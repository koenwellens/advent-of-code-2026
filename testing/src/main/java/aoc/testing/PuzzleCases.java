package aoc.testing;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.params.ParameterizedInvocationConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ArgumentsSource;

/**
 * Runs one invocation for every expected output of a puzzle part.
 *
 * <p>The day is the final segment of the test class package and must match {@code day} plus
 * exactly two digits, for example {@code aoc.day01}. The part is the method name and must be
 * {@code part1} or {@code part2}. The method must accept exactly
 * {@code (PuzzleInput, PuzzleOutput)}.
 *
 * <p>Cases are the {@code .txt} files in {@code <day>/outputs/<part>/}, ordered lexicographically
 * by file name. Each file loads the input {@code <day>/inputs/<name>.txt}. The invocation display
 * name is {@code <name>}. An input with no expected output is not a case. An output with no
 * matching input fails the test. A part with no expected outputs fails the test.
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@ParameterizedTest(name = ParameterizedInvocationConstants.ARGUMENT_SET_NAME_PLACEHOLDER)
@ArgumentsSource(PuzzleArgumentsProvider.class)
public @interface PuzzleCases {
}
