package nl.saxion.app;

import nl.saxion.Models.*;

import java.util.List;

public interface Scheduler {
    PrintTask selectTask(Printer printer, List<PrintTask> queue, List<Spool> spools);
}
