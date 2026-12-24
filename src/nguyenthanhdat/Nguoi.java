/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nguyenthanhdat;

import java.time.LocalDate;

/**
 *
 * @author Administrator
 */
public class Nguoi {
    String hoten, diachi, gioitinh;
    LocalDate ngaysinh;
    public Nguoi(){
    }
    public Nguoi(String hoten, LocalDate ngaysinh, String diachi, String gioitinh){
        this.hoten=hoten;
        this.ngaysinh=ngaysinh;
        this.diachi=diachi;
        this.gioitinh=gioitinh;
    }
    public String getHoTen(){
        return hoten;
    }
    public void setHoTen(String hoten){
        this.hoten=hoten;
    }
    public LocalDate getNgaySinh(){
        return ngaysinh;
    }
    public void setNgaySinh(LocalDate ngaysinh){
        this.ngaysinh=ngaysinh;
    }
    public String getDiaChi(){
        return diachi;
    }
    public void setDiaChi(String diachi){
        this.diachi=diachi;
    }
    public String getGioiTinh(){
        return gioitinh;
    }
    public void setGioiTinh(String gioitinh){
        this.gioitinh=gioitinh;
    }
    public String hienThiThongTin(){
        return hoten+" - "+ngaysinh+" - "+diachi+" - "+gioitinh;
    }
}
