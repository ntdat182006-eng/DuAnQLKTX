/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nguyenthanhdat;

/**
 *
 * @author Administrator
 */
public class Phong {
    String maphong, matoa, trangthai;
    int tang, succhua;
    long giathang;
    public Phong(){
    }
    public Phong(String maphong, String matoa, int tang, int succhua, long giathang, String trangthai){
        this.maphong=maphong;
        this.matoa=matoa;
        this.tang=tang;
        this.succhua=succhua;
        this.giathang=giathang;
        this.trangthai=trangthai;
    }
    public String getMaPhong(){
        return maphong;
    }
    public void setMaPhong(String maphong){
        this.maphong=maphong;
    }
    public String getMaToa(){
        return matoa;
    }
    public void setMaToa(String matoa){
        this.matoa=matoa;
    }
    public int getTang(){
        return tang;
    }
    public void setTang(int tang){
        this.tang=tang;
    }
    public int getSucChua(){
        return succhua;
    }
    public void setSucChua(int succhua){
        this.succhua=succhua;
    }
    public long getGiaThang(){
        return giathang;
    }
    public void setGiaThang(long giathang){
        this.giathang=giathang;
    }
    public String getTrangThai(){
        return trangthai;
    }
    public void setTrangThai(String trangthai){
        this.trangthai=trangthai;
    }
}
