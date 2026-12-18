package org.example;

public class Main {

    public interface ExampleLibrary {
        double calculate(int a, double b, float c);

        long identity64(long value);

        float half(float value);

        @NativeName("store_value")
        void store(int value);

        @NativeName("read_value")
        int read();

        @NativeName("ascii_length")
        long asciiLength(String text);
    }

    public static void main(String[] args) {
        var lib = Native.load(System.getProperty("example.library"), ExampleLibrary.class);

        System.out.println("calculate(2, 3.5, 4.0f) = " + lib.calculate(2, 3.5, 4.0f));
        System.out.println("identity64(5_000_000_000L) = " + lib.identity64(5_000_000_000L));
        System.out.println("half(-2.5f) = " + lib.half(-2.5f));

        System.out.println("store_value(123)"); lib.store(123);
        System.out.println("read_value() = " + lib.read());

        System.out.println("ascii_length(\"Hello\") = " + lib.asciiLength("Hello"));
        System.out.println("ascii_length(\"\") = " + lib.asciiLength(""));
    }
}