package org.example;

import java.lang.foreign.Arena;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.Arrays;

public class NativeInvocationHandler implements InvocationHandler {

    private final NativeLibrary library;

    public NativeInvocationHandler(NativeLibrary library) {
        this.library = library;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        Object[] arguments = args == null ? new Object[0] : args;
        try (Arena arena = Arena.ofConfined()) {
            Arrays.setAll(arguments, i -> toNative(arguments[i], arena));
            return library.handleOf(method).invokeWithArguments(arguments);
        }
    }

    private static Object toNative(Object argument, Arena arena) {
        if (argument instanceof String text) {
            validate(text);
            return arena.allocateFrom(text);
        }
        return argument;
    }

    private static void validate(String text) {
        for (char c : text.toCharArray()) {
            if (c == 0 || c > 127) {
                throw new IllegalArgumentException("Строка должна содержать только ASCII-символы без нулевых байтов");
            }
        }
    }
}
