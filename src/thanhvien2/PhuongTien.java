/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package thanhvien2;

import java.time.YearMonth;

/**
 *
 * @author Administrator
 */
public class PhuongTien {
    String mapt, bienso, masv, loaixe;
    YearMonth tuthang, denthang;
    long dongia;
    public PhuongTien(){
    }
    public PhuongTien(String mapt, String bienso, String masv, String loaixe,
            YearMonth tuthang, YearMonth denthang, long dongia){
        this.mapt=mapt;
        this.bienso=bienso;
        this.masv=masv;
        this.loaixe=loaixe;
        this.tuthang=tuthang;
        this.denthang=denthang;
        this.dongia=dongia;
    }
    public String getMaPT(){
        return mapt;
    }
    public void setMaPT(String mapt){
        this.mapt=mapt;
    }
    public String getBienSo(){
        return bienso;
    }
    public void setBienSo(String bienso){
        this.bienso=bienso;
    }
    public String getMaSV(){
        return masv;
    }
    public void setMaSV(String masv){
        this.masv=masv;
    }
    public String getLoaiXe(){
        return loaixe;
    }
    public void setLoaiXe(String loaixe){
        this.loaixe=loaixe;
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
