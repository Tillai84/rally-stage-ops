package hu.rallyops.domain;

public record StandingEntry(
        RallyCar car,
        int completedStages,
        double totalTimeSeconds,
        int totalPenaltySeconds) implements Comparable<StandingEntry> {

    @Override
    public int compareTo(StandingEntry other) {
        int retiredCmp = Boolean.compare(this.car.isRetired(), other.car.isRetired());
        if (retiredCmp != 0) {
            return retiredCmp;
        }
        int stagesCmp = Integer.compare(other.completedStages, this.completedStages);
        if (stagesCmp != 0) {
            return stagesCmp;
        }
        int timeCmp = Double.compare(this.totalTimeSeconds, other.totalTimeSeconds);
        if (timeCmp != 0) {
            return timeCmp;
        }
        return Integer.compare(this.car.getCarNumber(), other.car.getCarNumber());
    }
}