/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package btnhom;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Font;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 *
 * @author Administrator
 */
public class Main {
    /**
     * @param args the command line arguments
     */
    public static void main(String[] args){
        if(!FlatLightLaf.setup()){
            System.err.println("Dùng giao diện Swing mặc định.");
        }
        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
        try{
            TrangChu.taiDuLieu();
        }catch(IllegalArgumentException ex){
            javax.swing.JOptionPane.showMessageDialog(null,ex.getMessage());
            return;
        }
        SwingUtilities.invokeLater(new Runnable(){
            public void run(){
                new DangNhap().setVisible(true);
            }
        });
    }
}
