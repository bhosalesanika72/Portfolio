package com.panamamatrix.nativeinterop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class NativeMathEngineTest {
    private static NativeMathEngine engine;

    @BeforeAll
    static void loadNativeLibrary() {
        engine = new NativeMathEngine();
    }

    @Test
    void performsNativeArithmetic() {
        assertEquals(7.0, engine.add(3.0, 4.0));
        assertEquals(-1.0, engine.subtract(3.0, 4.0));
        assertEquals(12.0, engine.multiply(3.0, 4.0));
        assertEquals(0.75, engine.divide(3.0, 4.0));
    }

    @Test
    void sumsNativeFloatArray() {
        assertEquals(6.5f, engine.sum(new float[]{1.25f, 2.0f, 3.25f}));
        assertEquals(0.0f, engine.sum(new float[0]));
    }

    @Test
    void rejectsNonFiniteOperands() {
        assertThrows(IllegalArgumentException.class, () -> engine.add(Double.NaN, 1.0));
        assertThrows(IllegalArgumentException.class, () -> engine.multiply(1.0, Double.POSITIVE_INFINITY));
    }

    @Test
    void rejectsNullOrNonFiniteArrayValues() {
        assertThrows(NullPointerException.class, () -> engine.sum(null));
        assertThrows(IllegalArgumentException.class,
                () -> engine.sum(new float[]{1.0f, Float.NaN}));
        assertThrows(IllegalArgumentException.class,
                () -> engine.sum(new float[]{Float.POSITIVE_INFINITY}));
    }

    @Test
    void rejectsDivisionByPositiveOrNegativeZero() {
        assertThrows(ArithmeticException.class, () -> engine.divide(1.0, 0.0));
        assertThrows(ArithmeticException.class, () -> engine.divide(1.0, -0.0));
    }

    @Test
    void reportsMissingNativeLibrary() {
        Path absentLibrary = Path.of("target", "missing-panamamatrix.dll");
        assertThrows(IllegalStateException.class, () -> new NativeLibraryLoader(absentLibrary));
    }

    @Test
    void rejectsUseAfterClose() {
        NativeMathEngine temporary = new NativeMathEngine();
        temporary.close();
        assertThrows(IllegalStateException.class, () -> temporary.add(1.0, 2.0));
    }
}
