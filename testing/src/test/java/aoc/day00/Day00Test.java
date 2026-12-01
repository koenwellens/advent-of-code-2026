package aoc.day00;

import static org.assertj.core.api.Assertions.assertThat;

import aoc.shared.input.PuzzleInput;
import aoc.testing.PuzzleCases;
import aoc.testing.PuzzleOutput;
import aoc.testing.PuzzleResources;
import aoc.testing.support.JupiterTests;
import java.lang.reflect.Method;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class Day00Test {

    private final Day00 solution = new Day00();

    private final PuzzleResources resources = PuzzleResources.forClass(getClass());

    @PuzzleCases
    void part1(PuzzleInput input, PuzzleOutput output) {
        assertThat(solution.part1(input)).isEqualTo(output.asLong());
    }

    @PuzzleCases
    void part2(PuzzleInput input, PuzzleOutput output) {
        assertThat(solution.part2(input)).isEqualTo(output.asLong());
    }

    @Test
    @Tag("puzzle-run")
    void runPart1() {
        System.out.println(solution.part1(resources.input("puzzle")));
    }

    @Test
    @Tag("puzzle-run")
    void runPart2() {
        System.out.println(solution.part2(resources.input("puzzle")));
    }

    @Test
    void handlesEmptyInput() {
        var input = PuzzleInput.of("");

        assertThat(solution.part1(input)).isZero();
        assertThat(solution.part2(input)).isEqualTo(1L);
    }

    @Test
    void sumsIntegersFromAString() {
        assertThat(solution.part1(PuzzleInput.of("1\n2\n3"))).isEqualTo(6L);
    }

    @Test
    void loadsNamedInputWithoutAnExpectedOutput() {
        assertThat(solution.part1(resources.input("pending"))).isEqualTo(7L);
        assertThat(getClass().getClassLoader().getResource("day00/outputs/part1/pending.txt")).isNull();
        assertThat(getClass().getClassLoader().getResource("day00/outputs/part2/pending.txt")).isNull();
    }

    @Test
    void manualRunsAreTaggedAndRegressionCasesAreNot() throws Exception {
        assertThat(tag(Day00Test.class.getDeclaredMethod("runPart1"))).isEqualTo("puzzle-run");
        assertThat(tag(Day00Test.class.getDeclaredMethod("runPart2"))).isEqualTo("puzzle-run");
        assertThat(caseMethod("part1").getAnnotation(Tag.class)).isNull();
        assertThat(caseMethod("part2").getAnnotation(Tag.class)).isNull();
    }

    @Test
    void discoversDifferentCasesForEachPart() {
        assertThat(JupiterTests.invocationNames(Day00Test.class, "part1"))
                .containsExactly("example", "example2", "puzzle");
        assertThat(JupiterTests.invocationNames(Day00Test.class, "part2"))
                .containsExactly("example", "example2", "negatives");
    }

    private static Method caseMethod(String name) throws NoSuchMethodException {
        return Day00Test.class.getDeclaredMethod(name, PuzzleInput.class, PuzzleOutput.class);
    }

    private static String tag(Method method) {
        Tag tag = method.getAnnotation(Tag.class);
        assertThat(tag).isNotNull();
        return tag.value();
    }
}
