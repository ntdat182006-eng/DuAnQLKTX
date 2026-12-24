/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nguyenvandong;

import java.awt.Component;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 *
 * @author Administrator
 */
public class XuatBaoCao {
    private static boolean xacNhan(java.awt.Component cha, String cauHoi){
        return JOptionPane.showConfirmDialog(cha, cauHoi, "Xác nhận",
                JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
    }

    public static final DateTimeFormatter NGAY=DateTimeFormatter.ofPattern("dd/MM/yyyy"),
                                           KY=DateTimeFormatter.ofPattern("MM/yyyy");
    public static final String KE="=".repeat(78)+"\n";

    public static void luu(Component cha, String ten, String duoi, String noidung){
        JFileChooser chon= new JFileChooser();
        chon.setSelectedFile(new File(ten.replaceAll("[^\\p{L}0-9_-]", "_")+duoi));
        chon.setAcceptAllFileFilterUsed(false);
        chon.setFileFilter(new FileNameExtensionFilter("Tệp "+duoi, duoi.substring(1)));
        if(chon.showSaveDialog(cha)!=JFileChooser.APPROVE_OPTION){
            return;
        }
        File f=chon.getSelectedFile();
        if(!f.getName().toLowerCase(Locale.ROOT).endsWith(duoi)){
            f= new File(f.getPath()+duoi);
        }
        if(f.exists() && !xacNhan(cha, "Ghi đè "+f.getName()+"?")){
            return;
        }
        try{
            Files.writeString(f.toPath(), noidung.replace("\r\n", "\n").replace("\n", "\r\n"), StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(cha, "Đã xuất "+f.getAbsolutePath());
        } catch (IOException ex){
            throw new IllegalArgumentException("Lỗi xuất tệp: "+ex.getMessage());
        }
    }
    public static String giua(String s){
        return " ".repeat(Math.max(0, (78-s.length())/2))+s+"\n";
    }
    public static String danhSach(JTable bang, String ten){
        StringBuilder s= new StringBuilder(giua(ten.toUpperCase(Locale.ROOT))+KE);
        s.append("Ngày xuất: ").append(LocalDate.now().format(NGAY))
         .append("     Số dòng: ").append(bang.getRowCount()).append("\n");
        for(int i=0;i<bang.getRowCount();i++){
            s.append("\n").append(i+1).append(". ").append("-".repeat(70)).append("\n");
            for(int j=0;j<bang.getColumnCount();j++){
                s.append(String.format("  %-25s %s\n", bang.getColumnName(j), bang.getValueAt(i, j)));
            }
        }
        return s.toString();
    }
}
