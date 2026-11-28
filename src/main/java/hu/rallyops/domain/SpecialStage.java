package hu.rallyops.domain;

public record SpecialStage(int stageNumber, String name, double lengthKm, String surface) {

    public SpecialStage {
        if (stageNumber <= 0) {
            throw new IllegalArgumentException("A szakasz sorszama pozitiv kell legyen.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A szakasz neve nem lehet ures.");
        }
        if (lengthKm <= 0) {
            throw new IllegalArgumentException("A szakasz hossza 0 km-nel nagyobb kell legyen.");
        }
        if (surface == null || surface.isBlank()) {
            throw new IllegalArgumentException("A burkolat nem lehet ures.");
        }
        name = name.trim();
        surface = surface.trim();
    }

    @Override
    public String toString() {
        return "SS" + stageNumber + " - " + name + " (" + lengthKm + " km, " + surface + ")";
    }
}