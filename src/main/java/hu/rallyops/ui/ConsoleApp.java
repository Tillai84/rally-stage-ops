package hu.rallyops.ui;

import hu.rallyops.domain.GroupACar;
import hu.rallyops.domain.Rally1Car;
import hu.rallyops.domain.RallyCar;
import hu.rallyops.domain.SpecialStage;
import hu.rallyops.domain.StandingEntry;
import hu.rallyops.domain.TwoWheelDriveCar;
import hu.rallyops.exception.RallyDomainException;
import hu.rallyops.service.RallyService;
import hu.rallyops.strategy.StandingsSortStrategy;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class ConsoleApp {

    private final RallyService service;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleApp(RallyService service) {
        this.service = service;
    }

    public void run() {
        System.out.println("RallyStageOps");

        if (!service.hasEvent()) {
            System.out.println("Meg nincs mentett verseny.");
            promptForNewEventName();
        }

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> handleAddStage();
                    case "2" -> handleRegisterCar();
                    case "3" -> handleRecordResult();
                    case "4" -> handleRetireCar();
                    case "5" -> handleShowStandings();
                    case "6" -> handleShowPoints();
                    case "7" -> {
                        service.loadDemoData();
                        System.out.println("Demo adatok betoltve.");
                    }
                    case "8" -> {
                        promptForNewEventName();
                        System.out.println("Verseny alaphelyzetbe allitva.");
                    }
                    case "0" -> {
                        service.saveEvent();
                        System.out.println("Adatok elmentve. Kilepes!");
                        running = false;
                    }
                    default -> System.out.println("Ervenytelen menupont.");
                }
            } catch (RallyDomainException | IllegalArgumentException e) {
                System.out.println("Hiba: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("Fajlkezelesi hiba: " + e.getMessage());
            }
        }
    }

    private void promptForNewEventName() {
        while (true) {
            System.out.print("Add meg az uj verseny nevet: ");
            try {
                service.createNewEvent(scanner.nextLine());
                return;
            } catch (IllegalArgumentException e) {
                System.out.println("Hiba: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("Aktiv verseny: " + service.getCurrentEvent().getName());
        System.out.println("Aktiv ranglista rendezes: " + service.getSortStrategy().getName());
        System.out.println("1. Gyorsasagi szakasz hozzaadasa");
        System.out.println("2. Rallyauto nevezese");
        System.out.println("3. Szakaszido es buntetes rogzitese");
        System.out.println("4. Paros kiesesenek (DNF) rogzitese");
        System.out.println("5. Ranglista megtekintese");
        System.out.println("6. Ponttablazat megtekintese");
        System.out.println("7. Demo adatok betoltese");
        System.out.println("8. Verseny alaphelyzetbe allitasa (Reset)");
        System.out.println("0. Mentes es kilepes");
        System.out.print("Valasztas: ");
    }

    private void handleAddStage() throws RallyDomainException {
        int number = readInt("Szakasz sorszama (pl. 1): ");
        System.out.print("Szakasz neve: ");
        String name = scanner.nextLine();
        double lengthKm = readDouble("Szakasz hossza (km): ");
        System.out.print("Burkolat (pl. Aszfalt, Murva, Ho): ");
        String surface = scanner.nextLine();

        service.addStage(number, name, lengthKm, surface);
        System.out.println("Szakasz sikeresen hozzaadva.");
    }

    private void handleRegisterCar() throws RallyDomainException {
        System.out.print("Kategoria (1=Rally1, 2=Group A Historic, 3=2WD Rally4): ");
        String category = scanner.nextLine().trim();
        int carNumber = readInt("Rajtszam: ");
        System.out.print("Pilota neve: ");
        String driver = scanner.nextLine();
        System.out.print("Navigator neve: ");
        String coDriver = scanner.nextLine();
        System.out.print("Auto modell (pl. Lancia Delta HF Integrale): ");
        String model = scanner.nextLine();

        RallyCar car = switch (category) {
            case "1" -> new Rally1Car(carNumber, driver, coDriver, model);
            case "2" -> new GroupACar(carNumber, driver, coDriver, model);
            case "3" -> new TwoWheelDriveCar(carNumber, driver, coDriver, model);
            default -> throw new IllegalArgumentException("Ismeretlen kategoria.");
        };

        service.registerCar(car);
        System.out.println("Nevezes rogzitve: " + car);
    }

    private void handleRecordResult() throws RallyDomainException {
        System.out.println("Szakaszok:");
        for (SpecialStage stage : service.getCurrentEvent().getStages()) {
            System.out.println("  " + stage);
        }
        printCars();
        int carNumber = readInt("Rajtszam: ");
        int stageNumber = readInt("Szakasz sorszama (SS): ");
        double rawTime = readTimeSeconds("Mert ido (mp vagy p:mp.t, pl. 378.4 vagy 6:18.4): ");
        int penalty = readInt("Buntetes (mp, ha nincs akkor 0): ");

        service.recordStageResult(carNumber, stageNumber, rawTime, penalty);
        System.out.println("Szakaszido rogzitve.");
    }

    private void handleRetireCar() throws RallyDomainException {
        printCars();
        int carNumber = readInt("Kiesett paros rajtszama: ");
        service.retireCar(carNumber);
        System.out.println("A #" + carNumber + " paros DNF statuszba kerult.");
    }

    private void handleShowStandings() {
        System.out.print("Rendezes (1=Osszido, 2=Rajtszam): ");
        String mode = scanner.nextLine().trim();

        switch (mode) {
            case "1" -> service.setSortStrategy(new StandingsSortStrategy.TotalTime());
            case "2" -> service.setSortStrategy(new StandingsSortStrategy.CarNumber());
            default -> throw new IllegalArgumentException("Ervenytelen rendezesi mod.");
        }

        List<StandingEntry> standings = service.getStandings();
        if (standings.isEmpty()) {
            System.out.println("Nincs meg nevezett auto.");
            return;
        }

        System.out.println("\n--- RANGLISTA (" + service.getSortStrategy().getName() + ") ---");
        int pos = 1;
        for (StandingEntry entry : standings) {
            RallyCar car = entry.car();
            String status = car.isRetired() ? "DNF" : pos + ".";
            System.out.printf("%-4s #%-3d %-26s | %-16s | Szakasz: %d | Ido: %s (+%ds)%n",
                    status,
                    car.getCarNumber(),
                    car.getCrewDisplay(),
                    car.getCategoryName(),
                    entry.completedStages(),
                    formatTime(entry.totalTimeSeconds()),
                    entry.totalPenaltySeconds());
            pos++;
        }
        System.out.println("Osszes nevezesi dij: " + service.getTotalEntryFeesEur() + " EUR");
    }

    private void handleShowPoints() {
        List<StandingEntry> finishers = service.getPointFinishers();
        System.out.println("\n--- PONTTABLAZAT (WRC pontozas: 25-18-15-12-10-8-6-4-2-1) ---");
        if (finishers.isEmpty()) {
            System.out.println("Nincs ertekelheto celba ero paros.");
            return;
        }
        for (int i = 0; i < finishers.size(); i++) {
            int rank = i + 1;
            int points = service.getPointsForRank(rank);
            if (points == 0) {
                break;
            }
            RallyCar car = finishers.get(i).car();
            System.out.printf("%d. #%d %s (%s) - %d pont%n",
                    rank, car.getCarNumber(), car.getCrewDisplay(), car.getCategoryName(), points);
        }
    }

    private void printCars() {
        System.out.println("Nevezett autok:");
        for (RallyCar car : service.getCurrentEvent().getCars()) {
            System.out.println("  " + car);
        }
    }

    private int readInt(String prompt) {
        System.out.print(prompt);
        String raw = scanner.nextLine().trim();
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Egesz szamot adj meg: '" + raw + "'");
        }
    }

    private double readDouble(String prompt) {
        System.out.print(prompt);
        String raw = scanner.nextLine().trim().replace(',', '.');
        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ervenyes szamot adj meg: '" + raw + "'");
        }
    }

    private double readTimeSeconds(String prompt) {
        System.out.print(prompt);
        String raw = scanner.nextLine().trim().replace(',', '.');
        try {
            if (raw.contains(":")) {
                String[] parts = raw.split(":");
                if (parts.length != 2) {
                    throw new IllegalArgumentException("Hibas idoformatum. Hasznald a p:mp.t formatumot.");
                }
                int minutes = Integer.parseInt(parts[0]);
                double seconds = Double.parseDouble(parts[1]);
                if (minutes < 0 || seconds < 0 || seconds >= 60) {
                    throw new IllegalArgumentException("Ervenytelen perc vagy masodperc ertek.");
                }
                return minutes * 60.0 + seconds;
            }
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Hibas idoformatum: '" + raw + "'");
        }
    }

    private String formatTime(double totalSeconds) {
        int totalHundredths = (int) Math.round(totalSeconds * 100);
        int minutes = totalHundredths / 6000;
        int seconds = (totalHundredths % 6000) / 100;
        int hundredths = totalHundredths % 100;
        return (minutes < 10 ? "0" : "") + minutes + ":"
                + (seconds < 10 ? "0" : "") + seconds + "."
                + (hundredths < 10 ? "0" : "") + hundredths;
    }
}