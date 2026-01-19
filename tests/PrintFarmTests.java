package nl.saxion;

import nl.saxion.Models.*;
import nl.saxion.app.PrintFarmService;
import nl.saxion.app.SameSpoolFirstScheduler;
import nl.saxion.app.Scheduler;
import nl.saxion.data.JsonDataStore;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PrintFarmTests {

    // helper: creates a simple 1-color print
    private Print oneColorPrint(String name, double filamentLen) {
        return new Print(name, 10, 10, 10, new ArrayList<>(List.of(filamentLen)), 10);
    }

    // helper: creates a simple 2-color print
    private Print twoColorPrint(String name, double f1, double f2) {
        return new Print(name, 10, 10, 10, new ArrayList<>(List.of(f1, f2)), 10);
    }

    @Test
    void Given_SpoolHasEnoughLength_When_ConsumeFilament_Then_LengthIsReduced() {
        Spool s = new Spool(1, "Blue", FilamentType.PLA, 10.0);

        boolean ok = s.consume(3.5);

        assertTrue(ok);
        assertEquals(6.5, s.getLength(), 0.0001);
    }

    @Test
    void Given_SpoolHasNotEnoughLength_When_ConsumeFilament_Then_ConsumeFailsAndLengthUnchanged() {
        Spool s = new Spool(1, "Blue", FilamentType.PLA, 2.0);

        boolean ok = s.consume(3.0);

        assertFalse(ok);
        assertEquals(2.0, s.getLength(), 0.0001);
    }

    @Test
    void Given_SpoolMatchSameColorAndType_When_SpoolMatchCalled_Then_ReturnsTrue() {
        Spool s = new Spool(1, "Red", FilamentType.PETG, 50.0);

        boolean ok = s.spoolMatch("Red", FilamentType.PETG);

        assertTrue(ok);
    }

    @Test
    void Given_SpoolMatchDifferentColorOrType_When_SpoolMatchCalled_Then_ReturnsFalse() {
        Spool s = new Spool(1, "Red", FilamentType.PETG, 50.0);

        assertFalse(s.spoolMatch("Blue", FilamentType.PETG));
        assertFalse(s.spoolMatch("Red", FilamentType.PLA));
    }

    @Test
    void Given_StandardFDM_When_CheckSupportsFilamentABS_Then_ReturnsFalse() {
        StandardFDM printer = new StandardFDM(1, "P1", "M", 200, 200, 200);
        PrintTask task = new PrintTask(oneColorPrint("A", 1.0), List.of("Blue"), FilamentType.ABS);

        boolean ok = printer.supports(task);

        assertFalse(ok);
    }

    @Test
    void Given_HousedPrinter_When_CheckSupportsFilamentABS_Then_ReturnsTrue() {
        HousedPrinter printer = new HousedPrinter(1, "P1", "M", 200, 200, 200);
        PrintTask task = new PrintTask(oneColorPrint("A", 1.0), List.of("Blue"), FilamentType.ABS);

        boolean ok = printer.supports(task);

        assertTrue(ok);
    }

    @Test
    void Given_MultiColorPrinterMax2_When_TaskNeeds3Colors_Then_SupportsReturnsFalse() {
        MultiColor printer = new MultiColor(1, "MC", "M", 200, 200, 200, 2);
        Print print3Colors = new Print("X", 10, 10, 10, new ArrayList<>(List.of(1.0, 1.0, 1.0)), 10);
        PrintTask task = new PrintTask(print3Colors, List.of("Blue", "Red", "Green"), FilamentType.PLA);

        boolean ok = printer.supports(task);

        assertFalse(ok);
    }

    @Test
    void Given_PrinterHasLoadedMatchingSpool_When_SchedulerSelectsTask_Then_PicksMatchingTaskFirst() {
        Scheduler scheduler = new SameSpoolFirstScheduler();

        StandardFDM printer = new StandardFDM(1, "P1", "M", 200, 200, 200);
        printer.setCurrentSpool(new Spool(10, "Blue", FilamentType.PLA, 100.0));

        Print p = oneColorPrint("A", 1.0);
        PrintTask red = new PrintTask(p, List.of("Red"), FilamentType.PLA);
        PrintTask blue = new PrintTask(p, List.of("Blue"), FilamentType.PLA);

        List<PrintTask> queue = new ArrayList<>();
        queue.add(red);
        queue.add(blue);

        PrintTask chosen = scheduler.selectTask(printer, queue, List.of());

        assertSame(blue, chosen);
    }

    @Test
    void Given_NoTaskMatchesLoadedSpool_When_SchedulerSelectsTask_Then_PicksFirstPrintableTask() {
        Scheduler scheduler = new SameSpoolFirstScheduler();

        StandardFDM printer = new StandardFDM(1, "P1", "M", 200, 200, 200);
        printer.setCurrentSpool(new Spool(10, "Blue", FilamentType.PLA, 100.0));

        Print p = oneColorPrint("A", 1.0);
        PrintTask red = new PrintTask(p, List.of("Red"), FilamentType.PLA);

        List<PrintTask> queue = new ArrayList<>();
        queue.add(red);

        PrintTask chosen = scheduler.selectTask(printer, queue, List.of());

        assertSame(red, chosen);
    }

    @Test
    void Given_WrongNumberOfColors_When_AddTask_Then_ReturnsValidationError() {
        PrintFarmService service = new PrintFarmService(new JsonDataStore(), new SameSpoolFirstScheduler());

        service.listPrints().add(twoColorPrint("TwoColor", 1.0, 2.0));
        service.listSpools().add(new Spool(1, "Blue", FilamentType.PLA, 100.0));
        service.listSpools().add(new Spool(2, "Red", FilamentType.PLA, 100.0));

        List<String> messages = service.addTask(0, FilamentType.PLA, List.of("Blue"));

        assertFalse(messages.isEmpty());
        assertTrue(messages.get(0).contains("Wrong number of colors"));
        assertEquals(0, service.listQueue().size());
    }

    @Test
    void Given_ColorNotAvailableInSpools_When_AddTask_Then_ReturnsValidationError() {
        PrintFarmService service = new PrintFarmService(new JsonDataStore(), new SameSpoolFirstScheduler());

        service.listPrints().add(oneColorPrint("OneColor", 1.0));
        service.listSpools().add(new Spool(1, "Blue", FilamentType.PLA, 100.0));

        List<String> messages = service.addTask(0, FilamentType.PLA, List.of("Green"));

        assertFalse(messages.isEmpty());
        assertTrue(messages.get(0).contains("not found in spools"));
        assertEquals(0, service.listQueue().size());
    }

    @Test
    void Given_PrinterAndValidTaskInQueue_When_StartQueue_Then_TaskMovesToRunning() {
        PrintFarmService service = new PrintFarmService(new JsonDataStore(), new SameSpoolFirstScheduler());

        StandardFDM printer = new StandardFDM(1, "P1", "M", 200, 200, 200);
        service.listPrinters().add(printer);

        service.listPrints().add(oneColorPrint("A", 2.0));
        service.listSpools().add(new Spool(1, "Blue", FilamentType.PLA, 100.0));

        service.addTask(0, FilamentType.PLA, List.of("Blue"));

        List<String> messages = service.startQueue();

        assertTrue(messages.stream().anyMatch(m -> m.contains("Started task")));
        assertEquals(0, service.listQueue().size());
        assertNotNull(service.getRunningTask(1));
    }

    @Test
    void Given_RunningTask_When_MarkFailed_Then_TaskReturnsToQueueAndRunningCleared() {
        PrintFarmService service = new PrintFarmService(new JsonDataStore(), new SameSpoolFirstScheduler());

        StandardFDM printer = new StandardFDM(1, "P1", "M", 200, 200, 200);
        service.listPrinters().add(printer);

        service.listPrints().add(oneColorPrint("A", 2.0));
        service.listSpools().add(new Spool(1, "Blue", FilamentType.PLA, 100.0));

        service.addTask(0, FilamentType.PLA, List.of("Blue"));
        service.startQueue();

        List<String> messages = service.markFailed(1);

        assertTrue(messages.stream().anyMatch(m -> m.contains("Failed")));
        assertNull(service.getRunningTask(1));
        assertEquals(1, service.listQueue().size());
    }

    @Test
    void Given_RunningTask_When_MarkDone_Then_SpoolLengthIsReduced() {
        PrintFarmService service = new PrintFarmService(new JsonDataStore(), new SameSpoolFirstScheduler());

        StandardFDM printer = new StandardFDM(1, "P1", "M", 200, 200, 200);
        service.listPrinters().add(printer);

        Print print = oneColorPrint("A", 5.0);
        service.listPrints().add(print);

        Spool blue = new Spool(1, "Blue", FilamentType.PLA, 20.0);
        service.listSpools().add(blue);

        service.addTask(0, FilamentType.PLA, List.of("Blue"));
        service.startQueue();

        double before = blue.getLength();
        service.markDone(1);
        double after = blue.getLength();

        assertEquals(before - 5.0, after, 0.0001);
        assertNull(service.getRunningTask(1));
    }

    @Test
    void Given_MultiColorTask_When_EnsureSpools_Then_PrinterGetsAllNeededSpools() {
        MultiColor printer = new MultiColor(1, "MC", "M", 200, 200, 200, 2);

        Spool blue = new Spool(1, "Blue", FilamentType.PLA, 100.0);
        Spool red = new Spool(2, "Red", FilamentType.PLA, 100.0);
        List<Spool> free = new ArrayList<>(List.of(blue, red));

        PrintTask task = new PrintTask(twoColorPrint("Two", 1.0, 1.0), List.of("Blue", "Red"), FilamentType.PLA);

        List<String> msgs = printer.ensureSpools(task, free);
        Spool[] loaded = printer.getCurrentSpools();

        assertTrue(msgs.size() >= 1);
        assertNotNull(loaded[0]);
        assertNotNull(loaded[1]);
        assertTrue(loaded[0].spoolMatch("Blue", FilamentType.PLA));
        assertTrue(loaded[1].spoolMatch("Red", FilamentType.PLA));
    }
}
