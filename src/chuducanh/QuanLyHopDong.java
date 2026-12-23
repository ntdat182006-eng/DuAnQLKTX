/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package chuducanh;

import nguyenthanhdat.SinhVien;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import btnhom.KetNoiCSDL;
import btnhom.TrangChu;
import java.sql.Date;
import btnhom.BoChonNgay;
import btnhom.GiaoDienChung;
import btnhom.XuatBaoCao;
import nguyenthanhdat.Phong;
import java.time.LocalDate;
import java.time.YearMonth;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import static btnhom.DuLieuKyTucXa.*;
import static btnhom.XuLyDuLieu.*;

/**
 *
 * @author Administrator
 */
public class QuanLyHopDong extends javax.swing.JPanel {
    public static void docDuLieu(Statement st) throws SQLException{
        try(ResultSet rs=st.executeQuery("SELECT * FROM HopDong ORDER BY MaHD")){
            dsHopDong.clear();
            while(rs.next()){
                HopDong x= new HopDong(rs.getString("MaHD"), rs.getString("MaSV"),
                        rs.getString("MaPhong"), rs.getDate("NgayBatDau").toLocalDate(),
                        rs.getDate("NgayKetThuc").toLocalDate(), rs.getString("TrangThai"));
                Date ngayNgung=rs.getDate("NgayNgung");
                if(ngayNgung!=null) x.setNgayNgung(ngayNgung.toLocalDate());
                x.setNgayLap(rs.getDate("NgayLap").toLocalDate());
                x.setDaiDien(rs.getString("DaiDien"));
                x.setTienCoc(rs.getLong("TienCoc"));
                dsHopDong.add(x);
                TrangChu.docMa("HD",x.getMaHD());
            }
        }
    }

    private void themCSDL(HopDong x){
        String sql="INSERT INTO HopDong (MaHD,MaSV,MaPhong,NgayBatDau,NgayKetThuc,TrangThai,NgayLap,DaiDien,TienCoc) VALUES (?,?,?,?,?,?,?,?,?)";
        try(Connection conn=KetNoiCSDL.ketNoi()){
            try{
                TrangChu.batDauGhi(conn);
                try(PreparedStatement prest=conn.prepareStatement(sql)){
                    prest.setString(1,x.getMaHD());
                    prest.setString(2,x.getMaSV());
                    prest.setString(3,x.getMaPhong());
                    prest.setDate(4,Date.valueOf(x.getNgayBatDau()));
                    prest.setDate(5,Date.valueOf(x.getNgayKetThuc()));
                    prest.setString(6,x.getTrangThai());
                    prest.setDate(7,Date.valueOf(x.getNgayLap()));
                    prest.setString(8,x.getDaiDien());
                    prest.setLong(9,x.getTienCoc());
                    if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                }
                nguyenducdat.QuanLyHoaDonVaThanhToan.dongBoHoaDon(conn);
                TrangChu.luuGiaoDich(conn,"HD");
            }catch(SQLException ex){
                conn.rollback();
                throw ex;
            }
        }catch(SQLException ex){
            TrangChu.loiGhi(ex);
        }
    }

    private void suaCSDL(HopDong x){
        String sql="UPDATE HopDong SET NgayBatDau=?,NgayKetThuc=?,TienCoc=?,TrangThai=?,NgayNgung=? WHERE MaHD=?";
        try(Connection conn=KetNoiCSDL.ketNoi()){
            try{
                TrangChu.batDauGhi(conn);
                try(PreparedStatement prest=conn.prepareStatement(sql)){
                    prest.setDate(1,Date.valueOf(x.getNgayBatDau()));
                    prest.setDate(2,Date.valueOf(x.getNgayKetThuc()));
                    prest.setLong(3,x.getTienCoc());
                    prest.setString(4,x.getTrangThai());
                    prest.setDate(5,x.getNgayNgung()==null ? null : Date.valueOf(x.getNgayNgung()));
                    prest.setString(6,x.getMaHD());
                    if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                }
                nguyenducdat.QuanLyHoaDonVaThanhToan.dongBoHoaDon(conn);
                TrangChu.luuGiaoDich(conn,null);
            }catch(SQLException ex){
                conn.rollback();
                throw ex;
            }
        }catch(SQLException ex){
            TrangChu.loiGhi(ex);
        }
    }

    private void xoaCSDL(HopDong x){
        String sql="DELETE FROM HopDong WHERE MaHD=?";
        try(Connection conn=KetNoiCSDL.ketNoi()){
            try{
                TrangChu.batDauGhi(conn);
                try(PreparedStatement prest=conn.prepareStatement(sql)){
                    prest.setString(1,x.getMaHD());
                    if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                }
                nguyenducdat.QuanLyHoaDonVaThanhToan.dongBoHoaDon(conn);
                TrangChu.luuGiaoDich(conn,null);
            }catch(SQLException ex){
                conn.rollback();
                throw ex;
            }
        }catch(SQLException ex){
            TrangChu.loiGhi(ex);
        }
    }


    private final BoChonNgay boNgayKetThuc, boNgayBatDau;

    private void lamMoi(){
        txtTim.setText("");
        chuanBiThem();
        hienThi();
    }

    private void chuanBiThem(){
        btnThem.setEnabled(true);
        btnSua.setEnabled(false);
        cboTrangThai.setSelectedIndex(0);
        cboTrangThai.setEnabled(false);
        cboMaSV.setEnabled(true);
        cboMaPhong.setEnabled(true);
        txtTienCoc.setText("0");
        txtMaHD.setText(TrangChu.maMoi("HD"));
        if(cboMaSV.getItemCount()>0){
            cboMaSV.setSelectedIndex(0);
        }
        if(cboMaPhong.getItemCount()>0){
            cboMaPhong.setSelectedIndex(0);
        }
        boNgayBatDau.setNgay(LocalDate.now());
        boNgayKetThuc.setNgay(LocalDate.now());
    }
    private void hienThi(){
        DefaultTableModel model= (DefaultTableModel) tblHopDong.getModel();
        model.setRowCount(0);
        String tuKhoa=txtTim.getText().trim().toLowerCase(java.util.Locale.ROOT);
        int cot=cboTieuChi.getSelectedIndex()-1;
        for(HopDong x:dsHopDong){
            Object[] dong= {
                x.getMaHD(), x.getMaSV(), x.getMaPhong(), x.getNgayBatDau(), x.getNgayKetThuc(),
                x.getTrangThai()
            };
            boolean trongThoiGian=false;
            if(cot<0 && tuKhoa.matches("[0-9]{4}-[0-9]{2}(-[0-9]{2})?")){
                try{
                    if(tuKhoa.length()==7){
                        trongThoiGian=coMat(x, thang(tuKhoa));
                    }
                    else{
                        trongThoiGian=oTai(x, ngay(tuKhoa));
                    }
                } catch (IllegalArgumentException ex){
                    // Vẫn tìm theo phần chữ của mã hợp đồng, mã phòng hoặc mã SV.
                }
            }
            if(trongThoiGian || khop(dong, cot, tuKhoa)){
                model.addRow(dong);
            }
        }
        lblSoDong.setText("Số dòng: "+model.getRowCount());
        GiaoDienChung.canCot(tblHopDong);
    }
    private HopDong daChon(){
        int dong=tblHopDong.getSelectedRow();
        kiemTra(dong>=0, "Hãy chọn một dòng trong bảng.");
        return timHopDong(tblHopDong.getValueAt(dong, 0).toString());
    }
    private void kiemTraXoa(HopDong x){
        kiemTra(!daTra(x.getMaSV(), YearMonth.from(x.getNgayBatDau()), YearMonth.from(x.getNgayKetThuc())), "Có hóa đơn đã trả.");
    }
    private void luu(HopDong x, HopDong cu){
        if(cu==null){
            kiemTra(timHopDong(x.getMaHD())==null, "Mã đã tồn tại.");
        } else{
            kiemTra(x.getMaHD().equals(cu.getMaHD()), "Không đổi mã đã chọn.");
        }
        kiemTra(!x.getNgayKetThuc().isBefore(x.getNgayBatDau()),"Ngày hết hạn phải từ ngày bắt đầu.");
        if(cu!=null && !HopDong.HIEU_LUC.equals(x.getTrangThai())){
            x.setNgayNgung(cu.getNgayNgung()==null ? LocalDate.now() : cu.getNgayNgung());
        }
        if(cu!=null){
            x.setNgayLap(cu.getNgayLap());
            x.setDaiDien(cu.getDaiDien());
        } else if(nguoiDungHienTai!=null){
            x.setDaiDien(nguoiDungHienTai.getHoTen());
        }
        int i=dsHopDong.indexOf(cu);
        if(cu==null){
            dsHopDong.add(x);
        }
        else{
            dsHopDong.set(i, x);
        }
        try{
            kiemTraHopDong(x);
            capNhatHoaDon();
        } catch (RuntimeException ex){
            if(cu==null){
                dsHopDong.remove(x);
            }
            else{
                dsHopDong.set(i, cu);
            }
            throw ex;
        }
        if(cu==null) themCSDL(x);
        else suaCSDL(x);
        lamMoi();
        lblSoDong.setText("Đã lưu "+x.getMaHD()+"   •   "+lblSoDong.getText());
    }

    /**
     * Creates new form QuanLyHopDong
     */
    public QuanLyHopDong(){
        initComponents();
        boNgayKetThuc= new BoChonNgay(cboNgayKetThuc, cboThangKetThuc, cboNamKetThuc);
        boNgayBatDau= new BoChonNgay(cboNgayBatDau, cboThangBatDau, cboNamBatDau);
        for(SinhVien item:dsSinhVien){
            cboMaSV.addItem(item.getMaSV());
        }
        for(Phong item:dsPhong){
            cboMaPhong.addItem(item.getMaPhong());
        }
        GiaoDienChung.bang(tblHopDong);
        lamMoi();
    }

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        try{
            String mahd=TrangChu.maMoi("HD"),
                   masv=maSinhVien(cboMaSV),
                   maphong=nhap((String) cboMaPhong.getSelectedItem(), "Tên phòng");
            LocalDate ngaybatdau=boNgayBatDau.getNgay(),
                      ngayketthuc=boNgayKetThuc.getNgay();
            kiemTra(!ngayketthuc.isBefore(LocalDate.now()),"Hợp đồng mới không được có ngày hết hạn trong quá khứ.");
            HopDong x= new HopDong(mahd, masv, maphong, ngaybatdau, ngayketthuc, HopDong.HIEU_LUC);
            x.setTienCoc(so(txtTienCoc.getText().trim(), "Tiền cọc"));
            luu(x, null);
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (ArithmeticException ex){
            JOptionPane.showMessageDialog(this, "Số tiền quá lớn.");
        }
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        try{
            HopDong cu=daChon();
            kiemTra(cu.getMaHD().equals(txtMaHD.getText()),"Hãy chọn lại hợp đồng cần sửa.");
            String trangthai=(String)cboTrangThai.getSelectedItem();
            LocalDate ngaybatdau=boNgayBatDau.getNgay(),
                      ngayketthuc=boNgayKetThuc.getNgay();
            HopDong x=new HopDong(cu.getMaHD(),cu.getMaSV(),cu.getMaPhong(),ngaybatdau,ngayketthuc,trangthai);
            x.setTienCoc(so(txtTienCoc.getText().trim(), "Tiền cọc"));
            luu(x, cu);
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (ArithmeticException ex){
            JOptionPane.showMessageDialog(this, "Số tiền quá lớn.");
        }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        try{
            HopDong x=daChon();
            kiemTraXoa(x);
            if(!xacNhan(this, "Xóa "+x.getMaHD()+"?")){
                return;
            }
            int i=dsHopDong.indexOf(x);
            dsHopDong.remove(i);
            try{
                capNhatHoaDon();
            } catch (RuntimeException ex){
                dsHopDong.add(i, x);
                throw ex;
            }
            xoaCSDL(x);
            lamMoi();
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (ArithmeticException ex){
            JOptionPane.showMessageDialog(this, "Số tiền quá lớn.");
        }
    }//GEN-LAST:event_btnXoaActionPerformed

    private void btnTimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimActionPerformed
        chuanBiThem();
        hienThi();
    }//GEN-LAST:event_btnTimActionPerformed

    private void btnMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMoiActionPerformed
        lamMoi();
    }//GEN-LAST:event_btnMoiActionPerformed

    private void btnXuatHopDongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXuatHopDongActionPerformed
        xuLyXuatHopDong();
    }//GEN-LAST:event_btnXuatHopDongActionPerformed

    private void xuLyXuatHopDong(){
        try{
            HopDong hd=daChon();
            XuatBaoCao.luu(this, "HopDong_"+hd.getMaHD(), ".txt", XuatBaoCao.hopDong(hd));
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void tblHopDongMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblHopDongMouseClicked
        int k=tblHopDong.getSelectedRow();
        if(k<0){
            return;
        }
        txtMaHD.setText(tblHopDong.getValueAt(k, 0)+"");
        btnThem.setEnabled(false);
        btnSua.setEnabled(true);
        cboTrangThai.setEnabled(true);
        cboTrangThai.setSelectedItem(daChon().getTrangThai());
        cboMaSV.setEnabled(false);
        cboMaPhong.setEnabled(false);
        cboMaSV.setSelectedItem(tblHopDong.getValueAt(k, 1));
        cboMaPhong.setSelectedItem(tblHopDong.getValueAt(k, 2));
        boNgayBatDau.setNgay((LocalDate) tblHopDong.getValueAt(k, 3));
        boNgayKetThuc.setNgay((LocalDate) tblHopDong.getValueAt(k, 4));
        txtTienCoc.setText(String.valueOf(daChon().getTienCoc()));
        txtMaHD.setEditable(false);
    }//GEN-LAST:event_tblHopDongMouseClicked

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlTrangThai = new javax.swing.JPanel();
        lblTrangThai = new javax.swing.JLabel();
        cboTrangThai = new javax.swing.JComboBox<String>();
        btnXuatHopDong = new javax.swing.JButton();
        pnlTienCoc = new javax.swing.JPanel();
        lblTienCoc = new javax.swing.JLabel();
        txtTienCoc = new javax.swing.JTextField();
        pnlDau = new javax.swing.JPanel();
        lblTieuDe = new javax.swing.JLabel();
        pnlNhapLieu = new javax.swing.JPanel();
        pnlMaHD = new javax.swing.JPanel();
        lblMaHD = new javax.swing.JLabel();
        txtMaHD = new javax.swing.JTextField();
        pnlMaSV = new javax.swing.JPanel();
        lblMaSV = new javax.swing.JLabel();
        cboMaSV = new javax.swing.JComboBox<String>();
        pnlMaPhong = new javax.swing.JPanel();
        lblMaPhong = new javax.swing.JLabel();
        cboMaPhong = new javax.swing.JComboBox<String>();
        pnlNgayBatDau = new javax.swing.JPanel();
        lblNgayBatDau = new javax.swing.JLabel();
        pnlChonNgayBatDau = new javax.swing.JPanel();
        cboNgayBatDau = new javax.swing.JComboBox<>();
        cboThangBatDau = new javax.swing.JComboBox<>();
        cboNamBatDau = new javax.swing.JComboBox<>();
        pnlNgayKetThuc = new javax.swing.JPanel();
        lblNgayKetThuc = new javax.swing.JLabel();
        pnlChonNgayKetThuc = new javax.swing.JPanel();
        cboNgayKetThuc = new javax.swing.JComboBox<>();
        cboThangKetThuc = new javax.swing.JComboBox<>();
        cboNamKetThuc = new javax.swing.JComboBox<>();
        pnlThaoTac = new javax.swing.JPanel();
        pnlNut = new javax.swing.JPanel();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnTim = new javax.swing.JButton();
        btnMoi = new javax.swing.JButton();
        pnlTim = new javax.swing.JPanel();
        lblTim = new javax.swing.JLabel();
        cboTieuChi = new javax.swing.JComboBox<String>();
        txtTim = new javax.swing.JTextField();
        scrHopDong = new javax.swing.JScrollPane();
        tblHopDong = new javax.swing.JTable();
        lblSoDong = new javax.swing.JLabel();

        setBackground(new java.awt.Color(0xF1F5F9));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 12, 18));
        setLayout(new java.awt.BorderLayout(10, 10));
        pnlDau.setBackground(new java.awt.Color(0xF1F5F9));
        pnlDau.setLayout(new java.awt.BorderLayout(8, 8));
        lblTieuDe.setText("Quản lý hợp đồng");
        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblTieuDe.setForeground(new java.awt.Color(0x0F172A));
        pnlDau.add(lblTieuDe, java.awt.BorderLayout.NORTH);
        pnlNhapLieu.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNhapLieu.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 8, 12));
        pnlNhapLieu.setLayout(new java.awt.GridLayout(0, 3, 10, 10));
        pnlMaHD.setBackground(new java.awt.Color(0xFFFFFF));
        pnlMaHD.setLayout(new java.awt.BorderLayout(3, 3));
        lblMaHD.setText("Mã hợp đồng");
        lblMaHD.setForeground(new java.awt.Color(0x475569));
        pnlMaHD.add(lblMaHD, java.awt.BorderLayout.NORTH);
        txtMaHD.setPreferredSize(new java.awt.Dimension(170, 35));
        txtMaHD.setEditable(false);
        pnlMaHD.add(txtMaHD, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlMaHD);
        pnlMaSV.setBackground(new java.awt.Color(0xFFFFFF));
        pnlMaSV.setLayout(new java.awt.BorderLayout(3, 3));
        lblMaSV.setText("Mã SV");
        lblMaSV.setForeground(new java.awt.Color(0x475569));
        pnlMaSV.add(lblMaSV, java.awt.BorderLayout.NORTH);
        cboMaSV.setPreferredSize(new java.awt.Dimension(170, 35));
        cboMaSV.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {  }));
        cboMaSV.setEditable(true);
        pnlMaSV.add(cboMaSV, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlMaSV);
        pnlMaPhong.setBackground(new java.awt.Color(0xFFFFFF));
        pnlMaPhong.setLayout(new java.awt.BorderLayout(3, 3));
        lblMaPhong.setText("Tên phòng");
        lblMaPhong.setForeground(new java.awt.Color(0x475569));
        pnlMaPhong.add(lblMaPhong, java.awt.BorderLayout.NORTH);
        cboMaPhong.setPreferredSize(new java.awt.Dimension(170, 35));
        cboMaPhong.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {  }));
        pnlMaPhong.add(cboMaPhong, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlMaPhong);
        pnlNgayBatDau.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNgayBatDau.setLayout(new java.awt.BorderLayout(3, 3));
        lblNgayBatDau.setText("Ngày bắt đầu (ngày / tháng / năm)");
        lblNgayBatDau.setForeground(new java.awt.Color(0x475569));
        pnlNgayBatDau.add(lblNgayBatDau, java.awt.BorderLayout.NORTH);
        pnlChonNgayBatDau.setBackground(java.awt.Color.WHITE);
        pnlChonNgayBatDau.setPreferredSize(new java.awt.Dimension(224, 35));
        pnlChonNgayBatDau.setLayout(new java.awt.GridLayout(1, 3, 4, 0));
        cboNgayBatDau.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Ngày"}));
        pnlChonNgayBatDau.add(cboNgayBatDau);
        cboThangBatDau.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Tháng"}));
        pnlChonNgayBatDau.add(cboThangBatDau);
        cboNamBatDau.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Năm"}));
        pnlChonNgayBatDau.add(cboNamBatDau);
        pnlNgayBatDau.add(pnlChonNgayBatDau, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlNgayBatDau);
        pnlNgayKetThuc.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNgayKetThuc.setLayout(new java.awt.BorderLayout(3, 3));
        lblNgayKetThuc.setText("Ngày hết hạn (ngày / tháng / năm)");
        lblNgayKetThuc.setForeground(new java.awt.Color(0x475569));
        pnlNgayKetThuc.add(lblNgayKetThuc, java.awt.BorderLayout.NORTH);
        pnlChonNgayKetThuc.setBackground(java.awt.Color.WHITE);
        pnlChonNgayKetThuc.setPreferredSize(new java.awt.Dimension(224, 35));
        pnlChonNgayKetThuc.setLayout(new java.awt.GridLayout(1, 3, 4, 0));
        cboNgayKetThuc.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Ngày"}));
        pnlChonNgayKetThuc.add(cboNgayKetThuc);
        cboThangKetThuc.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Tháng"}));
        pnlChonNgayKetThuc.add(cboThangKetThuc);
        cboNamKetThuc.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Năm"}));
        pnlChonNgayKetThuc.add(cboNamKetThuc);
        pnlNgayKetThuc.add(pnlChonNgayKetThuc, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlNgayKetThuc);
        pnlTienCoc.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTienCoc.setLayout(new java.awt.BorderLayout(3, 3));
        lblTienCoc.setText("Tiền cọc (VNĐ)");
        lblTienCoc.setForeground(new java.awt.Color(0x475569));
        pnlTienCoc.add(lblTienCoc, java.awt.BorderLayout.NORTH);
        txtTienCoc.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlTienCoc.add(txtTienCoc, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlTienCoc);
        pnlTrangThai.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTrangThai.setLayout(new java.awt.BorderLayout(3, 3));
        lblTrangThai.setText("Trạng thái");
        lblTrangThai.setForeground(new java.awt.Color(0x475569));
        pnlTrangThai.add(lblTrangThai, java.awt.BorderLayout.NORTH);
        cboTrangThai.setPreferredSize(new java.awt.Dimension(170, 35));
        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Đang hiệu lực", "Đã hết hạn", "Đã hủy" }));
        pnlTrangThai.add(cboTrangThai, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlTrangThai);
        pnlDau.add(pnlNhapLieu, java.awt.BorderLayout.CENTER);
        pnlThaoTac.setBackground(new java.awt.Color(0xFFFFFF));
        pnlThaoTac.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 6, 8, 6));
        pnlThaoTac.setLayout(new java.awt.GridLayout(0, 1, 3, 3));
        pnlNut.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNut.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 5));
        btnThem.setBackground(new java.awt.Color(0x047857));
        btnThem.setForeground(java.awt.Color.WHITE);
        btnThem.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnThem.setPreferredSize(new java.awt.Dimension(94, 36));
        btnThem.setText("Thêm");
        btnThem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemActionPerformed(evt);
            }
        });
        pnlNut.add(btnThem);
        btnSua.setBackground(new java.awt.Color(0x2563EB));
        btnSua.setForeground(java.awt.Color.WHITE);
        btnSua.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnSua.setPreferredSize(new java.awt.Dimension(94, 36));
        btnSua.setText("Sửa");
        btnSua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSuaActionPerformed(evt);
            }
        });
        pnlNut.add(btnSua);
        btnXoa.setBackground(new java.awt.Color(0xB91C1C));
        btnXoa.setForeground(java.awt.Color.WHITE);
        btnXoa.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnXoa.setPreferredSize(new java.awt.Dimension(94, 36));
        btnXoa.setText("Xóa");
        btnXoa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaActionPerformed(evt);
            }
        });
        pnlNut.add(btnXoa);
        btnTim.setBackground(new java.awt.Color(0x2563EB));
        btnTim.setForeground(java.awt.Color.WHITE);
        btnTim.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnTim.setPreferredSize(new java.awt.Dimension(104, 36));
        btnTim.setText("Tìm kiếm");
        btnTim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimActionPerformed(evt);
            }
        });
        pnlNut.add(btnTim);
        btnMoi.setBackground(new java.awt.Color(0x475569));
        btnMoi.setForeground(java.awt.Color.WHITE);
        btnMoi.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnMoi.setPreferredSize(new java.awt.Dimension(96, 36));
        btnMoi.setText("Làm mới");
        btnMoi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMoiActionPerformed(evt);
            }
        });
        pnlNut.add(btnMoi);
        pnlThaoTac.add(pnlNut);
        btnXuatHopDong.setBackground(new java.awt.Color(0x0F766E));
        btnXuatHopDong.setForeground(java.awt.Color.WHITE);
        btnXuatHopDong.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnXuatHopDong.setPreferredSize(new java.awt.Dimension(115, 36));
        btnXuatHopDong.setText("Xuất TXT");
        btnXuatHopDong.addActionListener(this::btnXuatHopDongActionPerformed);
        pnlNut.add(btnXuatHopDong);
        pnlTim.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTim.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 6, 0, 6));
        pnlTim.setLayout(new java.awt.BorderLayout(8, 8));
        lblTim.setText("Tìm theo");
        pnlTim.add(lblTim, java.awt.BorderLayout.WEST);
        cboTieuChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Mã hợp đồng", "Mã SV", "Tên phòng", "Ngày bắt đầu", "Ngày hết hạn", "Trạng thái" }));
        pnlTim.add(cboTieuChi, java.awt.BorderLayout.CENTER);
        txtTim.setPreferredSize(new java.awt.Dimension(290, 34));
        pnlTim.add(txtTim, java.awt.BorderLayout.EAST);
        pnlThaoTac.add(pnlTim);
        pnlDau.add(pnlThaoTac, java.awt.BorderLayout.SOUTH);
        add(pnlDau, java.awt.BorderLayout.NORTH);
        tblHopDong.setBackground(new java.awt.Color(0xFFFFFF));
        tblHopDong.setForeground(new java.awt.Color(0x1E293B));
        tblHopDong.setSelectionBackground(new java.awt.Color(0xDBEAFE));
        tblHopDong.setSelectionForeground(new java.awt.Color(0x1E3A8A));
        tblHopDong.setGridColor(new java.awt.Color(0xE2E8F0));
        tblHopDong.setRowHeight(30);
        tblHopDong.setModel(new javax.swing.table.DefaultTableModel(new Object[0][],
                new String[] { "Mã hợp đồng", "Mã SV", "Tên phòng", "Ngày bắt đầu", "Ngày hết hạn", "Trạng thái" }) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblHopDong.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblHopDongMouseClicked(evt);
            }
        });
        scrHopDong.setViewportView(tblHopDong);
        add(scrHopDong, java.awt.BorderLayout.CENTER);
        lblSoDong.setText("Danh sách");
        lblSoDong.setForeground(new java.awt.Color(0x475569));
        add(lblSoDong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlTrangThai;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JButton btnXuatHopDong;
    private javax.swing.JPanel pnlTienCoc;
    private javax.swing.JLabel lblTienCoc;
    private javax.swing.JTextField txtTienCoc;
    private javax.swing.JPanel pnlDau;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JPanel pnlNhapLieu;
    private javax.swing.JPanel pnlMaHD;
    private javax.swing.JLabel lblMaHD;
    private javax.swing.JTextField txtMaHD;
    private javax.swing.JPanel pnlMaSV;
    private javax.swing.JLabel lblMaSV;
    private javax.swing.JComboBox<String> cboMaSV;
    private javax.swing.JPanel pnlMaPhong;
    private javax.swing.JLabel lblMaPhong;
    private javax.swing.JComboBox<String> cboMaPhong;
    private javax.swing.JPanel pnlNgayBatDau;
    private javax.swing.JLabel lblNgayBatDau;
    private javax.swing.JPanel pnlChonNgayBatDau;
    private javax.swing.JComboBox<String> cboNgayBatDau;
    private javax.swing.JComboBox<String> cboThangBatDau;
    private javax.swing.JComboBox<String> cboNamBatDau;
    private javax.swing.JPanel pnlNgayKetThuc;
    private javax.swing.JLabel lblNgayKetThuc;
    private javax.swing.JPanel pnlChonNgayKetThuc;
    private javax.swing.JComboBox<String> cboNgayKetThuc;
    private javax.swing.JComboBox<String> cboThangKetThuc;
    private javax.swing.JComboBox<String> cboNamKetThuc;
    private javax.swing.JPanel pnlThaoTac;
    private javax.swing.JPanel pnlNut;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnXoa;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnMoi;
    private javax.swing.JPanel pnlTim;
    private javax.swing.JLabel lblTim;
    private javax.swing.JComboBox<String> cboTieuChi;
    private javax.swing.JTextField txtTim;
    private javax.swing.JScrollPane scrHopDong;
    private javax.swing.JTable tblHopDong;
    private javax.swing.JLabel lblSoDong;
    // End of variables declaration//GEN-END:variables
}
