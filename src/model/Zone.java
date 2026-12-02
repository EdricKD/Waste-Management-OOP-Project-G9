package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;


// One area of the city (e.g. Osu). A Zone owns a list of Bins and has position on the map //

public class Zone implements Collectable {

    // A zone needs a truck once its fullest bin reaches this percent. //
    public static final double PICKUP_THRESHOLD_PERCENT = 70.0;

    private final String name;
    private final double x;
    private final double y;
    private final List<Bin> bins = new ArrayList<>();   // Zone has Bins

    public Zone(String name, double x, double y) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Zone needs a name");
        }
        this.name = name;
        this.x = x;
        this.y = y;
    }

    public void addBin(Bin bin) {
        if (bin == null) {
            throw new IllegalArgumentException("Bin cannot be null");
        }
        bins.add(bin);
    }

    // Total kg of rubbish across all bins in this zone. //
    public double totalWaste() {
        double total = 0;
        for (Bin b : bins) {
            total += b.pendingWaste();
        }
        return total;
    }

    // Average fill % of the bins and used for colouring. //
    public double averageFillPercent() {
        if (bins.isEmpty()) return 0;
        double sum = 0;
        for (Bin b : bins) {
            sum += b.fillPercent();
        }
        return sum / bins.size();
    }

    // true if any bin is full enough that a truck should come. //
    public boolean needsPickup() {
        for (Bin b : bins) {
            if (b.fillPercent() >= PICKUP_THRESHOLD_PERCENT) {
                return true;
            }
        }
        return false;
    }

    // straight-line distance to another zone on the map. //
    public double distanceTo(Zone other) {
        double dx = x - other.x;
        double dy = y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
        
    }

    
    // A truck arrives with spaceKg of room left, empties bins into it until the space runs out and returns how many kg were actually collected//
     
    public double collectInto(double spaceKg) {
        double collected = 0;
        for (Bin b : bins) {
            if (collected >= spaceKg) break;
            collected += b.emptyUpTo(spaceKg - collected);
        }
        return collected;
    }

    // Re-empty every bin //
    public void resetBins() {
        for (Bin b : bins) {
            b.empty();
        }
    }

    public String getName() { return name; }
    public double getX()    { return x; }
    public double getY()    { return y; }

    // outsiders can look but not change the list //
    public List<Bin> getBins() {
        return Collections.unmodifiableList(bins);
    }

    @Override
    public double pendingWaste() {   // required by Collectable
        return totalWaste();
    }

    // Zone is used as a KEY in CityMap's Map<Zone, List<Zone>>, so two zones with the same name must count as the same zone //
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Zone)) return false;
        return name.equals(((Zone) o).name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return name;
    }
}
