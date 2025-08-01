/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package modernuiforjavaswing;

import java.awt.FlowLayout;
import javax.swing.JFrame;

/**
 *
 * @author atkiw
 */
public class ModernUIforjavaSwing {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
    JFrame frame = new JFrame("DateTimePicker Demo");
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setLayout(new FlowLayout());
    
    DateTimePicker picker = new DateTimePicker();
    frame.add(picker);
    
    frame.pack();
    frame.setVisible(true);
    }
    
}
