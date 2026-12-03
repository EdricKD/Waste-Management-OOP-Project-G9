package gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;

import logic.CityMap;
import logic.Route;
import model.Zone;

public class MapPanel extends JPanel {

    static final Color[] ROUTE_COLORS = {Color.BLUE, Color.ORANGE, Color.MAGENTA, Color.CYAN, Color.DARK_GRAY};
    static final String[] ROUTE_COLOR_NAMES = {"Blue", "Orange", "Magenta", "Cyan", "Grey"};

    // fixed scale: pixels per km, and where (0, 0) km sits on screen
    private static final int SCALE = 35;
    private static final int ORIGIN_X = 200;
    private static final int ORIGIN_Y = 450;

    private CityMap map;
    private List<Route> routes = new ArrayList<>();

    public MapPanel(CityMap map) {
        this.map = map;
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(700, 600));
    }

    public void setMap(CityMap map) {
        this.map = map;
        this.routes = new ArrayList<>();
        repaint();
    }

    public void setRoutes(List<Route> routes) {
        this.routes = routes;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // 1. roads
        g2.setStroke(new BasicStroke(2));
        g2.setColor(Color.LIGHT_GRAY);
        for (Zone[] road : map.getRoads()) {
            g2.drawLine(x(road[0]), y(road[0]), x(road[1]), y(road[1]));
        }

        // 2. routes, one colour per truck
        g2.setStroke(new BasicStroke(3));
        for (int i = 0; i < routes.size(); i++) {
            g2.setColor(ROUTE_COLORS[i % ROUTE_COLORS.length]);
            List<Zone> stops = routes.get(i).getStops();
            for (int j = 1; j < stops.size(); j++) {
                Zone a = stops.get(j - 1);
                Zone b = stops.get(j);
                g2.drawLine(x(a), y(a), x(b), y(b));
            }
        }

        // 3. zones, coloured by how full they are
        for (Zone zone : map.getZones()) {
            double fill = zone.averageFillPercent();
            g2.setColor(fill >= 70 ? Color.RED : fill >= 40 ? Color.YELLOW : Color.GREEN);
            g2.fillOval(x(zone) - 15, y(zone) - 15, 30, 30);
            g2.setColor(Color.BLACK);
            g2.drawOval(x(zone) - 15, y(zone) - 15, 30, 30);
            g2.drawString(zone.getName(), x(zone) - 20, y(zone) + 30);
        }
    }

    private int x(Zone zone) {
        return ORIGIN_X + (int) (zone.getX() * SCALE);
    }

    private int y(Zone zone) {
        return ORIGIN_Y - (int) (zone.getY() * SCALE);   // minus: screen y goes down
    }
}