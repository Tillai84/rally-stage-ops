package hu.rallyops.domain;

public class Rally1Car extends RallyCar {

    public Rally1Car(int carNumber, String driverName, String coDriverName, String model) {
        super(carNumber, driverName, coDriverName, model, "RALLY1", "Rally1");
    }

    @Override
    public int getEntryFeeEur() {
        return 1500;
    }
}