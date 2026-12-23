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
public class HopDong {
    public static final String HIEU_LUC="Đang hiệu lực",
                               HET_HAN="Đã hết hạn",
                               DA_HUY="Đã hủy";
    public LocalDate getNgayNgung(){
        return ngayngung;
    }
    public void setNgayNgung(LocalDate ngay){
        ngayngung=ngay;
    }

    long tiencoc;
    public long getTienCoc(){
        return tiencoc;
    }
    public void setTienCoc(long tiencoc){
        this.tiencoc=tiencoc;
    }
    String mahd, masv, maphong, trangthai;
    // Ngày ngừng là ngày trả chỗ thực tế, có thể sớm hơn ngày kết thúc.
    LocalDate ngaybatdau, ngayketthuc, ngayngung, ngaylap=LocalDate.now();
    String daidien="Ban quản lý ký túc xá";
    public LocalDate getNgayLap(){
        return ngaylap;
    }
    public void setNgayLap(LocalDate ngaylap){
        this.ngaylap=ngaylap;
    }
    public String getDaiDien(){
        return daidien;
    }
    public void setDaiDien(String daidien){
        this.daidien=daidien;
    }
    public HopDong(){
    }
    public HopDong(String mahd, String masv, String maphong, LocalDate ngaybatdau,
            LocalDate ngayketthuc, String trangthai){
        this.mahd=mahd;
        this.masv=masv;
        this.maphong=maphong;
        this.ngaybatdau=ngaybatdau;
        this.ngayketthuc=ngayketthuc;
        this.trangthai=trangthai;
    }
    public String getMaHD(){
        return mahd;
    }
    public void setMaHD(String mahd){
        this.mahd=mahd;
    }
    public String getMaSV(){
        return masv;
    }
    public void setMaSV(String masv){
        this.masv=masv;
    }
    public String getMaPhong(){
        return maphong;
    }
    public void setMaPhong(String maphong){
        this.maphong=maphong;
    }
    public LocalDate getNgayBatDau(){
        return ngaybatdau;
    }
    public void setNgayBatDau(LocalDate ngaybatdau){
        this.ngaybatdau=ngaybatdau;
    }
    public LocalDate getNgayKetThuc(){
        return ngayketthuc;
    }
    public void setNgayKetThuc(LocalDate ngayketthuc){
        this.ngayketthuc=ngayketthuc;
    }
    public String getTrangThai(){
        if(HIEU_LUC.equals(trangthai) && ngayketthuc!=null && ngayketthuc.isBefore(LocalDate.now())){
            return HET_HAN;
        }
        return trangthai;
    }
    public void setTrangThai(String trangthai){
        this.trangthai=trangthai;
    }
}
