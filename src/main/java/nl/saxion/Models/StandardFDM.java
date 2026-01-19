package nl.saxion.Models;

import java.util.ArrayList;
import java.util.List;

public class StandardFDM extends Printer {
    private final int maxX;
    private final int maxY;
    private final int maxZ;

    private Spool currentSpool;

    public StandardFDM(int id, String printerName, String manufacturer, int maxX, int maxY, int maxZ) {
        super(id, printerName, manufacturer);
        this.maxX = maxX;
        this.maxY = maxY;
        this.maxZ = maxZ;
    }

    public void setCurrentSpool(Spool spool) {
        this.currentSpool = spool;
    }

    @Override
    public Spool[] getCurrentSpools() {
        return new Spool[]{ currentSpool };
    }

    @Override
    public void setCurrentSpools(ArrayList<Spool> spools) {
        if (spools == null || spools.isEmpty()) {
            currentSpool = null;
            return;
        }
        currentSpool = spools.get(0);
    }

    @Override
    public boolean printFits(Print print) {
        return print.getHeight() <= maxZ && print.getWidth() <= maxX && print.getLength() <= maxY;
    }

    @Override
    public int getMaxColors() {
        return 1;
    }

    @Override
    protected boolean supportsFilament(FilamentType type) {
        // standard printers cannot print ABS (matches your old logic)
        return type != FilamentType.ABS;
    }

    @Override
    public List<String> ensureSpools(PrintTask task, List<Spool> freeSpools) {
        List<String> out = new ArrayList<>();
        if (task.getColors().size() != 1) return out;

        String color = task.getColors().get(0);
        FilamentType type = task.getFilamentType();

        if (currentSpool != null && currentSpool.spoolMatch(color, type)) return out;

        Spool chosen = findFreeSpool(freeSpools, color, type);
        if (chosen == null) {
            out.add("- No free spool found for " + color + " (" + type + ")");
            return out;
        }

        out.add("- Spool change: place spool " + chosen.getId() + " in printer " + getName());
        currentSpool = chosen;
        return out;
    }

    protected Spool findFreeSpool(List<Spool> freeSpools, String color, FilamentType type) {
        for (Spool s : freeSpools) {
            if (s.spoolMatch(color, type)) return s;
        }
        return null;
    }

    @Override
    public String toString() {
        String spoolInfo = (currentSpool == null) ? "none" : String.valueOf(currentSpool.getId());
        return super.toString() + ", maxX=" + maxX + ", maxY=" + maxY + ", maxZ=" + maxZ + ", spool=" + spoolInfo;
    }
}
