package aoc.testing.support;

import static org.assertj.core.api.Assertions.assertThat;

import aoc.shared.input.PuzzleInput;
import aoc.testing.PuzzleOutput;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.testkit.engine.EngineTestKit;
import org.junit.platform.testkit.engine.Event;

/**
 * Runs selected Jupiter tests and returns what the launcher reported.
 */
public final class JupiterTests {

    private JupiterTests() {}

    public static List<String> invocationNames(Class<?> testClass, String methodName) {
        Method method = declaredCase(testClass, methodName);
        var results = EngineTestKit.engine("junit-jupiter")
                .selectors(DiscoverySelectors.selectMethod(testClass, method))
                .execute();
        results.testEvents().assertStatistics(stats -> stats.failed(0));
        return results.testEvents().succeeded().stream()
                .map(event -> event.getTestDescriptor().getDisplayName())
                .toList();
    }

    public static String failureText(Class<?> testClass) {
        var results = EngineTestKit.engine("junit-jupiter")
                .selectors(DiscoverySelectors.selectClass(testClass))
                .execute();
        List<Event> failed = results.allEvents().failed().list();
        assertThat(failed).as("expected %s to fail", testClass.getName()).isNotEmpty();
        StringBuilder text = new StringBuilder();
        for (Event event : failed) {
            event.getPayload(TestExecutionResult.class)
                    .flatMap(TestExecutionResult::getThrowable)
                    .ifPresent(throwable -> append(text, throwable));
        }
        return text.toString();
    }

    private static Method declaredCase(Class<?> testClass, String methodName) {
        try {
            return testClass.getDeclaredMethod(methodName, PuzzleInput.class, PuzzleOutput.class);
        } catch (NoSuchMethodException exception) {
            throw new IllegalStateException(
                    "No " + methodName + "(PuzzleInput, PuzzleOutput) on " + testClass.getName(), exception);
        }
    }

    private static void append(StringBuilder text, Throwable throwable) {
        List<Throwable> chain = new ArrayList<>();
        Throwable current = throwable;
        while (current != null && !chain.contains(current)) {
            chain.add(current);
            text.append(current.getMessage()).append('\n');
            current = current.getCause();
        }
    }
}
