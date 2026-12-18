package org.example;

import java.lang.reflect.Proxy;

public class Native {

    public static <T> T load(String libraryName, Class<T> libraryType) {
        if (!libraryType.isInterface()) {
            throw new IllegalArgumentException(libraryType.getName() + " должен быть интерфейсом");
        }

        NativeLibrary library = NativeLibrary.open(libraryName);
        library.bindAll(libraryType);

        Object proxy = Proxy.newProxyInstance(
                libraryType.getClassLoader(),
                new Class<?>[]{ libraryType },
                new NativeInvocationHandler(library));
        return libraryType.cast(proxy);
    }
}
