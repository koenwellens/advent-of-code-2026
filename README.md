# Advent of Code 2026

Java workspace for solving [Advent of Code 2026](https://adventofcode.com/2026). Puzzle code stays free of files, expected answers, and test libraries. Adding an expected-output file adds a regression test.

## Prerequisites

- JDK 25
- Maven 3.9 or newer
- IntelliJ IDEA, if you want the IDE runner

Import the repository by opening the root `pom.xml` as a Maven project and selecting JDK 25. Tests use the classpath, so no working-directory setting is required. Run a test from the gutter icon.

## Modules

| Module | Role |
| --- | --- |
| `shared` | Production input type `PuzzleInput`. No JUnit or AssertJ on the compile classpath. |
| `testing` | `PuzzleOutput`, `PuzzleResources`, and `@PuzzleCases`. Depends on `shared` and JUnit. |
| `solutions` | One package per day. Compile scope: `shared`. Test scope: `testing`, JUnit, AssertJ. |

`testing` also contains a synthetic sum/product example (`aoc.day00`) and a multiline-string example (`aoc.day93`). Those are fixtures, not Advent of Code puzzles. Real solutions go in `solutions`.

## Run tests

Regression tests, from the repository root:

```bash
mvn clean verify
```

`@Tag("puzzle-run")` methods are excluded from that run. They are for executing a puzzle before the answer is known.

One day, once `Day01Test` exists:

```bash
mvn test -pl solutions -Dtest=Day01Test
```

Manual runs only:

```bash
mvn test -Ppuzzle-runs
mvn test -pl solutions -Ppuzzle-runs -Dtest=Day01Test#runPart1
```

Regression tests and manual runs together:

```bash
mvn test -Pall-tests
```

In IntelliJ, run `runPart1` directly. The IDE does not apply the Maven tag filter. Surefire writes successful `System.out` output to `target/surefire-reports`.

The synthetic example:

```bash
mvn test -pl testing -Dtest=Day00Test,Day93Test
mvn test -pl testing -Ppuzzle-runs -Dtest=Day00Test
```

## New day

No registry or Maven change is required.

1. Create `solutions/src/main/java/aoc/day02/Day02.java`.
2. Create `solutions/src/test/java/aoc/day02/Day02Test.java`.
3. Add inputs under `solutions/src/test/resources/day02/inputs/`.
4. Add expected outputs under `solutions/src/test/resources/day02/outputs/part1/` and `part2/`.

```java
package aoc.day02;

import aoc.shared.input.PuzzleInput;

public class Day02 {

    public long part1(PuzzleInput input) {
        return 0L;
    }

    public long part2(PuzzleInput input) {
        return 0L;
    }
}
```

```java
package aoc.day02;

import static org.assertj.core.api.Assertions.assertThat;

import aoc.shared.input.PuzzleInput;
import aoc.testing.PuzzleCases;
import aoc.testing.PuzzleOutput;
import aoc.testing.PuzzleResources;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class Day02Test {

    private final Day02 solution = new Day02();

    private final PuzzleResources resources =
            PuzzleResources.forClass(getClass());

    @PuzzleCases
    void part1(PuzzleInput input, PuzzleOutput output) {
        assertThat(solution.part1(input))
                .isEqualTo(output.asLong());
    }

    @PuzzleCases
    void part2(PuzzleInput input, PuzzleOutput output) {
        assertThat(solution.part2(input))
                .isEqualTo(output.asLong());
    }

    @Test
    @Tag("puzzle-run")
    void runPart1() {
        System.out.println(
                solution.part1(resources.input("puzzle")));
    }

    @Test
    @Tag("puzzle-run")
    void runPart2() {
        System.out.println(
                solution.part2(resources.input("puzzle")));
    }

    @Test
    void handlesEmptyInput() {
        var input = PuzzleInput.of("");

        assertThat(solution.part1(input)).isZero();
    }
}
```

Return `int`, `long`, `BigInteger`, `String`, or another type. Compare it with `asInt()`, `asLong()`, `asBigInteger()`, or `asString()`. There is no shared solution interface and no required `main` method.

Ordinary `@Test` methods stay available. They do not need resource files.

## Conventions

The day is the final package segment. `aoc.day01` reads `day01/` on the test classpath. The segment is `day` plus exactly two digits. A subpackage such as `aoc.day01.part` does not count.

`@PuzzleCases` reads the part from the method name. Only `part1` and `part2` are accepted. The method parameters are exactly `(PuzzleInput, PuzzleOutput)`.

```text
src/test/resources/day01/
├── inputs/
│   ├── example.txt
│   ├── example2.txt
│   └── puzzle.txt
└── outputs/
    ├── part1/
    │   ├── example.txt
    │   └── puzzle.txt
    └── part2/
        └── example.txt
```

An output file pairs with the input of the same name. `outputs/part1/example.txt` runs against `inputs/example.txt`. Part 1 and part 2 can use different names. Only `.txt` files directly in that directory are cases, in lexicographic file-name order. IntelliJ shows each invocation as that file name without `.txt`.

An input with no output is valid. Use it from a manual run:

```java
resources.input("puzzle"); // day01/inputs/puzzle.txt
```

The name has no extension. After Advent of Code accepts the answer, add `outputs/part1/puzzle.txt`. The existing `@PuzzleCases` method picks it up. No Java change.

An output with no matching input fails. A `@PuzzleCases` method with no output files fails. An empty output file is a real expected answer and is different from a missing file.

Case names start with a letter or digit and then use letters, digits, `.`, `_`, or `-`.

Files under `solutions/src/test/resources/` are gitignored, except `.gitkeep` placeholders. Put personal inputs and answers there. Fixtures under `testing/src/test/resources/` are committed. This project does not download puzzles or use a session token.

## Input and output text

`PuzzleInput.of("1\n2\n3")` keeps that string as `raw()`.

`lines()` follows `BufferedReader.readLine()`: `\n`, `\r`, and `\r\n` are terminators, a final terminator does not add a line, and blank lines stay as `""`. Spaces on a line are kept.

`blocks()` splits on empty lines. A line of spaces is content, not a separator. Consecutive empty lines are one separator. Each block joins its lines with `\n`.

`ints()` and `longs()` parse one trimmed decimal number per line. A leading `+` or `-` is accepted. A blank or non-numeric line throws `IllegalArgumentException`. An empty input returns an empty list.

`PuzzleOutput.raw()` is the file contents. `asString()` drops one trailing line ending (`\r\n`, `\n`, or `\r`) and leaves every other character in place, including internal line endings and surrounding spaces. A file that contains only a newline has an empty textual answer; its raw value still contains the newline. Numeric methods trim that text, accept one leading `+`, and parse a decimal integer. Invalid numbers throw `IllegalArgumentException`.

Resource files in git use LF (see `.gitattributes`). The parsers still accept Windows line endings.

## Limitations

- Directory listing supports `file:` and `jar:` classpaths. A `URLClassLoader` is also scanned when the directory URL itself cannot be resolved, which covers JAR entries that have no directory record. Other class loaders that cannot resolve the directory are not scanned. Maven and IntelliJ both expose test resources as directories.
- Nested archives, such as a JAR inside another archive, are not listed.
- `@PuzzleCases` does not accept extra parameters such as `TestInfo`.
- There is no puzzle downloader.
