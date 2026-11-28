package hu.rallyops.domain;

public class TwoWheelDriveCar extends RallyCar {

    public TwoWheelDriveCar(int carNumber, String driverName, String coDriverName, String model) {
        super(carNumber, driverName, coDriverName, model, "2WD", "2WD (Rally4)");
    }

    @Override
    public int getEntryFeeEur() {
        return 500;
    }
}