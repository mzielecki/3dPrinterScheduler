package nl.saxion.Models;

public class HousedPrinter extends StandardFDM {

    public HousedPrinter(int id, String printerName, String manufacturer, int maxX, int maxY, int maxZ) {
        super(id, printerName, manufacturer, maxX, maxY, maxZ);
    }

    @Override
    protected boolean supportsFilament(FilamentType type) {
        // housed printer can print all (including ABS)
        return true;
    }

    @Override
    public String toString() {
        return super.toString() + " (HOUSED)";
    }
}
