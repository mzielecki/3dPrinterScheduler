package nl.saxion.app;

import nl.saxion.Models.*;

import java.util.List;

public class SameSpoolFirstScheduler implements Scheduler {

    public PrintTask selectTask(Printer printer, List<PrintTask> queue, List<Spool> spools) {
        if (queue == null || queue.isEmpty()) return null;

        Spool[] loaded = printer.getCurrentSpools();

        // 1) try tasks that match current loaded spools (less spool changes)
        for (PrintTask t : queue) {
            if (!printer.supports(t)) continue;
            if (matchesLoaded(loaded, t)) return t;
        }

        // 2) else first printable task (simple)
        for (PrintTask t : queue) {
            if (printer.supports(t)) return t;
        }

        return null;
    }

    private boolean matchesLoaded(Spool[] loaded, PrintTask task) {
        if (loaded == null || loaded.length == 0 || loaded[0] == null) return false;

        for (int i = 0; i < task.getColors().size(); i++) {
            if (i >= loaded.length) return false;
            Spool s = loaded[i];
            if (s == null) return false;
            if (!s.spoolMatch(task.getColors().get(i), task.getFilamentType())) return false;
        }
        return true;
    }
}
