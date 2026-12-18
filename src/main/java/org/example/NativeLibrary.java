package org.example;

import java.lang.foreign.Arena;
import java.lang.foreign.Linker;
import java.lang.foreign.SymbolLookup;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class NativeLibrary {

    private final SymbolLookup lookup;
    private final Linker linker = Linker.nativeLinker();
    private final Map<Method, MethodHandle> handles = new HashMap<>();

    private NativeLibrary(SymbolLookup lookup) {
        this.lookup = lookup;
    }

    public static NativeLibrary open(String name) {
        try {
            Arena arena = Arena.ofAuto();
            SymbolLookup lookup = SymbolLookup.libraryLookup(name, arena);
            return new NativeLibrary(lookup);
        } catch (Exception e) {
            throw new RuntimeException("Не удалось загрузить библиотеку '" + name + "': " + e.getMessage());
        }
    }

    public void bindAll(Class<?> libraryType) {
        for (Method method : libraryType.getMethods()) {
            handles.put(method, link(method));
        }
    }

    public MethodHandle handleOf(Method method) {
        return handles.get(method);
    }

    private MethodHandle link(Method method) {
        String functionName = nativeNameOf(method);
        var address = lookup.findOrThrow(functionName);
        return linker.downcallHandle(address, Signatures.of(method));
    }

    private static String nativeNameOf(Method method) {
        NativeName annotation = method.getAnnotation(NativeName.class);
        return annotation == null ? method.getName() : annotation.value();
    }
}
