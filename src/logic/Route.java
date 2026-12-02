package logic;

import java.util.ArrayList;
import java.util.List;

import model.Truck;
import model.Zone;

public class Route {
    private Truck truck;
    private List<Zone> stops;

    public Route(Truck truck) {
        this.truck = truck;
        this.stops = new ArrayList<>();
    }

    public Truck getTruck() {
        return truck;
    }

    public List<Zone> getStops() {
        return stops;
    }

    public boolean addStop(Zone z) {
        if (z == null) {
            return false;
        }

        stops.add(z);
        return true;
    }

    public double totalDistance() {
        double distance = 0;

        for (int i = 0; i < stops.size() - 1; i++) {
            distance += stops.get(i).distanceTo(stops.get(i + 1));
        }

        return distance;
    }

    public double totalCost() {
        return totalDistance() * truck.costPerKm();
    }
}
