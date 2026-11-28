package hu.rallyops.domain;

public class GroupACar extends RallyCar {

    public GroupACar(int carNumber, String driverName, String coDriverName, String model) {
        super(carNumber, driverName, coDriverName, model, "GROUP_A", "Group A Historic");
    }

    @Override
    public int getEntryFeeEur() {
        return 800;
    }
}