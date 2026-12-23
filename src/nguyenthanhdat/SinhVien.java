/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nguyenthanhdat;

import btnhom.Nguoi;
import java.time.LocalDate;

/**
 *
 * @author Administrator
 */
public class SinhVien extends Nguoi{
    String masv, lop, dienthoai, cccd;
    public String getCCCD(){
        return cccd;
    }
    public void setCCCD(String cccd){
        this.cccd=cccd;
    }
    public SinhVien(){
    }
    public SinhVien(String hoten, LocalDate ngaysinh, String diachi, String gioitinh, String masv,
            String lop, String dienthoai, String cccd){
        super(hoten, ngaysinh, diachi, gioitinh);
        this.masv=masv;
        this.lop=lop;
        this.cccd=cccd;
        this.dienthoai=dienthoai;
    }
    public String getMaSV(){
        return masv;
    }
    public void setMaSV(String masv){
        this.masv=masv;
    }
    public String getLop(){
        return lop;
    }
    public void setLop(String lop){
        this.lop=lop;
    }
    public String getDienThoai(){
        return dienthoai;
    }
    public void setDienThoai(String dienthoai){
        this.dienthoai=dienthoai;
    }
    @Override
    public String hienThiThongTin(){
        return super.hienThiThongTin()+" - "+masv+" - "+lop;
    }
}
