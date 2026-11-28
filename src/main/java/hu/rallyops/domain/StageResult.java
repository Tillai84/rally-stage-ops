package hu.rallyops.domain;

public record StageResult(RallyCar car, SpecialStage stage, double rawTimeSeconds, int penaltySeconds) {

    public StageResult {
        if (car == null) {
            throw new IllegalArgumentException("Az auto nem lehet null.");
        }
        if (stage == null) {
            throw new IllegalArgumentException("A szakasz nem lehet null.");
        }
        if (rawTimeSeconds <= 0) {
            throw new IllegalArgumentException("A mert idonek pozitivnak kell lennie.");
        }
        if (penaltySeconds < 0) {
            throw new IllegalArgumentException("A buntetes nem lehet negativ.");
        }
    }
}