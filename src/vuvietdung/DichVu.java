/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vuvietdung;

/**
 *
 * @author Administrator
 */
public class DichVu {
    String madv, tendv, trangthai;
    long dongia;
    public DichVu(){
    }
    public DichVu(String madv, String tendv, long dongia, String trangthai){
        this.madv=madv;
        this.tendv=tendv;
        this.dongia=dongia;
        this.trangthai=trangthai;
    }
    public String getMaDV(){
        return madv;
    }
    public void setMaDV(String madv){
        this.madv=madv;
    }
    public String getTenDV(){
        return tendv;
    }
    public void setTenDV(String tendv){
        this.tendv=tendv;
    }
    public long getDonGia(){
        return dongia;
    }
    public void setDonGia(long dongia){
        this.dongia=dongia;
    }
    public String getTrangThai(){
        return trangthai;
    }
    public void setTrangThai(String trangthai){
        this.trangthai=trangthai;
    }
}
