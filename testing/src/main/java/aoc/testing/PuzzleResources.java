package aoc.testing;

import aoc.shared.input.PuzzleInput;
import java.util.Objects;

/**
 * Loads puzzle inputs for one test class.
 *
 * <p>The day is the final segment of the supplied class's package. {@code input("puzzle")}
 * reads {@code <day>/inputs/puzzle.txt} from that class's class loader. No expected output is
 * required. Instances are immutable.
 */
public final class PuzzleResources {

    private final String day;
    private final ClassLoader classLoader;

    private PuzzleResources(String day, ClassLoader classLoader) {
        this.day = day;
        this.classLoader = classLoader;
    }

    public static PuzzleResources forClass(Class<?> type) {
        Objects.requireNonNull(type, "type");
        return new PuzzleResources(
                PuzzleConventions.requireDay(type.getPackageName()),
                ClasspathResources.loader(type));
    }

    /**
     * Returns the {@code dayXX} directory name derived from the class package.
     */
    public String day() {
        return day;
    }

    /**
     * Loads {@code <day>/inputs/<name>.txt}. {@code name} does not include the extension.
     */
    public PuzzleInput input(String name) {
        String baseName = PuzzleConventions.requireInputName(name);
        String path = PuzzleConventions.inputFile(day, baseName);
        return PuzzleInput.of(ClasspathResources.read(classLoader, path));
    }
}
