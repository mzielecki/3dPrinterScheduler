package nl.saxion.Models;

import java.util.ArrayList;
import java.util.List;

public class MultiColor extends StandardFDM {
    private final int maxColors;
    private final Spool[] slots;

    public MultiColor(int id, String printerName, String manufacturer, int maxX, int maxY, int maxZ, int maxColors) {
        super(id, printerName, manufacturer, maxX, maxY, maxZ);
        this.maxColors = maxColors;
        this.slots = new Spool[maxColors];
    }

    @Override
    public int getMaxColors() {
        return maxColors;
    }

    @Override
    protected boolean supportsFilament(FilamentType type) {
        // old logic: MultiColor cannot ABS
        return type != FilamentType.ABS;
    }

    @Override
    public Spool[] getCurrentSpools() {
        return slots.clone();
    }

    @Override
    public void setCurrentSpools(ArrayList<Spool> spools) {
        for (int i = 0; i < slots.length; i++) slots[i] = null;
        if (spools == null) return;

        for (int i = 0; i < spools.size() && i < slots.length; i++) {
            slots[i] = spools.get(i);
        }
    }

    @Override
    public List<String> ensureSpools(PrintTask task, List<Spool> freeSpools) {
        List<String> out = new ArrayList<>();
        if (task.getColors().size() > maxColors) {
            out.add("- Task needs more colors than this printer supports");
            return out;
        }

        for (int i = 0; i < task.getColors().size(); i++) {
            String color = task.getColors().get(i);
            FilamentType type = task.getFilamentType();

            if (slots[i] != null && slots[i].spoolMatch(color, type)) continue;

            Spool chosen = findFreeSpool(freeSpools, color, type);
            if (chosen == null) {
                out.add("- No free spool found for slot " + (i + 1) + ": " + color + " (" + type + ")");
                return out;
            }

            slots[i] = chosen;
            out.add("- Spool change: place spool " + chosen.getId() + " in printer " + getName() + " position " + (i + 1));
        }
        return out;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(super.toString()).append(" (MULTICOLOR maxColors=").append(maxColors).append(", spools=");
        for (int i = 0; i < slots.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(slots[i] == null ? "none" : slots[i].getId());
        }
        sb.append(")");
        return sb.toString();
    }
}
