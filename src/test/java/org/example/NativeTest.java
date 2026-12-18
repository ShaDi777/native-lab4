package org.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NativeTest {

    private static final String EXAMPLE_LIBRARY = System.getProperty("example.library");

    private interface MathLibrary {
        double sqrt(double x);

        double pow(double x, double y);

        double hypot(double x, double y);
    }

    private interface StandardLibrary {
        @NativeName("abs")
        int absoluteValue(int value);

        int getpid();
    }

    private interface ExampleLibrary {
        double calculate(int a, double b, float c);

        long identity64(long value);

        float half(float value);

        @NativeName("store_value")
        void store(int value);

        @NativeName("read_value")
        int read();

        @NativeName("ascii_length")
        long length(String text);
    }

    private static String systemLibrary() {
        if (System.getProperty("os.name").startsWith("Mac")) {
            return "libSystem.dylib";
        }
        return "libm.so.6";
    }

    @Test
    void mathLibraryCalls() {
        MathLibrary math = Native.load(systemLibrary(), MathLibrary.class);

        assertEquals(4.0, math.sqrt(16.0), 0.0);
        assertEquals(1024.0, math.pow(2.0, 10.0), 0.0);
        assertEquals(5.0, math.hypot(3.0, 4.0), 0.0);
    }

    @Test
    void multipleLibrariesAndRepeatedCalls() {
        ExampleLibrary example = Native.load(EXAMPLE_LIBRARY, ExampleLibrary.class);
        MathLibrary math = Native.load(systemLibrary(), MathLibrary.class);
        StandardLibrary standard = Native.load(systemLibrary(), StandardLibrary.class);

        for (int i = 0; i < 3; i++) {
            assertEquals(16.0, example.calculate(2, 3.5, 4.0f), 0.0);
            assertEquals(5_000_000_000L, example.identity64(5_000_000_000L));
            assertEquals(4.0, math.sqrt(16.0), 0.0);
            assertEquals(42, standard.absoluteValue(-42));
            assertTrue(standard.getpid() > 0);
        }
    }

    @Test
    void mixedArguments() {
        ExampleLibrary lib = Native.load(EXAMPLE_LIBRARY, ExampleLibrary.class);

        assertEquals(16.0, lib.calculate(2, 3.5, 4.0f), 0.0);
    }

    @Test
    void longBeyondIntRange() {
        ExampleLibrary lib = Native.load(EXAMPLE_LIBRARY, ExampleLibrary.class);

        assertEquals(5_000_000_000L, lib.identity64(5_000_000_000L));
    }

    @Test
    void floatArgumentAndResult() {
        ExampleLibrary lib = Native.load(EXAMPLE_LIBRARY, ExampleLibrary.class);

        assertEquals(-1.25f, lib.half(-2.5f), 0.0f);
    }

    @Test
    void voidResultAndNoArguments() {
        ExampleLibrary lib = Native.load(EXAMPLE_LIBRARY, ExampleLibrary.class);

        lib.store(7);
        assertEquals(7, lib.read());
        lib.store(-3);
        assertEquals(-3, lib.read());
    }

    @Test
    void stringArguments() {
        ExampleLibrary lib = Native.load(EXAMPLE_LIBRARY, ExampleLibrary.class);

        assertEquals(5L, lib.length("Hello"));
        assertEquals(0L, lib.length(""));
    }

    @Test
    void invalidStringsRejected() {
        ExampleLibrary lib = Native.load(EXAMPLE_LIBRARY, ExampleLibrary.class);

        assertThrows(IllegalArgumentException.class, () -> lib.length("a\u0000b"));
        assertThrows(IllegalArgumentException.class, () -> lib.length("привет"));
    }

    @Test
    void nativeNameAndMethodNameBinding() {
        StandardLibrary lib = Native.load(systemLibrary(), StandardLibrary.class);

        assertEquals(123, lib.absoluteValue(-123));
        assertTrue(lib.getpid() > 0);
    }

    @Test
    void missingLibraryFails() {
        assertThrows(RuntimeException.class,
                () -> Native.load("no_such_library_12345", MathLibrary.class));
    }

    @Test
    void missingFunctionFails() {
        interface NoSuchFunction {
            double missingFunction();
        }

        assertThrows(RuntimeException.class,
                () -> Native.load(EXAMPLE_LIBRARY, NoSuchFunction.class));
    }

    @Test
    void unsupportedTypesFail() {
        interface BadParameter {
            double calculate(int a, double b, float c, boolean flag);
        }

        interface BadResult {
            @NativeName("calculate")
            boolean calculate();
        }

        assertThrows(IllegalArgumentException.class,
                () -> Native.load(EXAMPLE_LIBRARY, BadParameter.class));
        assertThrows(IllegalArgumentException.class,
                () -> Native.load(EXAMPLE_LIBRARY, BadResult.class));
    }

    @Test
    void nonInterfaceTypeFails() {
        assertThrows(IllegalArgumentException.class,
                () -> Native.load(EXAMPLE_LIBRARY, String.class));
    }
}
