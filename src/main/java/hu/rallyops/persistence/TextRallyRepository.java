package hu.rallyops.persistence;

import hu.rallyops.domain.GroupACar;
import hu.rallyops.domain.Rally1Car;
import hu.rallyops.domain.RallyCar;
import hu.rallyops.domain.RallyEvent;
import hu.rallyops.domain.SpecialStage;
import hu.rallyops.domain.StageResult;
import hu.rallyops.domain.StandingEntry;
import hu.rallyops.domain.TwoWheelDriveCar;
import hu.rallyops.exception.RallyDomainException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class TextRallyRepository {

    private static final String DATA_FILE = "rally_data.txt";
    private static final String RESULTS_FILE = "rally_eredmenyek.txt";
    private static final String DELIMITER = ";";
    private static final String[] CATEGORIES = {"Rally1", "Group A Historic", "2WD (Rally4)"};

    public void save(RallyEvent event) throws IOException {
        saveRawData(event);
        saveResultsReport(event);
    }

    public RallyEvent load() throws IOException, RallyDomainException {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return null;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String headerLine = null;
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("EVENT;")) {
                    headerLine = line;
                    break;
                }
            }

            if (headerLine == null) {
                throw new IOException("Ervenytelen fajlformatum: hianyzo EVENT fejlec.");
            }
            String[] headerParts = headerLine.split(DELIMITER, -1);
            if (headerParts.length < 2) {
                throw new IOException("Ervenytelen EVENT sor a fajlban.");
            }

            RallyEvent event = new RallyEvent(headerParts[1]);
            List<Integer> retiredCars = new ArrayList<>();

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(DELIMITER, -1);
                switch (parts[0]) {
                    case "STAGE" -> parseStage(parts, event);
                    case "CAR" -> parseCar(parts, event, retiredCars);
                    case "RESULT" -> parseResult(parts, event);
                    default -> throw new IOException("Ismeretlen rekordtipus: " + parts[0]);
                }
            }

            for (int carNumber : retiredCars) {
                event.findCarByNumber(carNumber).markRetired();
            }
            return event;
        } catch (IllegalArgumentException e) {
            throw new IOException("Hibas adat a mentett fajlban: " + e.getMessage(), e);
        }
    }

    private void saveRawData(RallyEvent event) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_FILE))) {
            writer.write("EVENT;" + sanitize(event.getName()));
            writer.newLine();

            for (SpecialStage stage : event.getStages()) {
                writer.write("STAGE;" + stage.stageNumber() + ";" + sanitize(stage.name())
                        + ";" + stage.lengthKm() + ";" + sanitize(stage.surface()));
                writer.newLine();
            }

            for (RallyCar car : event.getCars()) {
                writer.write("CAR;" + car.getCategoryCode() + ";" + car.getCarNumber()
                        + ";" + sanitize(car.getDriverName()) + ";" + sanitize(car.getCoDriverName())
                        + ";" + sanitize(car.getModel()) + ";" + car.isRetired());
                writer.newLine();
            }

            for (StageResult result : event.getResults()) {
                writer.write("RESULT;" + result.car().getCarNumber() + ";" + result.stage().stageNumber()
                        + ";" + result.rawTimeSeconds() + ";" + result.penaltySeconds());
                writer.newLine();
            }
        }
    }

    private void saveResultsReport(RallyEvent event) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(RESULTS_FILE))) {
            writer.write("VERSENY EREDMENYEK: " + event.getName());
            writer.newLine();
            writer.newLine();

            writeOverallByCategory(writer, event);
            writeStageResultsByCategory(writer, event);
        }
    }

    private void writeOverallByCategory(BufferedWriter writer, RallyEvent event) throws IOException {
        writer.write("OSSZESITETT EREDMENY KATEGORIANKENT");
        writer.newLine();

        for (String category : CATEGORIES) {
            writer.newLine();
            writer.write("[" + category + "]");
            writer.newLine();

            List<StandingEntry> entries = new ArrayList<>();
            for (RallyCar car : event.getCars()) {
                if (!car.getCategoryName().equals(category)) {
                    continue;
                }
                int completed = 0;
                double totalRaw = 0.0;
                int totalPenalty = 0;

                for (StageResult result : event.getResults()) {
                    if (result.car().getCarNumber() == car.getCarNumber()) {
                        completed++;
                        totalRaw += result.rawTimeSeconds();
                        totalPenalty += result.penaltySeconds();
                    }
                }
                entries.add(new StandingEntry(car, completed, totalRaw + totalPenalty, totalPenalty));
            }

            if (entries.isEmpty()) {
                writer.write("  (Nincs nevezo)");
                writer.newLine();
                continue;
            }

            entries.sort(null);
            int pos = 1;
            for (StandingEntry entry : entries) {
                RallyCar car = entry.car();
                String status = car.isRetired() ? "DNF" : pos + ".";
                writer.write("  " + status + " #" + car.getCarNumber() + " " + car.getCrewDisplay()
                        + " (" + car.getModel() + ") | Szakasz: " + entry.completedStages()
                        + " | Ido: " + formatTime(entry.totalTimeSeconds())
                        + " (+" + entry.totalPenaltySeconds() + "s)");
                writer.newLine();
                pos++;
            }
        }
        writer.newLine();
    }

    private void writeStageResultsByCategory(BufferedWriter writer, RallyEvent event) throws IOException {
        writer.write("GYORSASAGI SZAKASZOK EREDMENYEI KATEGORIANKENT");
        writer.newLine();

        List<SpecialStage> stages = event.getStages();
        if (stages.isEmpty()) {
            writer.write("  (Nincs rogzitett gyorsasagi szakasz)");
            writer.newLine();
            return;
        }

        stages.sort((a, b) -> Integer.compare(a.stageNumber(), b.stageNumber()));

        for (SpecialStage stage : stages) {
            writer.newLine();
            writer.write(stage.toString());
            writer.newLine();

            for (String category : CATEGORIES) {
                writer.write("  [" + category + "]");
                writer.newLine();

                List<StageResult> stageResults = new ArrayList<>();
                for (StageResult result : event.getResults()) {
                    if (result.stage().stageNumber() == stage.stageNumber()
                            && result.car().getCategoryName().equals(category)) {
                        stageResults.add(result);
                    }
                }

                if (stageResults.isEmpty()) {
                    writer.write("    (Nincs rogzitett ido)");
                    writer.newLine();
                    continue;
                }

                stageResults.sort((a, b) -> {
                    double timeA = a.rawTimeSeconds() + a.penaltySeconds();
                    double timeB = b.rawTimeSeconds() + b.penaltySeconds();
                    int timeCmp = Double.compare(timeA, timeB);
                    if (timeCmp != 0) {
                        return timeCmp;
                    }
                    return Integer.compare(a.car().getCarNumber(), b.car().getCarNumber());
                });

                int pos = 1;
                for (StageResult result : stageResults) {
                    RallyCar car = result.car();
                    double totalStageTime = result.rawTimeSeconds() + result.penaltySeconds();
                    writer.write("    " + pos + ". #" + car.getCarNumber() + " " + car.getCrewDisplay()
                            + " | Ido: " + formatTime(totalStageTime)
                            + " (+" + result.penaltySeconds() + "s)");
                    writer.newLine();
                    pos++;
                }
            }
        }
    }

    private void parseStage(String[] parts, RallyEvent event) throws IOException, RallyDomainException {
        if (parts.length != 5) {
            throw new IOException("Hibas STAGE sor.");
        }
        event.addStage(new SpecialStage(
                Integer.parseInt(parts[1]),
                parts[2],
                Double.parseDouble(parts[3]),
                parts[4]));
    }

    private void parseCar(String[] parts, RallyEvent event, List<Integer> retiredCars)
            throws IOException, RallyDomainException {
        if (parts.length != 7) {
            throw new IOException("Hibas CAR sor.");
        }
        int carNumber = Integer.parseInt(parts[2]);
        RallyCar car = switch (parts[1]) {
            case "RALLY1" -> new Rally1Car(carNumber, parts[3], parts[4], parts[5]);
            case "GROUP_A" -> new GroupACar(carNumber, parts[3], parts[4], parts[5]);
            case "2WD" -> new TwoWheelDriveCar(carNumber, parts[3], parts[4], parts[5]);
            default -> throw new IOException("Ismeretlen autokategoria: " + parts[1]);
        };

        event.registerCar(car);
        if (Boolean.parseBoolean(parts[6])) {
            retiredCars.add(carNumber);
        }
    }

    private void parseResult(String[] parts, RallyEvent event) throws IOException, RallyDomainException {
        if (parts.length != 5) {
            throw new IOException("Hibas RESULT sor.");
        }
        event.recordResult(
                Integer.parseInt(parts[1]),
                Integer.parseInt(parts[2]),
                Double.parseDouble(parts[3]),
                Integer.parseInt(parts[4]));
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

    private String sanitize(String value) {
        return value.replace(DELIMITER, ",");
    }
}