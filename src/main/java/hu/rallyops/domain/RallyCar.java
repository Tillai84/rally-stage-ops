package hu.rallyops.domain;

public abstract class RallyCar {

    private final int carNumber;
    private final String driverName;
    private final String coDriverName;
    private final String model;
    private final String categoryCode;
    private final String categoryName;
    private boolean retired;

    protected RallyCar(
            int carNumber,
            String driverName,
            String coDriverName,
            String model,
            String categoryCode,
            String categoryName) {
        if (carNumber <= 0) {
            throw new IllegalArgumentException("A rajtszamnak pozitiv egesz szamnak kell lennie.");
        }
        if (driverName == null || driverName.isBlank()) {
            throw new IllegalArgumentException("A pilota neve nem lehet ures.");
        }
        if (coDriverName == null || coDriverName.isBlank()) {
            throw new IllegalArgumentException("A navigator neve nem lehet ures.");
        }
        if (model == null || model.isBlank()) {
            throw new IllegalArgumentException("Az auto tipusa nem lehet ures.");
        }
        this.carNumber = carNumber;
        this.driverName = driverName.trim();
        this.coDriverName = coDriverName.trim();
        this.model = model.trim();
        this.categoryCode = categoryCode;
        this.categoryName = categoryName;
        this.retired = false;
    }

    public abstract int getEntryFeeEur();

    public void markRetired() {
        this.retired = true;
    }

    public int getCarNumber() {
        return carNumber;
    }

    public String getDriverName() {
        return driverName;
    }

    public String getCoDriverName() {
        return coDriverName;
    }

    public String getModel() {
        return model;
    }

    public String getCategoryCode() {
        return categoryCode;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public boolean isRetired() {
        return retired;
    }

    public String getCrewDisplay() {
        return driverName + " / " + coDriverName;
    }

    @Override
    public String toString() {
        return "#" + carNumber + " " + getCrewDisplay()
                + " (" + model + " - " + categoryName + ", Nevezesi dij: " + getEntryFeeEur() + " EUR)"
                + (retired ? " [DNF]" : "");
    }
}