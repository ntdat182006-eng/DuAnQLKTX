/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package vuvietdung;

import java.util.Locale;
import nguyenthanhdat.Phong;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import btnhom.KetNoiCSDL;
import btnhom.TrangChu;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import static nguyenthanhdat.QuanLyPhong.dsPhong;
import static vuvietdung.QuanLyYeuCauSuaChua.dsSuaChua;

/**
 *
 * @author Administrator
 */
public class QuanLyThietBi extends javax.swing.JPanel {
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
    private static int soDuong(String s, String ten){
        long n=so(s, ten);
        kiemTra(n>0 && n<=Integer.MAX_VALUE, ten+" phải là số nguyên dương trong phạm vi int.");
        return (int) n;
    }

    private static ThietBi docThietBi(ResultSet rs) throws SQLException{
        ThietBi x= new ThietBi(rs.getString("MaTB"), rs.getString("TenTB"),
                rs.getString("MaPhong"), rs.getInt("SoLuong"),
                rs.getString("TinhTrang"));
        return x;
    }

    public static java.util.List<ThietBi> dsThietBi(){
        return KetNoiCSDL.truyVan("SELECT * FROM ThietBi ORDER BY MaTB", QuanLyThietBi::docThietBi);
    }

    public static ThietBi timThietBi(String ma){
        return KetNoiCSDL.timMot("SELECT * FROM ThietBi WHERE MaTB=?", QuanLyThietBi::docThietBi, ma);
    }

    public static void dongBoThietBi(Connection conn,String ma) throws SQLException{
        String sql="UPDATE ThietBi SET TinhTrang=CASE "
                +"WHEN EXISTS(SELECT 1 FROM YeuCauSuaChua WHERE MaTB=? AND TrangThai='Đang sửa') THEN 'Đang sửa' "
                +"WHEN EXISTS(SELECT 1 FROM YeuCauSuaChua WHERE MaTB=? AND TrangThai='Chờ xử lý') THEN 'Hỏng' "
                +"ELSE 'Tốt' END WHERE MaTB=?";
        try(PreparedStatement p=conn.prepareStatement(sql)){
            for(int i=1;i<=3;i++) p.setString(i,ma);
            p.executeUpdate();
        }
    }

    private void lamMoi(){
        txtMaTB.setText(TrangChu.maMoi("TB"));
        txtTenTB.setText("");
        if(cboMaPhong.getItemCount()>0){
            cboMaPhong.setSelectedIndex(0);
        }
        txtSoLuong.setText("");
        if(cboTinhTrang.getItemCount()>0){
            cboTinhTrang.setSelectedIndex(0);
        }

        txtTim.setText("");
        hienThi();
    }
    private void hienThi(){
        DefaultTableModel model= (DefaultTableModel) tblThietBi.getModel();
        model.setRowCount(0);
        String tuKhoa=txtTim.getText().trim().toLowerCase(java.util.Locale.ROOT);
        int cot=cboTieuChi.getSelectedIndex()-1;
        for(ThietBi x:dsThietBi()){
            Object[] dong= { x.getMaTB(), x.getTenTB(), x.getMaPhong(), x.getSoLuong(), x.getTinhTrang() };
            if(khop(dong, cot, tuKhoa)){
                model.addRow(dong);
            }
        }
        lblSoDong.setText("Số dòng: "+model.getRowCount());
    }
    private ThietBi daChon(){
        int dong=tblThietBi.getSelectedRow();
        kiemTra(dong>=0, "Hãy chọn một dòng trong bảng.");
        ThietBi banGhi=timThietBi(tblThietBi.getValueAt(dong, 0).toString());
        kiemTra(banGhi!=null, "Bản ghi không còn tồn tại. Hãy làm mới danh sách.");
        return banGhi;
    }
    private void kiemTraLuu(ThietBi x, ThietBi cu){
        if(cu==null){
            kiemTra(timThietBi(x.getMaTB())==null, "Mã đã tồn tại.");
        } else{
            kiemTra(x.getMaTB().equals(cu.getMaTB()), "Không đổi mã đã chọn.");
        }
        String tinhtrang=tinhTrangTB(x.getMaTB());
        kiemTra(tinhtrang.equals("Tốt") || tinhtrang.equals(x.getTinhTrang()), "Thiết bị còn sự cố: "+tinhtrang);
        for(ThietBi tb:dsThietBi()){
            if((cu==null || !tb.getMaTB().equalsIgnoreCase(cu.getMaTB())) && tb.getMaPhong().equals(x.getMaPhong()) && tb.getTinhTrang().equals(x.getTinhTrang())){
                kiemTra(!trungTen(tb.getTenTB(),x.getTenTB()),"Đã có thiết bị cùng tên và tình trạng trong phòng. Hãy sửa số lượng.");
            }
        }
    }

    private void sauKhiLuu(ThietBi x){
        lamMoi();
        lblSoDong.setText("Đã lưu "+x.getMaTB()+"   •   "+lblSoDong.getText());
    }

    /**
     * Creates new form QuanLyThietBi
     */
    public QuanLyThietBi(){
        initComponents();
        for(Phong item:dsPhong()){
            cboMaPhong.addItem(item.getMaPhong());
        }
        tblThietBi.getTableHeader().setFont(tblThietBi.getFont().deriveFont(java.awt.Font.BOLD, 13f));
        tblThietBi.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 34));
        lamMoi();
    }

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        try{
            String matb=TrangChu.maMoi("TB"),
                   tentb=nhap(txtTenTB.getText().trim(), "Tên thiết bị"),
                   maphong=nhap((String) cboMaPhong.getSelectedItem(), "Tên phòng");
            int soluong=soDuong(txtSoLuong.getText().trim(), "Số lượng");
            String tinhtrang=nhap((String) cboTinhTrang.getSelectedItem(), "Tình trạng");
            ThietBi x= new ThietBi(matb, tentb, maphong, soluong, tinhtrang);
            kiemTraLuu(x, null);

            String sql="INSERT INTO ThietBi (MaTB,TenTB,MaPhong,SoLuong,TinhTrang) VALUES (?,?,?,?,?)";
            try(Connection conn=KetNoiCSDL.ketNoi()){
                conn.setAutoCommit(false);
                try{
                    try(PreparedStatement prest=conn.prepareStatement(sql)){
                        prest.setString(1,x.getMaTB());
                        prest.setString(2,x.getTenTB());
                        prest.setString(3,x.getMaPhong());
                        prest.setInt(4,x.getSoLuong());
                        prest.setString(5,x.getTinhTrang());
                        if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                    }
                    TrangChu.capNhatSoThuTu(conn,"TB");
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
            ThietBi cu=daChon();
            String matb=nhap(txtMaTB.getText().trim(), "Mã thiết bị"),
                   tentb=nhap(txtTenTB.getText().trim(), "Tên thiết bị"),
                   maphong=nhap((String) cboMaPhong.getSelectedItem(), "Tên phòng");
            int soluong=soDuong(txtSoLuong.getText().trim(), "Số lượng");
            String tinhtrang=nhap((String) cboTinhTrang.getSelectedItem(), "Tình trạng");
            ThietBi x= new ThietBi(matb, tentb, maphong, soluong, tinhtrang);
            kiemTraLuu(x, cu);

            String sql="UPDATE ThietBi SET TenTB=?,MaPhong=?,SoLuong=?,TinhTrang=? WHERE MaTB=?";
            try(Connection conn=KetNoiCSDL.ketNoi();
                PreparedStatement prest=conn.prepareStatement(sql)){
                prest.setString(1,x.getTenTB());
                prest.setString(2,x.getMaPhong());
                prest.setInt(3,x.getSoLuong());
                prest.setString(4,x.getTinhTrang());
                prest.setString(5,x.getMaTB());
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
            ThietBi x=daChon();
            for(YeuCauSuaChua item:dsSuaChua()){
                kiemTra(!item.getMaTB().equals(x.getMaTB()), "Còn dữ liệu liên quan: Mã thiết bị "+x.getMaTB());
            }
            if(!xacNhan(this, "Xóa "+x.getMaTB()+"?")){
                return;
            }
            String sql="DELETE FROM ThietBi WHERE MaTB=?";
            try(Connection conn=KetNoiCSDL.ketNoi();
                PreparedStatement prest=conn.prepareStatement(sql)){
                prest.setString(1,x.getMaTB());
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

    private void tblThietBiMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblThietBiMouseClicked
        int k=tblThietBi.getSelectedRow();
        if(k<0){
            return;
        }
        txtMaTB.setText(tblThietBi.getValueAt(k, 0)+"");
        txtTenTB.setText(tblThietBi.getValueAt(k, 1)+"");
        cboMaPhong.setSelectedItem(tblThietBi.getValueAt(k, 2));
        txtSoLuong.setText(tblThietBi.getValueAt(k, 3)+"");
        cboTinhTrang.setSelectedItem(tblThietBi.getValueAt(k, 4));
    }//GEN-LAST:event_tblThietBiMouseClicked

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
        pnlMaTB = new javax.swing.JPanel();
        lblMaTB = new javax.swing.JLabel();
        txtMaTB = new javax.swing.JTextField();
        pnlTenTB = new javax.swing.JPanel();
        lblTenTB = new javax.swing.JLabel();
        txtTenTB = new javax.swing.JTextField();
        pnlMaPhong = new javax.swing.JPanel();
        lblMaPhong = new javax.swing.JLabel();
        cboMaPhong = new javax.swing.JComboBox<String>();
        pnlSoLuong = new javax.swing.JPanel();
        lblSoLuong = new javax.swing.JLabel();
        txtSoLuong = new javax.swing.JTextField();
        pnlTinhTrang = new javax.swing.JPanel();
        lblTinhTrang = new javax.swing.JLabel();
        cboTinhTrang = new javax.swing.JComboBox<String>();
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
        scrThietBi = new javax.swing.JScrollPane();
        tblThietBi = new javax.swing.JTable();
        lblSoDong = new javax.swing.JLabel();

        setBackground(new java.awt.Color(0xF1F5F9));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 12, 18));
        setLayout(new java.awt.BorderLayout(10, 10));
        pnlDau.setBackground(new java.awt.Color(0xF1F5F9));
        pnlDau.setLayout(new java.awt.BorderLayout(8, 8));
        lblTieuDe.setText("Quản lý thiết bị");
        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblTieuDe.setForeground(new java.awt.Color(0x0F172A));
        pnlDau.add(lblTieuDe, java.awt.BorderLayout.NORTH);
        pnlNhapLieu.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNhapLieu.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 8, 12));
        pnlNhapLieu.setLayout(new java.awt.GridLayout(0, 3, 10, 10));
        pnlMaTB.setBackground(new java.awt.Color(0xFFFFFF));
        pnlMaTB.setLayout(new java.awt.BorderLayout(3, 3));
        lblMaTB.setText("Mã thiết bị");
        lblMaTB.setForeground(new java.awt.Color(0x475569));
        pnlMaTB.add(lblMaTB, java.awt.BorderLayout.NORTH);
        txtMaTB.setPreferredSize(new java.awt.Dimension(170, 35));
        txtMaTB.setEditable(false);
        pnlMaTB.add(txtMaTB, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlMaTB);
        pnlTenTB.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTenTB.setLayout(new java.awt.BorderLayout(3, 3));
        lblTenTB.setText("Tên thiết bị");
        lblTenTB.setForeground(new java.awt.Color(0x475569));
        pnlTenTB.add(lblTenTB, java.awt.BorderLayout.NORTH);
        txtTenTB.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlTenTB.add(txtTenTB, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlTenTB);
        pnlMaPhong.setBackground(new java.awt.Color(0xFFFFFF));
        pnlMaPhong.setLayout(new java.awt.BorderLayout(3, 3));
        lblMaPhong.setText("Tên phòng");
        lblMaPhong.setForeground(new java.awt.Color(0x475569));
        pnlMaPhong.add(lblMaPhong, java.awt.BorderLayout.NORTH);
        cboMaPhong.setPreferredSize(new java.awt.Dimension(170, 35));
        cboMaPhong.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {  }));
        pnlMaPhong.add(cboMaPhong, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlMaPhong);
        pnlSoLuong.setBackground(new java.awt.Color(0xFFFFFF));
        pnlSoLuong.setLayout(new java.awt.BorderLayout(3, 3));
        lblSoLuong.setText("Số lượng");
        lblSoLuong.setForeground(new java.awt.Color(0x475569));
        pnlSoLuong.add(lblSoLuong, java.awt.BorderLayout.NORTH);
        txtSoLuong.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlSoLuong.add(txtSoLuong, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlSoLuong);
        pnlTinhTrang.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTinhTrang.setLayout(new java.awt.BorderLayout(3, 3));
        lblTinhTrang.setText("Tình trạng");
        lblTinhTrang.setForeground(new java.awt.Color(0x475569));
        pnlTinhTrang.add(lblTinhTrang, java.awt.BorderLayout.NORTH);
        cboTinhTrang.setPreferredSize(new java.awt.Dimension(170, 35));
        cboTinhTrang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tốt", "Hỏng", "Đang sửa" }));
        pnlTinhTrang.add(cboTinhTrang, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlTinhTrang);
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
        cboTieuChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Mã thiết bị", "Tên thiết bị", "Tên phòng", "Số lượng", "Tình trạng" }));
        pnlTim.add(cboTieuChi, java.awt.BorderLayout.CENTER);
        txtTim.setPreferredSize(new java.awt.Dimension(290, 34));
        pnlTim.add(txtTim, java.awt.BorderLayout.EAST);
        pnlThaoTac.add(pnlTim);
        pnlDau.add(pnlThaoTac, java.awt.BorderLayout.SOUTH);
        add(pnlDau, java.awt.BorderLayout.NORTH);
        tblThietBi.setBackground(new java.awt.Color(0xFFFFFF));
        tblThietBi.setForeground(new java.awt.Color(0x1E293B));
        tblThietBi.setSelectionBackground(new java.awt.Color(0xDBEAFE));
        tblThietBi.setSelectionForeground(new java.awt.Color(0x1E3A8A));
        tblThietBi.setGridColor(new java.awt.Color(0xE2E8F0));
        tblThietBi.setRowHeight(30);
        tblThietBi.setModel(new javax.swing.table.DefaultTableModel(new Object[0][],
                new String[] { "Mã thiết bị", "Tên thiết bị", "Tên phòng", "Số lượng", "Tình trạng" }) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblThietBi.setAutoCreateRowSorter(true);
        tblThietBi.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tblThietBi.setFillsViewportHeight(true);
        tblThietBi.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblThietBi.getTableHeader().setReorderingAllowed(false);
        tblThietBi.getColumnModel().getColumn(0).setPreferredWidth(150);
        tblThietBi.getColumnModel().getColumn(1).setPreferredWidth(300);
        tblThietBi.getColumnModel().getColumn(2).setPreferredWidth(154);
        tblThietBi.getColumnModel().getColumn(3).setPreferredWidth(136);
        tblThietBi.getColumnModel().getColumn(4).setPreferredWidth(260);
        tblThietBi.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblThietBiMouseClicked(evt);
            }
        });
        scrThietBi.setViewportView(tblThietBi);
        add(scrThietBi, java.awt.BorderLayout.CENTER);
        lblSoDong.setText("Danh sách");
        lblSoDong.setForeground(new java.awt.Color(0x475569));
        add(lblSoDong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlDau;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JPanel pnlNhapLieu;
    private javax.swing.JPanel pnlMaTB;
    private javax.swing.JLabel lblMaTB;
    private javax.swing.JTextField txtMaTB;
    private javax.swing.JPanel pnlTenTB;
    private javax.swing.JLabel lblTenTB;
    private javax.swing.JTextField txtTenTB;
    private javax.swing.JPanel pnlMaPhong;
    private javax.swing.JLabel lblMaPhong;
    private javax.swing.JComboBox<String> cboMaPhong;
    private javax.swing.JPanel pnlSoLuong;
    private javax.swing.JLabel lblSoLuong;
    private javax.swing.JTextField txtSoLuong;
    private javax.swing.JPanel pnlTinhTrang;
    private javax.swing.JLabel lblTinhTrang;
    private javax.swing.JComboBox<String> cboTinhTrang;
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
    private javax.swing.JScrollPane scrThietBi;
    private javax.swing.JTable tblThietBi;
    private javax.swing.JLabel lblSoDong;
    // End of variables declaration//GEN-END:variables

    public static String tinhTrangTB(String ma){
        String tt="Tốt";
        for(YeuCauSuaChua yc:dsSuaChua()){
            if(!yc.getMaTB().equals(ma)){
                continue;
            }
            if(yc.getTrangThai().equals("Đang sửa")){
                return "Đang sửa";
            }
            if(yc.getTrangThai().equals("Chờ xử lý")){
                tt="Hỏng";
            }
        }
        return tt;
    }

}
