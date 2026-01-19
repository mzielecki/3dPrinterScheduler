package nl.saxion.ui;

import nl.saxion.Models.*;
import nl.saxion.app.PrintFarmService;

import java.util.ArrayList;
import java.util.List;

public class ConsoleUI {
    private final InputReader input;
    private final PrintFarmService service;

    public ConsoleUI(InputReader input, PrintFarmService service) {
        this.input = input;
        this.service = service;
    }

    public void run() {
        int choice = -1;
        while (choice != 0) {
            menu();
            choice = input.readInt(0, 9);

            if (choice == 1) addNewPrintTask();
            if (choice == 2) registerCompletion();
            if (choice == 3) registerFailure();
            if (choice == 4) changeStrategyInfoOnly();
            if (choice == 5) startQueue();
            if (choice == 6) showPrints();
            if (choice == 7) showPrinters();
            if (choice == 8) showSpools();
            if (choice == 9) showPendingTasks();
        }
    }

    private void menu() {
        System.out.println("------------- Menu ----------------");
        System.out.println("- 1) Add new Print Task");
        System.out.println("- 2) Register Printer Completion");
        System.out.println("- 3) Register Printer Failure");
        System.out.println("- 4) Change printing style (demo)");
        System.out.println("- 5) Start Print Queue");
        System.out.println("- 6) Show prints");
        System.out.println("- 7) Show printers");
        System.out.println("- 8) Show spools");
        System.out.println("- 9) Show pending print tasks");
        System.out.println("- 0) Exit");
        System.out.print("> ");
    }

    private void addNewPrintTask() {
        List<Print> prints = service.listPrints();
        if (prints.isEmpty()) {
            System.out.println("- No prints loaded");
            return;
        }

        System.out.println("---------- Available prints ----------");
        for (int i = 0; i < prints.size(); i++) {
            System.out.println("- " + (i + 1) + ": " + prints.get(i).getName());
        }
        System.out.print("- Print number: ");
        int printIndex = input.readInt(1, prints.size()) - 1;

        System.out.println("---------- Filament Type ----------");
        System.out.println("- 1: PLA");
        System.out.println("- 2: PETG");
        System.out.println("- 3: ABS");
        System.out.print("- Filament type number: ");
        int ftype = input.readInt(1, 3);

        FilamentType type = (ftype == 1) ? FilamentType.PLA : (ftype == 2) ? FilamentType.PETG : FilamentType.ABS;

        Print chosenPrint = prints.get(printIndex);
        int colorsNeeded = chosenPrint.getFilamentLength().size();

        List<String> possibleColors = service.listAvailableColors(type);
        if (possibleColors.isEmpty()) {
            System.out.println("- No colors available for " + type);
            return;
        }

        System.out.println("---------- Colors ----------");
        for (int i = 0; i < possibleColors.size(); i++) {
            System.out.println("- " + (i + 1) + ": " + possibleColors.get(i) + " (" + type + ")");
        }

        List<String> colors = new ArrayList<>();
        for (int i = 0; i < colorsNeeded; i++) {
            System.out.print("- Color number (" + (i + 1) + "/" + colorsNeeded + "): ");
            int c = input.readInt(1, possibleColors.size()) - 1;
            colors.add(possibleColors.get(c));
        }

        List<String> messages = service.addTask(printIndex, type, colors);
        printMessages(messages);
    }

    private void startQueue() {
        printMessages(service.startQueue());
    }

    private void registerCompletion() {
        printRunning();
        System.out.print("- Printer that is done (ID): ");
        int printerId = input.readInt(1, service.listPrinters().size());
        printMessages(service.markDone(printerId));
    }

    private void registerFailure() {
        printRunning();
        System.out.print("- Printer ID that failed: ");
        int printerId = input.readInt(1, service.listPrinters().size());
        printMessages(service.markFailed(printerId));
    }

    private void printRunning() {
        System.out.println("---------- Currently Running Printers ----------");
        for (Printer p : service.listPrinters()) {
            PrintTask t = service.getRunningTask(p.getId());
            if (t != null) {
                System.out.println("- " + p.getId() + ": " + p.getName() + " - " + t);
            }
        }
    }

    private void showPrints() {
        System.out.println("---------- Prints ----------");
        for (Print p : service.listPrints()) System.out.println(p);
    }

    private void showPrinters() {
        System.out.println("---------- Printers ----------");
        for (Printer p : service.listPrinters()) System.out.println(p);
    }

    private void showSpools() {
        System.out.println("---------- Spools ----------");
        for (Spool s : service.listSpools()) System.out.println(s);
    }

    private void showPendingTasks() {
        System.out.println("---------- Pending Print Tasks ----------");
        for (PrintTask t : service.listQueue()) System.out.println("- " + t);
    }

    private void changeStrategyInfoOnly() {
        System.out.println("- This redesign supports strategy by replacing Scheduler object in Main.");
        System.out.println("- For now we use SameSpoolFirstScheduler.");
    }

    private void printMessages(List<String> messages) {
        for (String m : messages) System.out.println(m);
    }
}
