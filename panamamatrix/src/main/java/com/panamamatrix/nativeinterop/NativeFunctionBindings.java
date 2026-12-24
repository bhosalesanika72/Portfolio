package com.panamamatrix.nativeinterop;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.util.Objects;

public final class NativeFunctionBindings {
    private static final FunctionDescriptor BINARY_DOUBLE =
            FunctionDescriptor.of(ValueLayout.JAVA_DOUBLE,
                    ValueLayout.JAVA_DOUBLE, ValueLayout.JAVA_DOUBLE);
    private static final FunctionDescriptor FLOAT_ARRAY_SUM =
            FunctionDescriptor.of(ValueLayout.JAVA_FLOAT,
                    ValueLayout.ADDRESS, ValueLayout.JAVA_LONG);

    private final MethodHandle add;
    private final MethodHandle subtract;
    private final MethodHandle multiply;
    private final MethodHandle divide;
    private final MethodHandle sumFloats;

    public NativeFunctionBindings(SymbolLookup symbolLookup) {
        Objects.requireNonNull(symbolLookup, "symbolLookup must not be null");
        Linker linker = Linker.nativeLinker();
        add = bind(linker, symbolLookup, "pm_add", BINARY_DOUBLE);
        subtract = bind(linker, symbolLookup, "pm_subtract", BINARY_DOUBLE);
        multiply = bind(linker, symbolLookup, "pm_multiply", BINARY_DOUBLE);
        divide = bind(linker, symbolLookup, "pm_divide", BINARY_DOUBLE);
        sumFloats = bind(linker, symbolLookup, "pm_sum_floats", FLOAT_ARRAY_SUM);
    }

    private static MethodHandle bind(Linker linker,
                                     SymbolLookup symbolLookup,
                                     String name,
                                     FunctionDescriptor descriptor) {
        MemorySegment symbol = symbolLookup.find(name)
                .orElseThrow(() -> new IllegalStateException(
                        "Native library is missing required function '" + name + "'."));
        return linker.downcallHandle(symbol, descriptor);
    }

    double add(double left, double right) {
        return invokeDouble(add, left, right, "pm_add");
    }

    double subtract(double left, double right) {
        return invokeDouble(subtract, left, right, "pm_subtract");
    }

    double multiply(double left, double right) {
        return invokeDouble(multiply, left, right, "pm_multiply");
    }

    double divide(double left, double right) {
        return invokeDouble(divide, left, right, "pm_divide");
    }

    float sumFloats(MemorySegment values, long length) {
        try {
            return (float) sumFloats.invokeExact(values, length);
        } catch (Throwable exception) {
            throw new IllegalStateException("Native function 'pm_sum_floats' failed.", exception);
        }
    }

    private static double invokeDouble(MethodHandle function, double left, double right, String name) {
        try {
            return (double) function.invokeExact(left, right);
        } catch (Throwable exception) {
            throw new IllegalStateException("Native function '" + name + "' failed.", exception);
        }
    }
}
