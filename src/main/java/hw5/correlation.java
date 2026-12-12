package hw5;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

public class correlation {
    private static final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("1. Calculate Pearson correlation\n2. Calculate Spearman correlation"
                    + "\n3. Compare both methods\n4. App info\n5. Devinfo\n0. Exit");
            String choice = in.nextLine().trim();
            if (isExit(choice)) {
                return;
            }
            switch (choice) {
                case "1":
                    calculate(false);
                    break;
                case "2":
                    calculate(true);
                    break;
                case "3":
                    compareMethods();
                    break;
                case "4":
                    System.out.println("Calculates Pearson and Spearman correlation coefficients.");
                    break;
                case "5":
                    System.out.println("Rasputin M.A., nothing else you need to know.");
                    break;
                default:
                    System.out.println("Whatever you've just typed in, don't type it in again, I beg of you.");
            }
        }
    }

    private static void calculate(boolean useSpearman) {
        double[] x = readData("X", -1);
        if (x == null) {
            return;
        }
        double[] y = readData("Y", x.length);
        if (y == null) {
            return;
        }
        correlationAnalysis analysis = useSpearman
                ? new spearmanAnalysis("Spearman", x, y, true)
                : new pearsonAnalysis("Pearson", x, y, true);
        System.out.println("Result: " + analysis.calculate());
    }

    // Обработать объекты через общий тип: ... список общего типа.
    private static void compareMethods() {
        double[] x = readData("X", -1);
        if (x == null) {
            return;
        }
        double[] y = readData("Y", x.length);
        if (y == null) {
            return;
        }
        List<correlationAnalysis> analyses = new ArrayList<>();
        analyses.add(new pearsonAnalysis("Pearson", x, y, true));
        analyses.add(new spearmanAnalysis("Spearman", x, y, true));
        Collections.sort(analyses);
        System.out.println("Methods ranked by absolute correlation strength:");
        for (correlationAnalysis analysis : analyses) {
            System.out.println(analysis.getName() + ": " + analysis.calculate());
        }
    }

    private static double[] readData(String name, int expectedLength) {
        while (true) {
            System.out.println("Type in your spaced-out " + name + " values"
                    + (expectedLength < 0 ? " (no less than 2)" : " (exactly " + expectedLength + ")")
                    + "; you can always use exit to take a step back.");
            String input = in.nextLine().trim();
            if (isExit(input)) {
                return null;
            }
            String[] values = input.isEmpty() ? new String[0] : input.split("\\s+");
            if (values.length < 2 || (expectedLength >= 0 && values.length != expectedLength)) {
                System.out.println("SMH you've got those basic requirements wrong.");
                continue;
            }
            double[] result = new double[values.length];
            try {
                for (int i = 0; i < values.length; i++) {
                    result[i] = Double.parseDouble(values[i]);
                    if (!Double.isFinite(result[i])) {
                        throw new NumberFormatException();
                    }
                }
                return result;
            } catch (NumberFormatException e) {
                System.out.println("SMH you can't even type proper values in, what a bum.");
            }
        }
    }

    private static boolean isExit(String input) {
        return input.equalsIgnoreCase("выход") || input.equalsIgnoreCase("exit")
                || input.equalsIgnoreCase("q") || input.equals("0");
    }
}

// Создать иерархию минимум из абстрактного базового класса ...
// Выбрать и реализовать один интерфейс: Comparable<T> — чтобы сортировать объекты стандартными средствами Java по осмысленному критерию ...
abstract class correlationAnalysis implements Comparable<correlationAnalysis> {
    private final String name;
    private final double[] x;
    private final double[] y;

    protected correlationAnalysis(String name, double[] x, double[] y) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name must not be blank");
        }
        if (x == null || y == null) {
            throw new IllegalArgumentException("Data arrays must not be null");
        }
        if (x.length < 2 || x.length != y.length) {
            throw new IllegalArgumentException("Arrays must have equal lengths of at least 2");
        }
        validateFinite(x, "X");
        validateFinite(y, "Y");
        this.name = name.trim();
        this.x = x.clone();
        this.y = y.clone();
    }

    private static void validateFinite(double[] values, String label) {
        for (double value : values) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException(label + " values must be finite numbers");
            }
        }
    }

    public final String getName() { return name; }
    protected final double[] getX() { return x.clone(); }
    protected final double[] getY() { return y.clone(); }

    public abstract double calculate();

    
    // Выбрать и реализовать один интерфейс: Comparable<T> — чтобы сортировать объекты стандартными средствами Java по осмысленному критерию ...
    @Override
    public final int compareTo(correlationAnalysis other) {
        Objects.requireNonNull(other, "Cannot compare with null analysis");
        double thisCoefficient = calculate();
        double otherCoefficient = other.calculate();
        boolean thisUndefined = !Double.isFinite(thisCoefficient);
        boolean otherUndefined = !Double.isFinite(otherCoefficient);
        if (thisUndefined != otherUndefined) return thisUndefined ? 1 : -1;
        if (thisUndefined) return getName().compareTo(other.getName());
        int byStrength = Double.compare(Math.abs(otherCoefficient), Math.abs(thisCoefficient));
        if (byStrength != 0) return byStrength;
        int byCoefficient = Double.compare(otherCoefficient, thisCoefficient);
        if (byCoefficient != 0) return byCoefficient;
        int byName = getName().compareTo(other.getName());
        return byName != 0 ? byName : getClass().getName().compareTo(other.getClass().getName());
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{name='" + name + "', x="
                + Arrays.toString(x) + ", y=" + Arrays.toString(y) + '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        correlationAnalysis other = (correlationAnalysis) object;
        return name.equals(other.name)
                && Arrays.equals(x, other.x)
                && Arrays.equals(y, other.y);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(getClass(), name);
        result = 31 * result + Arrays.hashCode(x);
        result = 31 * result + Arrays.hashCode(y);
        return result;
    }
}

// ...  и двух конкретных наследников ...
final class pearsonAnalysis extends correlationAnalysis {
    private final boolean clampToUnitInterval;

    public pearsonAnalysis(String name, double[] x, double[] y, boolean clampToUnitInterval) {
        super(name, x, y);
        this.clampToUnitInterval = clampToUnitInterval;
    }

    @Override
    public double calculate() {
        double[] x = getX();
        double[] y = getY();
        double meanX = mean(x);
        double meanY = mean(y);
        double numerator = 0.0, sumX = 0.0, sumY = 0.0;
        for (int i = 0; i < x.length; i++) {
            double dx = x[i] - meanX;
            double dy = y[i] - meanY;
            numerator += dx * dy;
            sumX += dx * dx;
            sumY += dy * dy;
        }
        if (sumX == 0.0 || sumY == 0.0) return Double.NaN;
        double result = numerator / Math.sqrt(sumX * sumY);
        return clampToUnitInterval ? Math.max(-1.0, Math.min(1.0, result)) : result;
    }

    private static double mean(double[] values) {
        double sum = 0.0;
        for (double value : values) sum += value;
        return sum / values.length;
    }

    @Override
    public String toString() {
        return super.toString().replaceFirst("\\}$", ", clampToUnitInterval=" + clampToUnitInterval + "}");
    }

    @Override
    public boolean equals(Object object) {
        return super.equals(object)
                && clampToUnitInterval == ((pearsonAnalysis) object).clampToUnitInterval;
    }

    @Override
    public int hashCode() {
        return 31 * super.hashCode() + Boolean.hashCode(clampToUnitInterval);
    }
}

// ...  и двух конкретных наследников ...
final class spearmanAnalysis extends correlationAnalysis {
    private final boolean averageTies;

    public spearmanAnalysis(String name, double[] x, double[] y, boolean averageTies) {
        super(name, x, y);
        this.averageTies = averageTies;
    }

    @Override
    public double calculate() {
        double[] ranksX = ranks(getX());
        double[] ranksY = ranks(getY());
        pearsonAnalysis rankCorrelation = new pearsonAnalysis("rank correlation", ranksX, ranksY, true);
        return rankCorrelation.calculate();
    }

    private double[] ranks(double[] values) {
        Integer[] order = new Integer[values.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, (a, b) -> Double.compare(values[a], values[b]));
        double[] ranks = new double[values.length];
        int start = 0;
        while (start < order.length) {
            int end = start;
            while (end + 1 < order.length
                    && Double.compare(values[order[end]], values[order[end + 1]]) == 0) {
                end++;
            }
            double rank = averageTies ? ((start + 1) + (end + 1)) / 2.0 : start + 1;
            for (int i = start; i <= end; i++) ranks[order[i]] = rank;
            start = end + 1;
        }
        return ranks;
    }

    @Override
    public String toString() {
        return super.toString().replaceFirst("\\}$", ", averageTies=" + averageTies + "}");
    }

    @Override
    public boolean equals(Object object) {
        return super.equals(object)
                && averageTies == ((spearmanAnalysis) object).averageTies;
    }

    @Override
    public int hashCode() {
        return 31 * super.hashCode() + Boolean.hashCode(averageTies);
    }
}
