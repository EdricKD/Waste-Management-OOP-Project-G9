package logic;

import java.util.ArrayList;
import java.util.List;

import model.Truck;
import model.Zone;

public class Depot {
    private List<Truck> fleet;
    private Zone location;

    public Depot(Zone location) {
        this.location = location;
        this.fleet = new ArrayList<>();
    }

    public List<Truck> getFleet() {
        return fleet;
    }

    public Zone getLocation() {
        return location;
    }

    public void addTruck(Truck truck) {
        if (truck != null) {
            fleet.add(truck);
        }
    }

    public List<Route> dispatch(CityMap map) {
        RouteOptimizer optimizer = new RouteOptimizer();
        return optimizer.plan(this, map);
    }

    public Zone nearestZone(Zone from) {
        return location;
    }
}
