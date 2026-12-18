package org.example;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

public class NativeInvocationHandler implements InvocationHandler {

    private final NativeLibrary library;

    public NativeInvocationHandler(NativeLibrary library) {
        this.library = library;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        Object[] arguments = args == null ? new Object[0] : args;
        return library.handleOf(method).invokeWithArguments(arguments);
    }
}
