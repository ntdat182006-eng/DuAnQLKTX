/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package btnhom;

import xacthuc.DangNhap;
import static xacthuc.PhienDangNhap.nguoiDungHienTai;
import static xacthuc.PhienDangNhap.dangXuat;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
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

/**
 *
 * @author Administrator
 */
public class TrangChu extends javax.swing.JFrame {
    private boolean xacNhan(java.awt.Component cha, String cauHoi){
        return JOptionPane.showConfirmDialog(cha, cauHoi, "Xác nhận",
                JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
    }

    private static long soTiepTheo(Connection conn,String loai) throws SQLException{
        String bang,cot;
        switch(loai){
            case "HD": bang="HopDong"; cot="MaHD"; break;
            case "PT": bang="PhuongTien"; cot="MaPT"; break;
            case "VP": bang="ViPham"; cot="MaVP"; break;
            case "DN": bang="DienNuoc"; cot="MaDienNuoc"; break;
            case "BILL": bang="HoaDon"; cot="MaHD"; break;
            case "KC": bang="KhoanChi"; cot="MaChi"; break;
            case "TOA": bang="ToaNha"; cot="MaToa"; break;
            case "DK": bang="DangKyDichVu"; cot="MaDK"; break;
            case "DV": bang="DichVu"; cot="MaDV"; break;
            case "TB": bang="ThietBi"; cot="MaTB"; break;
            case "YC": bang="YeuCauSuaChua"; cot="MaYC"; break;
            default: throw new IllegalArgumentException("Loại mã không hợp lệ.");
        }
        // Chỉ dùng tên bảng và cột trong danh sách trên. Mã nhập sẵn có thể vượt bộ đếm.
        String sql="SELECT GREATEST(COALESCE((SELECT SoTiepTheo FROM SoThuTu WHERE LoaiMa=?),1),"
                +"COALESCE(MAX(CAST(SUBSTRING("+cot+",?) AS UNSIGNED)),0)+1) FROM "+bang+" WHERE "+cot+" REGEXP ?";
        return KetNoiCSDL.truyVan(conn,sql,rs -> rs.getLong(1),loai,loai.length()+1,"^"+loai+"[0-9]+$").get(0);
    }

    public static String maMoi(String loai){
        try(Connection conn=KetNoiCSDL.ketNoi()){
            long so=soTiepTheo(conn,loai);
            return loai+(so<10 ? "00" : so<100 ? "0" : "")+so;
        }catch(SQLException ex){
            throw new IllegalArgumentException("Không tạo được mã. "+ex.getMessage(),ex);
        }
    }

    public static void capNhatSoThuTu(Connection conn,String loai) throws SQLException{
        String sql="INSERT INTO SoThuTu(LoaiMa,SoTiepTheo) VALUES (?,?) ON DUPLICATE KEY UPDATE SoTiepTheo=?";
        try(PreparedStatement p=conn.prepareStatement(sql)){
            long so=soTiepTheo(conn,loai);
            p.setString(1,loai);
            p.setLong(2,so);
            p.setLong(3,so);
            p.executeUpdate();
        }
    }

    public static void loiGhi(SQLException ex){
        if(ex.getSQLState()!=null && ex.getSQLState().startsWith("08")){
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
    private java.awt.Color mauCu;
    private java.awt.Font fontCu;

    private void mo(javax.swing.JComponent trang, JButton nut){
        if(nutDangChon!=null){
            nutDangChon.setBackground(mauCu);
            nutDangChon.setFont(fontCu);
        }
        nutDangChon=nut;
        mauCu=nut.getBackground();
        fontCu=nut.getFont();
        nut.setBackground(new java.awt.Color(0x2563EB));
        nut.setFont(fontCu.deriveFont(java.awt.Font.BOLD));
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
        for(java.awt.Component c:pnlMenu.getComponents()){
            if(c instanceof JButton){
                ((JButton)c).putClientProperty("FlatLaf.style", "hoverBackground: #1E293B; borderWidth: 0; focusWidth: 0");
            }
        }
        scrMenu.getViewport().setBackground(pnlMenu.getBackground());
        scrMenu.getVerticalScrollBar().setUnitIncrement(24);
        if(nguoiDungHienTai!=null){
            lblNguoiDung.setText("Xin chào, "+nguoiDungHienTai.getTenDangNhap());
        }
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
        btnSinhVien = new javax.swing.JButton();
        btnHopDong = new javax.swing.JButton();
        btnViPham = new javax.swing.JButton();
        btnPhuongTien = new javax.swing.JButton();
        btnThietBi = new javax.swing.JButton();
        btnSuaChua = new javax.swing.JButton();
        btnDichVu = new javax.swing.JButton();
        btnDienNuoc = new javax.swing.JButton();
        btnHoaDon = new javax.swing.JButton();
        btnKhoanChi = new javax.swing.JButton();
        btnNhanVien = new javax.swing.JButton();
        btnTaiKhoan = new javax.swing.JButton();
        btnThongKe = new javax.swing.JButton();
        scrTrang = new javax.swing.JScrollPane();
        pnlNoiDung = new javax.swing.JPanel();
        lblChan = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Quản lý ký túc xá");
        setPreferredSize(new java.awt.Dimension(1280, 760));

        pnlHeader.setBackground(new java.awt.Color(15, 23, 42));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 20, 10, 20));
        pnlHeader.setLayout(new java.awt.BorderLayout());

        lblTieuDe.setText("QUẢN LÝ KÝ TÚC XÁ");
        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTieuDe.setForeground(new java.awt.Color(255, 255, 255));
        pnlHeader.add(lblTieuDe, java.awt.BorderLayout.WEST);

        lblNguoiDung.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblNguoiDung.setText("Xin chào, Quản lý");
        lblNguoiDung.setForeground(new java.awt.Color(255, 255, 255));
        pnlHeader.add(lblNguoiDung, java.awt.BorderLayout.CENTER);

        btnDangXuat.setText("Đăng xuất");
        btnDangXuat.setBackground(new java.awt.Color(220, 38, 38));
        btnDangXuat.setForeground(new java.awt.Color(255, 255, 255));
        btnDangXuat.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnDangXuat.setPreferredSize(new java.awt.Dimension(112, 36));
        btnDangXuat.addActionListener(this::btnDangXuatActionPerformed);
        pnlHeader.add(btnDangXuat, java.awt.BorderLayout.EAST);

        getContentPane().add(pnlHeader, java.awt.BorderLayout.NORTH);

        scrMenu.setPreferredSize(new java.awt.Dimension(276, 600));

        pnlMenu.setBackground(new java.awt.Color(15, 23, 42));
        pnlMenu.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 4, 8, 4));
        pnlMenu.setLayout(new java.awt.GridLayout(0, 1));

        btnToaNha.setText("Quản lý tòa nhà");
        btnToaNha.setBackground(new java.awt.Color(15, 23, 42));
        btnToaNha.setForeground(new java.awt.Color(255, 255, 255));
        btnToaNha.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnToaNha.setPreferredSize(new java.awt.Dimension(248, 39));
        btnToaNha.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnToaNha.addActionListener(this::btnToaNhaActionPerformed);
        pnlMenu.add(btnToaNha);

        btnPhong.setText("Quản lý phòng");
        btnPhong.setBackground(new java.awt.Color(15, 23, 42));
        btnPhong.setForeground(new java.awt.Color(255, 255, 255));
        btnPhong.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnPhong.setPreferredSize(new java.awt.Dimension(248, 39));
        btnPhong.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnPhong.addActionListener(this::btnPhongActionPerformed);
        pnlMenu.add(btnPhong);

        btnSinhVien.setText("Quản lý sinh viên");
        btnSinhVien.setBackground(new java.awt.Color(15, 23, 42));
        btnSinhVien.setForeground(new java.awt.Color(255, 255, 255));
        btnSinhVien.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnSinhVien.setPreferredSize(new java.awt.Dimension(248, 39));
        btnSinhVien.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnSinhVien.addActionListener(this::btnSinhVienActionPerformed);
        pnlMenu.add(btnSinhVien);

        btnHopDong.setText("Quản lý hợp đồng");
        btnHopDong.setBackground(new java.awt.Color(15, 23, 42));
        btnHopDong.setForeground(new java.awt.Color(255, 255, 255));
        btnHopDong.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnHopDong.setPreferredSize(new java.awt.Dimension(248, 39));
        btnHopDong.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnHopDong.addActionListener(this::btnHopDongActionPerformed);
        pnlMenu.add(btnHopDong);

        btnViPham.setText("Quản lý vi phạm nội quy");
        btnViPham.setBackground(new java.awt.Color(15, 23, 42));
        btnViPham.setForeground(new java.awt.Color(255, 255, 255));
        btnViPham.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnViPham.setPreferredSize(new java.awt.Dimension(248, 39));
        btnViPham.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnViPham.addActionListener(this::btnViPhamActionPerformed);
        pnlMenu.add(btnViPham);

        btnPhuongTien.setText("Quản lý phương tiện");
        btnPhuongTien.setBackground(new java.awt.Color(15, 23, 42));
        btnPhuongTien.setForeground(new java.awt.Color(255, 255, 255));
        btnPhuongTien.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnPhuongTien.setPreferredSize(new java.awt.Dimension(248, 39));
        btnPhuongTien.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnPhuongTien.addActionListener(this::btnPhuongTienActionPerformed);
        pnlMenu.add(btnPhuongTien);

        btnThietBi.setText("Quản lý thiết bị");
        btnThietBi.setBackground(new java.awt.Color(15, 23, 42));
        btnThietBi.setForeground(new java.awt.Color(255, 255, 255));
        btnThietBi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnThietBi.setPreferredSize(new java.awt.Dimension(248, 39));
        btnThietBi.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnThietBi.addActionListener(this::btnThietBiActionPerformed);
        pnlMenu.add(btnThietBi);

        btnSuaChua.setText("Quản lý yêu cầu sửa chữa");
        btnSuaChua.setBackground(new java.awt.Color(15, 23, 42));
        btnSuaChua.setForeground(new java.awt.Color(255, 255, 255));
        btnSuaChua.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnSuaChua.setPreferredSize(new java.awt.Dimension(248, 39));
        btnSuaChua.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnSuaChua.addActionListener(this::btnSuaChuaActionPerformed);
        pnlMenu.add(btnSuaChua);

        btnDichVu.setText("Quản lý dịch vụ");
        btnDichVu.setBackground(new java.awt.Color(15, 23, 42));
        btnDichVu.setForeground(new java.awt.Color(255, 255, 255));
        btnDichVu.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnDichVu.setPreferredSize(new java.awt.Dimension(248, 39));
        btnDichVu.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnDichVu.addActionListener(this::btnDichVuActionPerformed);
        pnlMenu.add(btnDichVu);

        btnDienNuoc.setText("Quản lý điện nước");
        btnDienNuoc.setBackground(new java.awt.Color(15, 23, 42));
        btnDienNuoc.setForeground(new java.awt.Color(255, 255, 255));
        btnDienNuoc.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnDienNuoc.setPreferredSize(new java.awt.Dimension(248, 39));
        btnDienNuoc.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnDienNuoc.addActionListener(this::btnDienNuocActionPerformed);
        pnlMenu.add(btnDienNuoc);

        btnHoaDon.setText("Quản lý hóa đơn và thanh toán");
        btnHoaDon.setBackground(new java.awt.Color(15, 23, 42));
        btnHoaDon.setForeground(new java.awt.Color(255, 255, 255));
        btnHoaDon.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnHoaDon.setPreferredSize(new java.awt.Dimension(248, 39));
        btnHoaDon.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnHoaDon.addActionListener(this::btnHoaDonActionPerformed);
        pnlMenu.add(btnHoaDon);

        btnKhoanChi.setText("Quản lý khoản chi");
        btnKhoanChi.setBackground(new java.awt.Color(15, 23, 42));
        btnKhoanChi.setForeground(new java.awt.Color(255, 255, 255));
        btnKhoanChi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnKhoanChi.setPreferredSize(new java.awt.Dimension(248, 39));
        btnKhoanChi.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnKhoanChi.addActionListener(this::btnKhoanChiActionPerformed);
        pnlMenu.add(btnKhoanChi);

        btnNhanVien.setText("Quản lý nhân viên");
        btnNhanVien.setBackground(new java.awt.Color(15, 23, 42));
        btnNhanVien.setForeground(new java.awt.Color(255, 255, 255));
        btnNhanVien.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnNhanVien.setPreferredSize(new java.awt.Dimension(248, 39));
        btnNhanVien.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNhanVien.addActionListener(this::btnNhanVienActionPerformed);
        pnlMenu.add(btnNhanVien);

        btnTaiKhoan.setText("Quản lý tài khoản");
        btnTaiKhoan.setBackground(new java.awt.Color(15, 23, 42));
        btnTaiKhoan.setForeground(new java.awt.Color(255, 255, 255));
        btnTaiKhoan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnTaiKhoan.setPreferredSize(new java.awt.Dimension(248, 39));
        btnTaiKhoan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnTaiKhoan.addActionListener(this::btnTaiKhoanActionPerformed);
        pnlMenu.add(btnTaiKhoan);

        btnThongKe.setText("Thống kê");
        btnThongKe.setBackground(new java.awt.Color(15, 23, 42));
        btnThongKe.setForeground(new java.awt.Color(255, 255, 255));
        btnThongKe.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnThongKe.setPreferredSize(new java.awt.Dimension(248, 39));
        btnThongKe.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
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

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDangXuat;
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
    private javax.swing.JButton btnViPham;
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
