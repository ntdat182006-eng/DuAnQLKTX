/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nguyenvandong;

/**
 *
 * @author Administrator
 */
public class TaiKhoan {
    String tendangnhap, hoten, matkhau, trangthai;
    public TaiKhoan(){
    }
    public TaiKhoan(String tendangnhap, String hoten, String matkhau, String trangthai){
        this.tendangnhap=tendangnhap;
        this.hoten=hoten;
        this.matkhau=matkhau;
        this.trangthai=trangthai;
    }
    public String getTenDangNhap(){
        return tendangnhap;
    }
    public void setTenDangNhap(String tendangnhap){
        this.tendangnhap=tendangnhap;
    }
    public String getHoTen(){
        return hoten;
    }
    public void setHoTen(String hoten){
        this.hoten=hoten;
    }
    public String getMatKhau(){
        return matkhau;
    }
    public void setMatKhau(String matkhau){
        this.matkhau=matkhau;
    }
    public String getTrangThai(){
        return trangthai;
    }
    public void setTrangThai(String trangthai){
        this.trangthai=trangthai;
    }
}
