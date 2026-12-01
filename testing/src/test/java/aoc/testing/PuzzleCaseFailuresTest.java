package aoc.testing;

import static org.assertj.core.api.Assertions.assertThat;

import aoc.day91.OrphanOutputFixture;
import aoc.day92.EmptyOutputFixture;
import aoc.day94.InvalidMethodFixture;
import aoc.day95.InvalidSignatureFixture;
import aoc.day96.InvalidCaseNameFixture;
import aoc.notaday.InvalidPackageFixture;
import aoc.testing.support.JupiterTests;
import org.junit.jupiter.api.Test;

class PuzzleCaseFailuresTest {

    @Test
    void outputWithoutMatchingInputFails() {
        assertThat(JupiterTests.failureText(OrphanOutputFixture.class))
                .contains("day91/outputs/part1/orphan.txt")
                .contains("day91/inputs/orphan.txt");
    }

    @Test
    void emptyOutputDirectoryFails() {
        assertThat(JupiterTests.failureText(EmptyOutputFixture.class))
                .contains("No regression cases")
                .contains("day92/outputs/part1");
    }

    @Test
    void methodNameMustBePart1OrPart2() {
        assertThat(JupiterTests.failureText(InvalidMethodFixture.class))
                .contains("part1 or part2")
                .contains("#solve");
    }

    @Test
    void methodMustAcceptInputAndOutput() {
        assertThat(JupiterTests.failureText(InvalidSignatureFixture.class))
                .contains("(PuzzleInput, PuzzleOutput)")
                .contains("(String)");
    }

    @Test
    void invalidOutputFileNameFails() {
        assertThat(JupiterTests.failureText(InvalidCaseNameFixture.class))
                .contains("bad name.txt")
                .contains("valid case name");
    }

    @Test
    void packageMustEndInDayXX() {
        assertThat(JupiterTests.failureText(InvalidPackageFixture.class))
                .contains("aoc.notaday")
                .contains("dayXX");
    }
}
