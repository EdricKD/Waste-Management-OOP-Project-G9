package logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

import model.Zone;

/** The road network: zones are nodes, roads are two-way links weighted by distance. */
public class CityMap {
    private final Map<Zone, List<Zone>> graph = new LinkedHashMap<>();

    public void addZone(Zone zone) {
        if (zone == null) {
            throw new IllegalArgumentException("Zone cannot be null.");
        }
        if (graph.containsKey(zone)) {
            throw new IllegalArgumentException("Duplicate zone name: " + zone.getName());
        }
        graph.put(zone, new ArrayList<>());
    }

    public void addRoad(Zone a, Zone b) {
        requireKnown(a);
        requireKnown(b);
        if (a.equals(b)) {
            throw new IllegalArgumentException("A road must join two different zones.");
        }
        if (!graph.get(a).contains(b)) {
            graph.get(a).add(b);
            graph.get(b).add(a);
        }
    }

    public List<Zone> neighbors(Zone z) {
        requireKnown(z);
        return Collections.unmodifiableList(graph.get(z));
    }

    public List<Zone> getZones() {
        return new ArrayList<>(graph.keySet());
    }

    /** Finds a zone by name, or returns null if there is none. */
    public Zone findZone(String name) {
        for (Zone z : graph.keySet()) {
            if (z.getName().equals(name)) {
                return z;
            }
        }
        return null;
    }

    /** Every road once, as a pair of zones. */
    public List<Zone[]> getRoads() {
        List<Zone[]> roads = new ArrayList<>();
        for (Map.Entry<Zone, List<Zone>> entry : graph.entrySet()) {
            for (Zone other : entry.getValue()) {
                if (entry.getKey().getName().compareTo(other.getName()) < 0) {
                    roads.add(new Zone[] {entry.getKey(), other});
                }
            }
        }
        return roads;
    }

    /** Shortest path by road distance (Dijkstra). Includes both end zones. */
    public List<Zone> shortestPath(Zone from, Zone to) throws RoutingException {
        requireKnown(from);
        requireKnown(to);

        Map<Zone, Double> dist = new HashMap<>();
        Map<Zone, Zone> previous = new HashMap<>();
        PriorityQueue<Node> queue = new PriorityQueue<>(Comparator.comparingDouble((Node n) -> n.dist));
        dist.put(from, 0.0);
        queue.add(new Node(from, 0.0));

        while (!queue.isEmpty()) {
            Node current = queue.poll();
            if (current.dist > dist.get(current.zone)) {
                continue; // outdated queue entry
            }
            if (current.zone.equals(to)) {
                break;
            }
            for (Zone next : graph.get(current.zone)) {
                double newDist = current.dist + current.zone.distanceTo(next);
                if (newDist < dist.getOrDefault(next, Double.POSITIVE_INFINITY)) {
                    dist.put(next, newDist);
                    previous.put(next, current.zone);
                    queue.add(new Node(next, newDist));
                }
            }
        }

        if (!dist.containsKey(to)) {
            throw new RoutingException("No road path from " + from + " to " + to + ".");
        }
        LinkedList<Zone> path = new LinkedList<>();
        for (Zone z = to; z != null; z = previous.get(z)) {
            path.addFirst(z);
        }
        return new ArrayList<>(path);
    }

    /** Total length of a path in km. */
    public double pathDistance(List<Zone> path) {
        double total = 0;
        for (int i = 1; i < path.size(); i++) {
            total += path.get(i - 1).distanceTo(path.get(i));
        }
        return total;
    }

    private void requireKnown(Zone z) {
        if (z == null || !graph.containsKey(z)) {
            throw new IllegalArgumentException("Zone is not on the map: " + z);
        }
    }

    private static class Node {
        final Zone zone;
        final double dist;

        Node(Zone zone, double dist) {
            this.zone = zone;
            this.dist = dist;
        }
    }
}
