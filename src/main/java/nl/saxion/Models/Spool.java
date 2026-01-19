package nl.saxion.Models;

public class Spool {
    private final int id;
    private final String color;
    private final FilamentType filamentType;
    private double length;

    public Spool(int id, String color, FilamentType filamentType, double length) {
        this.id = id;
        this.color = color;
        this.filamentType = filamentType;
        this.length = length;
    }

    public int getId() { return id; }
    public String getColor() { return color; }
    public FilamentType getFilamentType() { return filamentType; }
    public double getLength() { return length; }

    public boolean spoolMatch(String color, FilamentType type) {
        return this.color.equals(color) && this.filamentType == type;
    }

    // fixed: never subtract twice, never goes negative
    public boolean consume(double byLength) {
        if (byLength < 0) return false;
        if (length < byLength) return false;
        length -= byLength;
        return true;
    }

    @Override
    public String toString() {
        return "- id=" + id + ", color=" + color + ", type=" + filamentType + ", length=" + length;
    }
}
