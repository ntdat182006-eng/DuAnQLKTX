/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package vuvietdung;

import java.util.Locale;
import javax.swing.table.DefaultTableCellRenderer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import btnhom.KetNoiCSDL;
import btnhom.TrangChu;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import static vuvietdung.QuanLyDangKyDichVu.dsDangKyDV;

/**
 *
 * @author Administrator
 */
public class QuanLyDichVu extends javax.swing.JPanel {
    private boolean khop(Object[] dong, int cot, String tuKhoa){
        for(int i=0;i<dong.length;i++){
            if(cot>=0 && cot!=i){
                continue;
            }
            String giaTri=dong[i].toString().toLowerCase(Locale.ROOT);
            if(giaTri.contains(tuKhoa)){
                return true;
            }
            if(giaTri.endsWith(" vnđ") && giaTri.replace(".", "").contains(tuKhoa)){
                return true;
            }
        }
        return false;
    }
    private String tien(long n){
        return String.format(Locale.forLanguageTag("vi-VN"), "%,d VNĐ", n);
    }
    private boolean xacNhan(java.awt.Component cha, String cauHoi){
        return JOptionPane.showConfirmDialog(cha, cauHoi, "Xác nhận",
                JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
    }

    private static void kiemTra(boolean dung, String loi){
        if(!dung){
            throw new IllegalArgumentException(loi);
        }
    }
    private static boolean trungTen(String a,String b){
        return a.trim().replaceAll("\\s+"," ").equalsIgnoreCase(b.trim().replaceAll("\\s+"," "));
    }
    private static String nhap(String s, String ten){
        kiemTra(s!=null && !s.isBlank(), "Vui lòng nhập "+ten);
        return s.trim();
    }
    private static long so(String s, String ten){
        try{
            long n=Long.parseLong(s);
            kiemTra(n>=0, ten+" không được âm.");
            return n;
        } catch (NumberFormatException e){
            throw new IllegalArgumentException(ten+" cần là số nguyên hợp lệ.");
        }
    }

    private static DichVu docDichVu(ResultSet rs) throws SQLException{
        DichVu x= new DichVu(rs.getString("MaDV"), rs.getString("TenDV"),
                rs.getLong("DonGia"), rs.getString("TrangThai"));
        return x;
    }

    public static java.util.List<DichVu> dsDichVu(){
        return KetNoiCSDL.truyVan("SELECT * FROM DichVu ORDER BY MaDV", QuanLyDichVu::docDichVu);
    }

    public static DichVu timDichVu(String ma){
        return KetNoiCSDL.timMot("SELECT * FROM DichVu WHERE MaDV=?", QuanLyDichVu::docDichVu, ma);
    }

    private void lamMoi(){
        txtTenDV.setText("");
        txtDonGia.setText("");
        if(cboTrangThai.getItemCount()>0){
            cboTrangThai.setSelectedIndex(0);
        }

        txtTim.setText("");
        hienThi();
    }
    private final java.util.List<DichVu> dichVuHienThi = new java.util.ArrayList<>();

    private void hienThi(){
        DefaultTableModel model= (DefaultTableModel) tblDichVu.getModel();
        model.setRowCount(0);
        dichVuHienThi.clear();
        String tuKhoa=txtTim.getText().trim().toLowerCase(java.util.Locale.ROOT);
        int cot=cboTieuChi.getSelectedIndex()-1;
        for(DichVu x:dsDichVu()){
            Object[] dong= { x.getTenDV(), tien(x.getDonGia()), x.getTrangThai() };
            if(khop(dong, cot, tuKhoa)){
                dichVuHienThi.add(x);
                model.addRow(dong);
            }
        }
        lblSoDong.setText("Số dòng: "+model.getRowCount());
    }
    private DichVu daChon(){
        int dong=tblDichVu.getSelectedRow();
        kiemTra(dong>=0, "Hãy chọn một dòng trong bảng.");
        DichVu banGhi=timDichVu(dichVuHienThi.get(tblDichVu.convertRowIndexToModel(dong)).getMaDV());
        kiemTra(banGhi!=null, "Bản ghi không còn tồn tại. Hãy làm mới danh sách.");
        return banGhi;
    }
    private void kiemTraLuu(DichVu x, DichVu cu){
        if(cu==null){
            kiemTra(timDichVu(x.getMaDV())==null, "Mã đã tồn tại.");
        } else{
            kiemTra(x.getMaDV().equals(cu.getMaDV()), "Không đổi mã đã chọn.");
        }
        for(DichVu dv:dsDichVu()){
            kiemTra((cu!=null && dv.getMaDV().equalsIgnoreCase(cu.getMaDV())) || !trungTen(dv.getTenDV(),x.getTenDV()), "Tên dịch vụ đã tồn tại.");
        }
    }

    private void sauKhiLuu(DichVu x){
        lamMoi();
        lblSoDong.setText("Đã lưu "+x.getTenDV()+"   •   "+lblSoDong.getText());
    }

    /**
     * Creates new form QuanLyDichVu
     */
    public QuanLyDichVu(){
        initComponents();
        tblDichVu.getTableHeader().setFont(tblDichVu.getFont().deriveFont(java.awt.Font.BOLD, 13f));
        tblDichVu.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 34));
        DefaultTableCellRenderer phai= new DefaultTableCellRenderer();
        phai.setHorizontalAlignment(SwingConstants.RIGHT);
        tblDichVu.getColumnModel().getColumn(1).setCellRenderer(phai);
        lamMoi();
    }

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        try{
            String madv=TrangChu.maMoi("DV"),
                   tendv=nhap(txtTenDV.getText().trim(), "Tên dịch vụ");
            long dongia=so(txtDonGia.getText().trim(), "Đơn giá");
            String trangthai=nhap((String) cboTrangThai.getSelectedItem(), "Trạng thái");
            DichVu x= new DichVu(madv, tendv, dongia, trangthai);
            kiemTraLuu(x, null);

            String sql="INSERT INTO DichVu (MaDV,TenDV,DonGia,TrangThai) VALUES (?,?,?,?)";
            try(Connection conn=KetNoiCSDL.ketNoi()){
                conn.setAutoCommit(false);
                try{
                    try(PreparedStatement prest=conn.prepareStatement(sql)){
                        prest.setString(1,x.getMaDV());
                        prest.setString(2,x.getTenDV());
                        prest.setLong(3,x.getDonGia());
                        prest.setString(4,x.getTrangThai());
                        if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                    }
                    TrangChu.capNhatSoThuTu(conn,"DV");
                    conn.commit();
                }catch(SQLException | RuntimeException ex){
                    conn.rollback();
                    throw ex;
                }
            }catch(SQLException ex){
                TrangChu.loiGhi(ex);
            }
            sauKhiLuu(x);
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        try{
            DichVu cu=daChon();
            String madv=cu.getMaDV(),
                   tendv=nhap(txtTenDV.getText().trim(), "Tên dịch vụ");
            long dongia=so(txtDonGia.getText().trim(), "Đơn giá");
            String trangthai=nhap((String) cboTrangThai.getSelectedItem(), "Trạng thái");
            DichVu x= new DichVu(madv, tendv, dongia, trangthai);
            kiemTraLuu(x, cu);

            String sql="UPDATE DichVu SET TenDV=?,DonGia=?,TrangThai=? WHERE MaDV=?";
            try(Connection conn=KetNoiCSDL.ketNoi();
                PreparedStatement prest=conn.prepareStatement(sql)){
                prest.setString(1,x.getTenDV());
                prest.setLong(2,x.getDonGia());
                prest.setString(3,x.getTrangThai());
                prest.setString(4,x.getMaDV());
                if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
            }catch(SQLException ex){
                TrangChu.loiGhi(ex);
            }
            sauKhiLuu(x);
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        try{
            DichVu x=daChon();
            for(DangKyDichVu item:dsDangKyDV()){
                kiemTra(!item.getMaDV().equals(x.getMaDV()), "Đã có đăng ký dịch vụ "+x.getTenDV());
            }
            if(!xacNhan(this, "Xóa dịch vụ "+x.getTenDV()+"?")){
                return;
            }
            String sql="DELETE FROM DichVu WHERE MaDV=?";
            try(Connection conn=KetNoiCSDL.ketNoi();
                PreparedStatement prest=conn.prepareStatement(sql)){
                prest.setString(1,x.getMaDV());
                if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
            }catch(SQLException ex){
                TrangChu.loiGhi(ex);
            }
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


    private void tblDichVuMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblDichVuMouseClicked
        int k=tblDichVu.getSelectedRow();
        if(k<0){
            return;
        }
        txtTenDV.setText(tblDichVu.getValueAt(k, 0)+"");
        txtDonGia.setText(tblDichVu.getValueAt(k, 1).toString().replace(".", "").replace(" VNĐ", ""));
        cboTrangThai.setSelectedItem(tblDichVu.getValueAt(k, 2));
    }//GEN-LAST:event_tblDichVuMouseClicked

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
        pnlTenDV = new javax.swing.JPanel();
        lblTenDV = new javax.swing.JLabel();
        txtTenDV = new javax.swing.JTextField();
        pnlDonGia = new javax.swing.JPanel();
        lblDonGia = new javax.swing.JLabel();
        txtDonGia = new javax.swing.JTextField();
        pnlTrangThai = new javax.swing.JPanel();
        lblTrangThai = new javax.swing.JLabel();
        cboTrangThai = new javax.swing.JComboBox<String>();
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
        scrDichVu = new javax.swing.JScrollPane();
        tblDichVu = new javax.swing.JTable();
        lblSoDong = new javax.swing.JLabel();

        setBackground(new java.awt.Color(0xF1F5F9));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 12, 18));
        setLayout(new java.awt.BorderLayout(10, 10));
        pnlDau.setBackground(new java.awt.Color(0xF1F5F9));
        pnlDau.setLayout(new java.awt.BorderLayout(8, 8));
        lblTieuDe.setText("Danh mục dịch vụ");
        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblTieuDe.setForeground(new java.awt.Color(0x0F172A));
        pnlDau.add(lblTieuDe, java.awt.BorderLayout.NORTH);
        pnlNhapLieu.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNhapLieu.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 8, 12));
        pnlNhapLieu.setLayout(new java.awt.GridLayout(0, 3, 10, 10));
        pnlTenDV.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTenDV.setLayout(new java.awt.BorderLayout(3, 3));
        lblTenDV.setText("Tên dịch vụ");
        lblTenDV.setForeground(new java.awt.Color(0x475569));
        pnlTenDV.add(lblTenDV, java.awt.BorderLayout.NORTH);
        txtTenDV.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlTenDV.add(txtTenDV, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlTenDV);
        pnlDonGia.setBackground(new java.awt.Color(0xFFFFFF));
        pnlDonGia.setLayout(new java.awt.BorderLayout(3, 3));
        lblDonGia.setText("Đơn giá");
        lblDonGia.setForeground(new java.awt.Color(0x475569));
        pnlDonGia.add(lblDonGia, java.awt.BorderLayout.NORTH);
        txtDonGia.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlDonGia.add(txtDonGia, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlDonGia);
        pnlTrangThai.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTrangThai.setLayout(new java.awt.BorderLayout(3, 3));
        lblTrangThai.setText("Trạng thái");
        lblTrangThai.setForeground(new java.awt.Color(0x475569));
        pnlTrangThai.add(lblTrangThai, java.awt.BorderLayout.NORTH);
        cboTrangThai.setPreferredSize(new java.awt.Dimension(170, 35));
        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Hoạt động", "Ngừng hoạt động" }));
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
        pnlTim.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTim.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 6, 0, 6));
        pnlTim.setLayout(new java.awt.BorderLayout(8, 8));
        lblTim.setText("Tìm theo");
        pnlTim.add(lblTim, java.awt.BorderLayout.WEST);
        cboTieuChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Tên dịch vụ", "Đơn giá", "Trạng thái" }));
        pnlTim.add(cboTieuChi, java.awt.BorderLayout.CENTER);
        txtTim.setPreferredSize(new java.awt.Dimension(290, 34));
        pnlTim.add(txtTim, java.awt.BorderLayout.EAST);
        pnlThaoTac.add(pnlTim);
        pnlDau.add(pnlThaoTac, java.awt.BorderLayout.SOUTH);
        add(pnlDau, java.awt.BorderLayout.NORTH);
        tblDichVu.setBackground(new java.awt.Color(0xFFFFFF));
        tblDichVu.setForeground(new java.awt.Color(0x1E293B));
        tblDichVu.setSelectionBackground(new java.awt.Color(0xDBEAFE));
        tblDichVu.setSelectionForeground(new java.awt.Color(0x1E3A8A));
        tblDichVu.setGridColor(new java.awt.Color(0xE2E8F0));
        tblDichVu.setRowHeight(30);
        tblDichVu.setModel(new javax.swing.table.DefaultTableModel(new Object[0][],
                new String[] { "Tên dịch vụ", "Đơn giá", "Trạng thái" }) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblDichVu.setAutoCreateRowSorter(true);
        tblDichVu.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tblDichVu.setFillsViewportHeight(true);
        tblDichVu.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblDichVu.getTableHeader().setReorderingAllowed(false);
        tblDichVu.getColumnModel().getColumn(0).setPreferredWidth(412);
        tblDichVu.getColumnModel().getColumn(1).setPreferredWidth(280);
        tblDichVu.getColumnModel().getColumn(2).setPreferredWidth(308);
        tblDichVu.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblDichVuMouseClicked(evt);
            }
        });
        scrDichVu.setViewportView(tblDichVu);
        add(scrDichVu, java.awt.BorderLayout.CENTER);
        lblSoDong.setText("Danh sách");
        lblSoDong.setForeground(new java.awt.Color(0x475569));
        add(lblSoDong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlDau;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JPanel pnlNhapLieu;
    private javax.swing.JPanel pnlTenDV;
    private javax.swing.JLabel lblTenDV;
    private javax.swing.JTextField txtTenDV;
    private javax.swing.JPanel pnlDonGia;
    private javax.swing.JLabel lblDonGia;
    private javax.swing.JTextField txtDonGia;
    private javax.swing.JPanel pnlTrangThai;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JComboBox<String> cboTrangThai;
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
    private javax.swing.JScrollPane scrDichVu;
    private javax.swing.JTable tblDichVu;
    private javax.swing.JLabel lblSoDong;
    // End of variables declaration//GEN-END:variables
}
