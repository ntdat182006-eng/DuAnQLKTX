/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package chuducanh;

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
import nguyenthanhdat.SinhVien;
import java.time.YearMonth;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import static btnhom.DuLieuKyTucXa.*;
import static btnhom.XuLyDuLieu.*;

/**
 *
 * @author Administrator
 */
public class QuanLyPhuongTien extends javax.swing.JPanel {
    public static void docDuLieu(Statement st) throws SQLException{
        try(ResultSet rs=st.executeQuery("SELECT * FROM PhuongTien ORDER BY MaPT")){
            dsPhuongTien.clear();
            while(rs.next()){
                PhuongTien x= new PhuongTien(rs.getString("MaPT"), rs.getString("BienSo"),
                        rs.getString("MaSV"), rs.getString("LoaiXe"),
                        YearMonth.from(rs.getDate("TuThang").toLocalDate()), YearMonth.from(rs.getDate("DenThang").toLocalDate()),
                        rs.getLong("DonGia"));
                dsPhuongTien.add(x);
                TrangChu.docMa("PT",x.getMaPT());
            }
        }
    }

    private void themCSDL(PhuongTien x){
        String sql="INSERT INTO PhuongTien (MaPT,BienSo,MaSV,LoaiXe,TuThang,DenThang,DonGia) VALUES (?,?,?,?,?,?,?)";
        try(Connection conn=KetNoiCSDL.ketNoi()){
            try{
                TrangChu.batDauGhi(conn);
                try(PreparedStatement prest=conn.prepareStatement(sql)){
                    prest.setString(1,x.getMaPT());
                    prest.setString(2,x.getBienSo());
                    prest.setString(3,x.getMaSV());
                    prest.setString(4,x.getLoaiXe());
                    prest.setDate(5,Date.valueOf(x.getTuThang().atDay(1)));
                    prest.setDate(6,Date.valueOf(x.getDenThang().atDay(1)));
                    prest.setLong(7,x.getDonGia());
                    if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                }
                nguyenducdat.QuanLyHoaDonVaThanhToan.dongBoHoaDon(conn);
                TrangChu.luuGiaoDich(conn,"PT");
            }catch(SQLException ex){
                conn.rollback();
                throw ex;
            }
        }catch(SQLException ex){
            TrangChu.loiGhi(ex);
        }
    }

    private void suaCSDL(PhuongTien x){
        String sql="UPDATE PhuongTien SET BienSo=?,MaSV=?,LoaiXe=?,TuThang=?,DenThang=?,DonGia=? WHERE MaPT=?";
        try(Connection conn=KetNoiCSDL.ketNoi()){
            try{
                TrangChu.batDauGhi(conn);
                try(PreparedStatement prest=conn.prepareStatement(sql)){
                    prest.setString(1,x.getBienSo());
                    prest.setString(2,x.getMaSV());
                    prest.setString(3,x.getLoaiXe());
                    prest.setDate(4,Date.valueOf(x.getTuThang().atDay(1)));
                    prest.setDate(5,Date.valueOf(x.getDenThang().atDay(1)));
                    prest.setLong(6,x.getDonGia());
                    prest.setString(7,x.getMaPT());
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

    private void xoaCSDL(PhuongTien x){
        String sql="DELETE FROM PhuongTien WHERE MaPT=?";
        try(Connection conn=KetNoiCSDL.ketNoi()){
            try{
                TrangChu.batDauGhi(conn);
                try(PreparedStatement prest=conn.prepareStatement(sql)){
                    prest.setString(1,x.getMaPT());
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


    private final BoChonNgay boDenThang, boTuThang;

    private void lamMoi(){
        txtMaPT.setText(TrangChu.maMoi("PT"));
        txtBienSo.setText("");
        if(cboMaSV.getItemCount()>0){
            cboMaSV.setSelectedIndex(0);
        }
        if(cboLoaiXe.getItemCount()>0){
            cboLoaiXe.setSelectedIndex(0);
        }
        txtDonGia.setText("");
        boTuThang.setThang(YearMonth.now());
        boDenThang.setThang(YearMonth.now());
        txtTim.setText("");
        hienThi();
    }
    private void hienThi(){
        DefaultTableModel model= (DefaultTableModel) tblPhuongTien.getModel();
        model.setRowCount(0);
        String tuKhoa=txtTim.getText().trim().toLowerCase(java.util.Locale.ROOT);
        int cot=cboTieuChi.getSelectedIndex()-1;
        for(PhuongTien x:dsPhuongTien){
            Object[] dong= {
                x.getMaPT(), x.getBienSo(), x.getMaSV(), x.getLoaiXe(), x.getTuThang(),
                x.getDenThang(), tien(x.getDonGia()), trangThaiKy(x.getTuThang(), x.getDenThang())
            };
            if(khop(dong, cot, tuKhoa)){
                model.addRow(dong);
            }
        }
        lblSoDong.setText("Số dòng: "+model.getRowCount());
        GiaoDienChung.canCot(tblPhuongTien);
    }
    private PhuongTien daChon(){
        int dong=tblPhuongTien.getSelectedRow();
        kiemTra(dong>=0, "Hãy chọn một dòng trong bảng.");
        return timPhuongTien(tblPhuongTien.getValueAt(dong, 0).toString());
    }
    private void kiemTraXoa(PhuongTien x){
        kiemTra(!daTra(x.getMaSV(), x.getTuThang(), x.getDenThang()), "Có hóa đơn đã trả.");
    }
    private void luu(PhuongTien x, PhuongTien cu){
        if(cu==null){
            kiemTra(timPhuongTien(x.getMaPT())==null, "Mã đã tồn tại.");
        } else{
            kiemTra(x.getMaPT().equals(cu.getMaPT()), "Không đổi mã đã chọn.");
        }
        int i=dsPhuongTien.indexOf(cu);
        if(cu==null){
            dsPhuongTien.add(x);
        }
        else{
            dsPhuongTien.set(i, x);
        }
        try{
            kiemTra(!x.getDenThang().isBefore(x.getTuThang()), "Kỳ kết thúc phải từ kỳ bắt đầu.");
            if(cu!=null){
                kiemTra(cu.getMaSV().equals(x.getMaSV()), "Giữ nguyên sinh viên.");
                if(cu.getDonGia()!=x.getDonGia()) kiemTraXoa(cu);
                if(!x.getTuThang().equals(cu.getTuThang())){
                    kiemTra(!daTra(cu.getMaSV(), cu.getTuThang(), cu.getDenThang()), "Đã có kỳ thanh toán.");
                }
            }
            kiemTra(x.getBienSo().length()<=50 && x.getBienSo().matches("[A-Za-z0-9 .-]+")
                    && x.getBienSo().matches(".*[0-9].*"), "Biển số phải có chữ số, chỉ dùng chữ, số, dấu cách, chấm và gạch ngang.");
            for(PhuongTien d:dsPhuongTien){
                if(d!=x && d.getBienSo().replaceAll("[ .-]", "").equalsIgnoreCase(x.getBienSo().replaceAll("[ .-]", ""))){
                    kiemTra(d.getDenThang().isBefore(x.getTuThang()) || d.getTuThang().isAfter(x.getDenThang()), "Trùng kỳ đăng ký.");
                }
            }
            if(cu==null || !cu.getTuThang().equals(x.getTuThang())){
                kiemTra(!daTra(x.getMaSV(), x.getTuThang(), x.getDenThang()), "Kỳ đã thanh toán.");
            } else if(!cu.getDenThang().equals(x.getDenThang())){
                YearMonth dau=cu.getDenThang().isBefore(x.getDenThang()) ? cu.getDenThang() : x.getDenThang(),
                          cuoi=dau.equals(cu.getDenThang()) ? x.getDenThang() : cu.getDenThang();
                kiemTra(!daTra(x.getMaSV(), dau.plusMonths(1), cuoi), "Kỳ đã thanh toán.");
            }
            kiemTra(cu==null || cu.getTuThang().equals(x.getTuThang()), "Giữ nguyên tháng bắt đầu gửi xe.");
            capNhatHoaDon();
        } catch (RuntimeException ex){
            if(cu==null){
                dsPhuongTien.remove(x);
            }
            else{
                dsPhuongTien.set(i, cu);
            }
            throw ex;
        }
        if(cu==null) themCSDL(x);
        else suaCSDL(x);
        lamMoi();
        lblSoDong.setText("Đã lưu "+x.getMaPT()+"   •   "+lblSoDong.getText());
    }

    /**
     * Creates new form QuanLyPhuongTien
     */
    public QuanLyPhuongTien(){
        initComponents();
        boDenThang= new BoChonNgay(null, cboDenThang, cboDenNam);
        boTuThang= new BoChonNgay(null, cboTuThang, cboTuNam);
        for(SinhVien item:dsSinhVien){
            cboMaSV.addItem(item.getMaSV());
        }
        GiaoDienChung.bang(tblPhuongTien, 6);
        lamMoi();
    }

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        try{
            String mapt=TrangChu.maMoi("PT"),
                   bienso=nhap(txtBienSo.getText().trim(), "Biển số"),
                   masv=maSinhVien(cboMaSV),
                   loaixe=nhap((String) cboLoaiXe.getSelectedItem(), "Loại xe");
            YearMonth tuthang=boTuThang.getThang(),
                      denthang=boDenThang.getThang();
            long dongia=so(txtDonGia.getText().trim(), "Phí gửi mỗi tháng");
            PhuongTien x= new PhuongTien(mapt, bienso, masv, loaixe, tuthang, denthang, dongia);
            luu(x, null);
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (ArithmeticException ex){
            JOptionPane.showMessageDialog(this, "Số tiền quá lớn.");
        }
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        try{
            PhuongTien cu=daChon();
            String mapt=cu.getMaPT(),
                   bienso=nhap(txtBienSo.getText().trim(), "Biển số"),
                   masv=maSinhVien(cboMaSV),
                   loaixe=nhap((String) cboLoaiXe.getSelectedItem(), "Loại xe");
            YearMonth tuthang=boTuThang.getThang(),
                      denthang=boDenThang.getThang();
            long dongia=so(txtDonGia.getText().trim(), "Phí gửi mỗi tháng");
            PhuongTien x= new PhuongTien(mapt, bienso, masv, loaixe, tuthang, denthang, dongia);
            luu(x, cu);
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (ArithmeticException ex){
            JOptionPane.showMessageDialog(this, "Số tiền quá lớn.");
        }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        try{
            PhuongTien x=daChon();
            kiemTraXoa(x);
            if(!xacNhan(this, "Xóa "+x.getMaPT()+"?")){
                return;
            }
            int i=dsPhuongTien.indexOf(x);
            dsPhuongTien.remove(i);
            try{
                capNhatHoaDon();
            } catch (RuntimeException ex){
                dsPhuongTien.add(i, x);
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
        hienThi();
    }//GEN-LAST:event_btnTimActionPerformed

    private void btnMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMoiActionPerformed
        lamMoi();
    }//GEN-LAST:event_btnMoiActionPerformed


    private void tblPhuongTienMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblPhuongTienMouseClicked
        int k=tblPhuongTien.getSelectedRow();
        if(k<0){
            return;
        }
        txtMaPT.setText(tblPhuongTien.getValueAt(k, 0)+"");
        txtBienSo.setText(tblPhuongTien.getValueAt(k, 1)+"");
        cboMaSV.setSelectedItem(tblPhuongTien.getValueAt(k, 2));
        cboLoaiXe.setSelectedItem(tblPhuongTien.getValueAt(k, 3));
        txtDonGia.setText(tblPhuongTien.getValueAt(k, 6).toString().replace(".", "").replace(" VNĐ", ""));
        boTuThang.setThang((YearMonth) tblPhuongTien.getValueAt(k, 4));
        boDenThang.setThang((YearMonth) tblPhuongTien.getValueAt(k, 5));
    }//GEN-LAST:event_tblPhuongTienMouseClicked

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlDonGia = new javax.swing.JPanel();
        lblDonGia = new javax.swing.JLabel();
        txtDonGia = new javax.swing.JTextField();
        pnlDau = new javax.swing.JPanel();
        lblTieuDe = new javax.swing.JLabel();
        pnlNhapLieu = new javax.swing.JPanel();
        pnlMaPT = new javax.swing.JPanel();
        lblMaPT = new javax.swing.JLabel();
        txtMaPT = new javax.swing.JTextField();
        pnlBienSo = new javax.swing.JPanel();
        lblBienSo = new javax.swing.JLabel();
        txtBienSo = new javax.swing.JTextField();
        pnlMaSV = new javax.swing.JPanel();
        lblMaSV = new javax.swing.JLabel();
        cboMaSV = new javax.swing.JComboBox<String>();
        pnlLoaiXe = new javax.swing.JPanel();
        lblLoaiXe = new javax.swing.JLabel();
        cboLoaiXe = new javax.swing.JComboBox<String>();
        pnlTuThang = new javax.swing.JPanel();
        lblTuThang = new javax.swing.JLabel();
        pnlChonTuThang = new javax.swing.JPanel();
        cboTuThang = new javax.swing.JComboBox<>();
        cboTuNam = new javax.swing.JComboBox<>();
        pnlDenThang = new javax.swing.JPanel();
        lblDenThang = new javax.swing.JLabel();
        pnlChonDenThang = new javax.swing.JPanel();
        cboDenThang = new javax.swing.JComboBox<>();
        cboDenNam = new javax.swing.JComboBox<>();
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
        scrPhuongTien = new javax.swing.JScrollPane();
        tblPhuongTien = new javax.swing.JTable();
        lblSoDong = new javax.swing.JLabel();

        setBackground(new java.awt.Color(0xF1F5F9));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 12, 18));
        setLayout(new java.awt.BorderLayout(10, 10));
        pnlDau.setBackground(new java.awt.Color(0xF1F5F9));
        pnlDau.setLayout(new java.awt.BorderLayout(8, 8));
        lblTieuDe.setText("Quản lý phương tiện");
        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblTieuDe.setForeground(new java.awt.Color(0x0F172A));
        pnlDau.add(lblTieuDe, java.awt.BorderLayout.NORTH);
        pnlNhapLieu.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNhapLieu.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 8, 12));
        pnlNhapLieu.setLayout(new java.awt.GridLayout(0, 3, 10, 10));
        pnlMaPT.setBackground(new java.awt.Color(0xFFFFFF));
        pnlMaPT.setLayout(new java.awt.BorderLayout(3, 3));
        lblMaPT.setText("Mã phương tiện");
        lblMaPT.setForeground(new java.awt.Color(0x475569));
        pnlMaPT.add(lblMaPT, java.awt.BorderLayout.NORTH);
        txtMaPT.setEditable(false);
        txtMaPT.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlMaPT.add(txtMaPT, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlMaPT);
        pnlBienSo.setBackground(new java.awt.Color(0xFFFFFF));
        pnlBienSo.setLayout(new java.awt.BorderLayout(3, 3));
        lblBienSo.setText("Biển số");
        lblBienSo.setForeground(new java.awt.Color(0x475569));
        pnlBienSo.add(lblBienSo, java.awt.BorderLayout.NORTH);
        txtBienSo.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlBienSo.add(txtBienSo, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlBienSo);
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
        pnlLoaiXe.setBackground(new java.awt.Color(0xFFFFFF));
        pnlLoaiXe.setLayout(new java.awt.BorderLayout(3, 3));
        lblLoaiXe.setText("Loại xe");
        lblLoaiXe.setForeground(new java.awt.Color(0x475569));
        pnlLoaiXe.add(lblLoaiXe, java.awt.BorderLayout.NORTH);
        cboLoaiXe.setPreferredSize(new java.awt.Dimension(170, 35));
        cboLoaiXe.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Xe máy", "Xe đạp", "Xe điện", "Ô tô", "Khác" }));
        pnlLoaiXe.add(cboLoaiXe, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlLoaiXe);
        pnlTuThang.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTuThang.setLayout(new java.awt.BorderLayout(3, 3));
        lblTuThang.setText("Từ tháng (tháng / năm)");
        lblTuThang.setForeground(new java.awt.Color(0x475569));
        pnlTuThang.add(lblTuThang, java.awt.BorderLayout.NORTH);
        pnlChonTuThang.setBackground(java.awt.Color.WHITE);
        pnlChonTuThang.setPreferredSize(new java.awt.Dimension(176, 35));
        pnlChonTuThang.setLayout(new java.awt.GridLayout(1, 2, 4, 0));
        cboTuThang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Tháng"}));
        pnlChonTuThang.add(cboTuThang);
        cboTuNam.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Năm"}));
        pnlChonTuThang.add(cboTuNam);
        pnlTuThang.add(pnlChonTuThang, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlTuThang);
        pnlDenThang.setBackground(new java.awt.Color(0xFFFFFF));
        pnlDenThang.setLayout(new java.awt.BorderLayout(3, 3));
        lblDenThang.setText("Đến tháng (tháng / năm)");
        lblDenThang.setForeground(new java.awt.Color(0x475569));
        pnlDenThang.add(lblDenThang, java.awt.BorderLayout.NORTH);
        pnlChonDenThang.setBackground(java.awt.Color.WHITE);
        pnlChonDenThang.setPreferredSize(new java.awt.Dimension(176, 35));
        pnlChonDenThang.setLayout(new java.awt.GridLayout(1, 2, 4, 0));
        cboDenThang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Tháng"}));
        pnlChonDenThang.add(cboDenThang);
        cboDenNam.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Năm"}));
        pnlChonDenThang.add(cboDenNam);
        pnlDenThang.add(pnlChonDenThang, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlDenThang);
        pnlDonGia.setBackground(new java.awt.Color(0xFFFFFF));
        pnlDonGia.setLayout(new java.awt.BorderLayout(3, 3));
        lblDonGia.setText("Phí gửi mỗi tháng (VNĐ)");
        lblDonGia.setForeground(new java.awt.Color(0x475569));
        pnlDonGia.add(lblDonGia, java.awt.BorderLayout.NORTH);
        txtDonGia.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlDonGia.add(txtDonGia, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlDonGia);
        pnlDau.add(pnlNhapLieu, java.awt.BorderLayout.CENTER);
        pnlThaoTac.setBackground(new java.awt.Color(0xFFFFFF));
        pnlThaoTac.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 6, 8, 6));
        pnlThaoTac.setLayout(new java.awt.GridLayout(0, 1, 3, 3));
        pnlNut.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNut.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 5));
        btnThem.setBackground(new java.awt.Color(0x047857));
        btnThem.setForeground(java.awt.Color.WHITE);
        btnThem.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnThem.setPreferredSize(new java.awt.Dimension(120, 36));
        btnThem.setText("Đăng ký xe");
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
        pnlTim.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTim.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 6, 0, 6));
        pnlTim.setLayout(new java.awt.BorderLayout(8, 8));
        lblTim.setText("Tìm theo");
        pnlTim.add(lblTim, java.awt.BorderLayout.WEST);
        cboTieuChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Mã phương tiện", "Biển số", "Mã SV", "Loại xe", "Từ tháng", "Đến tháng", "Phí gửi/tháng", "Trạng thái" }));
        pnlTim.add(cboTieuChi, java.awt.BorderLayout.CENTER);
        txtTim.setPreferredSize(new java.awt.Dimension(290, 34));
        pnlTim.add(txtTim, java.awt.BorderLayout.EAST);
        pnlThaoTac.add(pnlTim);
        pnlDau.add(pnlThaoTac, java.awt.BorderLayout.SOUTH);
        add(pnlDau, java.awt.BorderLayout.NORTH);
        tblPhuongTien.setBackground(new java.awt.Color(0xFFFFFF));
        tblPhuongTien.setForeground(new java.awt.Color(0x1E293B));
        tblPhuongTien.setSelectionBackground(new java.awt.Color(0xDBEAFE));
        tblPhuongTien.setSelectionForeground(new java.awt.Color(0x1E3A8A));
        tblPhuongTien.setGridColor(new java.awt.Color(0xE2E8F0));
        tblPhuongTien.setRowHeight(30);
        tblPhuongTien.setModel(new javax.swing.table.DefaultTableModel(new Object[0][],
                new String[] { "Mã phương tiện", "Biển số", "Mã SV", "Loại xe", "Từ tháng", "Đến tháng", "Phí gửi/tháng", "Trạng thái" }) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblPhuongTien.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPhuongTienMouseClicked(evt);
            }
        });
        scrPhuongTien.setViewportView(tblPhuongTien);
        add(scrPhuongTien, java.awt.BorderLayout.CENTER);
        lblSoDong.setText("Danh sách");
        lblSoDong.setForeground(new java.awt.Color(0x475569));
        add(lblSoDong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlDonGia;
    private javax.swing.JLabel lblDonGia;
    private javax.swing.JTextField txtDonGia;
    private javax.swing.JPanel pnlDau;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JPanel pnlNhapLieu;
    private javax.swing.JPanel pnlMaPT;
    private javax.swing.JLabel lblMaPT;
    private javax.swing.JTextField txtMaPT;
    private javax.swing.JPanel pnlBienSo;
    private javax.swing.JLabel lblBienSo;
    private javax.swing.JTextField txtBienSo;
    private javax.swing.JPanel pnlMaSV;
    private javax.swing.JLabel lblMaSV;
    private javax.swing.JComboBox<String> cboMaSV;
    private javax.swing.JPanel pnlLoaiXe;
    private javax.swing.JLabel lblLoaiXe;
    private javax.swing.JComboBox<String> cboLoaiXe;
    private javax.swing.JPanel pnlTuThang;
    private javax.swing.JLabel lblTuThang;
    private javax.swing.JPanel pnlChonTuThang;
    private javax.swing.JComboBox<String> cboTuThang;
    private javax.swing.JComboBox<String> cboTuNam;
    private javax.swing.JPanel pnlDenThang;
    private javax.swing.JLabel lblDenThang;
    private javax.swing.JPanel pnlChonDenThang;
    private javax.swing.JComboBox<String> cboDenThang;
    private javax.swing.JComboBox<String> cboDenNam;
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
    private javax.swing.JScrollPane scrPhuongTien;
    private javax.swing.JTable tblPhuongTien;
    private javax.swing.JLabel lblSoDong;
    // End of variables declaration//GEN-END:variables
}
