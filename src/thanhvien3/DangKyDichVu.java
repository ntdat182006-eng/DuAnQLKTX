/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package thanhvien3;

import java.time.YearMonth;

/**
 *
 * @author Administrator
 */
public class DangKyDichVu {
    String madk, masv, maphong, madv;
    YearMonth tuthang, denthang;
    long dongia;
    private boolean daNgung;

    public boolean isDaNgung(){
        return daNgung || denthang.isBefore(YearMonth.now());
    }

    public void setDaNgung(boolean daNgung){
        this.daNgung=daNgung;
    }
    public DangKyDichVu(){
    }
    public DangKyDichVu(String madk, String masv, String maphong, String madv, YearMonth tuthang, YearMonth denthang, long dongia){
        this.madk=madk;
        this.masv=masv;
        this.maphong=maphong;
        this.madv=madv;
        this.tuthang=tuthang;
        this.denthang=denthang;
        this.dongia=dongia;
    }
    public String getMaPhong(){
        return maphong;
    }
    public void setMaPhong(String maphong){
        this.maphong=maphong;
    }
    public String getMaDK(){
        return madk;
    }
    public void setMaDK(String madk){
        this.madk=madk;
    }
    public String getMaSV(){
        return masv;
    }
    public void setMaSV(String masv){
        this.masv=masv;
        this.maphong=maphong;
    }
    public String getMaDV(){
        return madv;
    }
    public void setMaDV(String madv){
        this.madv=madv;
    }
    public YearMonth getTuThang(){
        return tuthang;
    }
    public void setTuThang(YearMonth tuthang){
        this.tuthang=tuthang;
    }
    public YearMonth getDenThang(){
        return denthang;
    }
    public void setDenThang(YearMonth denthang){
        this.denthang=denthang;
    }
    public long getDonGia(){
        return dongia;
    }
    public void setDonGia(long dongia){
        this.dongia=dongia;
    }
}
