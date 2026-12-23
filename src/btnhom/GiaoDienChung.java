/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package btnhom;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;

/**
 *
 * @author Administrator
 */
public class GiaoDienChung {
    public static final Color NEN= new Color(0xF1F5F9),
                              MENU= new Color(0x0F172A),
                              CHON= new Color(0x2563EB);

    public static void menu(JButton b, boolean chon){
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBackground(chon ? CHON : MENU);
        b.setForeground(Color.WHITE);
        b.setFont(b.getFont().deriveFont(chon ? Font.BOLD : Font.PLAIN, 13f));
        b.putClientProperty("FlatLaf.style", "hoverBackground: #1E293B; borderWidth: 0; focusWidth: 0");
        b.setPreferredSize(new Dimension(248, 39));
    }
    public static void bang(JTable b, int... cotTien){
        b.setRowHeight(30);
        b.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        b.setAutoCreateRowSorter(true);
        b.setFillsViewportHeight(true);
        b.getTableHeader().setFont(b.getFont().deriveFont(Font.BOLD, 13f));
        b.getTableHeader().setPreferredSize(new Dimension(0, 34));
        b.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        b.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer phai= new DefaultTableCellRenderer();
        phai.setHorizontalAlignment(SwingConstants.RIGHT);
        for(int i:cotTien){
            b.getColumnModel().getColumn(i).setCellRenderer(phai);
        }
        b.getParent().addComponentListener(new java.awt.event.ComponentAdapter(){
            public void componentResized(java.awt.event.ComponentEvent evt){
                canCot(b);
            }
        });
    }
    public static void canCot(JTable b){
        int[] rong= new int[b.getColumnCount()];
        FontMetrics fm=b.getFontMetrics(b.getFont());
        int tong=0;
        for(int j=0;j<rong.length;j++){
            rong[j]=fm.stringWidth(b.getColumnName(j))+42;
            for(int i=0;i<b.getRowCount();i++){
                rong[j]=Math.max(rong[j], fm.stringWidth(String.valueOf(b.getValueAt(i, j)))+28);
            }
            tong+=rong[j];
        }
        int du=Math.max(0, b.getParent().getWidth()-tong);
        for(int j=0;j<rong.length;j++){
            b.getColumnModel().getColumn(j).setPreferredWidth(rong[j]+du/rong.length);
        }
    }
}
