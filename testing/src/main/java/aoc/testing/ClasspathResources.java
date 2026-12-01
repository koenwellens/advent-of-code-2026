package aoc.testing;

import java.io.IOException;
import java.io.InputStream;
import java.net.JarURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;

/**
 * Classpath reads and directory listings for filesystem and JAR resources.
 *
 * <p>A directory URL with the {@code file} protocol is listed directly. A {@code jar} URL is
 * listed from the archive entries under that directory. When the class loader cannot resolve the
 * directory itself, a {@link URLClassLoader} is scanned for a matching directory or JAR entry
 * prefix. Other class loaders that cannot resolve the directory URL are not scanned. Child
 * directories are not included. Only this project's test class loaders need to resolve
 * {@code target/test-classes} or an IDE output directory.
 */
final class ClasspathResources {

    private ClasspathResources() {}

    static ClassLoader loader(Class<?> type) {
        ClassLoader loader = type.getClassLoader();
        if (loader == null) {
            return ClassLoader.getSystemClassLoader();
        }
        return loader;
    }

    static String read(ClassLoader loader, String path) {
        String contents = readIfPresent(loader, path);
        if (contents == null) {
            throw new IllegalStateException(
                    "Missing classpath resource '" + path + "'. Add it under src/test/resources/" + path + ".");
        }
        return contents;
    }

    static String readIfPresent(ClassLoader loader, String path) {
        Objects.requireNonNull(loader, "loader");
        Objects.requireNonNull(path, "path");
        try (InputStream input = loader.getResourceAsStream(path)) {
            if (input == null) {
                return null;
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot read classpath resource '" + path + "'.", exception);
        }
    }

    /**
     * Returns the base names of {@code .txt} files directly inside {@code directory}, in
     * lexicographic order. A missing directory yields an empty list.
     */
    static List<String> listTxtBaseNames(ClassLoader loader, String directory) {
        Objects.requireNonNull(loader, "loader");
        Objects.requireNonNull(directory, "directory");
        String normalized = stripTrailingSlash(directory);
        List<String> names = new ArrayList<>();
        for (String fileName : listChildFileNames(loader, normalized)) {
            if (fileName.endsWith(".txt")) {
                names.add(fileName.substring(0, fileName.length() - 4));
            }
        }
        names.sort(Comparator.naturalOrder());
        return List.copyOf(names);
    }

    private static List<String> listChildFileNames(ClassLoader loader, String directory) {
        URL url = loader.getResource(directory);
        if (url == null) {
            url = loader.getResource(directory + "/");
        }
        if (url != null) {
            return switch (url.getProtocol()) {
                case "file" -> listFileDirectory(url);
                case "jar" -> listJarUrl(url, directory);
                default -> throw new IllegalStateException(
                        "Cannot list classpath directory '" + directory + "'. Unsupported protocol '"
                                + url.getProtocol() + "'. Filesystem directories and JAR archives are supported.");
            };
        }
        if (loader instanceof URLClassLoader urlClassLoader) {
            return listFromRoots(urlClassLoader.getURLs(), directory);
        }
        return List.of();
    }

    private static List<String> listFromRoots(URL[] roots, String directory) {
        LinkedHashSet<String> names = new LinkedHashSet<>();
        for (URL root : roots) {
            names.addAll(listRoot(root, directory));
        }
        return List.copyOf(names);
    }

    private static List<String> listRoot(URL root, String directory) {
        if (!"file".equals(root.getProtocol())) {
            return List.of();
        }
        try {
            Path path = Path.of(root.toURI());
            if (Files.isDirectory(path)) {
                Path nested = path.resolve(directory);
                if (Files.isDirectory(nested)) {
                    return regularFiles(nested);
                }
                return List.of();
            }
            Path fileName = path.getFileName();
            if (fileName != null && fileName.toString().endsWith(".jar") && Files.isRegularFile(path)) {
                return listJarFile(path, directory);
            }
            return List.of();
        } catch (URISyntaxException | IOException exception) {
            throw new IllegalStateException("Cannot list classpath root " + root, exception);
        }
    }

    private static List<String> listFileDirectory(URL url) {
        try {
            Path directory = Path.of(url.toURI());
            if (!Files.isDirectory(directory)) {
                throw new IllegalStateException("Classpath resource is not a directory: " + url);
            }
            return regularFiles(directory);
        } catch (URISyntaxException | IOException exception) {
            throw new IllegalStateException("Cannot list classpath directory " + url, exception);
        }
    }

    private static List<String> regularFiles(Path directory) throws IOException {
        try (Stream<Path> entries = Files.list(directory)) {
            return entries
                    .filter(Files::isRegularFile)
                    .map(path -> path.getFileName().toString())
                    .toList();
        }
    }

    private static List<String> listJarUrl(URL url, String directory) {
        try {
            JarURLConnection connection = (JarURLConnection) url.openConnection();
            connection.setUseCaches(false);
            try (JarFile jarFile = connection.getJarFile()) {
                return entriesIn(jarFile, directory);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot list JAR directory " + url, exception);
        }
    }

    private static List<String> listJarFile(Path jar, String directory) throws IOException {
        try (JarFile jarFile = new JarFile(jar.toFile())) {
            return entriesIn(jarFile, directory);
        }
    }

    private static List<String> entriesIn(JarFile jarFile, String directory) {
        String prefix = directory + "/";
        return jarFile.stream()
                .filter(entry -> !entry.isDirectory())
                .map(JarEntry::getName)
                .filter(name -> name.startsWith(prefix))
                .map(name -> name.substring(prefix.length()))
                .filter(rest -> !rest.isEmpty() && !rest.contains("/"))
                .toList();
    }

    private static String stripTrailingSlash(String directory) {
        if (directory.endsWith("/")) {
            return directory.substring(0, directory.length() - 1);
        }
        return directory;
    }
}
