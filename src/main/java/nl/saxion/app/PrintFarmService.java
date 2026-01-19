package nl.saxion.app;

import nl.saxion.data.JsonDataStore;
import nl.saxion.Models.*;

import java.util.*;

public class PrintFarmService {
    private final JsonDataStore store;
    private final Scheduler scheduler;

    private List<Printer> printers = new ArrayList<>();
    private List<Spool> spools = new ArrayList<>();
    private List<Print> prints = new ArrayList<>();
    private List<PrintTask> queue = new ArrayList<>();
    private Map<Integer, PrintTask> running = new HashMap<>();

    public PrintFarmService(JsonDataStore store, Scheduler scheduler) {
        this.store = store;
        this.scheduler = scheduler;
    }

    public void loadData(String printsPath, String spoolsPath, String printersPath) {
        this.prints = store.loadPrints(printsPath);
        this.spools = store.loadSpools(spoolsPath);
        this.printers = store.loadPrinters(printersPath);
    }

    public List<Printer> listPrinters() { return printers; }
    public List<Spool> listSpools() { return spools; }
    public List<Print> listPrints() { return prints; }
    public List<PrintTask> listQueue() { return queue; }

    public PrintTask getRunningTask(int printerId) {
        return running.get(printerId);
    }

    public List<String> listAvailableColors(FilamentType type) {
        Set<String> colors = new LinkedHashSet<>();
        for (Spool s : spools) {
            if (s.getFilamentType() == type) colors.add(s.getColor());
        }
        return new ArrayList<>(colors);
    }

    public List<String> addTask(int printIndex, FilamentType type, List<String> colors) {
        List<String> out = new ArrayList<>();

        if (printIndex < 0 || printIndex >= prints.size()) {
            out.add("- Invalid print index");
            return out;
        }

        Print p = prints.get(printIndex);

        if (colors == null || colors.isEmpty()) {
            out.add("- Need at least one color");
            return out;
        }

        if (colors.size() != p.getFilamentLength().size()) {
            out.add("- Wrong number of colors. This print needs " + p.getFilamentLength().size());
            return out;
        }

        for (String c : colors) {
            if (!hasColor(type, c)) {
                out.add("- Color " + c + " (" + type + ") not found in spools");
                return out;
            }
        }

        PrintTask task = new PrintTask(p, colors, type);
        queue.add(task);
        out.add("- Added task to queue: " + task);
        return out;
    }

    private boolean hasColor(FilamentType type, String color) {
        for (Spool s : spools) {
            if (s.getFilamentType() == type && s.getColor().equals(color)) return true;
        }
        return false;
    }

    public List<String> startQueue() {
        List<String> out = new ArrayList<>();
        for (Printer printer : printers) {
            if (running.containsKey(printer.getId())) continue;
            out.addAll(tryAssign(printer));
        }
        if (out.isEmpty()) out.add("- No printers could start a task");
        return out;
    }

    public List<String> markDone(int printerId) {
        List<String> out = new ArrayList<>();
        PrintTask task = running.get(printerId);
        if (task == null) {
            out.add("- No running task on printer " + printerId);
            return out;
        }

        Printer printer = findPrinter(printerId);
        if (printer == null) {
            out.add("- Printer not found");
            return out;
        }

        consumeFilament(printer, task, out);
        running.remove(printerId);

        out.add("- Completed: " + task + " on printer " + printer.getName());
        out.addAll(tryAssign(printer));
        store.saveSpools("spools.json", spools);
        return out;
    }

    public List<String> markFailed(int printerId) {
        List<String> out = new ArrayList<>();
        PrintTask task = running.get(printerId);

        if (task == null) {
            out.add("- No running task on printer " + printerId);
            return out;
        }

        Printer printer = findPrinter(printerId);
        if (printer == null) {
            out.add("- Printer not found");
            return out;
        }

        running.remove(printerId);
        queue.add(task);

        out.add("- Failed: task returned to queue: " + task);
        out.add("- Printer " + printer.getName() + " is now idle");

        return out;
    }


    private void consumeFilament(Printer printer, PrintTask task, List<String> out) {
        Spool[] loaded = printer.getCurrentSpools();
        List<Double> filament = task.getPrint().getFilamentLength();

        for (int i = 0; i < filament.size(); i++) {
            Spool s = (i < loaded.length) ? loaded[i] : null;
            if (s == null) {
                out.add("- Warning: printer spool missing at position " + (i + 1));
                continue;
            }
            boolean ok = s.consume(filament.get(i));
            if (!ok) out.add("- Warning: spool " + s.getId() + " did not have enough filament");
        }
    }

    private List<String> tryAssign(Printer printer) {
        List<String> out = new ArrayList<>();

        PrintTask chosen = scheduler.selectTask(printer, queue, spools);
        if (chosen == null) return out;

        if (!printer.supports(chosen)) return out;

        List<String> spoolMsgs = printer.ensureSpools(chosen, spools);
        out.addAll(spoolMsgs);

        running.put(printer.getId(), chosen);
        queue.remove(chosen);

        out.add("- Started task: " + chosen + " on printer " + printer.getName());
        return out;
    }

    private Printer findPrinter(int printerId) {
        for (Printer p : printers) if (p.getId() == printerId) return p;
        return null;
    }
}
