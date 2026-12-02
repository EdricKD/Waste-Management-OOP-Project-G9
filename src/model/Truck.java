package model;

public abstract class Truck {
    private String id;
    private double loadKg;

    public Truck(String id) {
        this.id = id;
        this.loadKg = 0;
    }

    public String getId() {
        return id;
    }

    public double getLoadKg() {
        return loadKg;
    }

    public abstract double capacityKg();

    public abstract double costPerKm();

    public boolean canLoad(double kg) {
        return kg >= 0 && loadKg + kg <= capacityKg();
    }

    public void load(double kg) {
        if (!canLoad(kg)) {
            throw new IllegalArgumentException("Invalid load or truck capacity exceeded");
        }

        loadKg += kg;
    }
}
