package logic;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;

import model.Bin;
import model.CompactorTruck;
import model.RecyclingTruck;
import model.TipperTruck;
import model.Truck;
import model.Zone;

/**
 * Saves and loads data as a CSV text file. One record per line:
 *   ZONE,name,x,y
 *   BIN,zoneName,binId,capacityKg,currentKg
 *   ROAD,zoneA,zoneB
 *   DEPOT,zoneName
 *   TRUCK,COMPACTOR|TIPPER|RECYCLING,id,capacityKg,costPerKm
 * Blank lines and lines starting with # are ignored.
 */
public class MapFileManager {

    public void saveScenario(CityMap map, Depot depot, String path) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(Paths.get(path))) {
            w.write("# Waste collection data");
            w.newLine();
            for (Zone z : map.getZones()) {
                checkNoComma(z.getName());
                w.write("ZONE," + z.getName() + "," + z.getX() + "," + z.getY());
                w.newLine();
            }
            for (Zone z : map.getZones()) {
                for (Bin b : z.getBins()) {
                    checkNoComma(b.getId());
                    w.write("BIN," + z.getName() + "," + b.getId() + "," + b.getCapacityKg() + "," + b.getCurrentKg());
                    w.newLine();
                }
            }
            for (Zone[] road : map.getRoads()) {
                w.write("ROAD," + road[0].getName() + "," + road[1].getName());
                w.newLine();
            }
            w.write("DEPOT," + depot.getLocation().getName());
            w.newLine();
            for (Truck t : depot.getFleet()) {
                checkNoComma(t.getId());
                w.write("TRUCK," + typeOf(t) + "," + t.getId() + "," + t.capacityKg() + "," + t.costPerKm());
                w.newLine();
            }
        }
    }

    public Scenario loadScenario(String path) throws IOException, InvalidDataException {
        List<String> lines = Files.readAllLines(Paths.get(path));
        CityMap map = new CityMap();
        Depot depot = null;

        for (int i = 0; i < lines.size(); i++) {
            int n = i + 1;
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] p = line.split(",", -1);
            for (int k = 0; k < p.length; k++) {
                p[k] = p[k].trim();
            }
            try {
                switch (p[0].toUpperCase()) {
                    case "ZONE":
                        needFields(p, 4, n);
                        map.addZone(new Zone(p[1], number(p[2], n), number(p[3], n)));
                        break;
                    case "BIN": {
                        needFields(p, 5, n);
                        Zone z = zone(map, p[1], n);
                        for (Bin existing : z.getBins()) {
                            if (existing.getId().equals(p[2])) {
                                throw new InvalidDataException(n, "Duplicate bin id '" + p[2] + "' in " + z.getName() + ".");
                            }
                        }
                        z.addBin(new Bin(p[2], number(p[3], n), number(p[4], n)));
                        break;
                    }
                    case "ROAD":
                        needFields(p, 3, n);
                        map.addRoad(zone(map, p[1], n), zone(map, p[2], n));
                        break;
                    case "DEPOT":
                        needFields(p, 2, n);
                        if (depot != null) {
                            throw new InvalidDataException(n, "More than one DEPOT line.");
                        }
                        depot = new Depot(zone(map, p[1], n));
                        break;
                    case "TRUCK":
                        needFields(p, 5, n);
                        if (depot == null) {
                            throw new InvalidDataException(n, "TRUCK must come after the DEPOT line.");
                        }
                        depot.addTruck(makeTruck(depot, p[1], p[2], number(p[3], n), number(p[4], n), n));
                        break;
                    default:
                        throw new InvalidDataException(n, "Unknown record type: " + p[0]);
                }
            } catch (IllegalArgumentException e) {
                throw new InvalidDataException(n, e.getMessage());
            }
        }
        if (depot == null) {
            throw new InvalidDataException(0, "The file has no DEPOT line.");
        }
        return new Scenario(map, depot);
    }

    /** Saves planned routes as a CSV report. The optimizer knows each route's pickups. */
    public void saveRoutes(List<Route> routes, RouteOptimizer optimizer, String path) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(Paths.get(path))) {
            w.write("truckId,type,collectedKg,distanceKm,cost,pickups,path");
            w.newLine();
            for (Route r : routes) {
                w.write(r.getTruck().getId() + "," + typeOf(r.getTruck()) + ","
                        + String.format(Locale.US, "%.1f,%.2f,%.2f,",
                                optimizer.getCollectedKg(r), r.totalDistance(), r.totalCost())
                        + join(optimizer.getPickups(r), ";") + "," + join(r.getStops(), " > "));
                w.newLine();
            }
        }
    }

    private String typeOf(Truck t) throws IOException {
        if (t instanceof CompactorTruck) {
            return "COMPACTOR";
        }
        if (t instanceof TipperTruck) {
            return "TIPPER";
        }
        if (t instanceof RecyclingTruck) {
            return "RECYCLING";
        }
        throw new IOException("Unknown truck type for truck " + t.getId());
    }

    private void checkNoComma(String text) throws IOException {
        if (text.contains(",")) {
            throw new IOException("Cannot save '" + text + "' because it contains a comma.");
        }
    }

    private String join(List<Zone> zones, String separator) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < zones.size(); i++) {
            if (i > 0) {
                sb.append(separator);
            }
            sb.append(zones.get(i).getName());
        }
        return sb.toString();
    }

    private void needFields(String[] p, int count, int line) throws InvalidDataException {
        if (p.length != count) {
            throw new InvalidDataException(line, p[0] + " needs " + count + " fields but has " + p.length + ".");
        }
    }

    private double number(String text, int line) throws InvalidDataException {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new InvalidDataException(line, "'" + text + "' is not a number.");
        }
    }

    private Zone zone(CityMap map, String name, int line) throws InvalidDataException {
        Zone z = map.findZone(name);
        if (z == null) {
            throw new InvalidDataException(line, "Unknown zone '" + name + "'. Define it with a ZONE line first.");
        }
        return z;
    }

    private Truck makeTruck(Depot depot, String type, String id, double capacity, double cost, int line)
            throws InvalidDataException {
        if (id.isEmpty()) {
            throw new InvalidDataException(line, "Truck id is missing.");
        }
        if (capacity <= 0) {
            throw new InvalidDataException(line, "Truck capacity must be positive.");
        }
        if (cost < 0) {
            throw new InvalidDataException(line, "Truck cost cannot be negative.");
        }
        for (Truck t : depot.getFleet()) {
            if (t.getId().equals(id)) {
                throw new InvalidDataException(line, "Duplicate truck id '" + id + "'.");
            }
        }
        switch (type.toUpperCase()) {
            case "COMPACTOR":
                return new CompactorTruck(id, capacity, cost);
            case "TIPPER":
                return new TipperTruck(id, capacity, cost);
            case "RECYCLING":
                return new RecyclingTruck(id, capacity, cost);
            default:
                throw new InvalidDataException(line, "Unknown truck type '" + type + "'.");
        }
    }
}
