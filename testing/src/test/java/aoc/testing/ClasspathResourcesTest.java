package aoc.testing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ClasspathResourcesTest {

    @Test
    void listsFilesystemCasesInOrderAndSkipsOtherFiles(@TempDir Path root) throws Exception {
        Path directory = root.resolve("day90/outputs/part1");
        Files.createDirectories(directory.resolve("nested"));
        Files.writeString(directory.resolve("b.txt"), "2\n");
        Files.writeString(directory.resolve("a.txt"), "1\n");
        Files.writeString(directory.resolve("notes.md"), "ignore");
        Files.writeString(directory.resolve(".gitkeep"), "");
        Files.writeString(directory.resolve("nested/hidden.txt"), "nope\n");

        try (URLClassLoader loader = new URLClassLoader(new URL[] {root.toUri().toURL()})) {
            assertThat(ClasspathResources.listTxtBaseNames(loader, "day90/outputs/part1"))
                    .containsExactly("a", "b");
            assertThat(ClasspathResources.read(loader, "day90/outputs/part1/a.txt")).isEqualTo("1\n");
            assertThat(ClasspathResources.readIfPresent(loader, "day90/outputs/part1/missing.txt")).isNull();
        }
    }

    @Test
    void listsJarEntriesWithoutDirectoryRecords(@TempDir Path root) throws Exception {
        Path jar = root.resolve("cases.jar");
        try (JarOutputStream output = new JarOutputStream(Files.newOutputStream(jar))) {
            writeEntry(output, "jarcase/outputs/part1/zeta.txt", "z\n");
            writeEntry(output, "jarcase/outputs/part1/alpha.txt", "a\n");
            writeEntry(output, "jarcase/outputs/part1/nested/skip.txt", "no\n");
            writeEntry(output, "jarcase/outputs/part1/notes.md", "skip");
        }

        try (URLClassLoader loader = new URLClassLoader(
                new URL[] {jar.toUri().toURL()}, ClassLoader.getPlatformClassLoader())) {
            assertThat(ClasspathResources.listTxtBaseNames(loader, "jarcase/outputs/part1"))
                    .containsExactly("alpha", "zeta");
            assertThat(ClasspathResources.read(loader, "jarcase/outputs/part1/alpha.txt")).isEqualTo("a\n");
        }
    }

    @Test
    void missingDirectoryIsEmptyAndMissingFileFails(@TempDir Path root) throws Exception {
        try (URLClassLoader loader = new URLClassLoader(new URL[] {root.toUri().toURL()})) {
            assertThat(ClasspathResources.listTxtBaseNames(loader, "day90/outputs/part1")).isEmpty();
            assertThatThrownBy(() -> ClasspathResources.read(loader, "day90/inputs/puzzle.txt"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("day90/inputs/puzzle.txt");
        }
    }

    private static void writeEntry(JarOutputStream output, String name, String contents) throws Exception {
        output.putNextEntry(new JarEntry(name));
        output.write(contents.getBytes(StandardCharsets.UTF_8));
        output.closeEntry();
    }
}
