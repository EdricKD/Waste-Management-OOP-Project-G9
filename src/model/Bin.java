package model;

 
public class Bin implements Collectable {

    
    private static int nextId = 1;      

    private final String id;
    private final double capacityKg;
    private double currentKg;
    private double overflowKg;   

  
    public Bin(String id, double capacityKg, double currentKg) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Bin needs an id");
        }
        if (capacityKg <= 0) {
            throw new IllegalArgumentException("Bin capacity must be positive");
        }
        if (currentKg < 0 || currentKg > capacityKg) {
            throw new IllegalArgumentException("Starting waste must be between 0 and capacity");
        }
        this.id = id;
        this.capacityKg = capacityKg;
        this.currentKg = currentKg;
        this.overflowKg = 0;
    }

    
    public Bin(double capacityKg) {
        this("BIN-" + (nextId++), capacityKg, 0);
    }

    
    public double fillPercent() {
        return (currentKg / capacityKg) * 100.0;
    }

    
    
    public void addWaste(double kg) {
        if (kg < 0) {
            throw new IllegalArgumentException("Cannot add negative waste");
        }
        double spaceLeft = capacityKg - currentKg;
        if (kg <= spaceLeft) {
            currentKg += kg;
        } else {
            currentKg = capacityKg;
            overflowKg += (kg - spaceLeft);
        }
    }

    
    public double empty() {
        double taken = currentKg;
        currentKg = 0;
        overflowKg = 0;
        return taken;
    }

    
    public double emptyUpTo(double maxKg) {
        double taken = Math.min(currentKg, Math.max(0, maxKg));
        currentKg -= taken;
        return taken;
    }

    public String getId()          { return id; }
    public boolean isOverflowing() { return overflowKg > 0; }
    public double getOverflowKg()  { return overflowKg; }
    public double getCapacityKg()  { return capacityKg; }
    public double getCurrentKg()   { return currentKg; }

    @Override
    public double pendingWaste() {   
        return currentKg;
    }
}
