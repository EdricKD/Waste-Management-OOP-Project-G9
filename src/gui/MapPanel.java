package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;


public class MapPanel extends JFrame {
    //--------Attributes--------
    //private CityMap map;


    //--------Constructor--------
    public MapPanel() {
        //this.map = map;
        setTitle("Map Panel");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBackground(java.awt.Color.WHITE);
        setSize(800, 600);
        setLayout(new BorderLayout());
    }

    //--------Methods--------
    /*  
    public void setMap(CityMap map) {
    }
    */ 

}
 