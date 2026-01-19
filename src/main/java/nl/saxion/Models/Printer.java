package nl.saxion.Models;

import java.util.ArrayList;
import java.util.List;

public abstract class Printer {
    private final int id;
    private final String name;
    private final String manufacturer;

    public Printer(int id, String printerName, String manufacturer) {
        this.id = id;
        this.name = printerName;
        this.manufacturer = manufacturer;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getManufacturer() { return manufacturer; }

    public abstract Spool[] getCurrentSpools();
    public abstract void setCurrentSpools(ArrayList<Spool> spools);
    public abstract boolean printFits(Print print);
    public abstract int getMaxColors();
    protected abstract boolean supportsFilament(FilamentType type);

    public boolean supports(PrintTask task) {
        if (task == null) return false;
        if (!printFits(task.getPrint())) return false;
        if (!supportsFilament(task.getFilamentType())) return false;
        return task.getColors().size() <= getMaxColors();
    }

    // keeps logic simple: if needed, UI prints spool-change instructions returned here
    public List<String> ensureSpools(PrintTask task, List<Spool> freeSpools) {
        List<String> out = new ArrayList<>();
        // default implementation: do nothing, subclasses override when needed
        return out;
    }

    @Override
    public String toString() {
        return "- ID: " + id + ", Name: " + name + ", Manufacturer: " + manufacturer;
    }
}
