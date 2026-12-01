package aoc.testing;

import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.ArgumentsProvider;
import org.junit.jupiter.params.support.ParameterDeclarations;

/**
 * Supplies one {@code (PuzzleInput, PuzzleOutput)} pair per expected output file.
 */
public final class PuzzleArgumentsProvider implements ArgumentsProvider {

    @Override
    public Stream<? extends Arguments> provideArguments(
            ParameterDeclarations parameters, ExtensionContext context) {
        return PuzzleCaseDiscovery.arguments(
                context.getRequiredTestClass(),
                context.getRequiredTestMethod()).stream();
    }
}
