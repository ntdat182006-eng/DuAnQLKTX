/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package nguyenducdat;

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
import java.time.YearMonth;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import static btnhom.DuLieuKyTucXa.*;
import static btnhom.XuLyDuLieu.*;

/**
 *
 * @author Administrator
 */
public class QuanLyHoaDonVaThanhToan extends javax.swing.JPanel {
    public static void docDuLieu(Statement st) throws SQLException{
        try(ResultSet rs=st.executeQuery("SELECT * FROM HoaDon ORDER BY MaHD")){
            dsHoaDon.clear();
            while(rs.next()){
                HoaDon x= new HoaDon(rs.getString("MaHD"), rs.getString("MaPhong"),
                        YearMonth.from(rs.getDate("Thang").toLocalDate()), rs.getLong("TienPhong"),
                        rs.getLong("TienDien"), rs.getLong("TienNuoc"),
                        rs.getLong("TienDV"), rs.getString("TrangThai"));
                dsHoaDon.add(x);
                TrangChu.docMa("BILL",x.getMaHD());
            }
        }
    }

    private void themCSDL(HoaDon x){
        String sql="INSERT INTO HoaDon (MaHD,MaPhong,Thang,TienPhong,TienDien,TienNuoc,TienDV,TrangThai) VALUES (?,?,?,?,?,?,?,?)";
        try(Connection conn=KetNoiCSDL.ketNoi()){
            try{
                TrangChu.batDauGhi(conn);
                try(PreparedStatement prest=conn.prepareStatement(sql)){
                    prest.setString(1,x.getMaHD());
                    prest.setString(2,x.getMaPhong());
                    prest.setDate(3,Date.valueOf(x.getThang().atDay(1)));
                    prest.setLong(4,x.getTienPhong());
                    prest.setLong(5,x.getTienDien());
                    prest.setLong(6,x.getTienNuoc());
                    prest.setLong(7,x.getTienDV());
                    prest.setString(8,x.getTrangThai());
                    if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                }
                TrangChu.luuGiaoDich(conn,"BILL");
            }catch(SQLException ex){
                conn.rollback();
                throw ex;
            }
        }catch(SQLException ex){
            TrangChu.loiGhi(ex);
        }
    }

    private void suaCSDL(HoaDon x){
        String sql="UPDATE HoaDon SET MaPhong=?,Thang=?,TienPhong=?,TienDien=?,TienNuoc=?,TienDV=?,TrangThai=? WHERE MaHD=?";
        try(Connection conn=KetNoiCSDL.ketNoi()){
            try{
                TrangChu.batDauGhi(conn);
                try(PreparedStatement prest=conn.prepareStatement(sql)){
                    prest.setString(1,x.getMaPhong());
                    prest.setDate(2,Date.valueOf(x.getThang().atDay(1)));
                    prest.setLong(3,x.getTienPhong());
                    prest.setLong(4,x.getTienDien());
                    prest.setLong(5,x.getTienNuoc());
                    prest.setLong(6,x.getTienDV());
                    prest.setString(7,x.getTrangThai());
                    prest.setString(8,x.getMaHD());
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

    private void xoaCSDL(HoaDon x){
        String sql="DELETE FROM HoaDon WHERE MaHD=?";
        try(Connection conn=KetNoiCSDL.ketNoi()){
            try{
                TrangChu.batDauGhi(conn);
                try(PreparedStatement prest=conn.prepareStatement(sql)){
                    prest.setString(1,x.getMaHD());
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

    public static void dongBoHoaDon(Connection conn) throws SQLException{
        try(PreparedStatement p=conn.prepareStatement("UPDATE HoaDon SET TienPhong=?,TienDien=?,TienNuoc=?,TienDV=? WHERE MaHD=? AND TrangThai='Chưa thanh toán'")){
            for(HoaDon h:dsHoaDon){
                if(h.getTrangThai().equals("Đã thanh toán")) continue;
                p.setLong(1,h.getTienPhong());
                p.setLong(2,h.getTienDien());
                p.setLong(3,h.getTienNuoc());
                p.setLong(4,h.getTienDV());
                p.setString(5,h.getMaHD());
                p.addBatch();
            }
            p.executeBatch();
        }
    }


    private final BoChonNgay boThang;

    private void lamMoi(){
        cboTrangThai.setSelectedIndex(0);
        txtMaHD.setText(TrangChu.maMoi("BILL"));
        if(cboMaPhong.getItemCount()>0){
            cboMaPhong.setSelectedIndex(0);
        }
        boThang.setThang(YearMonth.now());

        txtTim.setText("");
        hienThi();
    }
    private void hienThi(){
        DefaultTableModel model= (DefaultTableModel) tblHoaDon.getModel();
        model.setRowCount(0);
        String tuKhoa=txtTim.getText().trim().toLowerCase(java.util.Locale.ROOT);
        int cot=cboTieuChi.getSelectedIndex()-1;
        for(HoaDon x:dsHoaDon){
            Object[] dong= {
                x.getMaHD(), x.getMaPhong(), x.getThang(), tien(x.getTienPhong()),
                tien(x.getTienDien()), tien(x.getTienNuoc()), tien(x.getTienDV()), x.getTrangThai(),
                tien(x.tongTien())
            };
            if(khop(dong, cot, tuKhoa)){
                model.addRow(dong);
            }
        }
        lblSoDong.setText("Số dòng: "+model.getRowCount());
        GiaoDienChung.canCot(tblHoaDon);
    }
    private HoaDon daChon(){
        int dong=tblHoaDon.getSelectedRow();
        kiemTra(dong>=0, "Hãy chọn một dòng trong bảng.");
        return timHoaDon(tblHoaDon.getValueAt(dong, 0).toString());
    }
    private void kiemTraXoa(HoaDon x){
        kiemTra(!x.getTrangThai().equals("Đã thanh toán"), "Hóa đơn đã trả.");
    }
    private void luu(HoaDon x, HoaDon cu){
        if(cu==null){
            kiemTra(timHoaDon(x.getMaHD())==null, "Mã đã tồn tại.");
        } else{
            kiemTra(x.getMaHD().equals(cu.getMaHD()), "Không đổi mã đã chọn.");
        }
        int i=dsHoaDon.indexOf(cu);
        if(cu==null){
            dsHoaDon.add(x);
        }
        else{
            dsHoaDon.set(i, x);
        }
        try{
            if(cu!=null && cu.getTrangThai().equals("Đã thanh toán")){
                kiemTra(x.getMaPhong().equals(cu.getMaPhong()) && x.getThang().equals(cu.getThang()), "Không đổi phòng, kỳ của hóa đơn đã trả.");
                kiemTra(!x.getTrangThai().equals("Đã thanh toán"), "Hóa đơn đã thanh toán.");
            }
            for(HoaDon hd:dsHoaDon){
                kiemTra(hd==x || !hd.getMaPhong().equals(x.getMaPhong()) || !hd.getThang().equals(x.getThang()), "Phòng đã có hóa đơn tháng này.");
            }
            capNhatHoaDon();
        } catch (RuntimeException ex){
            if(cu==null){
                dsHoaDon.remove(x);
            }
            else{
                dsHoaDon.set(i, cu);
            }
            throw ex;
        }
        if(cu==null) themCSDL(x);
        else suaCSDL(x);
        lamMoi();
        lblSoDong.setText("Đã lưu "+x.getMaHD()+"   •   "+lblSoDong.getText());
    }

    /**
     * Creates new form QuanLyHoaDonVaThanhToan
     */
    public QuanLyHoaDonVaThanhToan(){
        initComponents();
        boThang= new BoChonNgay(null, cboThang, cboNam);
        for(Phong item:dsPhong){
            cboMaPhong.addItem(item.getMaPhong());
        }
        GiaoDienChung.bang(tblHoaDon, 3, 4, 5, 6, 8);
        lamMoi();
    }

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        try{
            String mahd=TrangChu.maMoi("BILL"),
                   maphong=nhap((String) cboMaPhong.getSelectedItem(), "Tên phòng");
            YearMonth thang=boThang.getThang();
            HoaDon x= lapHoaDon(mahd, maphong, thang);
            x.setTrangThai((String) cboTrangThai.getSelectedItem());
            luu(x, null);
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (ArithmeticException ex){
            JOptionPane.showMessageDialog(this, "Số tiền quá lớn.");
        }
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        try{
            HoaDon cu=daChon();
            String mahd=nhap(txtMaHD.getText().trim(), "Mã hóa đơn"),
                   maphong=nhap((String) cboMaPhong.getSelectedItem(), "Tên phòng");
            YearMonth thang=boThang.getThang();
            HoaDon x= lapHoaDon(mahd, maphong, thang);
            x.setTrangThai((String) cboTrangThai.getSelectedItem());
            if(!cu.getTrangThai().equals(x.getTrangThai()) && !xacNhan(this,"Chuyển hóa đơn sang "+x.getTrangThai()+"?")){
                return;
            }
            luu(x, cu);
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (ArithmeticException ex){
            JOptionPane.showMessageDialog(this, "Số tiền quá lớn.");
        }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        try{
            HoaDon x=daChon();
            kiemTraXoa(x);
            if(!xacNhan(this, "Xóa "+x.getMaHD()+"?")){
                return;
            }
            int i=dsHoaDon.indexOf(x);
            dsHoaDon.remove(i);
            try{
                capNhatHoaDon();
            } catch (RuntimeException ex){
                dsHoaDon.add(i, x);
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



    private void btnBillActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBillActionPerformed
        try{
            XuatBaoCao.luu(this, "HoaDon_"+daChon().getMaHD(), ".txt", XuatBaoCao.hoaDon(tblHoaDon));
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btnBillActionPerformed


    private void tblHoaDonMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblHoaDonMouseClicked
        int k=tblHoaDon.getSelectedRow();
        if(k<0){
            return;
        }
        txtMaHD.setText(tblHoaDon.getValueAt(k, 0)+"");
        cboMaPhong.setSelectedItem(tblHoaDon.getValueAt(k, 1));
        boThang.setThang((YearMonth) tblHoaDon.getValueAt(k, 2));
        cboTrangThai.setSelectedItem(tblHoaDon.getValueAt(k, 7));
        txtMaHD.setEditable(false);
    }//GEN-LAST:event_tblHoaDonMouseClicked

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
        pnlDau = new javax.swing.JPanel();
        lblTieuDe = new javax.swing.JLabel();
        pnlNhapLieu = new javax.swing.JPanel();
        pnlMaHD = new javax.swing.JPanel();
        lblMaHD = new javax.swing.JLabel();
        txtMaHD = new javax.swing.JTextField();
        pnlMaPhong = new javax.swing.JPanel();
        lblMaPhong = new javax.swing.JLabel();
        cboMaPhong = new javax.swing.JComboBox<String>();
        pnlThang = new javax.swing.JPanel();
        lblThang = new javax.swing.JLabel();
        pnlChonThang = new javax.swing.JPanel();
        cboThang = new javax.swing.JComboBox<>();
        cboNam = new javax.swing.JComboBox<>();
        pnlThaoTac = new javax.swing.JPanel();
        pnlNut = new javax.swing.JPanel();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnTim = new javax.swing.JButton();
        btnMoi = new javax.swing.JButton();
        pnlTacVu = new javax.swing.JPanel();
        btnBill = new javax.swing.JButton();
        pnlTim = new javax.swing.JPanel();
        lblTim = new javax.swing.JLabel();
        cboTieuChi = new javax.swing.JComboBox<String>();
        txtTim = new javax.swing.JTextField();
        scrHoaDon = new javax.swing.JScrollPane();
        tblHoaDon = new javax.swing.JTable();
        lblSoDong = new javax.swing.JLabel();

        setBackground(new java.awt.Color(0xF1F5F9));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 12, 18));
        setLayout(new java.awt.BorderLayout(10, 10));
        pnlDau.setBackground(new java.awt.Color(0xF1F5F9));
        pnlDau.setLayout(new java.awt.BorderLayout(8, 8));
        lblTieuDe.setText("Quản lý hóa đơn và thanh toán");
        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblTieuDe.setForeground(new java.awt.Color(0x0F172A));
        pnlDau.add(lblTieuDe, java.awt.BorderLayout.NORTH);
        pnlNhapLieu.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNhapLieu.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 8, 12));
        pnlNhapLieu.setLayout(new java.awt.GridLayout(0, 3, 10, 10));
        pnlMaHD.setBackground(new java.awt.Color(0xFFFFFF));
        pnlMaHD.setLayout(new java.awt.BorderLayout(3, 3));
        lblMaHD.setText("Mã hóa đơn");
        lblMaHD.setForeground(new java.awt.Color(0x475569));
        pnlMaHD.add(lblMaHD, java.awt.BorderLayout.NORTH);
        txtMaHD.setPreferredSize(new java.awt.Dimension(170, 35));
        txtMaHD.setEditable(false);
        pnlMaHD.add(txtMaHD, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlMaHD);
        pnlMaPhong.setBackground(new java.awt.Color(0xFFFFFF));
        pnlMaPhong.setLayout(new java.awt.BorderLayout(3, 3));
        lblMaPhong.setText("Tên phòng");
        lblMaPhong.setForeground(new java.awt.Color(0x475569));
        pnlMaPhong.add(lblMaPhong, java.awt.BorderLayout.NORTH);
        cboMaPhong.setPreferredSize(new java.awt.Dimension(170, 35));
        cboMaPhong.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {  }));
        pnlMaPhong.add(cboMaPhong, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlMaPhong);
        pnlThang.setBackground(new java.awt.Color(0xFFFFFF));
        pnlThang.setLayout(new java.awt.BorderLayout(3, 3));
        lblThang.setText("Tháng (tháng / năm)");
        lblThang.setForeground(new java.awt.Color(0x475569));
        pnlThang.add(lblThang, java.awt.BorderLayout.NORTH);
        pnlChonThang.setBackground(java.awt.Color.WHITE);
        pnlChonThang.setPreferredSize(new java.awt.Dimension(176, 35));
        pnlChonThang.setLayout(new java.awt.GridLayout(1, 2, 4, 0));
        cboThang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Tháng"}));
        pnlChonThang.add(cboThang);
        cboNam.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Năm"}));
        pnlChonThang.add(cboNam);
        pnlThang.add(pnlChonThang, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlThang);
        pnlTrangThai.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTrangThai.setLayout(new java.awt.BorderLayout(3, 3));
        lblTrangThai.setText("Thanh toán");
        lblTrangThai.setForeground(new java.awt.Color(0x475569));
        pnlTrangThai.add(lblTrangThai, java.awt.BorderLayout.NORTH);
        cboTrangThai.setPreferredSize(new java.awt.Dimension(170, 35));
        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Chưa thanh toán", "Đã thanh toán" }));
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
        btnThem.setPreferredSize(new java.awt.Dimension(128, 36));
        btnThem.setText("Lập hóa đơn");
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
        btnBill.setBackground(new java.awt.Color(0x0F766E));
        btnBill.setForeground(java.awt.Color.WHITE);
        btnBill.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnBill.setPreferredSize(new java.awt.Dimension(175, 36));
        btnBill.setText("Xuất hóa đơn TXT");
        btnBill.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBillActionPerformed(evt);
            }
        });
        pnlTacVu.add(btnBill);
        pnlThaoTac.add(pnlTacVu);
        pnlTim.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTim.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 6, 0, 6));
        pnlTim.setLayout(new java.awt.BorderLayout(8, 8));
        lblTim.setText("Tìm theo");
        pnlTim.add(lblTim, java.awt.BorderLayout.WEST);
        cboTieuChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Mã hóa đơn", "Tên phòng", "Tháng", "Tiền phòng", "Tiền điện", "Tiền nước", "Dịch vụ và xe", "Trạng thái", "Tổng tiền" }));
        pnlTim.add(cboTieuChi, java.awt.BorderLayout.CENTER);
        txtTim.setPreferredSize(new java.awt.Dimension(290, 34));
        pnlTim.add(txtTim, java.awt.BorderLayout.EAST);
        pnlThaoTac.add(pnlTim);
        pnlDau.add(pnlThaoTac, java.awt.BorderLayout.SOUTH);
        add(pnlDau, java.awt.BorderLayout.NORTH);
        tblHoaDon.setBackground(new java.awt.Color(0xFFFFFF));
        tblHoaDon.setForeground(new java.awt.Color(0x1E293B));
        tblHoaDon.setSelectionBackground(new java.awt.Color(0xDBEAFE));
        tblHoaDon.setSelectionForeground(new java.awt.Color(0x1E3A8A));
        tblHoaDon.setGridColor(new java.awt.Color(0xE2E8F0));
        tblHoaDon.setRowHeight(30);
        tblHoaDon.setModel(new javax.swing.table.DefaultTableModel(new Object[0][],
                new String[] { "Mã hóa đơn", "Tên phòng", "Tháng", "Tiền phòng", "Tiền điện", "Tiền nước", "Dịch vụ và xe", "Trạng thái", "Tổng tiền" }) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblHoaDon.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblHoaDonMouseClicked(evt);
            }
        });
        scrHoaDon.setViewportView(tblHoaDon);
        add(scrHoaDon, java.awt.BorderLayout.CENTER);
        lblSoDong.setText("Danh sách");
        lblSoDong.setForeground(new java.awt.Color(0x475569));
        add(lblSoDong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlTrangThai;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JPanel pnlDau;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JPanel pnlNhapLieu;
    private javax.swing.JPanel pnlMaHD;
    private javax.swing.JLabel lblMaHD;
    private javax.swing.JTextField txtMaHD;
    private javax.swing.JPanel pnlMaPhong;
    private javax.swing.JLabel lblMaPhong;
    private javax.swing.JComboBox<String> cboMaPhong;
    private javax.swing.JPanel pnlThang;
    private javax.swing.JLabel lblThang;
    private javax.swing.JPanel pnlChonThang;
    private javax.swing.JComboBox<String> cboThang;
    private javax.swing.JComboBox<String> cboNam;
    private javax.swing.JPanel pnlThaoTac;
    private javax.swing.JPanel pnlNut;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnXoa;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnMoi;
    private javax.swing.JPanel pnlTacVu;
    private javax.swing.JButton btnBill;
    private javax.swing.JPanel pnlTim;
    private javax.swing.JLabel lblTim;
    private javax.swing.JComboBox<String> cboTieuChi;
    private javax.swing.JTextField txtTim;
    private javax.swing.JScrollPane scrHoaDon;
    private javax.swing.JTable tblHoaDon;
    private javax.swing.JLabel lblSoDong;
    // End of variables declaration//GEN-END:variables
}
