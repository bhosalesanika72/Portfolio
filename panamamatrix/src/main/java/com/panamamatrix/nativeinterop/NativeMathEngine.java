package com.panamamatrix.nativeinterop;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.nio.file.Path;
import java.util.Objects;

public final class NativeMathEngine implements AutoCloseable {
    private final NativeLibraryLoader libraryLoader;
    private final NativeFunctionBindings functions;
    private boolean closed;

    public NativeMathEngine() {
        this(NativeLibraryLoader.loadDefault());
    }

    public NativeMathEngine(Path libraryPath) {
        this(new NativeLibraryLoader(libraryPath));
    }

    private NativeMathEngine(NativeLibraryLoader libraryLoader) {
        this.libraryLoader = libraryLoader;
        try {
            functions = new NativeFunctionBindings(libraryLoader.symbolLookup());
        } catch (RuntimeException | Error exception) {
            libraryLoader.close();
            throw exception;
        }
    }

    public double add(double left, double right) {
        ensureOpen();
        validateOperands(left, right);
        return functions.add(left, right);
    }

    public double subtract(double left, double right) {
        ensureOpen();
        validateOperands(left, right);
        return functions.subtract(left, right);
    }

    public double multiply(double left, double right) {
        ensureOpen();
        validateOperands(left, right);
        return functions.multiply(left, right);
    }

    public double divide(double left, double right) {
        ensureOpen();
        validateOperands(left, right);
        if (right == 0.0) {
            throw new ArithmeticException("Division by zero is not allowed.");
        }
        return functions.divide(left, right);
    }

    public float sum(float[] values) {
        ensureOpen();
        Objects.requireNonNull(values, "values must not be null");
        for (int index = 0; index < values.length; index++) {
            if (!Float.isFinite(values[index])) {
                throw new IllegalArgumentException(
                        "values[" + index + "] must be finite.");
            }
        }

        try (Arena arena = Arena.ofConfined()) {
            MemorySegment nativeValues =
                    arena.allocate(ValueLayout.JAVA_FLOAT, Math.max(1L, values.length));
            if (values.length > 0) {
                nativeValues.copyFrom(MemorySegment.ofArray(values));
            }
            return functions.sumFloats(nativeValues, values.length);
        }
    }

    private static void validateOperands(double left, double right) {
        if (!Double.isFinite(left) || !Double.isFinite(right)) {
            throw new IllegalArgumentException("Operands must be finite numbers.");
        }
    }

    private void ensureOpen() {
        if (closed) {
            throw new IllegalStateException("NativeMathEngine is closed.");
        }
    }

    @Override
    public void close() {
        if (!closed) {
            libraryLoader.close();
            closed = true;
        }
    }
}
