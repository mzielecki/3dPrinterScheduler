package nl.saxion;

import nl.saxion.app.PrintFarmService;
import nl.saxion.app.SameSpoolFirstScheduler;
import nl.saxion.app.Scheduler;
import nl.saxion.data.JsonDataStore;
import nl.saxion.ui.ConsoleUI;
import nl.saxion.ui.InputReader;

public class Main {

    public static void main(String[] args) {
        String printsPath = "src/main/resources/prints.json";
        String spoolsPath = "src/main/resources/spools.json";
        String printersPath = "src/main/resources/printers.json";

        if (args != null && args.length >= 3) {
            printsPath = args[0];
            spoolsPath = args[1];
            printersPath = args[2];
        }

        JsonDataStore store = new JsonDataStore();
        Scheduler scheduler = new SameSpoolFirstScheduler();
        PrintFarmService service = new PrintFarmService(store, scheduler);

        service.loadData(printsPath, spoolsPath, printersPath);

        ConsoleUI ui = new ConsoleUI(new InputReader(), service);
        ui.run();
    }
}

