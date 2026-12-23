/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package btnhom;

import java.awt.Component;
import java.time.LocalDate;
import java.time.YearMonth;
import javax.swing.*;
import static btnhom.XuLyDuLieu.kiemTra;

/**
 *
 * @author Administrator
 */
public class BoChonNgay {
    private final JComboBox<String> ngay, thang, nam;

    // Truyền null cho ô ngày nếu chỉ chọn kỳ thanh toán.
    public BoChonNgay(JComboBox<String> ngay, JComboBox<String> thang, JComboBox<String> nam){
        this.ngay=ngay;
        this.thang=thang;
        this.nam=nam;
        thang.removeAllItems();
        nam.removeAllItems();
        for(int i=1;i<=12;i++){
            thang.addItem(String.format("%02d", i));
        }
        for(int i=LocalDate.now().getYear()+100;i>=1900;i--){
            nam.addItem(String.valueOf(i));
        }
        if(ngay!=null){
            thang.addActionListener(e -> capNhatNgay());
            nam.addActionListener(e -> capNhatNgay());
            setNgay(LocalDate.now());
        } else{
            setThang(YearMonth.now());
        }
    }
    private void capNhatNgay(){
        int cu=ngay.getSelectedIndex(),
            soNgay=31;
        if(thang.getSelectedIndex()>=0){
            int y=nam.getSelectedIndex()<0 ? 2000 : Integer.parseInt((String) nam.getSelectedItem());
            soNgay=YearMonth.of(y, thang.getSelectedIndex()+1).lengthOfMonth();
        }
        ngay.removeAllItems();
        for(int i=1;i<=soNgay;i++){
            ngay.addItem(String.format("%02d", i));
        }
        ngay.setSelectedIndex(Math.min(cu, soNgay-1));
    }
    public void xoaChon(){
        nam.setSelectedIndex(-1);
        thang.setSelectedIndex(-1);
        if(ngay!=null){
            ngay.setSelectedIndex(-1);
        }
    }
    public YearMonth getThang(){
        kiemTra(nam.getSelectedIndex()>=0 && thang.getSelectedIndex()>=0, "Hãy chọn tháng và năm.");
        return YearMonth.of(Integer.parseInt((String) nam.getSelectedItem()), thang.getSelectedIndex()+1);
    }
    public LocalDate getNgay(){
        kiemTra(ngay.getSelectedIndex()>=0, "Hãy chọn ngày.");
        return getThang().atDay(ngay.getSelectedIndex()+1);
    }
    public void setThang(YearMonth ky){
        String y=String.valueOf(ky.getYear());
        nam.setSelectedItem(y);
        if(!y.equals(nam.getSelectedItem())){
            nam.addItem(y);
            nam.setSelectedItem(y);
        }
        thang.setSelectedIndex(ky.getMonthValue()-1);
    }
    public void setNgay(LocalDate d){
        setThang(YearMonth.from(d));
        ngay.setSelectedIndex(d.getDayOfMonth()-1);
    }
    public static String hoi(Component cha, String tieuDe, LocalDate d){
        HopThoaiChonNgay form= new HopThoaiChonNgay(true);
        form.boChon.setNgay(d);
        if(JOptionPane.showConfirmDialog(cha, form, tieuDe, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE)!=JOptionPane.OK_OPTION) return null;
        return form.boChon.getNgay().toString();
    }
    public static String hoi(Component cha, String tieuDe, YearMonth ky){
        HopThoaiChonNgay form= new HopThoaiChonNgay(false);
        form.boChon.setThang(ky);
        if(JOptionPane.showConfirmDialog(cha, form, tieuDe, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE)!=JOptionPane.OK_OPTION) return null;
        return form.boChon.getThang().toString();
    }
}
