/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package vuvietdung;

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
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import static btnhom.DuLieuKyTucXa.*;
import static btnhom.XuLyDuLieu.*;

/**
 *
 * @author Administrator
 */
public class QuanLyYeuCauSuaChua extends javax.swing.JPanel {
    public static void docDuLieu(Statement st) throws SQLException{
        try(ResultSet rs=st.executeQuery("SELECT * FROM YeuCauSuaChua ORDER BY MaYC")){
            dsSuaChua.clear();
            while(rs.next()){
                YeuCauSuaChua x= new YeuCauSuaChua(rs.getString("MaYC"), rs.getString("MaTB"),
                        rs.getString("NoiDung"), rs.getDate("NgayYeuCau").toLocalDate(),
                        rs.getString("TrangThai"));
                dsSuaChua.add(x);
                TrangChu.docMa("YC",x.getMaYC());
            }
        }
    }

    private void themCSDL(YeuCauSuaChua x){
        String sql="INSERT INTO YeuCauSuaChua (MaYC,MaTB,NoiDung,NgayYeuCau,TrangThai) VALUES (?,?,?,?,?)";
        try(Connection conn=KetNoiCSDL.ketNoi()){
            try{
                TrangChu.batDauGhi(conn);
                try(PreparedStatement prest=conn.prepareStatement(sql)){
                    prest.setString(1,x.getMaYC());
                    prest.setString(2,x.getMaTB());
                    prest.setString(3,x.getNoiDung());
                    prest.setDate(4,Date.valueOf(x.getNgayYeuCau()));
                    prest.setString(5,x.getTrangThai());
                    if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                }
                QuanLyThietBi.dongBoThietBi(conn);
                TrangChu.luuGiaoDich(conn,"YC");
            }catch(SQLException ex){
                conn.rollback();
                throw ex;
            }
        }catch(SQLException ex){
            TrangChu.loiGhi(ex);
        }
    }

    private void suaCSDL(YeuCauSuaChua x){
        String sql="UPDATE YeuCauSuaChua SET MaTB=?,NoiDung=?,NgayYeuCau=?,TrangThai=? WHERE MaYC=?";
        try(Connection conn=KetNoiCSDL.ketNoi()){
            try{
                TrangChu.batDauGhi(conn);
                try(PreparedStatement prest=conn.prepareStatement(sql)){
                    prest.setString(1,x.getMaTB());
                    prest.setString(2,x.getNoiDung());
                    prest.setDate(3,Date.valueOf(x.getNgayYeuCau()));
                    prest.setString(4,x.getTrangThai());
                    prest.setString(5,x.getMaYC());
                    if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                }
                QuanLyThietBi.dongBoThietBi(conn);
                TrangChu.luuGiaoDich(conn,null);
            }catch(SQLException ex){
                conn.rollback();
                throw ex;
            }
        }catch(SQLException ex){
            TrangChu.loiGhi(ex);
        }
    }

    private void xoaCSDL(YeuCauSuaChua x){
        String sql="DELETE FROM YeuCauSuaChua WHERE MaYC=?";
        try(Connection conn=KetNoiCSDL.ketNoi()){
            try{
                TrangChu.batDauGhi(conn);
                try(PreparedStatement prest=conn.prepareStatement(sql)){
                    prest.setString(1,x.getMaYC());
                    if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                }
                QuanLyThietBi.dongBoThietBi(conn);
                TrangChu.luuGiaoDich(conn,null);
            }catch(SQLException ex){
                conn.rollback();
                throw ex;
            }
        }catch(SQLException ex){
            TrangChu.loiGhi(ex);
        }
    }


    private final BoChonNgay boNgayYeuCau;

    private final java.util.ArrayList<ThietBi> thietBiPhong= new java.util.ArrayList<>();

    private boolean coYeuCauMo(String maTB, YeuCauSuaChua cu){
        for(YeuCauSuaChua yc:dsSuaChua){
            if(yc!=cu && yc.getMaTB().equals(maTB) && !"Hoàn thành".equals(yc.getTrangThai())){
                return true;
            }
        }
        return false;
    }

    private void napThietBi(){
        YeuCauSuaChua cu=tblSuaChua.getSelectedRow()<0 ? null : daChon();
        thietBiPhong.clear();
        DefaultComboBoxModel<String> model= new DefaultComboBoxModel<>();
        for(ThietBi tb:dsThietBi){
            if(tb.getMaPhong().equals(cboPhong.getSelectedItem())){
                if(coYeuCauMo(tb.getMaTB(),cu) && (cu==null || !tb.getMaTB().equals(cu.getMaTB()))) continue;
                thietBiPhong.add(tb);
                String ten=tb.getTenTB();
                int so=1;
                while(model.getIndexOf(ten)>=0){
                    so++;
                    ten=tb.getTenTB()+" ("+so+")";
                }
                model.addElement(ten);
            }
        }
        cboTenTB.setModel(model);
        cboTenTB.setEnabled(!thietBiPhong.isEmpty());
        if(thietBiPhong.isEmpty()) cboTenTB.addItem("Không còn thiết bị để chọn");
        btnThem.setEnabled(!thietBiPhong.isEmpty() && cu==null);
    }

    private String maThietBi(){
        kiemTra(cboPhong.getSelectedIndex()>=0, "Hãy chọn phòng.");
        int i=cboTenTB.getSelectedIndex();
        kiemTra(i>=0 && i<thietBiPhong.size(), "Phòng không còn thiết bị để chọn.");
        return thietBiPhong.get(i).getMaTB();
    }

    private void lamMoi(){
        tblSuaChua.clearSelection();
        txtMaYC.setText(TrangChu.maMoi("YC"));
        if(cboPhong.getItemCount()>0) cboPhong.setSelectedIndex(0);
        else napThietBi();
        txtNoiDung.setText("");
        boNgayYeuCau.setNgay(LocalDate.now());
        if(cboTrangThai.getItemCount()>0){
            cboTrangThai.setSelectedIndex(0);
        }

        txtTim.setText("");
        hienThi();
    }
    private void hienThi(){
        DefaultTableModel model= (DefaultTableModel) tblSuaChua.getModel();
        tblSuaChua.clearSelection();
        tblSuaChua.getSelectionModel().setAnchorSelectionIndex(-1);
        tblSuaChua.getSelectionModel().setLeadSelectionIndex(-1);
        model.setRowCount(0);
        String tuKhoa=txtTim.getText().trim().toLowerCase(java.util.Locale.ROOT);
        int cot=cboTieuChi.getSelectedIndex()-1;
        for(YeuCauSuaChua x:dsSuaChua){
            ThietBi tb=timThietBi(x.getMaTB());
            Object[] dong= { x.getMaYC(), tb.getMaPhong(), tb.getTenTB(), x.getNoiDung(), x.getNgayYeuCau(), x.getTrangThai() };
            if(khop(dong, cot, tuKhoa)){
                model.addRow(dong);
            }
        }
        lblSoDong.setText("Số dòng: "+model.getRowCount());
        GiaoDienChung.canCot(tblSuaChua);
    }
    private YeuCauSuaChua daChon(){
        int dong=tblSuaChua.getSelectedRow();
        kiemTra(dong>=0, "Hãy chọn một dòng trong bảng.");
        return timSuaChua(tblSuaChua.getValueAt(dong, 0).toString());
    }
    private void luu(YeuCauSuaChua x, YeuCauSuaChua cu){
        kiemTra(!x.getNgayYeuCau().isAfter(LocalDate.now()), "Ngày yêu cầu không được ở tương lai.");
        if(cu==null){
            kiemTra(timSuaChua(x.getMaYC())==null, "Mã đã tồn tại.");
        } else{
            kiemTra(x.getMaYC().equals(cu.getMaYC()), "Không đổi mã đã chọn.");
        }
        if(cu==null || !"Hoàn thành".equals(x.getTrangThai())){
            kiemTra(!coYeuCauMo(x.getMaTB(),cu), "Thiết bị đã có yêu cầu đang xử lý.");
        }
        for(YeuCauSuaChua yc:dsSuaChua){
            if(yc!=cu && yc.getMaTB().equals(x.getMaTB()) && yc.getNgayYeuCau().equals(x.getNgayYeuCau())){
                kiemTra(!trungTen(yc.getNoiDung(),x.getNoiDung()),"Yêu cầu sửa chữa đã được ghi trong ngày.");
            }
        }
        int i=dsSuaChua.indexOf(cu);
        if(cu==null){
            dsSuaChua.add(x);
        }
        else{
            dsSuaChua.set(i, x);
        }
        if(cu!=null){
            timThietBi(cu.getMaTB()).setTinhTrang(tinhTrangTB(cu.getMaTB()));
        }
        timThietBi(x.getMaTB()).setTinhTrang(tinhTrangTB(x.getMaTB()));
        if(cu==null) themCSDL(x);
        else suaCSDL(x);
        lamMoi();
        lblSoDong.setText("Đã lưu "+x.getMaYC()+"   •   "+lblSoDong.getText());
    }

    /**
     * Creates new form QuanLyYeuCauSuaChua
     */
    public QuanLyYeuCauSuaChua(){
        initComponents();
        boNgayYeuCau= new BoChonNgay(cboNgayYeuCau, cboThangYeuCau, cboNamYeuCau);
        for(nguyenthanhdat.Phong phong:dsPhong){
            cboPhong.addItem(phong.getMaPhong());
        }
        cboPhong.addActionListener(e -> napThietBi());
        GiaoDienChung.bang(tblSuaChua);
        btnThem.setToolTipText("Nhấn Làm mới trước khi tiếp nhận yêu cầu khác.");
        lamMoi();
    }

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        try{
            String mayc=TrangChu.maMoi("YC"),
                   matb=maThietBi(),
                   noidung=nhap(txtNoiDung.getText().trim(), "Nội dung sự cố");
            LocalDate ngayyeucau=boNgayYeuCau.getNgay();
            String trangthai=nhap((String) cboTrangThai.getSelectedItem(), "Trạng thái");
            YeuCauSuaChua x= new YeuCauSuaChua(mayc, matb, noidung, ngayyeucau, trangthai);
            luu(x, null);
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        try{
            YeuCauSuaChua cu=daChon();
            String mayc=nhap(txtMaYC.getText().trim(), "Mã yêu cầu"),
                   matb=maThietBi(),
                   noidung=nhap(txtNoiDung.getText().trim(), "Nội dung sự cố");
            LocalDate ngayyeucau=boNgayYeuCau.getNgay();
            String trangthai=nhap((String) cboTrangThai.getSelectedItem(), "Trạng thái");
            YeuCauSuaChua x= new YeuCauSuaChua(mayc, matb, noidung, ngayyeucau, trangthai);
            luu(x, cu);
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        try{
            YeuCauSuaChua x=daChon();
            if(!xacNhan(this, "Xóa "+x.getMaYC()+"?")){
                return;
            }
            dsSuaChua.remove(x);
            timThietBi(x.getMaTB()).setTinhTrang(tinhTrangTB(x.getMaTB()));
            xoaCSDL(x);
            lamMoi();
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btnXoaActionPerformed

    private void btnTimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimActionPerformed
        hienThi();
        napThietBi();
        txtMaYC.setText(TrangChu.maMoi("YC"));
        txtNoiDung.setText("");
        cboTrangThai.setSelectedIndex(0);
        boNgayYeuCau.setNgay(LocalDate.now());
    }//GEN-LAST:event_btnTimActionPerformed

    private void btnMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMoiActionPerformed
        lamMoi();
    }//GEN-LAST:event_btnMoiActionPerformed


    private void tblSuaChuaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblSuaChuaMouseClicked
        int k=tblSuaChua.getSelectedRow();
        if(k<0){
            return;
        }
        YeuCauSuaChua x=daChon();
        ThietBi tb=timThietBi(x.getMaTB());
        txtMaYC.setText(x.getMaYC());
        cboPhong.setSelectedItem(tb.getMaPhong());
        cboTenTB.setSelectedIndex(thietBiPhong.indexOf(tb));
        txtNoiDung.setText(x.getNoiDung());
        boNgayYeuCau.setNgay(x.getNgayYeuCau());
        cboTrangThai.setSelectedItem(x.getTrangThai());
    }//GEN-LAST:event_tblSuaChuaMouseClicked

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
        pnlMaYC = new javax.swing.JPanel();
        lblMaYC = new javax.swing.JLabel();
        txtMaYC = new javax.swing.JTextField();
        pnlPhong = new javax.swing.JPanel();
        lblPhong = new javax.swing.JLabel();
        cboPhong = new javax.swing.JComboBox<String>();
        pnlTenTB = new javax.swing.JPanel();
        lblTenTB = new javax.swing.JLabel();
        cboTenTB = new javax.swing.JComboBox<String>();
        pnlNoiDung = new javax.swing.JPanel();
        lblNoiDung = new javax.swing.JLabel();
        txtNoiDung = new javax.swing.JTextField();
        pnlNgayYeuCau = new javax.swing.JPanel();
        lblNgayYeuCau = new javax.swing.JLabel();
        pnlChonNgayYeuCau = new javax.swing.JPanel();
        cboNgayYeuCau = new javax.swing.JComboBox<>();
        cboThangYeuCau = new javax.swing.JComboBox<>();
        cboNamYeuCau = new javax.swing.JComboBox<>();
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
        scrSuaChua = new javax.swing.JScrollPane();
        tblSuaChua = new javax.swing.JTable();
        lblSoDong = new javax.swing.JLabel();

        setBackground(new java.awt.Color(0xF1F5F9));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 12, 18));
        setLayout(new java.awt.BorderLayout(10, 10));
        pnlDau.setBackground(new java.awt.Color(0xF1F5F9));
        pnlDau.setLayout(new java.awt.BorderLayout(8, 8));
        lblTieuDe.setText("Quản lý yêu cầu sửa chữa");
        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblTieuDe.setForeground(new java.awt.Color(0x0F172A));
        pnlDau.add(lblTieuDe, java.awt.BorderLayout.NORTH);
        pnlNhapLieu.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNhapLieu.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 8, 12));
        pnlNhapLieu.setLayout(new java.awt.GridLayout(0, 3, 10, 10));
        pnlMaYC.setBackground(new java.awt.Color(0xFFFFFF));
        pnlMaYC.setLayout(new java.awt.BorderLayout(3, 3));
        lblMaYC.setText("Mã yêu cầu");
        lblMaYC.setForeground(new java.awt.Color(0x475569));
        pnlMaYC.add(lblMaYC, java.awt.BorderLayout.NORTH);
        txtMaYC.setPreferredSize(new java.awt.Dimension(170, 35));
        txtMaYC.setEditable(false);
        pnlMaYC.add(txtMaYC, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlMaYC);
        pnlPhong.setBackground(new java.awt.Color(0xFFFFFF));
        pnlPhong.setLayout(new java.awt.BorderLayout(3, 3));
        lblPhong.setText("Phòng");
        lblPhong.setForeground(new java.awt.Color(0x475569));
        pnlPhong.add(lblPhong, java.awt.BorderLayout.NORTH);
        cboPhong.setPreferredSize(new java.awt.Dimension(170, 35));
        cboPhong.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {  }));
        pnlPhong.add(cboPhong, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlPhong);
        pnlTenTB.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTenTB.setLayout(new java.awt.BorderLayout(3, 3));
        lblTenTB.setText("Tên thiết bị");
        lblTenTB.setForeground(new java.awt.Color(0x475569));
        pnlTenTB.add(lblTenTB, java.awt.BorderLayout.NORTH);
        cboTenTB.setPreferredSize(new java.awt.Dimension(170, 35));
        cboTenTB.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {  }));
        pnlTenTB.add(cboTenTB, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlTenTB);
        pnlNoiDung.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNoiDung.setLayout(new java.awt.BorderLayout(3, 3));
        lblNoiDung.setText("Nội dung sự cố");
        lblNoiDung.setForeground(new java.awt.Color(0x475569));
        pnlNoiDung.add(lblNoiDung, java.awt.BorderLayout.NORTH);
        txtNoiDung.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlNoiDung.add(txtNoiDung, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlNoiDung);
        pnlNgayYeuCau.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNgayYeuCau.setLayout(new java.awt.BorderLayout(3, 3));
        lblNgayYeuCau.setText("Ngày yêu cầu (ngày / tháng / năm)");
        lblNgayYeuCau.setForeground(new java.awt.Color(0x475569));
        pnlNgayYeuCau.add(lblNgayYeuCau, java.awt.BorderLayout.NORTH);
        pnlChonNgayYeuCau.setBackground(java.awt.Color.WHITE);
        pnlChonNgayYeuCau.setPreferredSize(new java.awt.Dimension(224, 35));
        pnlChonNgayYeuCau.setLayout(new java.awt.GridLayout(1, 3, 4, 0));
        cboNgayYeuCau.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Ngày"}));
        pnlChonNgayYeuCau.add(cboNgayYeuCau);
        cboThangYeuCau.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Tháng"}));
        pnlChonNgayYeuCau.add(cboThangYeuCau);
        cboNamYeuCau.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Năm"}));
        pnlChonNgayYeuCau.add(cboNamYeuCau);
        pnlNgayYeuCau.add(pnlChonNgayYeuCau, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlNgayYeuCau);
        pnlTrangThai.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTrangThai.setLayout(new java.awt.BorderLayout(3, 3));
        lblTrangThai.setText("Trạng thái");
        lblTrangThai.setForeground(new java.awt.Color(0x475569));
        pnlTrangThai.add(lblTrangThai, java.awt.BorderLayout.NORTH);
        cboTrangThai.setPreferredSize(new java.awt.Dimension(170, 35));
        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Chờ xử lý", "Đang sửa", "Hoàn thành" }));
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
        btnThem.setPreferredSize(new java.awt.Dimension(112, 36));
        btnThem.setText("Tiếp nhận");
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
        cboTieuChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Mã yêu cầu", "Phòng", "Tên thiết bị", "Nội dung sự cố", "Ngày yêu cầu", "Trạng thái" }));
        pnlTim.add(cboTieuChi, java.awt.BorderLayout.CENTER);
        txtTim.setPreferredSize(new java.awt.Dimension(290, 34));
        pnlTim.add(txtTim, java.awt.BorderLayout.EAST);
        pnlThaoTac.add(pnlTim);
        pnlDau.add(pnlThaoTac, java.awt.BorderLayout.SOUTH);
        add(pnlDau, java.awt.BorderLayout.NORTH);
        tblSuaChua.setBackground(new java.awt.Color(0xFFFFFF));
        tblSuaChua.setForeground(new java.awt.Color(0x1E293B));
        tblSuaChua.setSelectionBackground(new java.awt.Color(0xDBEAFE));
        tblSuaChua.setSelectionForeground(new java.awt.Color(0x1E3A8A));
        tblSuaChua.setGridColor(new java.awt.Color(0xE2E8F0));
        tblSuaChua.setRowHeight(30);
        tblSuaChua.setModel(new javax.swing.table.DefaultTableModel(new Object[0][],
                new String[] { "Mã yêu cầu", "Phòng", "Tên thiết bị", "Nội dung sự cố", "Ngày yêu cầu", "Trạng thái" }) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblSuaChua.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblSuaChuaMouseClicked(evt);
            }
        });
        scrSuaChua.setViewportView(tblSuaChua);
        add(scrSuaChua, java.awt.BorderLayout.CENTER);
        lblSoDong.setText("Danh sách");
        lblSoDong.setForeground(new java.awt.Color(0x475569));
        add(lblSoDong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlDau;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JPanel pnlNhapLieu;
    private javax.swing.JPanel pnlMaYC;
    private javax.swing.JLabel lblMaYC;
    private javax.swing.JTextField txtMaYC;
    private javax.swing.JPanel pnlPhong;
    private javax.swing.JLabel lblPhong;
    private javax.swing.JComboBox<String> cboPhong;
    private javax.swing.JPanel pnlTenTB;
    private javax.swing.JLabel lblTenTB;
    private javax.swing.JComboBox<String> cboTenTB;
    private javax.swing.JPanel pnlNoiDung;
    private javax.swing.JLabel lblNoiDung;
    private javax.swing.JTextField txtNoiDung;
    private javax.swing.JPanel pnlNgayYeuCau;
    private javax.swing.JLabel lblNgayYeuCau;
    private javax.swing.JPanel pnlChonNgayYeuCau;
    private javax.swing.JComboBox<String> cboNgayYeuCau;
    private javax.swing.JComboBox<String> cboThangYeuCau;
    private javax.swing.JComboBox<String> cboNamYeuCau;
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
    private javax.swing.JScrollPane scrSuaChua;
    private javax.swing.JTable tblSuaChua;
    private javax.swing.JLabel lblSoDong;
    // End of variables declaration//GEN-END:variables
}
