package logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import model.Truck;
import model.Zone;

/**
 * Plans routes with a greedy "nearest zone first" method.
 * The biggest truck goes first. Each truck keeps going to the nearest zone
 * whose waste still fits, then returns to the depot.
 * This is a practical method, not a perfect one.
 *
 * Planning only reads the data. It does not change bins or trucks,
 * so Optimize can be clicked again and again.
 */
public class RouteOptimizer {
    private final List<Zone> unservedZones = new ArrayList<>();
    private final Map<Route, List<Zone>> pickupsByRoute = new HashMap<>();
    private final Map<Route, Double> collectedByRoute = new HashMap<>();

    public List<Route> plan(Depot depot, CityMap map) {
        if (depot == null || map == null) {
            throw new IllegalArgumentException("Depot and map are required.");
        }
        if (map.findZone(depot.getLocation().getName()) == null) {
            throw new IllegalArgumentException("The depot zone is not on the map.");
        }

        unservedZones.clear();
        pickupsByRoute.clear();
        collectedByRoute.clear();

        Set<Zone> pending = new LinkedHashSet<>();
        for (Zone z : map.getZones()) {
            if (z.needsPickup()) {
                pending.add(z);
            }
        }

        List<Truck> trucks = new ArrayList<>(depot.getFleet());
        trucks.sort(Comparator.comparingDouble(Truck::capacityKg).reversed());

        List<Route> routes = new ArrayList<>();
        for (Truck truck : trucks) {
            if (pending.isEmpty()) {
                break;
            }
            List<Zone> picked = new ArrayList<>();
            Route route = buildRoute(truck, depot, map, pending, picked);
            if (!picked.isEmpty()) {
                double kg = 0;
                for (Zone z : picked) {
                    kg += z.totalWaste();
                }
                routes.add(route);
                pickupsByRoute.put(route, picked);
                collectedByRoute.put(route, kg);
            }
        }
        unservedZones.addAll(pending);
        return routes;
    }

    /** Zones that needed pickup but could not be served in the last plan. */
    public List<Zone> getUnservedZones() {
        return Collections.unmodifiableList(unservedZones);
    }

    /** The zones where this route collects waste (from the last plan). */
    public List<Zone> getPickups(Route route) {
        List<Zone> picked = pickupsByRoute.get(route);
        return picked == null ? Collections.<Zone>emptyList() : Collections.unmodifiableList(picked);
    }

    /** Total kg this route collects (from the last plan). */
    public double getCollectedKg(Route route) {
        Double kg = collectedByRoute.get(route);
        return kg == null ? 0 : kg;
    }

    private Route buildRoute(Truck truck, Depot depot, CityMap map, Set<Zone> pending, List<Zone> picked) {
        Zone depotZone = map.findZone(depot.getLocation().getName());
        Route route = new Route(truck);
        route.addStop(depotZone);
        Zone here = depotZone;
        double carried = 0;

        try {
            while (true) {
                Zone next = nearestZone(here, truck.capacityKg() - carried, map, pending);
                if (next == null) {
                    break;
                }
                addPath(route, map.shortestPath(here, next));
                carried += next.totalWaste();
                picked.add(next);
                pending.remove(next);
                here = next;
            }
            addPath(route, map.shortestPath(here, depotZone));
        } catch (RoutingException e) {
            // Cannot happen: roads are two-way and nearestZone only returns reachable zones.
            throw new IllegalStateException(e.getMessage(), e);
        }
        return route;
    }

    /** Adds every zone of the path except the first one (the truck is already there). */
    private void addPath(Route route, List<Zone> path) {
        for (int i = 1; i < path.size(); i++) {
            route.addStop(path.get(i));
        }
    }

    /** The closest pending zone (by road distance) that fits in the space left, or null. */
    private Zone nearestZone(Zone from, double spaceKg, CityMap map, Set<Zone> pending) {
        Zone best = null;
        double bestDistance = Double.POSITIVE_INFINITY;
        for (Zone z : pending) {
            if (z.totalWaste() > spaceKg + 1e-9) {
                continue;
            }
            double d;
            try {
                d = map.pathDistance(map.shortestPath(from, z));
            } catch (RoutingException e) {
                continue; // unreachable zone, skip it
            }
            boolean closer = d < bestDistance - 1e-9;
            boolean tieButFuller = Math.abs(d - bestDistance) <= 1e-9 && best != null
                    && z.totalWaste() > best.totalWaste();
            if (closer || tieButFuller) {
                best = z;
                bestDistance = d;
            }
        }
        return best;
    }
}
