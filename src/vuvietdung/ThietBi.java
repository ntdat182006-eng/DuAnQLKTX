/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vuvietdung;

/**
 *
 * @author Administrator
 */
public class ThietBi {
    String matb, tentb, maphong, tinhtrang;
    int soluong;
    public ThietBi(){
    }
    public ThietBi(String matb, String tentb, String maphong, int soluong, String tinhtrang){
        this.matb=matb;
        this.tentb=tentb;
        this.maphong=maphong;
        this.soluong=soluong;
        this.tinhtrang=tinhtrang;
    }
    public String getMaTB(){
        return matb;
    }
    public void setMaTB(String matb){
        this.matb=matb;
    }
    public String getTenTB(){
        return tentb;
    }
    public void setTenTB(String tentb){
        this.tentb=tentb;
    }
    public String getMaPhong(){
        return maphong;
    }
    public void setMaPhong(String maphong){
        this.maphong=maphong;
    }
    public int getSoLuong(){
        return soluong;
    }
    public void setSoLuong(int soluong){
        this.soluong=soluong;
    }
    public String getTinhTrang(){
        return tinhtrang;
    }
    public void setTinhTrang(String tinhtrang){
        this.tinhtrang=tinhtrang;
    }
}
