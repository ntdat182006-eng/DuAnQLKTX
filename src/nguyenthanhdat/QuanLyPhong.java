/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package nguyenthanhdat;

import java.util.Locale;
import javax.swing.table.DefaultTableCellRenderer;
import static nguyenthanhdat.QuanLyToaNha.kiemTraGioiTinhPhong;
import static nguyenthanhdat.QuanLyToaNha.timTheoTenToa;
import vuvietdung.ThietBi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import btnhom.KetNoiCSDL;
import btnhom.TrangChu;
import chuducanh.HopDong;
import nguyenducdat.DienNuoc;
import nguyenducdat.HoaDon;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import static chuducanh.QuanLyHopDong.choTrong;
import static chuducanh.QuanLyHopDong.dsHopDong;
import static nguyenducdat.QuanLyDienNuoc.dsDienNuoc;
import static nguyenducdat.QuanLyHoaDonVaThanhToan.dsHoaDon;
import static nguyenthanhdat.QuanLyToaNha.dsToaNha;
import static nguyenthanhdat.QuanLyToaNha.timToaNha;
import static vuvietdung.QuanLyDangKyDichVu.dsDangKyDV;
import static vuvietdung.QuanLyThietBi.dsThietBi;

/**
 *
 * @author Administrator
 */
public class QuanLyPhong extends javax.swing.JPanel {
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

    public static Phong docPhong(ResultSet rs) throws SQLException{
        Phong x= new Phong(rs.getString("MaPhong"), rs.getString("MaToa"),
                rs.getInt("Tang"), rs.getInt("SucChua"),
                rs.getLong("TienPhong"), rs.getString("TrangThai"));
        return x;
    }

    public static java.util.List<Phong> dsPhong(){
        return KetNoiCSDL.truyVan("SELECT * FROM Phong ORDER BY MaPhong", QuanLyPhong::docPhong);
    }

    public static Phong timPhong(String ma){
        return KetNoiCSDL.timMot("SELECT * FROM Phong WHERE MaPhong=?", QuanLyPhong::docPhong, ma);
    }

    private void lamMoi(){
        txtMaPhong.setText("");
        if(cboMaToa.getItemCount()>0){
            cboMaToa.setSelectedIndex(0);
        }
        txtTang.setText("");
        txtSucChua.setText("");
        txtGiaThang.setText("");
        if(cboTrangThai.getItemCount()>0){
            cboTrangThai.setSelectedIndex(0);
        }
        txtMaPhong.setEditable(true);
        txtTim.setText("");
        hienThi();
    }
    private void hienThi(){
        DefaultTableModel model= (DefaultTableModel) tblPhong.getModel();
        model.setRowCount(0);
        String tuKhoa=txtTim.getText().trim().toLowerCase(java.util.Locale.ROOT);
        int cot=cboTieuChi.getSelectedIndex()-1;
        java.util.List<HopDong> hopDong=dsHopDong();
        java.util.Map<String,String> tenToa=new java.util.HashMap<>();
        for(ToaNha toa:dsToaNha()) tenToa.put(toa.getMaToa(),toa.getTenToa());
        for(Phong x:dsPhong()){
            Object[] dong= {
                x.getMaPhong(), tenToa.get(x.getMaToa()), x.getTang(), x.getSucChua(), tien(x.getGiaThang()),
                x.getTrangThai(), choTrong(x, LocalDate.now(), hopDong)
            };
            if(khop(dong, cot, tuKhoa)){
                model.addRow(dong);
            }
        }
        lblSoDong.setText("Số dòng: "+model.getRowCount());
    }
    private Phong daChon(){
        int dong=tblPhong.getSelectedRow();
        kiemTra(dong>=0, "Hãy chọn một dòng trong bảng.");
        Phong banGhi=timPhong(tblPhong.getValueAt(dong, 0).toString());
        kiemTra(banGhi!=null, "Bản ghi không còn tồn tại. Hãy làm mới danh sách.");
        return banGhi;
    }
    private void kiemTraLuu(Phong x, Phong cu){
        if(cu==null){
            kiemTra(timPhong(x.getMaPhong())==null, "Mã đã tồn tại.");
        } else{
            kiemTra(x.getMaPhong().equals(cu.getMaPhong()), "Không đổi mã đã chọn.");
        }
        ToaNha toa=timToaNha(x.getMaToa());
        kiemTra(x.getTang()<=toa.getSoTang(), "Tầng vượt số tầng của tòa.");
        kiemTraGioiTinhPhong(x,toa);
        kiemTraPhong(x);
    }

    private void sauKhiLuu(Phong x){
        lamMoi();
        lblSoDong.setText("Đã lưu "+x.getMaPhong()+"   •   "+lblSoDong.getText());
    }

    /**
     * Creates new form QuanLyPhong
     */
    public QuanLyPhong(){
        initComponents();
        for(ToaNha item:dsToaNha()){
            cboMaToa.addItem(item.getTenToa());
        }
        tblPhong.getTableHeader().setFont(tblPhong.getFont().deriveFont(java.awt.Font.BOLD, 13f));
        tblPhong.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 34));
        DefaultTableCellRenderer phai= new DefaultTableCellRenderer();
        phai.setHorizontalAlignment(SwingConstants.RIGHT);
        tblPhong.getColumnModel().getColumn(4).setCellRenderer(phai);
        lamMoi();
    }

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        try{
            String maphong=nhap(txtMaPhong.getText().trim(), "Tên phòng"),
                   matoa=timTheoTenToa(nhap((String) cboMaToa.getSelectedItem(), "Tên tòa")).getMaToa();
            int tang=soDuong(txtTang.getText().trim(), "Tầng"),
                succhua=soDuong(txtSucChua.getText().trim(), "Sức chứa");
            long giathang=so(txtGiaThang.getText().trim(), "Tiền phòng");
            String trangthai=nhap((String) cboTrangThai.getSelectedItem(), "Trạng thái");
            Phong x= new Phong(maphong, matoa, tang, succhua, giathang, trangthai);
            kiemTraLuu(x, null);

            String sql="INSERT INTO Phong (MaPhong,MaToa,Tang,SucChua,TienPhong,TrangThai) VALUES (?,?,?,?,?,?)";
            try(Connection conn=KetNoiCSDL.ketNoi()){
                conn.setAutoCommit(false);
                try{
                    try(PreparedStatement prest=conn.prepareStatement(sql)){
                        prest.setString(1,x.getMaPhong());
                        prest.setString(2,x.getMaToa());
                        prest.setInt(3,x.getTang());
                        prest.setInt(4,x.getSucChua());
                        prest.setLong(5,x.getGiaThang());
                        prest.setString(6,x.getTrangThai());
                        if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                    }
                    nguyenducdat.QuanLyHoaDonVaThanhToan.dongBoHoaDon(conn);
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
        } catch (ArithmeticException ex){
            JOptionPane.showMessageDialog(this, "Số tiền quá lớn.");
        }
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        try{
            Phong cu=daChon();
            String maphong=nhap(txtMaPhong.getText().trim(), "Tên phòng"),
                   matoa=timTheoTenToa(nhap((String) cboMaToa.getSelectedItem(), "Tên tòa")).getMaToa();
            int tang=soDuong(txtTang.getText().trim(), "Tầng"),
                succhua=soDuong(txtSucChua.getText().trim(), "Sức chứa");
            long giathang=so(txtGiaThang.getText().trim(), "Tiền phòng");
            String trangthai=nhap((String) cboTrangThai.getSelectedItem(), "Trạng thái");
            Phong x= new Phong(maphong, matoa, tang, succhua, giathang, trangthai);
            kiemTraLuu(x, cu);

            String sql="UPDATE Phong SET MaToa=?,Tang=?,SucChua=?,TienPhong=?,TrangThai=? WHERE MaPhong=?";
            try(Connection conn=KetNoiCSDL.ketNoi()){
                conn.setAutoCommit(false);
                try{
                    try(PreparedStatement prest=conn.prepareStatement(sql)){
                        prest.setString(1,x.getMaToa());
                        prest.setInt(2,x.getTang());
                        prest.setInt(3,x.getSucChua());
                        prest.setLong(4,x.getGiaThang());
                        prest.setString(5,x.getTrangThai());
                        prest.setString(6,x.getMaPhong());
                        if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                    }
                    nguyenducdat.QuanLyHoaDonVaThanhToan.dongBoHoaDon(conn);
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
        } catch (ArithmeticException ex){
            JOptionPane.showMessageDialog(this, "Số tiền quá lớn.");
        }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        try{
            Phong x=daChon();
            for(vuvietdung.DangKyDichVu d:dsDangKyDV()){
                kiemTra(!x.getMaPhong().equals(d.getMaPhong()), "Phòng đã đăng ký dịch vụ.");
            }
            for(ThietBi item:dsThietBi()){
                kiemTra(!item.getMaPhong().equals(x.getMaPhong()), "Còn dữ liệu liên quan: Tên phòng "+x.getMaPhong());
            }
            for(HopDong item:dsHopDong()){
                kiemTra(!item.getMaPhong().equals(x.getMaPhong()), "Còn dữ liệu liên quan: Tên phòng "+x.getMaPhong());
            }
            for(DienNuoc item:dsDienNuoc()){
                kiemTra(!item.getMaPhong().equals(x.getMaPhong()), "Còn dữ liệu liên quan: Tên phòng "+x.getMaPhong());
            }
            for(HoaDon item:dsHoaDon()){
                kiemTra(!item.getMaPhong().equals(x.getMaPhong()), "Còn dữ liệu liên quan: Tên phòng "+x.getMaPhong());
            }
            if(!xacNhan(this, "Xóa "+x.getMaPhong()+"?")){
                return;
            }
            String sql="DELETE FROM Phong WHERE MaPhong=?";
            try(Connection conn=KetNoiCSDL.ketNoi()){
                conn.setAutoCommit(false);
                try{
                    try(PreparedStatement prest=conn.prepareStatement(sql)){
                        prest.setString(1,x.getMaPhong());
                        if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                    }
                    nguyenducdat.QuanLyHoaDonVaThanhToan.dongBoHoaDon(conn);
                    conn.commit();
                }catch(SQLException | RuntimeException ex){
                    conn.rollback();
                    throw ex;
                }
            }catch(SQLException ex){
                TrangChu.loiGhi(ex);
            }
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


    private void tblPhongMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblPhongMouseClicked
        int k=tblPhong.getSelectedRow();
        if(k<0){
            return;
        }
        txtMaPhong.setText(tblPhong.getValueAt(k, 0)+"");
        cboMaToa.setSelectedItem(tblPhong.getValueAt(k, 1));
        txtTang.setText(tblPhong.getValueAt(k, 2)+"");
        txtSucChua.setText(tblPhong.getValueAt(k, 3)+"");
        txtGiaThang.setText(tblPhong.getValueAt(k, 4).toString().replace(".", "").replace(" VNĐ", ""));
        cboTrangThai.setSelectedItem(tblPhong.getValueAt(k, 5));
        txtMaPhong.setEditable(false);
    }//GEN-LAST:event_tblPhongMouseClicked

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
        pnlMaPhong = new javax.swing.JPanel();
        lblMaPhong = new javax.swing.JLabel();
        txtMaPhong = new javax.swing.JTextField();
        pnlMaToa = new javax.swing.JPanel();
        lblMaToa = new javax.swing.JLabel();
        cboMaToa = new javax.swing.JComboBox<String>();
        pnlTang = new javax.swing.JPanel();
        lblTang = new javax.swing.JLabel();
        txtTang = new javax.swing.JTextField();
        pnlSucChua = new javax.swing.JPanel();
        lblSucChua = new javax.swing.JLabel();
        txtSucChua = new javax.swing.JTextField();
        pnlGiaThang = new javax.swing.JPanel();
        lblGiaThang = new javax.swing.JLabel();
        txtGiaThang = new javax.swing.JTextField();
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
        scrPhong = new javax.swing.JScrollPane();
        tblPhong = new javax.swing.JTable();
        lblSoDong = new javax.swing.JLabel();

        setBackground(new java.awt.Color(0xF1F5F9));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 12, 18));
        setLayout(new java.awt.BorderLayout(10, 10));
        pnlDau.setBackground(new java.awt.Color(0xF1F5F9));
        pnlDau.setLayout(new java.awt.BorderLayout(8, 8));
        lblTieuDe.setText("Quản lý phòng");
        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblTieuDe.setForeground(new java.awt.Color(0x0F172A));
        pnlDau.add(lblTieuDe, java.awt.BorderLayout.NORTH);
        pnlNhapLieu.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNhapLieu.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 8, 12));
        pnlNhapLieu.setLayout(new java.awt.GridLayout(0, 3, 10, 10));
        pnlMaPhong.setBackground(new java.awt.Color(0xFFFFFF));
        pnlMaPhong.setLayout(new java.awt.BorderLayout(3, 3));
        lblMaPhong.setText("Tên phòng");
        lblMaPhong.setForeground(new java.awt.Color(0x475569));
        pnlMaPhong.add(lblMaPhong, java.awt.BorderLayout.NORTH);
        txtMaPhong.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlMaPhong.add(txtMaPhong, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlMaPhong);
        pnlMaToa.setBackground(new java.awt.Color(0xFFFFFF));
        pnlMaToa.setLayout(new java.awt.BorderLayout(3, 3));
        lblMaToa.setText("Tên tòa");
        lblMaToa.setForeground(new java.awt.Color(0x475569));
        pnlMaToa.add(lblMaToa, java.awt.BorderLayout.NORTH);
        cboMaToa.setPreferredSize(new java.awt.Dimension(170, 35));
        cboMaToa.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {  }));
        pnlMaToa.add(cboMaToa, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlMaToa);
        pnlTang.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTang.setLayout(new java.awt.BorderLayout(3, 3));
        lblTang.setText("Tầng");
        lblTang.setForeground(new java.awt.Color(0x475569));
        pnlTang.add(lblTang, java.awt.BorderLayout.NORTH);
        txtTang.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlTang.add(txtTang, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlTang);
        pnlSucChua.setBackground(new java.awt.Color(0xFFFFFF));
        pnlSucChua.setLayout(new java.awt.BorderLayout(3, 3));
        lblSucChua.setText("Sức chứa");
        lblSucChua.setForeground(new java.awt.Color(0x475569));
        pnlSucChua.add(lblSucChua, java.awt.BorderLayout.NORTH);
        txtSucChua.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlSucChua.add(txtSucChua, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlSucChua);
        pnlGiaThang.setBackground(new java.awt.Color(0xFFFFFF));
        pnlGiaThang.setLayout(new java.awt.BorderLayout(3, 3));
        lblGiaThang.setText("Tiền phòng");
        lblGiaThang.setForeground(new java.awt.Color(0x475569));
        pnlGiaThang.add(lblGiaThang, java.awt.BorderLayout.NORTH);
        txtGiaThang.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlGiaThang.add(txtGiaThang, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlGiaThang);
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
        cboTieuChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Tên phòng", "Tên tòa", "Tầng", "Sức chứa", "Tiền phòng", "Trạng thái", "Chỗ trống" }));
        pnlTim.add(cboTieuChi, java.awt.BorderLayout.CENTER);
        txtTim.setPreferredSize(new java.awt.Dimension(290, 34));
        pnlTim.add(txtTim, java.awt.BorderLayout.EAST);
        pnlThaoTac.add(pnlTim);
        pnlDau.add(pnlThaoTac, java.awt.BorderLayout.SOUTH);
        add(pnlDau, java.awt.BorderLayout.NORTH);
        tblPhong.setBackground(new java.awt.Color(0xFFFFFF));
        tblPhong.setForeground(new java.awt.Color(0x1E293B));
        tblPhong.setSelectionBackground(new java.awt.Color(0xDBEAFE));
        tblPhong.setSelectionForeground(new java.awt.Color(0x1E3A8A));
        tblPhong.setGridColor(new java.awt.Color(0xE2E8F0));
        tblPhong.setRowHeight(30);
        tblPhong.setModel(new javax.swing.table.DefaultTableModel(new Object[0][],
                new String[] { "Tên phòng", "Tên tòa", "Tầng", "Sức chứa", "Tiền phòng", "Trạng thái", "Chỗ trống" }) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblPhong.setAutoCreateRowSorter(true);
        tblPhong.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tblPhong.setFillsViewportHeight(true);
        tblPhong.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblPhong.getTableHeader().setReorderingAllowed(false);
        tblPhong.getColumnModel().getColumn(0).setPreferredWidth(154);
        tblPhong.getColumnModel().getColumn(1).setPreferredWidth(144);
        tblPhong.getColumnModel().getColumn(2).setPreferredWidth(90);
        tblPhong.getColumnModel().getColumn(3).setPreferredWidth(130);
        tblPhong.getColumnModel().getColumn(4).setPreferredWidth(173);
        tblPhong.getColumnModel().getColumn(5).setPreferredWidth(164);
        tblPhong.getColumnModel().getColumn(6).setPreferredWidth(145);
        tblPhong.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPhongMouseClicked(evt);
            }
        });
        scrPhong.setViewportView(tblPhong);
        add(scrPhong, java.awt.BorderLayout.CENTER);
        lblSoDong.setText("Danh sách");
        lblSoDong.setForeground(new java.awt.Color(0x475569));
        add(lblSoDong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlDau;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JPanel pnlNhapLieu;
    private javax.swing.JPanel pnlMaPhong;
    private javax.swing.JLabel lblMaPhong;
    private javax.swing.JTextField txtMaPhong;
    private javax.swing.JPanel pnlMaToa;
    private javax.swing.JLabel lblMaToa;
    private javax.swing.JComboBox<String> cboMaToa;
    private javax.swing.JPanel pnlTang;
    private javax.swing.JLabel lblTang;
    private javax.swing.JTextField txtTang;
    private javax.swing.JPanel pnlSucChua;
    private javax.swing.JLabel lblSucChua;
    private javax.swing.JTextField txtSucChua;
    private javax.swing.JPanel pnlGiaThang;
    private javax.swing.JLabel lblGiaThang;
    private javax.swing.JTextField txtGiaThang;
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
    private javax.swing.JScrollPane scrPhong;
    private javax.swing.JTable tblPhong;
    private javax.swing.JLabel lblSoDong;
    // End of variables declaration//GEN-END:variables

    // Số người chỉ có thể tăng vào ngày bắt đầu một hợp đồng.
    public static void kiemTraPhong(Phong p){
        java.util.List<HopDong> hopDong=dsHopDong();
        for(HopDong h:hopDong){
            if(!h.getMaPhong().equals(p.getMaPhong()) || !HopDong.HIEU_LUC.equals(h.getTrangThai())) continue;
            kiemTra(p.getTrangThai().equals("Hoạt động"), "Phòng còn hợp đồng.");
            LocalDate ngay=h.getNgayBatDau();
            if(ngay.isBefore(LocalDate.now())) ngay=LocalDate.now();
            kiemTra(choTrong(p,ngay,hopDong)>=0, "Vượt sức chứa phòng vào "+ngay);
        }
    }
}
