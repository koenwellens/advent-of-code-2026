package aoc.testing;

import aoc.shared.input.PuzzleInput;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Package, method, and resource-name rules shared by discovery and manual loading.
 */
final class PuzzleConventions {

    private static final Pattern DAY = Pattern.compile("day\\d{2}");
    private static final Pattern BASE_NAME = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._-]*");
    private static final Set<String> PARTS = Set.of("part1", "part2");

    private PuzzleConventions() {}

    static String requireDay(String packageName) {
        if (packageName == null || packageName.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot resolve the puzzle day from the default package. "
                            + "Put the test class in a package whose final segment is dayXX, for example aoc.day01.");
        }
        int dot = packageName.lastIndexOf('.');
        String segment = dot < 0 ? packageName : packageName.substring(dot + 1);
        if (!DAY.matcher(segment).matches()) {
            throw new IllegalArgumentException(
                    "Cannot resolve the puzzle day from package '" + packageName + "'. "
                            + "The final segment must be dayXX with exactly two digits, for example aoc.day01.");
        }
        return segment;
    }

    static String requirePart(Method method) {
        String name = method.getName();
        if (!PARTS.contains(name)) {
            throw new IllegalArgumentException(
                    "@PuzzleCases method " + method.getDeclaringClass().getName() + "#" + name
                            + " must be named part1 or part2. The puzzle part is taken from the method name.");
        }
        return name;
    }

    static void requireSignature(Method method) {
        Class<?>[] types = method.getParameterTypes();
        if (types.length == 2 && types[0] == PuzzleInput.class && types[1] == PuzzleOutput.class) {
            return;
        }
        String declared = Arrays.stream(types)
                .map(Class::getSimpleName)
                .collect(Collectors.joining(", ", "(", ")"));
        throw new IllegalArgumentException(
                "@PuzzleCases method " + method.getDeclaringClass().getName() + "#" + method.getName()
                        + " must accept exactly (PuzzleInput, PuzzleOutput) but declares " + declared + ".");
    }

    static String requireInputName(String name) {
        if (name == null) {
            throw new NullPointerException("name");
        }
        if (name.endsWith(".txt")) {
            throw new IllegalArgumentException(
                    "Input name '" + name + "' must not include the .txt extension.");
        }
        if (!BASE_NAME.matcher(name).matches()) {
            throw new IllegalArgumentException(
                    "Input name '" + name + "' must start with a letter or digit and then contain only "
                            + "letters, digits, '.', '_' or '-'.");
        }
        return name;
    }

    static void requireOutputBaseName(String baseName, String directory) {
        if (!BASE_NAME.matcher(baseName).matches()) {
            throw new IllegalStateException(
                    "Expected output '" + directory + "/" + baseName + ".txt' is not a valid case name. "
                            + "Use a name that starts with a letter or digit and then contains only "
                            + "letters, digits, '.', '_' or '-'.");
        }
    }

    static String inputFile(String day, String name) {
        return day + "/inputs/" + name + ".txt";
    }

    static String outputDirectory(String day, String part) {
        return day + "/outputs/" + part;
    }

    static String outputFile(String day, String part, String name) {
        return outputDirectory(day, part) + "/" + name + ".txt";
    }
}
