/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package nguyenthanhdat;

import chuducanh.HopDong;
import chuducanh.ViPham;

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
import vuvietdung.DangKyDichVu;
import chuducanh.PhuongTien;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import static btnhom.DuLieuKyTucXa.*;
import static btnhom.XuLyDuLieu.*;

/**
 *
 * @author Administrator
 */
public class QuanLySinhVien extends javax.swing.JPanel {
    public static void docDuLieu(Statement st) throws SQLException{
        try(ResultSet rs=st.executeQuery("SELECT * FROM SinhVien ORDER BY MaSV")){
            dsSinhVien.clear();
            while(rs.next()){
                SinhVien x= new SinhVien(rs.getString("HoTen"), rs.getDate("NgaySinh").toLocalDate(),
                        rs.getString("DiaChi"), rs.getString("GioiTinh"),
                        rs.getString("MaSV"), rs.getString("Lop"),
                        rs.getString("DienThoai"), rs.getString("CCCD"));
                dsSinhVien.add(x);
            }
        }
    }

    private void themCSDL(SinhVien x){
        String sql="INSERT INTO SinhVien (MaSV,HoTen,NgaySinh,DiaChi,GioiTinh,Lop,DienThoai,CCCD) VALUES (?,?,?,?,?,?,?,?)";
        try(Connection conn=KetNoiCSDL.ketNoi()){
            try{
                TrangChu.batDauGhi(conn);
                try(PreparedStatement prest=conn.prepareStatement(sql)){
                    prest.setString(1,x.getMaSV());
                    prest.setString(2,x.getHoTen());
                    prest.setDate(3,Date.valueOf(x.getNgaySinh()));
                    prest.setString(4,x.getDiaChi());
                    prest.setString(5,x.getGioiTinh());
                    prest.setString(6,x.getLop());
                    prest.setString(7,x.getDienThoai());
                    prest.setString(8,x.getCCCD());
                    if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                }
                TrangChu.luuGiaoDich(conn,null);
            }catch(SQLException ex){
                conn.rollback();
                throw ex;
            }
        }catch(SQLException ex){
            TrangChu.loiGhi(ex);
        }
    }

    private void suaCSDL(SinhVien x){
        String sql="UPDATE SinhVien SET HoTen=?,NgaySinh=?,DiaChi=?,GioiTinh=?,Lop=?,DienThoai=?,CCCD=? WHERE MaSV=?";
        try(Connection conn=KetNoiCSDL.ketNoi()){
            try{
                TrangChu.batDauGhi(conn);
                try(PreparedStatement prest=conn.prepareStatement(sql)){
                    prest.setString(1,x.getHoTen());
                    prest.setDate(2,Date.valueOf(x.getNgaySinh()));
                    prest.setString(3,x.getDiaChi());
                    prest.setString(4,x.getGioiTinh());
                    prest.setString(5,x.getLop());
                    prest.setString(6,x.getDienThoai());
                    prest.setString(7,x.getCCCD());
                    prest.setString(8,x.getMaSV());
                    if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                }
                TrangChu.luuGiaoDich(conn,null);
            }catch(SQLException ex){
                conn.rollback();
                throw ex;
            }
        }catch(SQLException ex){
            TrangChu.loiGhi(ex);
        }
    }

    private void xoaCSDL(SinhVien x){
        String sql="DELETE FROM SinhVien WHERE MaSV=?";
        try(Connection conn=KetNoiCSDL.ketNoi()){
            try{
                TrangChu.batDauGhi(conn);
                try(PreparedStatement prest=conn.prepareStatement(sql)){
                    prest.setString(1,x.getMaSV());
                    if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                }
                TrangChu.luuGiaoDich(conn,null);
            }catch(SQLException ex){
                conn.rollback();
                throw ex;
            }
        }catch(SQLException ex){
            TrangChu.loiGhi(ex);
        }
    }


    private final BoChonNgay boNgaySinh;

    private void lamMoi(){
        txtMaSV.setEditable(true);
        txtMaSV.setText("");
        txtHoTen.setText("");
        boNgaySinh.xoaChon();
        txtDiaChi.setText("");
        if(cboGioiTinh.getItemCount()>0){
            cboGioiTinh.setSelectedIndex(0);
        }
        txtLop.setText("");
        txtDienThoai.setText("");
        txtCCCD.setText("");

        txtTim.setText("");
        hienThi();
    }
    private void hienThi(){
        DefaultTableModel model= (DefaultTableModel) tblSinhVien.getModel();
        model.setRowCount(0);
        String tuKhoa=txtTim.getText().trim().toLowerCase(java.util.Locale.ROOT);
        int cot=cboTieuChi.getSelectedIndex()-1;
        for(SinhVien x:dsSinhVien){
            Object[] dong= {
                x.getMaSV(), x.getHoTen(), x.getNgaySinh(), x.getDiaChi(), x.getGioiTinh(),
                x.getLop(), x.getDienThoai(), phongHienTai(x.getMaSV()), x.getCCCD()
            };
            if(khop(dong, cot, tuKhoa)){
                model.addRow(dong);
            }
        }
        lblSoDong.setText("Số dòng: "+model.getRowCount());
        GiaoDienChung.canCot(tblSinhVien);
    }
    private SinhVien daChon(){
        int dong=tblSinhVien.getSelectedRow();
        kiemTra(dong>=0, "Hãy chọn một dòng trong bảng.");
        return timSinhVien(tblSinhVien.getValueAt(dong, 0).toString());
    }
    private void kiemTraXoa(SinhVien x){
        for(HopDong item:dsHopDong){
            kiemTra(!item.getMaSV().equals(x.getMaSV()), "Còn dữ liệu liên quan: Mã SV "+x.getMaSV());
        }
        for(ViPham item:dsViPham){
            kiemTra(!item.getMaSV().equals(x.getMaSV()), "Còn dữ liệu liên quan: Mã SV "+x.getMaSV());
        }
        for(PhuongTien item:dsPhuongTien){
            kiemTra(!item.getMaSV().equals(x.getMaSV()), "Còn dữ liệu liên quan: Mã SV "+x.getMaSV());
        }
        for(DangKyDichVu item:dsDangKyDV){
            kiemTra(!item.getMaSV().equals(x.getMaSV()), "Còn dữ liệu liên quan: Mã SV "+x.getMaSV());
        }
    }
    private void luu(SinhVien x, SinhVien cu){
        kiemTra(x.getCCCD().matches("[0-9]{12}"), "CCCD phải gồm 12 chữ số.");
        for(SinhVien sv:dsSinhVien){
            kiemTra(sv==cu || !sv.getCCCD().equals(x.getCCCD()), "CCCD đã được sử dụng.");
        }
        if(cu==null){
            kiemTra(timSinhVien(x.getMaSV())==null, "Mã đã tồn tại.");
        } else{
            kiemTra(x.getMaSV().equals(cu.getMaSV()), "Không đổi mã đã chọn.");
        }
        kiemTra(x.getHoTen().length()<=150 && x.getHoTen().matches(".*\\p{L}.*"),"Họ tên phải có chữ và tối đa 150 ký tự.");
        kiemTra(x.getDiaChi().length()<=300,"Địa chỉ tối đa 300 ký tự.");
        kiemTra(x.getDienThoai().matches("0[0-9]{9}"), "Điện thoại cần 10 chữ số, bắt đầu bằng 0.");
        kiemTra(!x.getNgaySinh().isAfter(LocalDate.now()), "Ngày sinh ở tương lai.");
        kiemTra(x.getMaSV().matches("[\\p{L}0-9_-]{1,50}"),"Mã SV tối đa 50 ký tự, chỉ dùng chữ, số, gạch ngang hoặc gạch dưới.");
        kiemTra(x.getLop().length()<=50,"Tên lớp tối đa 50 ký tự.");
        if(cu!=null){
            for(HopDong h:dsHopDong){
                if(h.getMaSV().equals(x.getMaSV()) && HopDong.HIEU_LUC.equals(h.getTrangThai())){
                    Phong phong=timPhong(h.getMaPhong());
                    kiemTraGioiTinh(x,timToaNha(phong.getMaToa()));
                }
            }
        }
        int i=dsSinhVien.indexOf(cu);
        if(cu==null){
            dsSinhVien.add(x);
        }
        else{
            dsSinhVien.set(i, x);
        }
        if(cu==null) themCSDL(x);
        else suaCSDL(x);
        lamMoi();
        lblSoDong.setText("Đã lưu "+x.getMaSV()+"   •   "+lblSoDong.getText());
    }

    /**
     * Creates new form QuanLySinhVien
     */
    public QuanLySinhVien(){
        initComponents();
        boNgaySinh= new BoChonNgay(cboNgaySinh, cboThangSinh, cboNamSinh);
        GiaoDienChung.bang(tblSinhVien);
        lamMoi();
    }

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        try{
            String masv=nhap(txtMaSV.getText().trim(), "Mã SV"),
                   hoten=nhap(txtHoTen.getText().trim(), "Họ tên");
            LocalDate ngaysinh=boNgaySinh.getNgay();
            String diachi=nhap(txtDiaChi.getText().trim(), "Địa chỉ"),
                   gioitinh=nhap((String) cboGioiTinh.getSelectedItem(), "Giới tính"),
                   lop=nhap(txtLop.getText().trim(), "Lớp"),
                   dienthoai=nhap(txtDienThoai.getText().trim(), "Điện thoại");
            SinhVien x= new SinhVien(hoten, ngaysinh, diachi, gioitinh, masv, lop, dienthoai, txtCCCD.getText().trim());
            luu(x, null);
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        try{
            SinhVien cu=daChon();
            String masv=nhap(txtMaSV.getText().trim(), "Mã SV"),
                   hoten=nhap(txtHoTen.getText().trim(), "Họ tên");
            LocalDate ngaysinh=boNgaySinh.getNgay();
            String diachi=nhap(txtDiaChi.getText().trim(), "Địa chỉ"),
                   gioitinh=nhap((String) cboGioiTinh.getSelectedItem(), "Giới tính"),
                   lop=nhap(txtLop.getText().trim(), "Lớp"),
                   dienthoai=nhap(txtDienThoai.getText().trim(), "Điện thoại");
            SinhVien x= new SinhVien(hoten, ngaysinh, diachi, gioitinh, masv, lop, dienthoai, txtCCCD.getText().trim());
            luu(x, cu);
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        try{
            SinhVien x=daChon();
            kiemTraXoa(x);
            if(!xacNhan(this, "Xóa "+x.getMaSV()+"?")){
                return;
            }
            dsSinhVien.remove(x);
            xoaCSDL(x);
            lamMoi();
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btnXoaActionPerformed

    private void btnTimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimActionPerformed
        hienThi();
    }//GEN-LAST:event_btnTimActionPerformed

    private void btnMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMoiActionPerformed
        lamMoi();
    }//GEN-LAST:event_btnMoiActionPerformed

    private void btnXuatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXuatActionPerformed
        try{
            XuatBaoCao.luu(this, "QuanLySinhVien", ".txt", XuatBaoCao.danhSach(tblSinhVien, "Quản lý sinh viên"));
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btnXuatActionPerformed

    private void tblSinhVienMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblSinhVienMouseClicked
        int k=tblSinhVien.getSelectedRow();
        if(k<0){
            return;
        }
        txtMaSV.setEditable(false);
        txtMaSV.setText(tblSinhVien.getValueAt(k, 0)+"");
        txtHoTen.setText(tblSinhVien.getValueAt(k, 1)+"");
        boNgaySinh.setNgay((LocalDate) tblSinhVien.getValueAt(k, 2));
        txtDiaChi.setText(tblSinhVien.getValueAt(k, 3)+"");
        cboGioiTinh.setSelectedItem(tblSinhVien.getValueAt(k, 4));
        txtLop.setText(tblSinhVien.getValueAt(k, 5)+"");
        txtDienThoai.setText(tblSinhVien.getValueAt(k, 6)+"");
        txtCCCD.setText(tblSinhVien.getValueAt(k, 8)+"");
    }//GEN-LAST:event_tblSinhVienMouseClicked

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlDau = new javax.swing.JPanel();
        lblTieuDe = new javax.swing.JLabel();
        pnlNhapLieu = new javax.swing.JPanel();
        pnlMaSV = new javax.swing.JPanel();
        lblMaSV = new javax.swing.JLabel();
        txtMaSV = new javax.swing.JTextField();
        pnlHoTen = new javax.swing.JPanel();
        lblHoTen = new javax.swing.JLabel();
        txtHoTen = new javax.swing.JTextField();
        pnlNgaySinh = new javax.swing.JPanel();
        lblNgaySinh = new javax.swing.JLabel();
        pnlChonNgaySinh = new javax.swing.JPanel();
        cboNgaySinh = new javax.swing.JComboBox<>();
        cboThangSinh = new javax.swing.JComboBox<>();
        cboNamSinh = new javax.swing.JComboBox<>();
        pnlDiaChi = new javax.swing.JPanel();
        lblDiaChi = new javax.swing.JLabel();
        txtDiaChi = new javax.swing.JTextField();
        pnlGioiTinh = new javax.swing.JPanel();
        lblGioiTinh = new javax.swing.JLabel();
        cboGioiTinh = new javax.swing.JComboBox<String>();
        pnlLop = new javax.swing.JPanel();
        lblLop = new javax.swing.JLabel();
        txtLop = new javax.swing.JTextField();
        pnlDienThoai = new javax.swing.JPanel();
        lblDienThoai = new javax.swing.JLabel();
        txtDienThoai = new javax.swing.JTextField();
        pnlCCCD = new javax.swing.JPanel();
        lblCCCD = new javax.swing.JLabel();
        txtCCCD = new javax.swing.JTextField();
        pnlThaoTac = new javax.swing.JPanel();
        pnlNut = new javax.swing.JPanel();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnTim = new javax.swing.JButton();
        btnMoi = new javax.swing.JButton();
        pnlTacVu = new javax.swing.JPanel();
        btnXuat = new javax.swing.JButton();
        pnlTim = new javax.swing.JPanel();
        lblTim = new javax.swing.JLabel();
        cboTieuChi = new javax.swing.JComboBox<String>();
        txtTim = new javax.swing.JTextField();
        scrSinhVien = new javax.swing.JScrollPane();
        tblSinhVien = new javax.swing.JTable();
        lblSoDong = new javax.swing.JLabel();

        setBackground(new java.awt.Color(0xF1F5F9));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 12, 18));
        setLayout(new java.awt.BorderLayout(10, 10));
        pnlDau.setBackground(new java.awt.Color(0xF1F5F9));
        pnlDau.setLayout(new java.awt.BorderLayout(8, 8));
        lblTieuDe.setText("Quản lý sinh viên");
        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblTieuDe.setForeground(new java.awt.Color(0x0F172A));
        pnlDau.add(lblTieuDe, java.awt.BorderLayout.NORTH);
        pnlNhapLieu.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNhapLieu.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 8, 12));
        pnlNhapLieu.setLayout(new java.awt.GridLayout(0, 3, 10, 10));
        pnlMaSV.setBackground(new java.awt.Color(0xFFFFFF));
        pnlMaSV.setLayout(new java.awt.BorderLayout(3, 3));
        lblMaSV.setText("Mã SV");
        lblMaSV.setForeground(new java.awt.Color(0x475569));
        pnlMaSV.add(lblMaSV, java.awt.BorderLayout.NORTH);
        txtMaSV.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlMaSV.add(txtMaSV, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlMaSV);
        pnlHoTen.setBackground(new java.awt.Color(0xFFFFFF));
        pnlHoTen.setLayout(new java.awt.BorderLayout(3, 3));
        lblHoTen.setText("Họ tên");
        lblHoTen.setForeground(new java.awt.Color(0x475569));
        pnlHoTen.add(lblHoTen, java.awt.BorderLayout.NORTH);
        txtHoTen.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlHoTen.add(txtHoTen, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlHoTen);
        pnlNgaySinh.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNgaySinh.setLayout(new java.awt.BorderLayout(3, 3));
        lblNgaySinh.setText("Ngày sinh (ngày / tháng / năm)");
        lblNgaySinh.setForeground(new java.awt.Color(0x475569));
        pnlNgaySinh.add(lblNgaySinh, java.awt.BorderLayout.NORTH);
        pnlChonNgaySinh.setBackground(java.awt.Color.WHITE);
        pnlChonNgaySinh.setPreferredSize(new java.awt.Dimension(224, 35));
        pnlChonNgaySinh.setLayout(new java.awt.GridLayout(1, 3, 4, 0));
        cboNgaySinh.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Ngày"}));
        pnlChonNgaySinh.add(cboNgaySinh);
        cboThangSinh.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Tháng"}));
        pnlChonNgaySinh.add(cboThangSinh);
        cboNamSinh.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Năm"}));
        pnlChonNgaySinh.add(cboNamSinh);
        pnlNgaySinh.add(pnlChonNgaySinh, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlNgaySinh);
        pnlDiaChi.setBackground(new java.awt.Color(0xFFFFFF));
        pnlDiaChi.setLayout(new java.awt.BorderLayout(3, 3));
        lblDiaChi.setText("Địa chỉ");
        lblDiaChi.setForeground(new java.awt.Color(0x475569));
        pnlDiaChi.add(lblDiaChi, java.awt.BorderLayout.NORTH);
        txtDiaChi.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlDiaChi.add(txtDiaChi, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlDiaChi);
        pnlGioiTinh.setBackground(new java.awt.Color(0xFFFFFF));
        pnlGioiTinh.setLayout(new java.awt.BorderLayout(3, 3));
        lblGioiTinh.setText("Giới tính");
        lblGioiTinh.setForeground(new java.awt.Color(0x475569));
        pnlGioiTinh.add(lblGioiTinh, java.awt.BorderLayout.NORTH);
        cboGioiTinh.setPreferredSize(new java.awt.Dimension(170, 35));
        cboGioiTinh.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Nam", "Nữ", "Khác" }));
        pnlGioiTinh.add(cboGioiTinh, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlGioiTinh);
        pnlLop.setBackground(new java.awt.Color(0xFFFFFF));
        pnlLop.setLayout(new java.awt.BorderLayout(3, 3));
        lblLop.setText("Lớp");
        lblLop.setForeground(new java.awt.Color(0x475569));
        pnlLop.add(lblLop, java.awt.BorderLayout.NORTH);
        txtLop.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlLop.add(txtLop, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlLop);
        pnlDienThoai.setBackground(new java.awt.Color(0xFFFFFF));
        pnlDienThoai.setLayout(new java.awt.BorderLayout(3, 3));
        lblDienThoai.setText("Điện thoại");
        lblDienThoai.setForeground(new java.awt.Color(0x475569));
        pnlDienThoai.add(lblDienThoai, java.awt.BorderLayout.NORTH);
        txtDienThoai.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlDienThoai.add(txtDienThoai, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlDienThoai);
        pnlCCCD.setBackground(new java.awt.Color(0xFFFFFF));
        pnlCCCD.setLayout(new java.awt.BorderLayout(3, 3));
        lblCCCD.setText("CCCD (12 chữ số)");
        lblCCCD.setForeground(new java.awt.Color(0x475569));
        pnlCCCD.add(lblCCCD, java.awt.BorderLayout.NORTH);
        txtCCCD.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlCCCD.add(txtCCCD, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlCCCD);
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
        pnlTacVu.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTacVu.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 5));
        btnXuat.setBackground(new java.awt.Color(0x0F766E));
        btnXuat.setForeground(java.awt.Color.WHITE);
        btnXuat.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnXuat.setPreferredSize(new java.awt.Dimension(104, 36));
        btnXuat.setText("Xuất TXT");
        btnXuat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXuatActionPerformed(evt);
            }
        });
        pnlTacVu.add(btnXuat);
        pnlThaoTac.add(pnlTacVu);
        pnlTim.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTim.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 6, 0, 6));
        pnlTim.setLayout(new java.awt.BorderLayout(8, 8));
        lblTim.setText("Tìm theo");
        pnlTim.add(lblTim, java.awt.BorderLayout.WEST);
        cboTieuChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Mã SV", "Họ tên", "Ngày sinh", "Địa chỉ", "Giới tính", "Lớp", "Điện thoại", "Phòng", "CCCD" }));
        pnlTim.add(cboTieuChi, java.awt.BorderLayout.CENTER);
        txtTim.setPreferredSize(new java.awt.Dimension(290, 34));
        pnlTim.add(txtTim, java.awt.BorderLayout.EAST);
        pnlThaoTac.add(pnlTim);
        pnlDau.add(pnlThaoTac, java.awt.BorderLayout.SOUTH);
        add(pnlDau, java.awt.BorderLayout.NORTH);
        tblSinhVien.setBackground(new java.awt.Color(0xFFFFFF));
        tblSinhVien.setForeground(new java.awt.Color(0x1E293B));
        tblSinhVien.setSelectionBackground(new java.awt.Color(0xDBEAFE));
        tblSinhVien.setSelectionForeground(new java.awt.Color(0x1E3A8A));
        tblSinhVien.setGridColor(new java.awt.Color(0xE2E8F0));
        tblSinhVien.setRowHeight(30);
        tblSinhVien.setModel(new javax.swing.table.DefaultTableModel(new Object[0][],
                new String[] { "Mã SV", "Họ tên", "Ngày sinh", "Địa chỉ", "Giới tính", "Lớp", "Điện thoại", "Phòng", "CCCD" }) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblSinhVien.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblSinhVienMouseClicked(evt);
            }
        });
        scrSinhVien.setViewportView(tblSinhVien);
        add(scrSinhVien, java.awt.BorderLayout.CENTER);
        lblSoDong.setText("Danh sách");
        lblSoDong.setForeground(new java.awt.Color(0x475569));
        add(lblSoDong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlDau;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JPanel pnlNhapLieu;
    private javax.swing.JPanel pnlMaSV;
    private javax.swing.JLabel lblMaSV;
    private javax.swing.JTextField txtMaSV;
    private javax.swing.JPanel pnlHoTen;
    private javax.swing.JLabel lblHoTen;
    private javax.swing.JTextField txtHoTen;
    private javax.swing.JPanel pnlNgaySinh;
    private javax.swing.JLabel lblNgaySinh;
    private javax.swing.JPanel pnlChonNgaySinh;
    private javax.swing.JComboBox<String> cboNgaySinh;
    private javax.swing.JComboBox<String> cboThangSinh;
    private javax.swing.JComboBox<String> cboNamSinh;
    private javax.swing.JPanel pnlDiaChi;
    private javax.swing.JLabel lblDiaChi;
    private javax.swing.JTextField txtDiaChi;
    private javax.swing.JPanel pnlGioiTinh;
    private javax.swing.JLabel lblGioiTinh;
    private javax.swing.JComboBox<String> cboGioiTinh;
    private javax.swing.JPanel pnlLop;
    private javax.swing.JLabel lblLop;
    private javax.swing.JTextField txtLop;
    private javax.swing.JPanel pnlDienThoai;
    private javax.swing.JLabel lblDienThoai;
    private javax.swing.JTextField txtDienThoai;
    private javax.swing.JPanel pnlCCCD;
    private javax.swing.JLabel lblCCCD;
    private javax.swing.JTextField txtCCCD;
    private javax.swing.JPanel pnlThaoTac;
    private javax.swing.JPanel pnlNut;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnXoa;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnMoi;
    private javax.swing.JPanel pnlTacVu;
    private javax.swing.JButton btnXuat;
    private javax.swing.JPanel pnlTim;
    private javax.swing.JLabel lblTim;
    private javax.swing.JComboBox<String> cboTieuChi;
    private javax.swing.JTextField txtTim;
    private javax.swing.JScrollPane scrSinhVien;
    private javax.swing.JTable tblSinhVien;
    private javax.swing.JLabel lblSoDong;
    // End of variables declaration//GEN-END:variables
}
