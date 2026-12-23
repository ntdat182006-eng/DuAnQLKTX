/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package btnhom;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.util.HashMap;
import nguyenthanhdat.QuanLyPhong;
import vuvietdung.QuanLyThietBi;
import nguyenthanhdat.QuanLyToaNha;
import chuducanh.QuanLyHopDong;
import nguyenthanhdat.QuanLySinhVien;
import chuducanh.QuanLyViPham;
import vuvietdung.QuanLyDichVu;
import vuvietdung.QuanLyDangKyDichVu;
import chuducanh.QuanLyPhuongTien;
import vuvietdung.QuanLyYeuCauSuaChua;
import nguyenducdat.QuanLyDienNuoc;
import nguyenducdat.QuanLyHoaDonVaThanhToan;
import nguyenducdat.QuanLyKhoanChi;
import nguyenvandong.QuanLyNhanVien;
import nguyenvandong.QuanLyTaiKhoan;
import nguyenvandong.ThongKeKyTucXa;
import java.awt.BorderLayout;
import javax.swing.*;
import static btnhom.DuLieuKyTucXa.*;
import static btnhom.XuLyDuLieu.*;

/**
 *
 * @author Administrator
 */
public class TrangChu extends javax.swing.JFrame {
    private static final HashMap<String,Long> soTiepTheo= new HashMap<>();
    private static long phien=-1;

    public static String maMoi(String loai){
        long so=soTiepTheo.getOrDefault(loai,1L);
        return loai+(so<10 ? "00" : so<100 ? "0" : "")+so;
    }

    public static void docMa(String loai,String ma){
        if(ma.startsWith(loai)){
            try{
                long n=Long.parseLong(ma.substring(loai.length()));
                soTiepTheo.put(loai,Math.max(n+1,soTiepTheo.getOrDefault(loai,1L)));
            }catch(NumberFormatException ex){
                // Mã cũ có thể không chứa số thứ tự.
            }
        }
    }

    public static void taiDuLieu(){
        String ten=nguoiDungHienTai==null ? null : nguoiDungHienTai.getTenDangNhap();
        try(Connection conn=KetNoiCSDL.ketNoi(); Statement st=conn.createStatement()){
            conn.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            conn.setAutoCommit(false);
            long lan;
            try(ResultSet rs=st.executeQuery("SELECT LanGhi FROM PhienBan WHERE ID=1")){
                if(!rs.next()) throw new SQLException("Thiếu thông tin phiên bản.");
                lan=rs.getLong(1);
            }
            soTiepTheo.clear();
            try(ResultSet rs=st.executeQuery("SELECT LoaiMa,SoTiepTheo FROM SoThuTu")){
                while(rs.next()) soTiepTheo.put(rs.getString(1),rs.getLong(2));
            }
            QuanLyToaNha.docDuLieu(st);
            QuanLyPhong.docDuLieu(st);
            QuanLyThietBi.docDuLieu(st);
            QuanLySinhVien.docDuLieu(st);
            QuanLyHopDong.docDuLieu(st);
            QuanLyViPham.docDuLieu(st);
            QuanLyDichVu.docDuLieu(st);
            QuanLyDangKyDichVu.docDuLieu(st);
            QuanLyPhuongTien.docDuLieu(st);
            QuanLyYeuCauSuaChua.docDuLieu(st);
            QuanLyDienNuoc.docDuLieu(st);
            QuanLyHoaDonVaThanhToan.docDuLieu(st);
            QuanLyKhoanChi.docDuLieu(st);
            QuanLyNhanVien.docDuLieu(st);
            QuanLyTaiKhoan.docDuLieu(st);
            conn.commit();
            phien=lan;
            if(ten!=null) nguoiDungHienTai=timTaiKhoan(ten);
        }catch(SQLException ex){
            phien=-1;
            throw new IllegalArgumentException("Không tải được dữ liệu. Kiểm tra MySQL và duanqlktx.sql. "+ex.getMessage(),ex);
        }
    }

    // Khóa phiên bản trước khi các form ghi dữ liệu liên quan.
    public static void batDauGhi(Connection conn) throws SQLException{
        conn.setAutoCommit(false);
        try(PreparedStatement p=conn.prepareStatement("UPDATE PhienBan SET LanGhi=LanGhi+1 WHERE ID=1 AND LanGhi=?")){
            p.setLong(1,phien);
            if(p.executeUpdate()!=1) throw new SQLException("Dữ liệu đã thay đổi, hãy mở lại mục và thử lại.");
        }
    }

    public static void luuGiaoDich(Connection conn,String loai) throws SQLException{
        if(loai!=null){
            try(PreparedStatement p=conn.prepareStatement("INSERT INTO SoThuTu(LoaiMa,SoTiepTheo) VALUES (?,?) ON DUPLICATE KEY UPDATE SoTiepTheo=?")){
                long so=soTiepTheo.getOrDefault(loai,1L)+1;
                p.setString(1,loai);
                p.setLong(2,so);
                p.setLong(3,so);
                p.executeUpdate();
            }
        }
        conn.commit();
        phien++;
        if(loai!=null) soTiepTheo.put(loai,soTiepTheo.getOrDefault(loai,1L)+1);
    }

    public static void loiGhi(SQLException ex){
        try{
            taiDuLieu();
        }catch(IllegalArgumentException matKetNoi){
            // Không tiếp tục dùng những thay đổi trong bộ nhớ khi giao dịch thất bại.
            dangXuat();
            javax.swing.SwingUtilities.invokeLater(() -> {
                for(java.awt.Window w:java.awt.Window.getWindows()){
                    if(w.isDisplayable()) w.dispose();
                }
                new DangNhap().setVisible(true);
            });
            throw new IllegalArgumentException("Mất kết nối cơ sở dữ liệu. Hãy kiểm tra rồi đăng nhập lại.",ex);
        }
        throw new IllegalArgumentException("Không lưu được thay đổi. "+ex.getMessage(),ex);
    }


    private JButton nutDangChon;

    private void mo(javax.swing.JComponent trang, JButton nut){
        if(nutDangChon!=null){
            GiaoDienChung.menu(nutDangChon, false);
        }
        nutDangChon=nut;
        GiaoDienChung.menu(nut, true);
        pnlNoiDung.removeAll();
        pnlNoiDung.add(trang, BorderLayout.CENTER);
        pnlNoiDung.revalidate();
        pnlNoiDung.repaint();
    }

    /**
     * Creates new form TrangChu
     */
    public TrangChu(){
        initComponents();
        GiaoDienChung.menu(btnToaNha, false);
        GiaoDienChung.menu(btnPhong, false);
        GiaoDienChung.menu(btnSinhVien, false);
        GiaoDienChung.menu(btnHopDong, false);
        GiaoDienChung.menu(btnViPham, false);
        GiaoDienChung.menu(btnPhuongTien, false);
        GiaoDienChung.menu(btnThietBi, false);
        GiaoDienChung.menu(btnSuaChua, false);
        GiaoDienChung.menu(btnDichVu, false);
        GiaoDienChung.menu(btnDienNuoc, false);
        GiaoDienChung.menu(btnHoaDon, false);
        GiaoDienChung.menu(btnKhoanChi, false);
        GiaoDienChung.menu(btnNhanVien, false);
        GiaoDienChung.menu(btnTaiKhoan, false);
        GiaoDienChung.menu(btnThongKe, false);
        scrMenu.setPreferredSize(new java.awt.Dimension(276, 600));
        scrMenu.getViewport().setBackground(GiaoDienChung.MENU);
        scrMenu.getVerticalScrollBar().setUnitIncrement(24);
        lblNguoiDung.setHorizontalAlignment(SwingConstants.RIGHT);
        if(nguoiDungHienTai!=null){
            lblNguoiDung.setText("Xin chào, "+nguoiDungHienTai.getTenDangNhap());
        }
        setSize(1280, 760);
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);
        mo(new ThongKeKyTucXa(), btnThongKe);
    }

    private void btnDangXuatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDangXuatActionPerformed
        if(xacNhan(this, "Đăng xuất khỏi hệ thống?")){
            dangXuat();
            dispose();
            new DangNhap().setVisible(true);
        }
    }//GEN-LAST:event_btnDangXuatActionPerformed

    private void btnToaNhaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnToaNhaActionPerformed
        mo(new QuanLyToaNha(), btnToaNha);
    }//GEN-LAST:event_btnToaNhaActionPerformed

    private void btnPhongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPhongActionPerformed
        mo(new QuanLyPhong(), btnPhong);
    }//GEN-LAST:event_btnPhongActionPerformed

    private void btnThietBiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThietBiActionPerformed
        mo(new QuanLyThietBi(), btnThietBi);
    }//GEN-LAST:event_btnThietBiActionPerformed

    private void btnSinhVienActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSinhVienActionPerformed
        mo(new QuanLySinhVien(), btnSinhVien);
    }//GEN-LAST:event_btnSinhVienActionPerformed

    private void btnHopDongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHopDongActionPerformed
        mo(new QuanLyHopDong(), btnHopDong);
    }//GEN-LAST:event_btnHopDongActionPerformed

    private void btnNhanVienActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNhanVienActionPerformed
        mo(new QuanLyNhanVien(), btnNhanVien);
    }//GEN-LAST:event_btnNhanVienActionPerformed

    private void btnDichVuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDichVuActionPerformed
        javax.swing.JTabbedPane tab=new javax.swing.JTabbedPane();
        QuanLyDangKyDichVu dangKy=new QuanLyDangKyDichVu();
        tab.addTab("Đăng ký tại phòng",dangKy);
        tab.addTab("Danh mục dịch vụ",new QuanLyDichVu());
        tab.addChangeListener(e -> {
            if(tab.getSelectedIndex()==0) dangKy.napDichVu();
        });
        mo(tab,btnDichVu);
    }//GEN-LAST:event_btnDichVuActionPerformed

    private void btnDienNuocActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDienNuocActionPerformed
        mo(new QuanLyDienNuoc(), btnDienNuoc);
    }//GEN-LAST:event_btnDienNuocActionPerformed

    private void btnTaiKhoanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTaiKhoanActionPerformed
        mo(new QuanLyTaiKhoan(), btnTaiKhoan);
    }//GEN-LAST:event_btnTaiKhoanActionPerformed

    private void btnHoaDonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHoaDonActionPerformed
        mo(new QuanLyHoaDonVaThanhToan(), btnHoaDon);
    }//GEN-LAST:event_btnHoaDonActionPerformed

    private void btnViPhamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViPhamActionPerformed
        mo(new QuanLyViPham(), btnViPham);
    }//GEN-LAST:event_btnViPhamActionPerformed

    private void btnKhoanChiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKhoanChiActionPerformed
        mo(new QuanLyKhoanChi(), btnKhoanChi);
    }//GEN-LAST:event_btnKhoanChiActionPerformed

    private void btnSuaChuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaChuaActionPerformed
        mo(new QuanLyYeuCauSuaChua(), btnSuaChua);
    }//GEN-LAST:event_btnSuaChuaActionPerformed

    private void btnPhuongTienActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPhuongTienActionPerformed
        mo(new QuanLyPhuongTien(), btnPhuongTien);
    }//GEN-LAST:event_btnPhuongTienActionPerformed

    private void btnThongKeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThongKeActionPerformed
        mo(new ThongKeKyTucXa(), btnThongKe);
    }//GEN-LAST:event_btnThongKeActionPerformed

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblTieuDe = new javax.swing.JLabel();
        lblNguoiDung = new javax.swing.JLabel();
        btnDangXuat = new javax.swing.JButton();
        scrMenu = new javax.swing.JScrollPane();
        pnlMenu = new javax.swing.JPanel();
        btnToaNha = new javax.swing.JButton();
        btnPhong = new javax.swing.JButton();
        btnThietBi = new javax.swing.JButton();
        btnSinhVien = new javax.swing.JButton();
        btnHopDong = new javax.swing.JButton();
        btnNhanVien = new javax.swing.JButton();
        btnDichVu = new javax.swing.JButton();
        btnDienNuoc = new javax.swing.JButton();
        btnTaiKhoan = new javax.swing.JButton();
        btnHoaDon = new javax.swing.JButton();
        btnViPham = new javax.swing.JButton();
        btnKhoanChi = new javax.swing.JButton();
        btnSuaChua = new javax.swing.JButton();
        btnPhuongTien = new javax.swing.JButton();
        btnThongKe = new javax.swing.JButton();
        scrTrang = new javax.swing.JScrollPane();
        pnlNoiDung = new javax.swing.JPanel();
        lblChan = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Quản lý ký túc xá");

        pnlHeader.setBackground(new java.awt.Color(15, 23, 42));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 20, 10, 20));
        pnlHeader.setLayout(new java.awt.BorderLayout());

        lblTieuDe.setText("QUẢN LÝ KÝ TÚC XÁ");
        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTieuDe.setForeground(new java.awt.Color(255, 255, 255));
        pnlHeader.add(lblTieuDe, java.awt.BorderLayout.WEST);

        lblNguoiDung.setText("Xin chào, Quản lý");
        lblNguoiDung.setForeground(new java.awt.Color(255, 255, 255));
        pnlHeader.add(lblNguoiDung, java.awt.BorderLayout.CENTER);

        btnDangXuat.setBackground(new java.awt.Color(0xDC2626));
        btnDangXuat.setForeground(java.awt.Color.WHITE);
        btnDangXuat.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnDangXuat.setPreferredSize(new java.awt.Dimension(112, 36));
        btnDangXuat.setText("Đăng xuất");
        btnDangXuat.addActionListener(this::btnDangXuatActionPerformed);
        pnlHeader.add(btnDangXuat, java.awt.BorderLayout.EAST);

        getContentPane().add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlMenu.setBackground(new java.awt.Color(15, 23, 42));
        pnlMenu.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 4, 8, 4));
        pnlMenu.setLayout(new java.awt.GridLayout(0, 1));

        btnToaNha.setBackground(new java.awt.Color(0x0F172A));
        btnToaNha.setForeground(java.awt.Color.WHITE);
        btnToaNha.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnToaNha.setPreferredSize(new java.awt.Dimension(248, 39));
        btnToaNha.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnToaNha.setText("Quản lý tòa nhà");
        btnToaNha.addActionListener(this::btnToaNhaActionPerformed);
        pnlMenu.add(btnToaNha);

        btnPhong.setBackground(new java.awt.Color(0x0F172A));
        btnPhong.setForeground(java.awt.Color.WHITE);
        btnPhong.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnPhong.setPreferredSize(new java.awt.Dimension(248, 39));
        btnPhong.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnPhong.setText("Quản lý phòng");
        btnPhong.addActionListener(this::btnPhongActionPerformed);
        pnlMenu.add(btnPhong);

        btnSinhVien.setBackground(new java.awt.Color(0x0F172A));
        btnSinhVien.setForeground(java.awt.Color.WHITE);
        btnSinhVien.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnSinhVien.setPreferredSize(new java.awt.Dimension(248, 39));
        btnSinhVien.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnSinhVien.setText("Quản lý sinh viên");
        btnSinhVien.addActionListener(this::btnSinhVienActionPerformed);
        pnlMenu.add(btnSinhVien);

        btnHopDong.setBackground(new java.awt.Color(0x0F172A));
        btnHopDong.setForeground(java.awt.Color.WHITE);
        btnHopDong.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnHopDong.setPreferredSize(new java.awt.Dimension(248, 39));
        btnHopDong.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnHopDong.setText("Quản lý hợp đồng");
        btnHopDong.addActionListener(this::btnHopDongActionPerformed);
        pnlMenu.add(btnHopDong);

        btnViPham.setBackground(new java.awt.Color(0x0F172A));
        btnViPham.setForeground(java.awt.Color.WHITE);
        btnViPham.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnViPham.setPreferredSize(new java.awt.Dimension(248, 39));
        btnViPham.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnViPham.setText("Quản lý vi phạm nội quy");
        btnViPham.addActionListener(this::btnViPhamActionPerformed);
        pnlMenu.add(btnViPham);

        btnPhuongTien.setBackground(new java.awt.Color(0x0F172A));
        btnPhuongTien.setForeground(java.awt.Color.WHITE);
        btnPhuongTien.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnPhuongTien.setPreferredSize(new java.awt.Dimension(248, 39));
        btnPhuongTien.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnPhuongTien.setText("Quản lý phương tiện");
        btnPhuongTien.addActionListener(this::btnPhuongTienActionPerformed);
        pnlMenu.add(btnPhuongTien);

        btnThietBi.setBackground(new java.awt.Color(0x0F172A));
        btnThietBi.setForeground(java.awt.Color.WHITE);
        btnThietBi.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnThietBi.setPreferredSize(new java.awt.Dimension(248, 39));
        btnThietBi.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnThietBi.setText("Quản lý thiết bị");
        btnThietBi.addActionListener(this::btnThietBiActionPerformed);
        pnlMenu.add(btnThietBi);

        btnSuaChua.setBackground(new java.awt.Color(0x0F172A));
        btnSuaChua.setForeground(java.awt.Color.WHITE);
        btnSuaChua.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnSuaChua.setPreferredSize(new java.awt.Dimension(248, 39));
        btnSuaChua.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnSuaChua.setText("Quản lý yêu cầu sửa chữa");
        btnSuaChua.addActionListener(this::btnSuaChuaActionPerformed);
        pnlMenu.add(btnSuaChua);

        btnDichVu.setBackground(new java.awt.Color(0x0F172A));
        btnDichVu.setForeground(java.awt.Color.WHITE);
        btnDichVu.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnDichVu.setPreferredSize(new java.awt.Dimension(248, 39));
        btnDichVu.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnDichVu.setText("Quản lý dịch vụ");
        btnDichVu.addActionListener(this::btnDichVuActionPerformed);
        pnlMenu.add(btnDichVu);

        btnDienNuoc.setBackground(new java.awt.Color(0x0F172A));
        btnDienNuoc.setForeground(java.awt.Color.WHITE);
        btnDienNuoc.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnDienNuoc.setPreferredSize(new java.awt.Dimension(248, 39));
        btnDienNuoc.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnDienNuoc.setText("Quản lý điện nước");
        btnDienNuoc.addActionListener(this::btnDienNuocActionPerformed);
        pnlMenu.add(btnDienNuoc);

        btnHoaDon.setBackground(new java.awt.Color(0x0F172A));
        btnHoaDon.setForeground(java.awt.Color.WHITE);
        btnHoaDon.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnHoaDon.setPreferredSize(new java.awt.Dimension(248, 39));
        btnHoaDon.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnHoaDon.setText("Quản lý hóa đơn và thanh toán");
        btnHoaDon.addActionListener(this::btnHoaDonActionPerformed);
        pnlMenu.add(btnHoaDon);

        btnKhoanChi.setBackground(new java.awt.Color(0x0F172A));
        btnKhoanChi.setForeground(java.awt.Color.WHITE);
        btnKhoanChi.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnKhoanChi.setPreferredSize(new java.awt.Dimension(248, 39));
        btnKhoanChi.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnKhoanChi.setText("Quản lý khoản chi");
        btnKhoanChi.addActionListener(this::btnKhoanChiActionPerformed);
        pnlMenu.add(btnKhoanChi);

        btnNhanVien.setBackground(new java.awt.Color(0x0F172A));
        btnNhanVien.setForeground(java.awt.Color.WHITE);
        btnNhanVien.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnNhanVien.setPreferredSize(new java.awt.Dimension(248, 39));
        btnNhanVien.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNhanVien.setText("Quản lý nhân viên");
        btnNhanVien.addActionListener(this::btnNhanVienActionPerformed);
        pnlMenu.add(btnNhanVien);

        btnTaiKhoan.setBackground(new java.awt.Color(0x0F172A));
        btnTaiKhoan.setForeground(java.awt.Color.WHITE);
        btnTaiKhoan.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnTaiKhoan.setPreferredSize(new java.awt.Dimension(248, 39));
        btnTaiKhoan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnTaiKhoan.setText("Quản lý tài khoản");
        btnTaiKhoan.addActionListener(this::btnTaiKhoanActionPerformed);
        pnlMenu.add(btnTaiKhoan);

        btnThongKe.setBackground(new java.awt.Color(0x0F172A));
        btnThongKe.setForeground(java.awt.Color.WHITE);
        btnThongKe.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnThongKe.setPreferredSize(new java.awt.Dimension(248, 39));
        btnThongKe.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnThongKe.setText("Thống kê");
        btnThongKe.addActionListener(this::btnThongKeActionPerformed);
        pnlMenu.add(btnThongKe);

        scrMenu.setViewportView(pnlMenu);

        getContentPane().add(scrMenu, java.awt.BorderLayout.WEST);

        pnlNoiDung.setPreferredSize(new java.awt.Dimension(885, 580));
        pnlNoiDung.setBackground(new java.awt.Color(241, 245, 249));
        pnlNoiDung.setLayout(new java.awt.BorderLayout());
        scrTrang.setViewportView(pnlNoiDung);

        getContentPane().add(scrTrang, java.awt.BorderLayout.CENTER);

        lblChan.setForeground(new java.awt.Color(71, 85, 105));
        lblChan.setText("   Hệ thống Quản lý ký túc xá — Dữ liệu MySQL / MariaDB");
        lblChan.setPreferredSize(new java.awt.Dimension(600, 28));
        getContentPane().add(lblChan, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDangXuat;
    private javax.swing.JButton btnViPham;
    private javax.swing.JButton btnDichVu;
    private javax.swing.JButton btnDienNuoc;
    private javax.swing.JButton btnHoaDon;
    private javax.swing.JButton btnHopDong;
    private javax.swing.JButton btnKhoanChi;
    private javax.swing.JButton btnNhanVien;
    private javax.swing.JButton btnPhong;
    private javax.swing.JButton btnPhuongTien;
    private javax.swing.JButton btnSinhVien;
    private javax.swing.JButton btnSuaChua;
    private javax.swing.JButton btnTaiKhoan;
    private javax.swing.JButton btnThietBi;
    private javax.swing.JButton btnThongKe;
    private javax.swing.JButton btnToaNha;
    private javax.swing.JLabel lblChan;
    private javax.swing.JLabel lblNguoiDung;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlMenu;
    private javax.swing.JPanel pnlNoiDung;
    private javax.swing.JScrollPane scrMenu;
    private javax.swing.JScrollPane scrTrang;
    // End of variables declaration//GEN-END:variables
}
