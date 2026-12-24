/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package nguyenthanhdat;

import java.util.Locale;
import chuducanh.HopDong;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import btnhom.KetNoiCSDL;
import btnhom.TrangChu;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import static chuducanh.QuanLyHopDong.dsHopDong;
import static nguyenthanhdat.QuanLyPhong.dsPhong;
import static nguyenthanhdat.QuanLySinhVien.timSinhVien;

/**
 *
 * @author Administrator
 */
public class QuanLyToaNha extends javax.swing.JPanel {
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
    private boolean xacNhan(java.awt.Component cha, String cauHoi){
        return JOptionPane.showConfirmDialog(cha, cauHoi, "Xác nhận",
                JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
    }

    private static void kiemTra(boolean dung, String loi){
        if(!dung){
            throw new IllegalArgumentException(loi);
        }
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
    private static int soDuong(String s, String ten){
        long n=so(s, ten);
        kiemTra(n>0 && n<=Integer.MAX_VALUE, ten+" phải là số nguyên dương trong phạm vi int.");
        return (int) n;
    }
    private static void kiemTraGioiTinh(SinhVien sv, ToaNha toa){
        kiemTra(sv.getGioiTinh().equalsIgnoreCase(toa.getGhiChu()),
                toa.getTenToa()+" chỉ dành cho sinh viên "+toa.getGhiChu()+".");
    }

    private static ToaNha docToaNha(ResultSet rs) throws SQLException{
        ToaNha x= new ToaNha(rs.getString("MaToa"), rs.getString("TenToa"),
                rs.getInt("SoTang"), rs.getString("GhiChu"));
        return x;
    }

    public static java.util.List<ToaNha> dsToaNha(){
        return KetNoiCSDL.truyVan("SELECT * FROM ToaNha ORDER BY MaToa", QuanLyToaNha::docToaNha);
    }

    public static ToaNha timToaNha(String ma){
        return KetNoiCSDL.timMot("SELECT * FROM ToaNha WHERE MaToa=?", QuanLyToaNha::docToaNha, ma);
    }

    private void lamMoi(){
        txtTenToa.setText("");
        txtSoTang.setText("");
        cboGhiChu.setSelectedIndex(0);
        txtTim.setText("");
        hienThi();
    }
    private void hienThi(){
        DefaultTableModel model= (DefaultTableModel) tblToaNha.getModel();
        model.setRowCount(0);
        String tuKhoa=txtTim.getText().trim().toLowerCase(java.util.Locale.ROOT);
        int cot=cboTieuChi.getSelectedIndex()-1;
        for(ToaNha x:dsToaNha()){
            Object[] dong= { x.getTenToa(), x.getSoTang(), x.getGhiChu() };
            if(khop(dong, cot, tuKhoa)){
                model.addRow(dong);
            }
        }
        lblSoDong.setText("Số dòng: "+model.getRowCount());
    }
    private ToaNha daChon(){
        int dong=tblToaNha.getSelectedRow();
        kiemTra(dong>=0, "Hãy chọn một dòng trong bảng.");
        ToaNha banGhi=timTheoTenToa(tblToaNha.getValueAt(dong, 0).toString());
        kiemTra(banGhi!=null, "Bản ghi không còn tồn tại. Hãy làm mới danh sách.");
        return banGhi;
    }
    private void kiemTraLuu(ToaNha x, ToaNha cu){
        String kyhieu=kyHieuToa(x.getTenToa());
        for(ToaNha t:dsToaNha()){
            kiemTra((cu!=null && t.getMaToa().equalsIgnoreCase(cu.getMaToa())) || !kyHieuToa(t.getTenToa()).equalsIgnoreCase(kyhieu),"Ký hiệu tòa đã tồn tại.");
        }
        ToaNha trung=timTheoTenToa(x.getTenToa());
        kiemTra(trung==null || (cu!=null && cu.getMaToa().equalsIgnoreCase(trung.getMaToa())), "Tên tòa đã tồn tại.");
        if(cu==null){
            kiemTra(timToaNha(x.getMaToa())==null, "Mã đã tồn tại.");
        } else{
            kiemTra(x.getMaToa().equals(cu.getMaToa()), "Không đổi mã đã chọn.");
        }
        for(Phong p:dsPhong()){
            if(p.getMaToa().equals(x.getMaToa())){
                kiemTraGioiTinhPhong(p,x);
                kiemTra(p.getTang()<=x.getSoTang(), "Đã có phòng ở tầng cao hơn.");
            }
        }
    }

    private void sauKhiLuu(ToaNha x){
        lamMoi();
        lblSoDong.setText("Đã lưu "+x.getTenToa()+"   •   "+lblSoDong.getText());
    }

    /**
     * Creates new form QuanLyToaNha
     */
    public QuanLyToaNha(){
        initComponents();
        tblToaNha.getTableHeader().setFont(tblToaNha.getFont().deriveFont(java.awt.Font.BOLD, 13f));
        tblToaNha.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 34));
        lamMoi();
    }

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        try{
            String matoa=TrangChu.maMoi("TOA"),
                   tentoa=nhap(txtTenToa.getText().trim(), "Tên tòa");
            int sotang=soDuong(txtSoTang.getText().trim(), "Số tầng");
            String ghichu=(String) cboGhiChu.getSelectedItem();
            ToaNha x= new ToaNha(matoa, tentoa, sotang, ghichu);
            kiemTraLuu(x, null);

            String sql="INSERT INTO ToaNha (MaToa,TenToa,SoTang,GhiChu) VALUES (?,?,?,?)";
            try(Connection conn=KetNoiCSDL.ketNoi()){
                conn.setAutoCommit(false);
                try{
                    try(PreparedStatement prest=conn.prepareStatement(sql)){
                        prest.setString(1,x.getMaToa());
                        prest.setString(2,x.getTenToa());
                        prest.setInt(3,x.getSoTang());
                        prest.setString(4,x.getGhiChu());
                        if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                    }
                    TrangChu.capNhatSoThuTu(conn,"TOA");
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
            ToaNha cu=daChon();
            String matoa=cu.getMaToa(),
                   tentoa=nhap(txtTenToa.getText().trim(), "Tên tòa");
            int sotang=soDuong(txtSoTang.getText().trim(), "Số tầng");
            String ghichu=(String) cboGhiChu.getSelectedItem();
            ToaNha x= new ToaNha(matoa, tentoa, sotang, ghichu);
            kiemTraLuu(x, cu);

            String sql="UPDATE ToaNha SET TenToa=?,SoTang=?,GhiChu=? WHERE MaToa=?";
            try(Connection conn=KetNoiCSDL.ketNoi();
                PreparedStatement prest=conn.prepareStatement(sql)){
                prest.setString(1,x.getTenToa());
                prest.setInt(2,x.getSoTang());
                prest.setString(3,x.getGhiChu());
                prest.setString(4,x.getMaToa());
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
            ToaNha x=daChon();
            for(Phong item:dsPhong()){
                kiemTra(!item.getMaToa().equals(x.getMaToa()), "Còn dữ liệu liên quan: Tên tòa "+x.getTenToa());
            }
            if(!xacNhan(this, "Xóa "+x.getTenToa()+"?")){
                return;
            }
            String sql="DELETE FROM ToaNha WHERE MaToa=?";
            try(Connection conn=KetNoiCSDL.ketNoi();
                PreparedStatement prest=conn.prepareStatement(sql)){
                prest.setString(1,x.getMaToa());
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


    private void tblToaNhaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblToaNhaMouseClicked
        int k=tblToaNha.getSelectedRow();
        if(k<0){
            return;
        }
        txtTenToa.setText(tblToaNha.getValueAt(k, 0)+"");
        txtSoTang.setText(tblToaNha.getValueAt(k, 1)+"");
        cboGhiChu.setSelectedItem(tblToaNha.getValueAt(k, 2));
    }//GEN-LAST:event_tblToaNhaMouseClicked

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlGhiChu = new javax.swing.JPanel();
        lblGhiChu = new javax.swing.JLabel();
        cboGhiChu = new javax.swing.JComboBox<String>();
        pnlDau = new javax.swing.JPanel();
        lblTieuDe = new javax.swing.JLabel();
        pnlNhapLieu = new javax.swing.JPanel();
        pnlTenToa = new javax.swing.JPanel();
        lblTenToa = new javax.swing.JLabel();
        txtTenToa = new javax.swing.JTextField();
        pnlSoTang = new javax.swing.JPanel();
        lblSoTang = new javax.swing.JLabel();
        txtSoTang = new javax.swing.JTextField();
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
        scrToaNha = new javax.swing.JScrollPane();
        tblToaNha = new javax.swing.JTable();
        lblSoDong = new javax.swing.JLabel();

        setBackground(new java.awt.Color(0xF1F5F9));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 12, 18));
        setLayout(new java.awt.BorderLayout(10, 10));
        pnlDau.setBackground(new java.awt.Color(0xF1F5F9));
        pnlDau.setLayout(new java.awt.BorderLayout(8, 8));
        lblTieuDe.setText("Quản lý tòa nhà");
        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblTieuDe.setForeground(new java.awt.Color(0x0F172A));
        pnlDau.add(lblTieuDe, java.awt.BorderLayout.NORTH);
        pnlNhapLieu.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNhapLieu.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 8, 12));
        pnlNhapLieu.setLayout(new java.awt.GridLayout(0, 3, 10, 10));
        pnlTenToa.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTenToa.setLayout(new java.awt.BorderLayout(3, 3));
        lblTenToa.setText("Tên tòa");
        lblTenToa.setForeground(new java.awt.Color(0x475569));
        pnlTenToa.add(lblTenToa, java.awt.BorderLayout.NORTH);
        txtTenToa.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlTenToa.add(txtTenToa, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlTenToa);
        pnlSoTang.setBackground(new java.awt.Color(0xFFFFFF));
        pnlSoTang.setLayout(new java.awt.BorderLayout(3, 3));
        lblSoTang.setText("Số tầng");
        lblSoTang.setForeground(new java.awt.Color(0x475569));
        pnlSoTang.add(lblSoTang, java.awt.BorderLayout.NORTH);
        txtSoTang.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlSoTang.add(txtSoTang, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlSoTang);
        pnlGhiChu.setBackground(new java.awt.Color(0xFFFFFF));
        pnlGhiChu.setLayout(new java.awt.BorderLayout(3, 3));
        lblGhiChu.setText("Ghi chú");
        lblGhiChu.setForeground(new java.awt.Color(0x475569));
        pnlGhiChu.add(lblGhiChu, java.awt.BorderLayout.NORTH);
        cboGhiChu.setPreferredSize(new java.awt.Dimension(170, 35));
        cboGhiChu.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Nam", "Nữ" }));
        pnlGhiChu.add(cboGhiChu, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlGhiChu);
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
        cboTieuChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Tên tòa", "Số tầng", "Ghi chú" }));
        pnlTim.add(cboTieuChi, java.awt.BorderLayout.CENTER);
        txtTim.setPreferredSize(new java.awt.Dimension(290, 34));
        pnlTim.add(txtTim, java.awt.BorderLayout.EAST);
        pnlThaoTac.add(pnlTim);
        pnlDau.add(pnlThaoTac, java.awt.BorderLayout.SOUTH);
        add(pnlDau, java.awt.BorderLayout.NORTH);
        tblToaNha.setBackground(new java.awt.Color(0xFFFFFF));
        tblToaNha.setForeground(new java.awt.Color(0x1E293B));
        tblToaNha.setSelectionBackground(new java.awt.Color(0xDBEAFE));
        tblToaNha.setSelectionForeground(new java.awt.Color(0x1E3A8A));
        tblToaNha.setGridColor(new java.awt.Color(0xE2E8F0));
        tblToaNha.setRowHeight(30);
        tblToaNha.setModel(new javax.swing.table.DefaultTableModel(new Object[0][],
                new String[] { "Tên tòa", "Số tầng", "Ghi chú" }) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblToaNha.setAutoCreateRowSorter(true);
        tblToaNha.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tblToaNha.setFillsViewportHeight(true);
        tblToaNha.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblToaNha.getTableHeader().setReorderingAllowed(false);
        tblToaNha.getColumnModel().getColumn(0).setPreferredWidth(360);
        tblToaNha.getColumnModel().getColumn(1).setPreferredWidth(280);
        tblToaNha.getColumnModel().getColumn(2).setPreferredWidth(360);
        tblToaNha.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblToaNhaMouseClicked(evt);
            }
        });
        scrToaNha.setViewportView(tblToaNha);
        add(scrToaNha, java.awt.BorderLayout.CENTER);
        lblSoDong.setText("Danh sách");
        lblSoDong.setForeground(new java.awt.Color(0x475569));
        add(lblSoDong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlGhiChu;
    private javax.swing.JLabel lblGhiChu;
    private javax.swing.JComboBox<String> cboGhiChu;
    private javax.swing.JPanel pnlDau;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JPanel pnlNhapLieu;
    private javax.swing.JPanel pnlTenToa;
    private javax.swing.JLabel lblTenToa;
    private javax.swing.JTextField txtTenToa;
    private javax.swing.JPanel pnlSoTang;
    private javax.swing.JLabel lblSoTang;
    private javax.swing.JTextField txtSoTang;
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
    private javax.swing.JScrollPane scrToaNha;
    private javax.swing.JTable tblToaNha;
    private javax.swing.JLabel lblSoDong;
    // End of variables declaration//GEN-END:variables

    public static String kyHieuToa(String ten){
        return ten.trim().replaceFirst("(?iu)^(tòa|toà|toa)\\s+(nhà\\s+)?","").trim();
    }

    public static void kiemTraGioiTinhPhong(Phong p, ToaNha toa){
        for(HopDong h:dsHopDong()){
            if(h.getMaPhong().equals(p.getMaPhong()) && HopDong.HIEU_LUC.equals(h.getTrangThai())){
                kiemTraGioiTinh(timSinhVien(h.getMaSV()),toa);
            }
        }
    }

    public static ToaNha timTheoTenToa(String ten){
        return KetNoiCSDL.timMot("SELECT * FROM ToaNha WHERE TenToa=?",QuanLyToaNha::docToaNha,ten);
    }
}
