/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package btnhom;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import javax.swing.*;

/**
 *
 * @author Administrator
 */
public class XuLyDuLieu {
    public static void kiemTra(boolean dung, String loi){
        if(!dung){
            throw new IllegalArgumentException(loi);
        }
    }
    public static boolean trungTen(String a,String b){
        return a.trim().replaceAll("\\s+"," ").equalsIgnoreCase(b.trim().replaceAll("\\s+"," "));
    }
    public static String nhap(String s, String ten){
        kiemTra(s!=null && !s.isBlank(), "Vui lòng nhập "+ten);
        return s.trim();
    }
    public static LocalDate ngay(String s){
        try{
            kiemTra(s.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}"), "Ngày theo dạng yyyy-MM-dd.");
            LocalDate d=LocalDate.parse(s);
            kiemTra(d.getYear()>0, "Năm phải lớn hơn 0.");
            return d;
        } catch (DateTimeParseException ex){
            throw new IllegalArgumentException("Ngày không hợp lệ: "+s);
        }
    }
    public static YearMonth thang(String s){
        try{
            kiemTra(s.matches("[0-9]{4}-[0-9]{2}"), "Tháng theo dạng yyyy-MM.");
            YearMonth ky=YearMonth.parse(s);
            kiemTra(ky.getYear()>0, "Năm phải lớn hơn 0.");
            return ky;
        } catch (DateTimeParseException ex){
            throw new IllegalArgumentException("Tháng không hợp lệ: "+s);
        }
    }
    public static long so(String s, String ten){
        try{
            long n=Long.parseLong(s);
            kiemTra(n>=0, ten+" không được âm.");
            return n;
        } catch (NumberFormatException e){
            throw new IllegalArgumentException(ten+" cần là số nguyên hợp lệ.");
        }
    }
    public static int soDuong(String s, String ten){
        long n=so(s, ten);
        kiemTra(n>0 && n<=Integer.MAX_VALUE, ten+" phải là số nguyên dương trong phạm vi int.");
        return (int) n;
    }
    public static boolean khop(Object[] dong, int cot, String tuKhoa){
        for(int i=0;i<dong.length;i++){
            if(cot>=0 && cot!=i){
                continue;
            }
            String giaTri=dong[i].toString().toLowerCase(Locale.ROOT);
            if(giaTri.contains(tuKhoa)){
                return true;
            }
            if(giaTri.endsWith(" vnđ") && giaTri.replace(".", "").contains(tuKhoa)){
                return true;
            }
        }
        return false;
    }
    public static String tien(long n){
        return String.format(Locale.forLanguageTag("vi-VN"), "%,d VNĐ", n);
    }
    public static boolean xacNhan(java.awt.Component cha, String cauHoi){
        return JOptionPane.showConfirmDialog(cha, cauHoi, "Xác nhận",
                JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
    }
}
