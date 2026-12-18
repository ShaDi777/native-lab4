package org.example;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemoryLayout;
import java.lang.reflect.Method;
import java.util.Arrays;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_DOUBLE;
import static java.lang.foreign.ValueLayout.JAVA_FLOAT;
import static java.lang.foreign.ValueLayout.JAVA_INT;
import static java.lang.foreign.ValueLayout.JAVA_LONG;

public class Signatures {

    static FunctionDescriptor of(Method method) {
        MemoryLayout result = layoutOf(method.getReturnType());
        MemoryLayout[] arguments = Arrays.stream(method.getParameterTypes())
                .map(Signatures::layoutOf)
                .toArray(MemoryLayout[]::new);

        return result == null
                ? FunctionDescriptor.ofVoid(arguments)
                : FunctionDescriptor.of(result, arguments);
    }

    private static MemoryLayout layoutOf(Class<?> type) {
        return switch (type.getName()) {
            case "int" -> JAVA_INT;
            case "long" -> JAVA_LONG; // Linker.nativeLinker().canonicalLayouts().get("size_t")
            case "float" -> JAVA_FLOAT;
            case "double" -> JAVA_DOUBLE;
            case "java.lang.String" -> ADDRESS;
            case "void" -> null;
            default -> throw new IllegalArgumentException("Неподдерживаемый тип: " + type.getName());
        };
    }
}
