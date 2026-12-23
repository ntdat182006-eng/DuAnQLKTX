/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nguyenthanhdat;

/**
 *
 * @author Administrator
 */
public class ToaNha {
    String matoa, tentoa, ghichu;
    int sotang;
    public ToaNha(){
    }
    public ToaNha(String matoa, String tentoa, int sotang, String ghichu){
        this.matoa=matoa;
        this.tentoa=tentoa;
        this.sotang=sotang;
        this.ghichu=ghichu;
    }
    public String getMaToa(){
        return matoa;
    }
    public void setMaToa(String matoa){
        this.matoa=matoa;
    }
    public String getTenToa(){
        return tentoa;
    }
    public void setTenToa(String tentoa){
        this.tentoa=tentoa;
    }
    public int getSoTang(){
        return sotang;
    }
    public void setSoTang(int sotang){
        this.sotang=sotang;
    }
    public String getGhiChu(){
        return ghichu;
    }
    public void setGhiChu(String ghichu){
        this.ghichu=ghichu;
    }
}
