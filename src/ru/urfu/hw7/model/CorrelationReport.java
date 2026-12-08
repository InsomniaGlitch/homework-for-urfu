package hw7.model;

import java.util.Objects;

record CorrelationReport(
    String methodName,
    double coefficient,
    CorrelationStrength strength,
    int sampleSize
) implements Comparable<CorrelationReport> {

    CorrelationReport {
        if (methodName == null || methodName.isBlank()) {
            throw new IllegalArgumentException("Method name must not be blank");
        }
        if (sampleSize < 2) {
            throw new IllegalArgumentException("Sample size must be at least 2");
        }
        Objects.requireNonNull(strength, "Strength must not be null");
    }

    public CorrelationReport withMethodName(String newName) {
        return new CorrelationReport(newName, this.coefficient, this.strength, this.sampleSize);
    }

    // 6. Для демонстрации работы используйте запись и перечисление в рабочих сценариях проекта, а не просто в main. Есть ещё 2 момента.
    public String summary() {
        return strength.recommendation(coefficient) + " | Метод: " + methodName + ", n=" + sampleSize;
    }

    @Override
    public int compareTo(CorrelationReport other) {
        Objects.requireNonNull(other, "Cannot compare with null report");
        boolean thisNaN = Double.isNaN(this.coefficient);
        boolean otherNaN = Double.isNaN(other.coefficient);
        if (thisNaN && otherNaN) return 0;
        if (thisNaN) return 1;
        if (otherNaN) return -1;
        int byAbs = Double.compare(Math.abs(other.coefficient), Math.abs(this.coefficient));
        if (byAbs != 0) return byAbs;
        return Double.compare(other.coefficient, this.coefficient);
    }
}
