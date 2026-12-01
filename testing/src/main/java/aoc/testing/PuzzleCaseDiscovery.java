package aoc.testing;

import aoc.shared.input.PuzzleInput;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.params.provider.Arguments;

/**
 * Finds the input and expected output pairs for one {@link PuzzleCases} method.
 */
final class PuzzleCaseDiscovery {

    private PuzzleCaseDiscovery() {}

    static List<Arguments> arguments(Class<?> testClass, Method method) {
        PuzzleConventions.requireSignature(method);
        String day = PuzzleConventions.requireDay(testClass.getPackageName());
        String part = PuzzleConventions.requirePart(method);
        ClassLoader loader = ClasspathResources.loader(testClass);
        String outputDirectory = PuzzleConventions.outputDirectory(day, part);
        List<String> names = ClasspathResources.listTxtBaseNames(loader, outputDirectory);
        if (names.isEmpty()) {
            throw new IllegalStateException(
                    "No regression cases found for " + testClass.getName() + "#" + method.getName() + ". "
                            + "Add one or more <name>.txt files under " + outputDirectory + "/. "
                            + "Each name must match an input at " + day + "/inputs/<name>.txt. "
                            + "An input without an expected output is not a case yet.");
        }

        List<Arguments> arguments = new ArrayList<>(names.size());
        for (String name : names) {
            PuzzleConventions.requireOutputBaseName(name, outputDirectory);
            String inputPath = PuzzleConventions.inputFile(day, name);
            String outputPath = PuzzleConventions.outputFile(day, part, name);
            String input = ClasspathResources.readIfPresent(loader, inputPath);
            if (input == null) {
                throw new IllegalStateException(
                        "Expected output '" + outputPath + "' has no matching input '" + inputPath + "'. "
                                + "An output file without its input is a configuration error.");
            }
            arguments.add(Arguments.argumentSet(
                    name,
                    PuzzleInput.of(input),
                    PuzzleOutput.of(ClasspathResources.read(loader, outputPath))));
        }
        return List.copyOf(arguments);
    }
}
