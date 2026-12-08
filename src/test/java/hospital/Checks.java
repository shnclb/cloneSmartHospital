package hospital;

import java.util.Objects;

final class Checks {
    private static int count;

    private Checks() {
    }

    static int count() {
        return count;
    }

    static void equal(Object expected, Object actual) {
        count++;
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("Expected " + expected + ", got " + actual);
        }
    }

    static void contains(String contents, String fragment) {
        count++;
        if (!contents.contains(fragment)) {
            throw new AssertionError("Console output did not contain \"" + fragment + "\":\n" + contents);
        }
    }

    static void throwsType(Class<? extends RuntimeException> expected, Runnable operation) {
        count++;
        try {
            operation.run();
        } catch (RuntimeException failure) {
            if (expected.isInstance(failure)) {
                return;
            }
            throw new AssertionError("Expected " + expected.getSimpleName(), failure);
        }
        throw new AssertionError("Expected " + expected.getSimpleName() + ", but operation succeeded");
    }
}
