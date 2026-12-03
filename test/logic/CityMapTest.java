package logic;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import model.Zone;
import org.junit.jupiter.api.Test;

public class CityMapTest {
    private final Zone a = new Zone("A", 0, 0);
    private final Zone b = new Zone("B", 3, 4);
    private final Zone c = new Zone("C", 6, 0);
    private final Zone d = new Zone("D", 50, 50);

    private CityMap buildMap() {
        CityMap map = new CityMap();
        map.addZone(a);
        map.addZone(b);
        map.addZone(c);
        map.addZone(d); // not connected to anything
        map.addRoad(a, b);
        map.addRoad(b, c);
        return map;
    }

    @Test
    void roadsAreTwoWay() {
        CityMap map = buildMap();
        assertTrue(map.neighbors(a).contains(b));
        assertTrue(map.neighbors(b).contains(a));
    }

    @Test
    void shortestPathGoesThroughMiddleZone() throws RoutingException {
        CityMap map = buildMap();
        List<Zone> path = map.shortestPath(a, c);
        assertEquals(3, path.size());
        assertEquals(b, path.get(1));
        assertEquals(10.0, map.pathDistance(path), 0.001);
    }

    @Test
    void directRoadBeatsLongWay() throws RoutingException {
        CityMap map = buildMap();
        map.addRoad(a, c); // 6 km direct, shorter than 10 km via B
        List<Zone> path = map.shortestPath(a, c);
        assertEquals(2, path.size());
        assertEquals(6.0, map.pathDistance(path), 0.001);
    }

    @Test
    void dijkstraUpdatesToAShorterRoute() throws RoutingException {
        // The hand-trace example: A(0,0) B(3,4) C(6,0) D(9,3).
        // D is first reached through B (11.08 km), then found shorter through C (10.24 km).
        CityMap map = new CityMap();
        Zone zoneD = new Zone("D", 9, 3);
        map.addZone(a);
        map.addZone(b);
        map.addZone(c);
        map.addZone(zoneD);
        map.addRoad(a, b);
        map.addRoad(a, c);
        map.addRoad(b, c);
        map.addRoad(b, zoneD);
        map.addRoad(c, zoneD);
        List<Zone> path = map.shortestPath(a, zoneD);
        assertEquals(3, path.size());
        assertEquals(c, path.get(1));
        assertEquals(10.2426, map.pathDistance(path), 0.001);
    }

    @Test
    void pathToSameZoneIsJustThatZone() throws RoutingException {
        assertEquals(1, buildMap().shortestPath(a, a).size());
    }

    @Test
    void unreachableZoneThrows() {
        CityMap map = buildMap();
        assertThrows(RoutingException.class, () -> map.shortestPath(a, d));
    }

    @Test
    void unknownZoneAndDuplicateZoneAreRejected() {
        CityMap map = buildMap();
        assertThrows(IllegalArgumentException.class, () -> map.addZone(new Zone("A", 1, 1)));
        assertThrows(IllegalArgumentException.class, () -> map.addRoad(a, new Zone("X", 1, 1)));
    }

    @Test
    void eachRoadIsListedOnce() {
        assertEquals(2, buildMap().getRoads().size());
    }
}
