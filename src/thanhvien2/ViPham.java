/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package thanhvien2;

import java.time.LocalDate;

/**
 *
 * @author Administrator
 */
public class ViPham {
    String mavp, masv, tenphong, noidung, hinhthuc;
    LocalDate ngayvipham;
    public ViPham(){
    }
    public ViPham(String mavp, String masv, String tenphong, LocalDate ngayvipham, String noidung, String hinhthuc){
        this.mavp=mavp;
        this.masv=masv;
        this.tenphong=tenphong;
        this.ngayvipham=ngayvipham;
        this.noidung=noidung;
        this.hinhthuc=hinhthuc;
    }
    public String getMaVP(){
        return mavp;
    }
    public void setMaVP(String mavp){
        this.mavp=mavp;
    }
    public String getMaSV(){
        return masv;
    }
    public void setMaSV(String masv){
        this.masv=masv;
    }
    public String getTenPhong(){
        return tenphong;
    }
    public void setTenPhong(String tenphong){
        this.tenphong=tenphong;
    }
    public LocalDate getNgayViPham(){
        return ngayvipham;
    }
    public void setNgayViPham(LocalDate ngayvipham){
        this.ngayvipham=ngayvipham;
    }
    public String getNoiDung(){
        return noidung;
    }
    public void setNoiDung(String noidung){
        this.noidung=noidung;
    }
    public String getHinhThuc(){
        return hinhthuc;
    }
    public void setHinhThuc(String hinhthuc){
        this.hinhthuc=hinhthuc;
    }
}
