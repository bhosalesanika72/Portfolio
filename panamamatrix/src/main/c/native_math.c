#include <stddef.h>

#ifdef _WIN32
#define PANAMAMATRIX_EXPORT __declspec(dllexport)
#else
#define PANAMAMATRIX_EXPORT
#endif

PANAMAMATRIX_EXPORT double pm_add(double left, double right) {
    return left + right;
}

PANAMAMATRIX_EXPORT double pm_subtract(double left, double right) {
    return left - right;
}

PANAMAMATRIX_EXPORT double pm_multiply(double left, double right) {
    return left * right;
}

PANAMAMATRIX_EXPORT double pm_divide(double left, double right) {
    return left / right;
}

PANAMAMATRIX_EXPORT float pm_sum_floats(const float *values, size_t length) {
    double sum = 0.0;

    for (size_t index = 0; index < length; index++) {
        sum += values[index];
    }

    return (float) sum;
}
