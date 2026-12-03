package logic;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import model.Bin;
import model.CompactorTruck;
import model.TipperTruck;
import model.Zone;
import org.junit.jupiter.api.Test;

public class RouteOptimizerTest {
    private final Zone depotZone = new Zone("Depot", 0, 0);
    private final Zone zoneA = wasteZone("A", 3, 4, 3000);   // 5 km from depot
    private final Zone zoneB = wasteZone("B", 6, 8, 3000);   // 5 km from A

    /** A zone with one bin that is 90% full and holds the given waste. */
    private Zone wasteZone(String name, double x, double y, double kg) {
        Zone z = new Zone(name, x, y);
        z.addBin(new Bin(name + "-B1", kg / 0.9, kg));
        return z;
    }

    private CityMap buildMap() {
        CityMap map = new CityMap();
        map.addZone(depotZone);
        map.addZone(zoneA);
        map.addZone(zoneB);
        map.addRoad(depotZone, zoneA);
        map.addRoad(zoneA, zoneB);
        return map;
    }

    @Test
    void oneBigTruckCollectsBothZonesNearestFirst() {
        Depot depot = new Depot(depotZone);
        depot.addTruck(new CompactorTruck("C1", 8000, 3.5));
        RouteOptimizer optimizer = new RouteOptimizer();
        List<Route> routes = optimizer.plan(depot, buildMap());

        assertEquals(1, routes.size());
        Route route = routes.get(0);
        List<Zone> pickups = optimizer.getPickups(route);
        assertEquals(2, pickups.size());
        assertEquals(zoneA, pickups.get(0));
        assertEquals(6000.0, optimizer.getCollectedKg(route), 0.001);
        assertEquals(20.0, route.totalDistance(), 0.001);
        assertEquals(70.0, route.totalCost(), 0.001);
    }

    @Test
    void routeStartsAndEndsAtDepot() {
        Depot depot = new Depot(depotZone);
        depot.addTruck(new CompactorTruck("C1", 8000, 3.5));
        Route route = new RouteOptimizer().plan(depot, buildMap()).get(0);
        List<Zone> stops = route.getStops();
        assertEquals(depotZone, stops.get(0));
        assertEquals(depotZone, stops.get(stops.size() - 1));
    }

    @Test
    void smallTrucksShareTheWork() {
        Depot depot = new Depot(depotZone);
        depot.addTruck(new TipperTruck("T1", 4000, 2.0));
        depot.addTruck(new TipperTruck("T2", 4000, 2.0));
        RouteOptimizer optimizer = new RouteOptimizer();
        List<Route> routes = optimizer.plan(depot, buildMap());

        assertEquals(2, routes.size());
        assertTrue(optimizer.getUnservedZones().isEmpty());
        for (Route r : routes) {
            assertTrue(optimizer.getCollectedKg(r) <= r.getTruck().capacityKg());
        }
    }

    @Test
    void zoneBiggerThanEveryTruckIsReportedAsUnserved() {
        Zone huge = wasteZone("Huge", 3, 4, 9000);
        CityMap map = new CityMap();
        map.addZone(depotZone);
        map.addZone(huge);
        map.addRoad(depotZone, huge);
        Depot depot = new Depot(depotZone);
        depot.addTruck(new CompactorTruck("C1", 8000, 3.5));

        RouteOptimizer optimizer = new RouteOptimizer();
        assertTrue(optimizer.plan(depot, map).isEmpty());
        assertEquals(1, optimizer.getUnservedZones().size());
    }

    @Test
    void unreachableZoneIsUnservedButOthersAreServed() {
        Zone island = wasteZone("Island", 90, 90, 1000);
        CityMap map = buildMap();
        map.addZone(island); // no road to it
        Depot depot = new Depot(depotZone);
        depot.addTruck(new CompactorTruck("C1", 8000, 3.5));

        RouteOptimizer optimizer = new RouteOptimizer();
        List<Route> routes = optimizer.plan(depot, map);
        assertEquals(1, routes.size());
        assertEquals(island, optimizer.getUnservedZones().get(0));
    }

    @Test
    void noFullBinsMeansNoRoutes() {
        Zone quiet = new Zone("Quiet", 1, 1);
        quiet.addBin(new Bin("Q1", 100, 10));
        CityMap map = new CityMap();
        map.addZone(depotZone);
        map.addZone(quiet);
        map.addRoad(depotZone, quiet);
        Depot depot = new Depot(depotZone);
        depot.addTruck(new TipperTruck("T1", 4000, 2.0));
        assertTrue(depot.dispatch(map).isEmpty());
    }

    @Test
    void replanningGivesTheSameResult() {
        Depot depot = new Depot(depotZone);
        depot.addTruck(new CompactorTruck("C1", 8000, 3.5));
        CityMap map = buildMap();
        RouteOptimizer optimizer = new RouteOptimizer();
        Route first = optimizer.plan(depot, map).get(0);
        double firstKg = optimizer.getCollectedKg(first);
        Route second = optimizer.plan(depot, map).get(0);
        assertEquals(firstKg, optimizer.getCollectedKg(second), 0.001);
        assertEquals(first.totalDistance(), second.totalDistance(), 0.001);
    }

    @Test
    void planningDoesNotChangeTheBins() {
        Depot depot = new Depot(depotZone);
        depot.addTruck(new CompactorTruck("C1", 8000, 3.5));
        new RouteOptimizer().plan(depot, buildMap());
        assertEquals(3000.0, zoneA.totalWaste(), 0.001);
    }

    @Test
    void depotMustBeOnTheMap() {
        Depot depot = new Depot(new Zone("Elsewhere", 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new RouteOptimizer().plan(depot, buildMap()));
    }
}
