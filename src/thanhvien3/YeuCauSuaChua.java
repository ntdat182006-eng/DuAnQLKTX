/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package thanhvien3;

import java.time.LocalDate;

/**
 *
 * @author Administrator
 */
public class YeuCauSuaChua {
    String mayc, matb, noidung, trangthai;
    LocalDate ngayyeucau;
    public YeuCauSuaChua(){
    }
    public YeuCauSuaChua(String mayc, String matb, String noidung, LocalDate ngayyeucau, String trangthai){
        this.mayc=mayc;
        this.matb=matb;
        this.noidung=noidung;
        this.ngayyeucau=ngayyeucau;
        this.trangthai=trangthai;
    }
    public String getMaYC(){
        return mayc;
    }
    public void setMaYC(String mayc){
        this.mayc=mayc;
    }
    public String getMaTB(){
        return matb;
    }
    public void setMaTB(String matb){
        this.matb=matb;
    }
    public String getNoiDung(){
        return noidung;
    }
    public void setNoiDung(String noidung){
        this.noidung=noidung;
    }
    public LocalDate getNgayYeuCau(){
        return ngayyeucau;
    }
    public void setNgayYeuCau(LocalDate ngayyeucau){
        this.ngayyeucau=ngayyeucau;
    }
    public String getTrangThai(){
        return trangthai;
    }
    public void setTrangThai(String trangthai){
        this.trangthai=trangthai;
    }
}
