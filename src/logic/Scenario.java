package logic;

/** A loaded data set: the city map plus the depot (with its fleet). */
public class Scenario {
    private final CityMap map;
    private final Depot depot;

    public Scenario(CityMap map, Depot depot) {
        this.map = map;
        this.depot = depot;
    }

    public CityMap getMap() { return map; }
    public Depot getDepot() { return depot; }
}
