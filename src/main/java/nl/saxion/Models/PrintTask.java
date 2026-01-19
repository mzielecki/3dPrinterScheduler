package nl.saxion.Models;

import java.util.List;

public class PrintTask {
    private final Print print;
    private final List<String> colors;
    private final FilamentType filamentType;

    public PrintTask(Print print, List<String> colors, FilamentType filamentType) {
        this.print = print;
        this.colors = colors;
        this.filamentType = filamentType;
    }

    public Print getPrint() { return print; }
    public List<String> getColors() { return colors; }
    public FilamentType getFilamentType() { return filamentType; }

    @Override
    public String toString() {
        return print.getName() + " " + filamentType + " " + colors;
    }
}
