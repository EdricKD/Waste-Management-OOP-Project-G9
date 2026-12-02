package model;

public abstract class Truck {
    //-----Attributes-----
    private String registrationNumber;
    private double loadKg;

    //-----Constructors-----
    public Truck(String registrationNumber, double loadKg) {
        this.registrationNumber = registrationNumber;
        this.loadKg = loadKg;
    }

    //-----Getters-----
    public String getRegistrationNumber() {return registrationNumber;}
    public double getLoadKg() {return loadKg;}

    public abstract double capacityKg();
    public abstract double costPerKm();
    public abstract boolean canLoad(double weight);
    public abstract void load(double weight);
}
