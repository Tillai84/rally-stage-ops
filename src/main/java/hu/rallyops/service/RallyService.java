package hu.rallyops.service;

import hu.rallyops.domain.GroupACar;
import hu.rallyops.domain.Rally1Car;
import hu.rallyops.domain.RallyCar;
import hu.rallyops.domain.RallyEvent;
import hu.rallyops.domain.SpecialStage;
import hu.rallyops.domain.StageResult;
import hu.rallyops.domain.StandingEntry;
import hu.rallyops.domain.TwoWheelDriveCar;
import hu.rallyops.exception.RallyDomainException;
import hu.rallyops.persistence.TextRallyRepository;
import hu.rallyops.strategy.StandingsSortStrategy;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class RallyService {

    private static final int[] POINTS_TABLE = {25, 18, 15, 12, 10, 8, 6, 4, 2, 1};

    private RallyEvent currentEvent;
    private StandingsSortStrategy sortStrategy;
    private final TextRallyRepository repository;

    public RallyService(StandingsSortStrategy sortStrategy, TextRallyRepository repository) {
        this.sortStrategy = sortStrategy;
        this.repository = repository;
    }

    public boolean hasEvent() {
        return currentEvent != null;
    }

    public RallyEvent getCurrentEvent() {
        return currentEvent;
    }

    public void createNewEvent(String name) {
        this.currentEvent = new RallyEvent(name);
    }

    public void addStage(int stageNumber, String name, double lengthKm, String surface)
            throws RallyDomainException {
        currentEvent.addStage(new SpecialStage(stageNumber, name, lengthKm, surface));
    }

    public void registerCar(RallyCar car) throws RallyDomainException {
        currentEvent.registerCar(car);
    }

    public void recordStageResult(int carNumber, int stageNumber, double rawTimeSeconds, int penaltySeconds)
            throws RallyDomainException {
        currentEvent.recordResult(carNumber, stageNumber, rawTimeSeconds, penaltySeconds);
    }

    public void retireCar(int carNumber) throws RallyDomainException {
        currentEvent.findCarByNumber(carNumber).markRetired();
    }

    public StandingsSortStrategy getSortStrategy() {
        return sortStrategy;
    }

    public void setSortStrategy(StandingsSortStrategy sortStrategy) {
        if (sortStrategy == null) {
            throw new IllegalArgumentException("A rendezesi strategia nem lehet null.");
        }
        this.sortStrategy = sortStrategy;
    }

    public List<StandingEntry> getStandings() {
        return sortStrategy.sort(buildStandings());
    }

    public List<StandingEntry> getPointFinishers() {
        List<StandingEntry> finishers = new ArrayList<>();
        for (StandingEntry entry : buildStandings()) {
            if (!entry.car().isRetired() && entry.completedStages() > 0) {
                finishers.add(entry);
            }
        }
        finishers.sort(null);
        return finishers;
    }

    public int getPointsForRank(int rank) {
        if (rank < 1 || rank > POINTS_TABLE.length) {
            return 0;
        }
        return POINTS_TABLE[rank - 1];
    }

    public int getTotalEntryFeesEur() {
        return currentEvent.calculateTotalEntryFeesEur();
    }

    public void saveEvent() throws IOException {
        repository.save(currentEvent);
    }

    public void loadEvent() throws IOException, RallyDomainException {
        this.currentEvent = repository.load();
    }

    public void loadDemoData() throws RallyDomainException {
        RallyEvent demo = new RallyEvent("Mecsek Rally Demo");
        demo.addStage(new SpecialStage(1, "Arpadteto - Orfu", 11.4, "Aszfalt"));
        demo.addStage(new SpecialStage(2, "Pecsvarad Murva", 14.2, "Murva"));

        demo.registerCar(new Rally1Car(1, "Kovacs Bence", "Szabo Mark", "Toyota GR Yaris Rally1"));
        demo.registerCar(new GroupACar(14, "Toth Gabor", "Nagy Daniel", "Lancia Delta HF Integrale"));
        demo.registerCar(new TwoWheelDriveCar(27, "Varga Adam", "Kiss Peter", "Peugeot 208 Rally4"));

        demo.recordResult(1, 1, 378.4, 0);
        demo.recordResult(14, 1, 402.1, 0);
        demo.recordResult(27, 1, 419.5, 10);

        demo.recordResult(1, 2, 485.0, 0);
        demo.recordResult(14, 2, 518.6, 0);
        demo.recordResult(27, 2, 542.0, 0);

        this.currentEvent = demo;
    }

    private List<StandingEntry> buildStandings() {
        List<StandingEntry> entries = new ArrayList<>();
        for (RallyCar car : currentEvent.getCars()) {
            int completed = 0;
            double totalRaw = 0.0;
            int totalPenalty = 0;

            for (StageResult result : currentEvent.getResults()) {
                if (result.car().getCarNumber() == car.getCarNumber()) {
                    completed++;
                    totalRaw += result.rawTimeSeconds();
                    totalPenalty += result.penaltySeconds();
                }
            }
            entries.add(new StandingEntry(car, completed, totalRaw + totalPenalty, totalPenalty));
        }
        return entries;
    }
}