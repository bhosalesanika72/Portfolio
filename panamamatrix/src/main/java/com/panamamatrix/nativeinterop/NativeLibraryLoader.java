package com.panamamatrix.nativeinterop;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.lang.foreign.Arena;
import java.lang.foreign.SymbolLookup;

public final class NativeLibraryLoader implements AutoCloseable {
    private final Arena arena;
    private final SymbolLookup symbolLookup;

    public NativeLibraryLoader(Path libraryPath) {
        Objects.requireNonNull(libraryPath, "libraryPath must not be null");
        Path absolutePath = libraryPath.toAbsolutePath().normalize();
        if (!Files.isRegularFile(absolutePath)) {
            throw new IllegalStateException("Native library does not exist: " + absolutePath);
        }

        arena = Arena.ofShared();
        try {
            symbolLookup = SymbolLookup.libraryLookup(absolutePath, arena);
        } catch (IllegalArgumentException exception) {
            arena.close();
            throw new IllegalStateException(
                    "Could not load native library '" + absolutePath
                            + "'. Check that it is a valid DLL matching this JVM's architecture.",
                    exception);
        }
    }

    public static NativeLibraryLoader loadDefault() {
        String configuredPath = System.getProperty("panamamatrix.native.path");
        Path libraryPath;
        if (configuredPath != null && !configuredPath.isBlank()) {
            libraryPath = Path.of(configuredPath);
        } else {
            String os = System.getProperty("os.name", "").toLowerCase();
            String fileName = os.contains("win") ? "panamamatrix.dll"
                    : os.contains("mac") ? "libpanamamatrix.dylib" : "libpanamamatrix.so";
            libraryPath = Path.of("target", "native", fileName);
        }
        return new NativeLibraryLoader(libraryPath);
    }

    public SymbolLookup symbolLookup() {
        return symbolLookup;
    }

    @Override
    public void close() {
        arena.close();
    }
}
