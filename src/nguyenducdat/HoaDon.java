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
public class HoaDon {
    String mahd, maphong, trangthai;
    YearMonth thang;
    long tienphong, tiendien, tiennuoc, tiendv;
    public HoaDon(){
    }
    public HoaDon(String mahd, String maphong, YearMonth thang, long tienphong, long tiendien,
            long tiennuoc, long tiendv, String trangthai){
        this.mahd=mahd;
        this.maphong=maphong;
        this.thang=thang;
        this.tienphong=tienphong;
        this.tiendien=tiendien;
        this.tiennuoc=tiennuoc;
        this.tiendv=tiendv;
        this.trangthai=trangthai;
    }
    public String getMaHD(){
        return mahd;
    }
    public void setMaHD(String mahd){
        this.mahd=mahd;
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
    public long getTienPhong(){
        return tienphong;
    }
    public void setTienPhong(long tienphong){
        this.tienphong=tienphong;
    }
    public long getTienDien(){
        return tiendien;
    }
    public void setTienDien(long tiendien){
        this.tiendien=tiendien;
    }
    public long getTienNuoc(){
        return tiennuoc;
    }
    public void setTienNuoc(long tiennuoc){
        this.tiennuoc=tiennuoc;
    }
    public long getTienDV(){
        return tiendv;
    }
    public void setTienDV(long tiendv){
        this.tiendv=tiendv;
    }
    public String getTrangThai(){
        return trangthai;
    }
    public void setTrangThai(String trangthai){
        this.trangthai=trangthai;
    }
    public long tongTien(){
        return Math.addExact(Math.addExact(tienphong, tiendien), Math.addExact(tiennuoc, tiendv));
    }
}
