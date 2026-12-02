package model;

public class RecyclingTruck extends Truck {
    private double capacity;
    private double cost;

    public RecyclingTruck(String id, double capacity, double cost) {
        super(id);
        this.capacity = capacity;
        this.cost = cost;
    }

    @Override
    public double capacityKg() {
        return capacity;
    }

    @Override
    public double costPerKm() {
        return cost;
    }
}
