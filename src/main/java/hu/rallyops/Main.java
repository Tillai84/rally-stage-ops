package hu.rallyops;

import hu.rallyops.exception.RallyDomainException;
import hu.rallyops.persistence.TextRallyRepository;
import hu.rallyops.service.RallyService;
import hu.rallyops.strategy.StandingsSortStrategy;
import hu.rallyops.ui.ConsoleApp;

import java.io.IOException;

public class Main {

    public static void main(String[] args) {
        TextRallyRepository repository = new TextRallyRepository();
        RallyService service = new RallyService(
                new StandingsSortStrategy.TotalTime(),
                repository);

        try {
            service.loadEvent();
        } catch (IOException | RallyDomainException e) {
            System.out.println("Figyelmeztetes: korabbi adatok betoltese sikertelen (" + e.getMessage() + ").");
        }

        ConsoleApp app = new ConsoleApp(service);
        app.run();
    }
}