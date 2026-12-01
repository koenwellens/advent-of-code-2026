package aoc.testing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import aoc.day00.Day00;
import aoc.day00.nested.NestedDayPackage;
import aoc.day93.Day93;
import org.junit.jupiter.api.Test;

class PuzzleResourcesTest {

    @Test
    void resolvesDifferentDaysFromThePackage() {
        assertThat(PuzzleResources.forClass(Day00.class).day()).isEqualTo("day00");
        assertThat(PuzzleResources.forClass(Day93.class).day()).isEqualTo("day93");
    }

    @Test
    void doesNotWalkUpToADayPackage() {
        assertThatThrownBy(() -> PuzzleResources.forClass(NestedDayPackage.class))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("aoc.day00.nested")
                .hasMessageContaining("dayXX");
        assertThatThrownBy(() -> PuzzleResources.forClass(Probe.class))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("aoc.testing");
    }

    @Test
    void loadsEachNamedInputAndPreservesTheOutputFile() {
        PuzzleResources resources = PuzzleResources.forClass(Day00.class);

        assertThat(resources.input("example").longs()).containsExactly(1L, 2L, 3L);
        assertThat(resources.input("example2").longs()).containsExactly(4L, 5L);
        assertThat(resources.input("puzzle").longs()).containsExactly(10L, 20L, 30L);
        assertThat(resources.input("negatives").longs()).containsExactly(-2L, 4L);
        assertThat(resources.input("pending").longs()).containsExactly(7L);
        assertThat(ClasspathResources.read(Day00.class.getClassLoader(), "day00/outputs/part1/example.txt"))
                .isEqualTo("6\n");
    }

    @Test
    void missingInputNamesTheResource() {
        assertThatThrownBy(() -> PuzzleResources.forClass(Day00.class).input("missing"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("day00/inputs/missing.txt");
    }

    @Test
    void emptyOutputFileIsDistinctFromAMissingFile() {
        ClassLoader loader = Day93.class.getClassLoader();

        assertThat(ClasspathResources.readIfPresent(loader, "day93/outputs/part1/blank.txt")).isEmpty();
        assertThat(ClasspathResources.readIfPresent(loader, "day93/outputs/part1/absent.txt")).isNull();
    }

    @Test
    void rejectsNullClass() {
        assertThatThrownBy(() -> PuzzleResources.forClass(null))
                .isInstanceOf(NullPointerException.class);
    }

    private static final class Probe {}
}
