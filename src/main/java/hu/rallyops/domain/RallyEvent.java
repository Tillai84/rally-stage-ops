package hu.rallyops.domain;

import hu.rallyops.exception.RallyDomainException;

import java.util.ArrayList;
import java.util.List;

public class RallyEvent {

    private final String name;
    private final List<SpecialStage> stages = new ArrayList<>();
    private final List<RallyCar> cars = new ArrayList<>();
    private final List<StageResult> results = new ArrayList<>();

    public RallyEvent(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A verseny neve nem lehet ures.");
        }
        this.name = name.trim();
    }

    public String getName() {
        return name;
    }

    public List<SpecialStage> getStages() {
        return new ArrayList<>(stages);
    }

    public List<RallyCar> getCars() {
        return new ArrayList<>(cars);
    }

    public List<StageResult> getResults() {
        return new ArrayList<>(results);
    }

    public void addStage(SpecialStage stage) throws RallyDomainException {
        if (stage == null) {
            throw new IllegalArgumentException("A szakasz nem lehet null.");
        }
        for (SpecialStage existing : stages) {
            if (existing.stageNumber() == stage.stageNumber()) {
                throw new RallyDomainException("Az SS" + stage.stageNumber() + " szakasz mar letezik.");
            }
        }
        stages.add(stage);
    }

    public void registerCar(RallyCar car) throws RallyDomainException {
        if (car == null) {
            throw new IllegalArgumentException("Az auto nem lehet null.");
        }
        for (RallyCar existing : cars) {
            if (existing.getCarNumber() == car.getCarNumber()) {
                throw new RallyDomainException("A #" + car.getCarNumber() + " rajtszam mar foglalt.");
            }
        }
        cars.add(car);
    }

    public void recordResult(int carNumber, int stageNumber, double rawTimeSeconds, int penaltySeconds)
            throws RallyDomainException {
        RallyCar car = findCarByNumber(carNumber);
        SpecialStage stage = findStageByNumber(stageNumber);

        if (car.isRetired()) {
            throw new RallyDomainException(
                    "A #" + carNumber + " rajtszamu paros mar kiesett (DNF), nem rogzitheto uj ido.");
        }
        for (StageResult existing : results) {
            if (existing.car().getCarNumber() == carNumber
                    && existing.stage().stageNumber() == stageNumber) {
                throw new RallyDomainException(
                        "A #" + carNumber + " parosnak mar van rogzitett ideje az SS" + stageNumber + " szakaszon.");
            }
        }
        results.add(new StageResult(car, stage, rawTimeSeconds, penaltySeconds));
    }

    public RallyCar findCarByNumber(int carNumber) throws RallyDomainException {
        for (RallyCar car : cars) {
            if (car.getCarNumber() == carNumber) {
                return car;
            }
        }
        throw new RallyDomainException("Nem talalhato #" + carNumber + " rajtszamu nevezo.");
    }

    public SpecialStage findStageByNumber(int stageNumber) throws RallyDomainException {
        for (SpecialStage stage : stages) {
            if (stage.stageNumber() == stageNumber) {
                return stage;
            }
        }
        throw new RallyDomainException("Nem talalhato SS" + stageNumber + " gyorsasagi szakasz.");
    }

    public int calculateTotalEntryFeesEur() {
        int total = 0;
        for (RallyCar car : cars) {
            total += car.getEntryFeeEur();
        }
        return total;
    }
}