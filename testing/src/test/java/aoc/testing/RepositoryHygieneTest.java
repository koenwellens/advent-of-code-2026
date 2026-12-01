package aoc.testing;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Test;

class RepositoryHygieneTest {

    @Test
    void ignoresSolutionPuzzleFilesAndTracksFixturesAndPlaceholders() throws Exception {
        Path root = repositoryRoot();
        List<Path> created = new ArrayList<>();
        Path puzzle = root.resolve("solutions/src/test/resources/day01/inputs/puzzle.txt");
        Path answer = root.resolve("solutions/src/test/resources/day01/outputs/part1/puzzle.txt");
        Path example = root.resolve("solutions/src/test/resources/day01/outputs/part2/example.txt");
        Path notes = root.resolve("solutions/src/test/resources/day02/notes.md");
        Path placeholder = root.resolve("solutions/src/test/resources/day01/inputs/.gitkeep");
        try {
            write(puzzle, "not-a-real-puzzle\n", created);
            write(answer, "123\n", created);
            write(example, "456\n", created);
            write(notes, "puzzle text\n", created);
            write(placeholder, "", created);

            assertThat(Files.readString(puzzle)).isEqualTo("not-a-real-puzzle\n");
            assertThat(ignored(root, puzzle)).isTrue();
            assertThat(ignored(root, answer)).isTrue();
            assertThat(ignored(root, example)).isTrue();
            assertThat(ignored(root, notes)).isTrue();
            assertThat(ignored(root, placeholder)).isFalse();
            assertThat(ignored(root, root.resolve("solutions/src/test/resources/.gitkeep"))).isFalse();
            assertThat(ignored(root, root.resolve("testing/src/test/resources/day00/inputs/example.txt"))).isFalse();
            assertThat(ignored(root, root.resolve("solutions/src/main/java/aoc/package-info.java"))).isFalse();
        } finally {
            created.sort(Comparator.reverseOrder());
            for (Path path : created) {
                Files.deleteIfExists(path);
            }
            deleteIfEmpty(root.resolve("solutions/src/test/resources/day01/outputs/part1"));
            deleteIfEmpty(root.resolve("solutions/src/test/resources/day01/outputs/part2"));
            deleteIfEmpty(root.resolve("solutions/src/test/resources/day01/outputs"));
            deleteIfEmpty(root.resolve("solutions/src/test/resources/day01/inputs"));
            deleteIfEmpty(root.resolve("solutions/src/test/resources/day01"));
            deleteIfEmpty(root.resolve("solutions/src/test/resources/day02"));
        }
    }

    @Test
    void wiresManualRunsOutOfTheDefaultMavenTestRun() throws IOException {
        String pom = Files.readString(repositoryRoot().resolve("pom.xml"));

        assertThat(pom).contains("<surefire.excludedGroups>puzzle-run</surefire.excludedGroups>");
        assertThat(pom).contains("<excludedGroups>${surefire.excludedGroups}</excludedGroups>");
        assertThat(pom).contains("<id>puzzle-runs</id>");
        assertThat(pom).contains("<groups>puzzle-run</groups>");
        assertThat(pom).contains("<id>all-tests</id>");
    }

    private static void write(Path path, String contents, List<Path> created) throws IOException {
        Files.createDirectories(path.getParent());
        Files.writeString(path, contents);
        created.add(path);
    }

    private static void deleteIfEmpty(Path directory) throws IOException {
        if (!Files.isDirectory(directory)) {
            return;
        }
        try (var entries = Files.list(directory)) {
            if (entries.findAny().isEmpty()) {
                Files.delete(directory);
            }
        }
    }

    private static boolean ignored(Path root, Path path) throws IOException, InterruptedException {
        String relative = root.relativize(path).toString().replace('\\', '/');
        Process process = new ProcessBuilder("git", "check-ignore", "-q", "--", relative)
                .directory(root.toFile())
                .redirectErrorStream(true)
                .start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        int code = process.waitFor();
        if (code == 0) {
            return true;
        }
        if (code == 1) {
            return false;
        }
        throw new IllegalStateException("git check-ignore exited " + code + " for " + relative + ": " + output);
    }

    private static Path repositoryRoot() {
        Path directory = Path.of("").toAbsolutePath();
        while (directory != null) {
            if (Files.isDirectory(directory.resolve(".git")) && Files.exists(directory.resolve("pom.xml"))) {
                return directory;
            }
            directory = directory.getParent();
        }
        throw new IllegalStateException("Cannot find the repository root from " + Path.of("").toAbsolutePath());
    }
}
