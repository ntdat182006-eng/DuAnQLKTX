/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nguyenvandong;

import nguyenthanhdat.Nguoi;
import java.time.LocalDate;

/**
 *
 * @author Administrator
 */
public class NhanVien extends Nguoi{
    String manv, chucvu, dienthoai, trangthai;
    public NhanVien(){
    }
    public NhanVien(String hoten, LocalDate ngaysinh, String diachi, String gioitinh, String manv,
            String chucvu, String dienthoai, String trangthai){
        super(hoten, ngaysinh, diachi, gioitinh);
        this.manv=manv;
        this.chucvu=chucvu;
        this.dienthoai=dienthoai;
        this.trangthai=trangthai;
    }
    public String getMaNV(){
        return manv;
    }
    public void setMaNV(String manv){
        this.manv=manv;
    }
    public String getChucVu(){
        return chucvu;
    }
    public void setChucVu(String chucvu){
        this.chucvu=chucvu;
    }
    public String getDienThoai(){
        return dienthoai;
    }
    public void setDienThoai(String dienthoai){
        this.dienthoai=dienthoai;
    }
    public String getTrangThai(){
        return trangthai;
    }
    public void setTrangThai(String trangthai){
        this.trangthai=trangthai;
    }
    @Override
    public String hienThiThongTin(){
        return super.hienThiThongTin()+" - "+manv+" - "+chucvu;
    }
}
