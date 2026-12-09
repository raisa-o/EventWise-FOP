package ui.model;

/** A category (e.g. Food) with the benchmark share the AI advisor compares against. */
public class Category {
    private String type;            // INCOME or EXPENSE
    private String name;
    private double benchmarkPercent;

    public Category(String type, String name, double benchmarkPercent) {
        this.type = type;
        this.name = name;
        this.benchmarkPercent = benchmarkPercent;
    }

    public String getType() { return type; }
    public String getName() { return name; }
    public double getBenchmarkPercent() { return benchmarkPercent; }

    public String toFileLine() { return type + "|" + name + "|" + benchmarkPercent; }

    @Override
    public String toString() { return name; }
}
