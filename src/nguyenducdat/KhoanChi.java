/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nguyenducdat;

import java.time.LocalDate;

/**
 *
 * @author Administrator
 */
public class KhoanChi {
    String machi, noidung, loaichi;
    LocalDate ngaychi;
    long sotien;
    public KhoanChi(){
    }
    public KhoanChi(String machi, String noidung, LocalDate ngaychi, long sotien, String loaichi){
        this.machi=machi;
        this.noidung=noidung;
        this.ngaychi=ngaychi;
        this.sotien=sotien;
        this.loaichi=loaichi;
    }
    public String getMaChi(){
        return machi;
    }
    public void setMaChi(String machi){
        this.machi=machi;
    }
    public String getNoiDung(){
        return noidung;
    }
    public void setNoiDung(String noidung){
        this.noidung=noidung;
    }
    public LocalDate getNgayChi(){
        return ngaychi;
    }
    public void setNgayChi(LocalDate ngaychi){
        this.ngaychi=ngaychi;
    }
    public long getSoTien(){
        return sotien;
    }
    public void setSoTien(long sotien){
        this.sotien=sotien;
    }
    public String getLoaiChi(){
        return loaichi;
    }
    public void setLoaiChi(String loaichi){
        this.loaichi=loaichi;
    }
}
