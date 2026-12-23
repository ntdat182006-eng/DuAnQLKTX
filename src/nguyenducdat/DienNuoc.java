/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nguyenducdat;

import java.time.YearMonth;

/**
 *
 * @author Administrator
 */
public class DienNuoc {
    String madiennuoc, maphong;
    YearMonth thang;
    long diencu, dienmoi, nuoccu, nuocmoi, giadien, gianuoc;
    public DienNuoc(){
    }
    public DienNuoc(String madiennuoc, String maphong, YearMonth thang, long diencu, long dienmoi,
            long nuoccu, long nuocmoi, long giadien, long gianuoc){
        this.madiennuoc=madiennuoc;
        this.maphong=maphong;
        this.thang=thang;
        this.diencu=diencu;
        this.dienmoi=dienmoi;
        this.nuoccu=nuoccu;
        this.nuocmoi=nuocmoi;
        this.giadien=giadien;
        this.gianuoc=gianuoc;
    }
    public String getMaDienNuoc(){
        return madiennuoc;
    }
    public void setMaDienNuoc(String madiennuoc){
        this.madiennuoc=madiennuoc;
    }
    public String getMaPhong(){
        return maphong;
    }
    public void setMaPhong(String maphong){
        this.maphong=maphong;
    }
    public YearMonth getThang(){
        return thang;
    }
    public void setThang(YearMonth thang){
        this.thang=thang;
    }
    public long getDienCu(){
        return diencu;
    }
    public void setDienCu(long diencu){
        this.diencu=diencu;
    }
    public long getDienMoi(){
        return dienmoi;
    }
    public void setDienMoi(long dienmoi){
        this.dienmoi=dienmoi;
    }
    public long getNuocCu(){
        return nuoccu;
    }
    public void setNuocCu(long nuoccu){
        this.nuoccu=nuoccu;
    }
    public long getNuocMoi(){
        return nuocmoi;
    }
    public void setNuocMoi(long nuocmoi){
        this.nuocmoi=nuocmoi;
    }
    public long getGiaDien(){
        return giadien;
    }
    public void setGiaDien(long giadien){
        this.giadien=giadien;
    }
    public long getGiaNuoc(){
        return gianuoc;
    }
    public void setGiaNuoc(long gianuoc){
        this.gianuoc=gianuoc;
    }
    public long tinhTienDien(){
        return Math.multiplyExact(dienmoi-diencu, giadien);
    }
    public long tinhTienNuoc(){
        return Math.multiplyExact(nuocmoi-nuoccu, gianuoc);
    }
}
