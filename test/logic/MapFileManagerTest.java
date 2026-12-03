package logic;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

import model.Bin;
import model.CompactorTruck;
import model.RecyclingTruck;
import model.TipperTruck;
import model.Zone;
import org.junit.jupiter.api.Test;

public class MapFileManagerTest {
    private final MapFileManager manager = new MapFileManager();

    private File tempFile(String content) throws IOException {
        File f = File.createTempFile("waste-test", ".csv");
        f.deleteOnExit();
        if (content != null) {
            Files.write(f.toPath(), content.getBytes());
        }
        return f;
    }

    private Scenario buildScenario() {
        CityMap map = new CityMap();
        Zone depotZone = new Zone("Depot", 0, 0);
        Zone osu = new Zone("Osu", 3.5, 4.25);
        Zone legon = new Zone("Legon", 10, 1);
        osu.addBin(new Bin("O1", 1500, 1400));
        osu.addBin(new Bin("O2", 1000, 125.5));
        legon.addBin(new Bin("L1", 2000, 300));
        map.addZone(depotZone);
        map.addZone(osu);
        map.addZone(legon);
        map.addRoad(depotZone, osu);
        map.addRoad(osu, legon);
        Depot depot = new Depot(depotZone);
        depot.addTruck(new CompactorTruck("C1", 8000, 3.5));
        depot.addTruck(new TipperTruck("T1", 4000, 2.0));
        depot.addTruck(new RecyclingTruck("R1", 3000, 1.5));
        return new Scenario(map, depot);
    }

    @Test
    void saveThenLoadGivesTheSameData() throws Exception {
        Scenario original = buildScenario();
        File file = tempFile(null);
        manager.saveScenario(original.getMap(), original.getDepot(), file.getPath());

        Scenario loaded = manager.loadScenario(file.getPath());

        assertEquals(3, loaded.getMap().getZones().size());
        assertEquals(2, loaded.getMap().getRoads().size());
        Zone osu = loaded.getMap().findZone("Osu");
        assertNotNull(osu);
        assertEquals(3.5, osu.getX(), 0.0001);
        assertEquals(4.25, osu.getY(), 0.0001);
        assertEquals(2, osu.getBins().size());
        assertEquals(1525.5, osu.totalWaste(), 0.0001);
        assertEquals("Depot", loaded.getDepot().getLocation().getName());
        assertEquals(3, loaded.getDepot().getFleet().size());
        assertTrue(loaded.getDepot().getFleet().get(0) instanceof CompactorTruck);
        assertTrue(loaded.getDepot().getFleet().get(1) instanceof TipperTruck);
        assertTrue(loaded.getDepot().getFleet().get(2) instanceof RecyclingTruck);
        assertEquals(8000.0, loaded.getDepot().getFleet().get(0).capacityKg(), 0.0001);
        assertEquals(2.0, loaded.getDepot().getFleet().get(1).costPerKm(), 0.0001);
        assertEquals("R1", loaded.getDepot().getFleet().get(2).getId());
    }

    @Test
    void savingTwiceGivesIdenticalFiles() throws Exception {
        Scenario original = buildScenario();
        File first = tempFile(null);
        manager.saveScenario(original.getMap(), original.getDepot(), first.getPath());
        Scenario loaded = manager.loadScenario(first.getPath());
        File second = tempFile(null);
        manager.saveScenario(loaded.getMap(), loaded.getDepot(), second.getPath());
        assertEquals(new String(Files.readAllBytes(first.toPath())), new String(Files.readAllBytes(second.toPath())));
    }

    @Test
    void saveRoutesWritesHeaderAndOneLinePerRoute() throws Exception {
        Scenario s = buildScenario();
        RouteOptimizer optimizer = new RouteOptimizer();
        List<Route> routes = optimizer.plan(s.getDepot(), s.getMap());
        File file = tempFile(null);
        manager.saveRoutes(routes, optimizer, file.getPath());
        List<String> lines = Files.readAllLines(file.toPath());
        assertEquals(routes.size() + 1, lines.size());
    }

    @Test
    void missingFileThrowsIOException() {
        assertThrows(IOException.class, () -> manager.loadScenario("no/such/file.csv"));
    }

    @Test
    void tooFewFieldsIsRejected() throws Exception {
        File f = tempFile("ZONE,A,0\nDEPOT,A\n");
        assertThrows(InvalidDataException.class, () -> manager.loadScenario(f.getPath()));
    }

    @Test
    void badNumberIsRejected() throws Exception {
        File f = tempFile("ZONE,A,x,0\nDEPOT,A\n");
        assertThrows(InvalidDataException.class, () -> manager.loadScenario(f.getPath()));
    }

    @Test
    void binForUnknownZoneIsRejected() throws Exception {
        File f = tempFile("ZONE,A,0,0\nBIN,Nope,B1,100,50\nDEPOT,A\n");
        assertThrows(InvalidDataException.class, () -> manager.loadScenario(f.getPath()));
    }

    @Test
    void invalidBinValuesAreRejected() throws Exception {
        File f = tempFile("ZONE,A,0,0\nBIN,A,B1,100,500\nDEPOT,A\n");
        assertThrows(InvalidDataException.class, () -> manager.loadScenario(f.getPath()));
    }

    @Test
    void duplicateBinIdIsRejected() throws Exception {
        File f = tempFile("ZONE,A,0,0\nBIN,A,B1,100,50\nBIN,A,B1,100,20\nDEPOT,A\n");
        assertThrows(InvalidDataException.class, () -> manager.loadScenario(f.getPath()));
    }

    @Test
    void unknownRecordAndTruckTypeAreRejected() throws Exception {
        File f1 = tempFile("ZONE,A,0,0\nDEPOT,A\nFOO,1\n");
        assertThrows(InvalidDataException.class, () -> manager.loadScenario(f1.getPath()));
        File f2 = tempFile("ZONE,A,0,0\nDEPOT,A\nTRUCK,BIKE,T1,100,1\n");
        assertThrows(InvalidDataException.class, () -> manager.loadScenario(f2.getPath()));
    }

    @Test
    void badTruckValuesAreRejected() throws Exception {
        File f1 = tempFile("ZONE,A,0,0\nDEPOT,A\nTRUCK,TIPPER,T1,-5,2\n");
        assertThrows(InvalidDataException.class, () -> manager.loadScenario(f1.getPath()));
        File f2 = tempFile("ZONE,A,0,0\nDEPOT,A\nTRUCK,TIPPER,T1,4000,2\nTRUCK,TIPPER,T1,4000,2\n");
        assertThrows(InvalidDataException.class, () -> manager.loadScenario(f2.getPath()));
    }

    @Test
    void fileWithoutDepotIsRejected() throws Exception {
        File f = tempFile("ZONE,A,0,0\n");
        assertThrows(InvalidDataException.class, () -> manager.loadScenario(f.getPath()));
    }
}
