# PanamaMatrix Module 3: Native C Interoperability

This standalone Java 25 Maven project calls functions exported by `native_math.c`
through the Foreign Function & Memory (FFM) API. It does not use JNI. The existing
workspace is a static portfolio and does not contain Module 1 or Module 2; this
project is isolated in `panamamatrix/` and does not modify the portfolio files.

## Windows 11 build

Install a **64-bit** C toolchain compatible with the 64-bit JDK. For MinGW-w64,
the compiler target should be `x86_64-w64-mingw32` (verify with
`gcc -dumpmachine`). Add its `bin` directory to `PATH`. The `gcc` currently found
on this machine reports `mingw32`, a 32-bit target, and cannot produce a DLL
loadable by the installed 64-bit JVM.

One option is MSYS2 with its UCRT64 toolchain. Install MSYS2, open the
**MSYS2 UCRT64** terminal, then run:

```bash
pacman -S --needed mingw-w64-ucrt-x86_64-gcc
```

Add `C:\msys64\ucrt64\bin` to Windows `PATH`, open a new PowerShell, and check
that `gcc -dumpmachine` reports an x86_64 Windows target before building.

From this directory, compile the DLL manually:

```powershell
New-Item -ItemType Directory -Force target\native | Out-Null
gcc -std=c11 -O2 -Wall -Wextra -shared -o target\native\panamamatrix.dll src\main\c\native_math.c
```

Maven runs the same native compilation in `generate-resources`, before Java
compilation and tests:

```powershell
mvn clean compile
mvn test
```

The native methods are loaded from `target\native\panamamatrix.dll`. To use a
different built library, set `-Dpanamamatrix.native.path=C:\path\to\library.dll`.
The array-sum binding uses a 64-bit `size_t`, matching Windows 11 x64.

## Example

```java
try (NativeMathEngine math = new NativeMathEngine()) {
    System.out.println(math.add(3, 4));
    System.out.println(math.sum(new float[]{1.25f, 2.0f, 3.25f}));
}
```

Expected output after building a compatible DLL:

```text
7.0
6.5
```
