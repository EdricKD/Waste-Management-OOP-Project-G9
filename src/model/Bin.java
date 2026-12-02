package model;

/**
 * One rubbish bin. It knows its size and how full it is.
 */
public class Bin implements Collectable {

    
    private static int nextId = 1;      // used to auto-name bins made without an id

    private final String id;
    private final double capacityKg;
    private double currentKg;
    private double overflowKg;   // rubbish that did not fit and spilled

    // loading bins from the data file //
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

    // an empty bin with an automatic id like "BIN-1". //
    public Bin(double capacityKg) {
        this("BIN-" + (nextId++), capacityKg, 0);
    }

    // How full the bin is, from 0 to 100. //
    public double fillPercent() {
        return (currentKg / capacityKg) * 100.0;
    }

    /**
     * Put rubbish in the bin. If it doesn't all fit, the bin fills to the top
     * and the extra is recorded as overflow.
     */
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

    // Empty the bin. Returns how many kg were taken out. //
    public double empty() {
        double taken = currentKg;
        currentKg = 0;
        overflowKg = 0;
        return taken;
    }

    // Take out at most the max Kg and returns kg taken. //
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
    public double pendingWaste() {   // required by Collectable
        return currentKg;
    }
}
