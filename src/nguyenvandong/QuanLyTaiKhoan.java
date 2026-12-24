/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package nguyenvandong;

import java.util.Locale;
import xacthuc.MatKhau;
import static xacthuc.PhienDangNhap.nguoiDungHienTai;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import btnhom.KetNoiCSDL;
import btnhom.TrangChu;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;


/**
 *
 * @author Administrator
 */
public class QuanLyTaiKhoan extends javax.swing.JPanel {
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

    private static TaiKhoan docTaiKhoan(ResultSet rs) throws SQLException{
        TaiKhoan x= new TaiKhoan(rs.getString("TenDangNhap"), rs.getString("HoTen"),
                rs.getString("MatKhauHash"), rs.getString("TrangThai"));
        return x;
    }

    public static java.util.List<TaiKhoan> dsTaiKhoan(){
        return KetNoiCSDL.truyVan("SELECT * FROM TaiKhoan ORDER BY TenDangNhap", QuanLyTaiKhoan::docTaiKhoan);
    }

    public static TaiKhoan timTaiKhoan(String ma){
        return KetNoiCSDL.timMot("SELECT * FROM TaiKhoan WHERE TenDangNhap=?", QuanLyTaiKhoan::docTaiKhoan, ma);
    }


    private void suaCSDL(TaiKhoan x){
        String sql="UPDATE TaiKhoan SET HoTen=?,MatKhauHash=?,TrangThai=? WHERE TenDangNhap=?";
        try(Connection conn=KetNoiCSDL.ketNoi();
            PreparedStatement prest=conn.prepareStatement(sql)){
            prest.setString(1,x.getHoTen());
            prest.setString(2,x.getMatKhau());
            prest.setString(3,x.getTrangThai());
            prest.setString(4,x.getTenDangNhap());
            if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
        }catch(SQLException ex){
            TrangChu.loiGhi(ex);
        }
    }

    private boolean dangNap;

    private void doiTrangThai(){
        int k=tblTaiKhoan.getSelectedRow();
        if(dangNap || k<0 || !txtTenDangNhap.getText().equals(tblTaiKhoan.getValueAt(k,0))) return;
        TaiKhoan cu=daChon();
        String tt=(String)cboTrangThai.getSelectedItem();
        if(cu==null || cu.getTrangThai().equals(tt)) return;
        try{
            TaiKhoan x=new TaiKhoan(cu.getTenDangNhap(),cu.getHoTen(),cu.getMatKhau(),tt);
            kiemTraTaiKhoan(x,cu);
            suaCSDL(x);
            tblTaiKhoan.setValueAt(tt,k,2);
            lblSoDong.setText("Đã lưu trạng thái của "+cu.getTenDangNhap());
        }catch(IllegalArgumentException ex){
            lamMoi();
            JOptionPane.showMessageDialog(this,ex.getMessage());
        }
    }

    private void lamMoi(){
        txtTenDangNhap.setText("");
        txtHoTen.setText("");
        txtMatKhau.setText("");
        if(cboTrangThai.getItemCount()>0){
            cboTrangThai.setSelectedIndex(0);
        }
        txtTenDangNhap.setEditable(true);
        txtMatKhau.setEnabled(true);
        txtTim.setText("");
        hienThi();
    }
    private void hienThi(){
        DefaultTableModel model= (DefaultTableModel) tblTaiKhoan.getModel();
        model.setRowCount(0);
        String tuKhoa=txtTim.getText().trim().toLowerCase(java.util.Locale.ROOT);
        int cot=cboTieuChi.getSelectedIndex()-1;
        for(TaiKhoan x:dsTaiKhoan()){
            Object[] dong= { x.getTenDangNhap(), x.getHoTen(), x.getTrangThai() };
            if(khop(dong, cot, tuKhoa)){
                model.addRow(dong);
            }
        }
        lblSoDong.setText("Số dòng: "+model.getRowCount());
    }
    private TaiKhoan daChon(){
        int dong=tblTaiKhoan.getSelectedRow();
        kiemTra(dong>=0, "Hãy chọn một dòng trong bảng.");
        TaiKhoan banGhi=timTaiKhoan(tblTaiKhoan.getValueAt(dong, 0).toString());
        kiemTra(banGhi!=null, "Bản ghi không còn tồn tại. Hãy làm mới danh sách.");
        return banGhi;
    }
    private void kiemTraLuu(TaiKhoan x, TaiKhoan cu){
        if(cu==null){
            kiemTra(timTaiKhoan(x.getTenDangNhap())==null, "Trùng mã hoặc tên đăng nhập.");
        } else{
            kiemTra(x.getTenDangNhap().equals(cu.getTenDangNhap()), "Không đổi mã đã chọn.");
        }
        kiemTraTaiKhoan(x, cu);
    }

    private void sauKhiLuu(TaiKhoan x){
        lamMoi();
        lblSoDong.setText("Đã lưu "+x.getTenDangNhap()+"   •   "+lblSoDong.getText());
    }

    /**
     * Creates new form QuanLyTaiKhoan
     */
    public QuanLyTaiKhoan(){
        initComponents();
        tblTaiKhoan.getTableHeader().setFont(tblTaiKhoan.getFont().deriveFont(java.awt.Font.BOLD, 13f));
        tblTaiKhoan.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 34));
        cboTrangThai.addActionListener(e -> doiTrangThai());
        lamMoi();
    }

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        try{
            String tendangnhap=txtTenDangNhap.getText(),
                   hoten=nhap(txtHoTen.getText().trim(), "Họ tên"),
                   matkhau= new String(txtMatKhau.getPassword()),
                   trangthai=nhap((String) cboTrangThai.getSelectedItem(), "Trạng thái");
            TaiKhoan x= new TaiKhoan(tendangnhap, hoten, matkhau, trangthai);
            kiemTraLuu(x, null);
            x.setMatKhau(MatKhau.bam(x.getMatKhau()));

            String sql="INSERT INTO TaiKhoan (TenDangNhap,HoTen,MatKhauHash,TrangThai) VALUES (?,?,?,?)";
            try(Connection conn=KetNoiCSDL.ketNoi();
                PreparedStatement prest=conn.prepareStatement(sql)){
                prest.setString(1,x.getTenDangNhap());
                prest.setString(2,x.getHoTen());
                prest.setString(3,x.getMatKhau());
                prest.setString(4,x.getTrangThai());
                if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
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
            TaiKhoan cu=daChon();
            String tendangnhap=txtTenDangNhap.getText(),
                   hoten=nhap(txtHoTen.getText().trim(), "Họ tên"),
                   matkhau=cu.getMatKhau(),
                   trangthai=nhap((String) cboTrangThai.getSelectedItem(), "Trạng thái");
            TaiKhoan x= new TaiKhoan(tendangnhap, hoten, matkhau, trangthai);
            kiemTraLuu(x, cu);
            suaCSDL(x);
            if(dangDung(cu)) nguoiDungHienTai=x;
            sauKhiLuu(x);
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        try{
            TaiKhoan x=daChon();
            choPhepKhoa(x);
            if(!xacNhan(this, "Xóa "+x.getTenDangNhap()+"?")){
                return;
            }
            String sql="DELETE FROM TaiKhoan WHERE TenDangNhap=?";
            try(Connection conn=KetNoiCSDL.ketNoi();
                PreparedStatement prest=conn.prepareStatement(sql)){
                prest.setString(1,x.getTenDangNhap());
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

    private void tblTaiKhoanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblTaiKhoanMouseClicked
        int k=tblTaiKhoan.getSelectedRow();
        if(k<0){
            return;
        }
        txtTenDangNhap.setText(tblTaiKhoan.getValueAt(k, 0)+"");
        txtHoTen.setText(tblTaiKhoan.getValueAt(k, 1)+"");
        txtMatKhau.setText("");
        dangNap=true;
        cboTrangThai.setSelectedItem(tblTaiKhoan.getValueAt(k, 2));
        dangNap=false;
        txtTenDangNhap.setEditable(false);
        txtMatKhau.setEnabled(false);
    }//GEN-LAST:event_tblTaiKhoanMouseClicked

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
        pnlTenDangNhap = new javax.swing.JPanel();
        lblTenDangNhap = new javax.swing.JLabel();
        txtTenDangNhap = new javax.swing.JTextField();
        pnlHoTen = new javax.swing.JPanel();
        lblHoTen = new javax.swing.JLabel();
        txtHoTen = new javax.swing.JTextField();
        pnlMatKhau = new javax.swing.JPanel();
        lblMatKhau = new javax.swing.JLabel();
        txtMatKhau = new javax.swing.JPasswordField();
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
        scrTaiKhoan = new javax.swing.JScrollPane();
        tblTaiKhoan = new javax.swing.JTable();
        lblSoDong = new javax.swing.JLabel();

        setBackground(new java.awt.Color(0xF1F5F9));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 12, 18));
        setLayout(new java.awt.BorderLayout(10, 10));
        pnlDau.setBackground(new java.awt.Color(0xF1F5F9));
        pnlDau.setLayout(new java.awt.BorderLayout(8, 8));
        lblTieuDe.setText("Quản lý tài khoản");
        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblTieuDe.setForeground(new java.awt.Color(0x0F172A));
        pnlDau.add(lblTieuDe, java.awt.BorderLayout.NORTH);
        pnlNhapLieu.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNhapLieu.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 8, 12));
        pnlNhapLieu.setLayout(new java.awt.GridLayout(0, 3, 10, 10));
        pnlTenDangNhap.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTenDangNhap.setLayout(new java.awt.BorderLayout(3, 3));
        lblTenDangNhap.setText("Tên đăng nhập");
        lblTenDangNhap.setForeground(new java.awt.Color(0x475569));
        pnlTenDangNhap.add(lblTenDangNhap, java.awt.BorderLayout.NORTH);
        txtTenDangNhap.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlTenDangNhap.add(txtTenDangNhap, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlTenDangNhap);
        pnlHoTen.setBackground(new java.awt.Color(0xFFFFFF));
        pnlHoTen.setLayout(new java.awt.BorderLayout(3, 3));
        lblHoTen.setText("Họ tên");
        lblHoTen.setForeground(new java.awt.Color(0x475569));
        pnlHoTen.add(lblHoTen, java.awt.BorderLayout.NORTH);
        txtHoTen.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlHoTen.add(txtHoTen, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlHoTen);
        pnlMatKhau.setBackground(new java.awt.Color(0xFFFFFF));
        pnlMatKhau.setLayout(new java.awt.BorderLayout(3, 3));
        lblMatKhau.setText("Mật khẩu");
        lblMatKhau.setForeground(new java.awt.Color(0x475569));
        pnlMatKhau.add(lblMatKhau, java.awt.BorderLayout.NORTH);
        txtMatKhau.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlMatKhau.add(txtMatKhau, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlMatKhau);
        pnlTrangThai.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTrangThai.setLayout(new java.awt.BorderLayout(3, 3));
        lblTrangThai.setText("Trạng thái");
        lblTrangThai.setForeground(new java.awt.Color(0x475569));
        pnlTrangThai.add(lblTrangThai, java.awt.BorderLayout.NORTH);
        cboTrangThai.setPreferredSize(new java.awt.Dimension(170, 35));
        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Hoạt động", "Đã khóa" }));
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
        cboTieuChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Tên đăng nhập", "Họ tên", "Trạng thái" }));
        pnlTim.add(cboTieuChi, java.awt.BorderLayout.CENTER);
        txtTim.setPreferredSize(new java.awt.Dimension(290, 34));
        pnlTim.add(txtTim, java.awt.BorderLayout.EAST);
        pnlThaoTac.add(pnlTim);
        pnlDau.add(pnlThaoTac, java.awt.BorderLayout.SOUTH);
        add(pnlDau, java.awt.BorderLayout.NORTH);
        tblTaiKhoan.setBackground(new java.awt.Color(0xFFFFFF));
        tblTaiKhoan.setForeground(new java.awt.Color(0x1E293B));
        tblTaiKhoan.setSelectionBackground(new java.awt.Color(0xDBEAFE));
        tblTaiKhoan.setSelectionForeground(new java.awt.Color(0x1E3A8A));
        tblTaiKhoan.setGridColor(new java.awt.Color(0xE2E8F0));
        tblTaiKhoan.setRowHeight(30);
        tblTaiKhoan.setModel(new javax.swing.table.DefaultTableModel(new Object[0][],
                new String[] { "Tên đăng nhập", "Họ tên", "Trạng thái" }) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblTaiKhoan.setAutoCreateRowSorter(true);
        tblTaiKhoan.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tblTaiKhoan.setFillsViewportHeight(true);
        tblTaiKhoan.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblTaiKhoan.getTableHeader().setReorderingAllowed(false);
        tblTaiKhoan.getColumnModel().getColumn(0).setPreferredWidth(300);
        tblTaiKhoan.getColumnModel().getColumn(1).setPreferredWidth(415);
        tblTaiKhoan.getColumnModel().getColumn(2).setPreferredWidth(285);
        tblTaiKhoan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblTaiKhoanMouseClicked(evt);
            }
        });
        scrTaiKhoan.setViewportView(tblTaiKhoan);
        add(scrTaiKhoan, java.awt.BorderLayout.CENTER);
        lblSoDong.setText("Danh sách");
        lblSoDong.setForeground(new java.awt.Color(0x475569));
        add(lblSoDong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlDau;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JPanel pnlNhapLieu;
    private javax.swing.JPanel pnlTenDangNhap;
    private javax.swing.JLabel lblTenDangNhap;
    private javax.swing.JTextField txtTenDangNhap;
    private javax.swing.JPanel pnlHoTen;
    private javax.swing.JLabel lblHoTen;
    private javax.swing.JTextField txtHoTen;
    private javax.swing.JPanel pnlMatKhau;
    private javax.swing.JLabel lblMatKhau;
    private javax.swing.JPasswordField txtMatKhau;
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
    private javax.swing.JScrollPane scrTaiKhoan;
    private javax.swing.JTable tblTaiKhoan;
    private javax.swing.JLabel lblSoDong;
    // End of variables declaration//GEN-END:variables

    public static void kiemTraTaiKhoan(TaiKhoan x, TaiKhoan cu){
        kiemTra(x.getTenDangNhap().length()<=100,"Tên đăng nhập tối đa 100 ký tự.");
        kiemTra(x.getHoTen().length()<=150,"Họ tên tối đa 150 ký tự.");
        kiemTra(x.getTenDangNhap().matches("(?U)\\S+"), "Tên đăng nhập không được chứa khoảng trắng.");
        kiemTra(!x.getHoTen().isBlank(), "Nhập họ tên.");
        kiemTra(x.getMatKhau().length()>=6 && !x.getMatKhau().isBlank(), "Mật khẩu cần ít nhất 6 ký tự.");
        kiemTra(cu==null ? timTaiKhoan(x.getTenDangNhap())==null : cu.getTenDangNhap().equalsIgnoreCase(x.getTenDangNhap()), "Tên đăng nhập đã tồn tại.");
        if(cu!=null && x.getTrangThai().equals("Đã khóa")){
            choPhepKhoa(cu);
        }
    }

    public static void choPhepKhoa(TaiKhoan cu){
        kiemTra(!dangDung(cu), "Đang đăng nhập bằng tài khoản này.");
        for(TaiKhoan tk:dsTaiKhoan()){
            if((cu==null || !tk.getTenDangNhap().equalsIgnoreCase(cu.getTenDangNhap())) && tk.getTrangThai().equals("Hoạt động")){
                return;
            }
        }
        throw new IllegalArgumentException("Phải còn một tài khoản hoạt động.");
    }

    private static boolean dangDung(TaiKhoan tk){
        return nguoiDungHienTai!=null && tk.getTenDangNhap().equalsIgnoreCase(nguoiDungHienTai.getTenDangNhap());
    }
}
