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
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import static btnhom.DuLieuKyTucXa.*;
import static btnhom.XuLyDuLieu.*;

/**
 *
 * @author Administrator
 */
public class QuanLyKhoanChi extends javax.swing.JPanel {
    public static void docDuLieu(Statement st) throws SQLException{
        try(ResultSet rs=st.executeQuery("SELECT * FROM KhoanChi ORDER BY MaChi")){
            dsKhoanChi.clear();
            while(rs.next()){
                KhoanChi x= new KhoanChi(rs.getString("MaChi"), rs.getString("NoiDung"),
                        rs.getDate("NgayChi").toLocalDate(), rs.getLong("SoTien"),
                        rs.getString("LoaiChi"));
                dsKhoanChi.add(x);
                TrangChu.docMa("KC",x.getMaChi());
            }
        }
    }

    private void themCSDL(KhoanChi x){
        String sql="INSERT INTO KhoanChi (MaChi,NoiDung,NgayChi,SoTien,LoaiChi) VALUES (?,?,?,?,?)";
        try(Connection conn=KetNoiCSDL.ketNoi()){
            try{
                TrangChu.batDauGhi(conn);
                try(PreparedStatement prest=conn.prepareStatement(sql)){
                    prest.setString(1,x.getMaChi());
                    prest.setString(2,x.getNoiDung());
                    prest.setDate(3,Date.valueOf(x.getNgayChi()));
                    prest.setLong(4,x.getSoTien());
                    prest.setString(5,x.getLoaiChi());
                    if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                }
                TrangChu.luuGiaoDich(conn,"KC");
            }catch(SQLException ex){
                conn.rollback();
                throw ex;
            }
        }catch(SQLException ex){
            TrangChu.loiGhi(ex);
        }
    }

    private void suaCSDL(KhoanChi x){
        String sql="UPDATE KhoanChi SET NoiDung=?,NgayChi=?,SoTien=?,LoaiChi=? WHERE MaChi=?";
        try(Connection conn=KetNoiCSDL.ketNoi()){
            try{
                TrangChu.batDauGhi(conn);
                try(PreparedStatement prest=conn.prepareStatement(sql)){
                    prest.setString(1,x.getNoiDung());
                    prest.setDate(2,Date.valueOf(x.getNgayChi()));
                    prest.setLong(3,x.getSoTien());
                    prest.setString(4,x.getLoaiChi());
                    prest.setString(5,x.getMaChi());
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

    private void xoaCSDL(KhoanChi x){
        String sql="DELETE FROM KhoanChi WHERE MaChi=?";
        try(Connection conn=KetNoiCSDL.ketNoi()){
            try{
                TrangChu.batDauGhi(conn);
                try(PreparedStatement prest=conn.prepareStatement(sql)){
                    prest.setString(1,x.getMaChi());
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


    private final BoChonNgay boNgayChi;

    private void lamMoi(){
        txtMaChi.setText(TrangChu.maMoi("KC"));
        txtNoiDung.setText("");
        boNgayChi.setNgay(LocalDate.now());
        txtSoTien.setText("");
        if(cboLoaiChi.getItemCount()>0){
            cboLoaiChi.setSelectedIndex(0);
        }

        txtTim.setText("");
        hienThi();
    }
    private void hienThi(){
        DefaultTableModel model= (DefaultTableModel) tblKhoanChi.getModel();
        model.setRowCount(0);
        String tuKhoa=txtTim.getText().trim().toLowerCase(java.util.Locale.ROOT);
        int cot=cboTieuChi.getSelectedIndex()-1;
        for(KhoanChi x:dsKhoanChi){
            Object[] dong= {
                x.getMaChi(), x.getNoiDung(), x.getNgayChi(), tien(x.getSoTien()), x.getLoaiChi()
            };
            if(khop(dong, cot, tuKhoa)){
                model.addRow(dong);
            }
        }
        lblSoDong.setText("Số dòng: "+model.getRowCount());
        GiaoDienChung.canCot(tblKhoanChi);
    }
    private KhoanChi daChon(){
        int dong=tblKhoanChi.getSelectedRow();
        kiemTra(dong>=0, "Hãy chọn một dòng trong bảng.");
        return timKhoanChi(tblKhoanChi.getValueAt(dong, 0).toString());
    }
    private void luu(KhoanChi x, KhoanChi cu){
        if(cu==null){
            kiemTra(timKhoanChi(x.getMaChi())==null, "Mã đã tồn tại.");
        } else{
            kiemTra(x.getMaChi().equals(cu.getMaChi()), "Không đổi mã đã chọn.");
        }
        kiemTra(x.getSoTien()>0, "Tiền chi phải dương.");
        kiemTra(!x.getNgayChi().isAfter(LocalDate.now()),"Ngày chi không được ở tương lai.");
        for(KhoanChi kc:dsKhoanChi){
            if(kc!=cu && kc.getNgayChi().equals(x.getNgayChi()) && kc.getSoTien()==x.getSoTien()
                    && kc.getLoaiChi().equals(x.getLoaiChi()) && trungTen(kc.getNoiDung(),x.getNoiDung())){
                if(!xacNhan(this,"Trùng khoản chi "+kc.getMaChi()+". Bạn vẫn muốn lưu?")) return;
                break;
            }
        }
        int i=dsKhoanChi.indexOf(cu);
        if(cu==null){
            dsKhoanChi.add(x);
        }
        else{
            dsKhoanChi.set(i, x);
        }
        if(cu==null) themCSDL(x);
        else suaCSDL(x);
        lamMoi();
        lblSoDong.setText("Đã lưu "+x.getMaChi()+"   •   "+lblSoDong.getText());
    }

    /**
     * Creates new form QuanLyKhoanChi
     */
    public QuanLyKhoanChi(){
        initComponents();
        boNgayChi= new BoChonNgay(cboNgayChi, cboThangChi, cboNamChi);
        GiaoDienChung.bang(tblKhoanChi, 3);
        lamMoi();
    }

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        try{
            String machi=TrangChu.maMoi("KC"),
                   noidung=nhap(txtNoiDung.getText().trim(), "Nội dung");
            LocalDate ngaychi=boNgayChi.getNgay();
            long sotien=so(txtSoTien.getText().trim(), "Số tiền");
            String loaichi=nhap((String) cboLoaiChi.getSelectedItem(), "Loại chi");
            KhoanChi x= new KhoanChi(machi, noidung, ngaychi, sotien, loaichi);
            luu(x, null);
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        try{
            KhoanChi cu=daChon();
            String machi=nhap(txtMaChi.getText().trim(), "Mã chi"),
                   noidung=nhap(txtNoiDung.getText().trim(), "Nội dung");
            LocalDate ngaychi=boNgayChi.getNgay();
            long sotien=so(txtSoTien.getText().trim(), "Số tiền");
            String loaichi=nhap((String) cboLoaiChi.getSelectedItem(), "Loại chi");
            KhoanChi x= new KhoanChi(machi, noidung, ngaychi, sotien, loaichi);
            luu(x, cu);
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        try{
            KhoanChi x=daChon();
            if(!xacNhan(this, "Xóa "+x.getMaChi()+"?")){
                return;
            }
            dsKhoanChi.remove(x);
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
            XuatBaoCao.luu(this, "QuanLyKhoanChi", ".txt", XuatBaoCao.danhSach(tblKhoanChi, "Quản lý khoản chi"));
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btnXuatActionPerformed

    private void tblKhoanChiMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblKhoanChiMouseClicked
        int k=tblKhoanChi.getSelectedRow();
        if(k<0){
            return;
        }
        txtMaChi.setText(tblKhoanChi.getValueAt(k, 0)+"");
        txtNoiDung.setText(tblKhoanChi.getValueAt(k, 1)+"");
        boNgayChi.setNgay((LocalDate) tblKhoanChi.getValueAt(k, 2));
        txtSoTien.setText(tblKhoanChi.getValueAt(k, 3).toString().replace(".", "").replace(" VNĐ", ""));
        cboLoaiChi.setSelectedItem(tblKhoanChi.getValueAt(k, 4));
        txtMaChi.setEditable(false);
    }//GEN-LAST:event_tblKhoanChiMouseClicked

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
        pnlMaChi = new javax.swing.JPanel();
        lblMaChi = new javax.swing.JLabel();
        txtMaChi = new javax.swing.JTextField();
        pnlNoiDung = new javax.swing.JPanel();
        lblNoiDung = new javax.swing.JLabel();
        txtNoiDung = new javax.swing.JTextField();
        pnlNgayChi = new javax.swing.JPanel();
        lblNgayChi = new javax.swing.JLabel();
        pnlChonNgayChi = new javax.swing.JPanel();
        cboNgayChi = new javax.swing.JComboBox<>();
        cboThangChi = new javax.swing.JComboBox<>();
        cboNamChi = new javax.swing.JComboBox<>();
        pnlSoTien = new javax.swing.JPanel();
        lblSoTien = new javax.swing.JLabel();
        txtSoTien = new javax.swing.JTextField();
        pnlLoaiChi = new javax.swing.JPanel();
        lblLoaiChi = new javax.swing.JLabel();
        cboLoaiChi = new javax.swing.JComboBox<String>();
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
        scrKhoanChi = new javax.swing.JScrollPane();
        tblKhoanChi = new javax.swing.JTable();
        lblSoDong = new javax.swing.JLabel();

        setBackground(new java.awt.Color(0xF1F5F9));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 12, 18));
        setLayout(new java.awt.BorderLayout(10, 10));
        pnlDau.setBackground(new java.awt.Color(0xF1F5F9));
        pnlDau.setLayout(new java.awt.BorderLayout(8, 8));
        lblTieuDe.setText("Quản lý khoản chi");
        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblTieuDe.setForeground(new java.awt.Color(0x0F172A));
        pnlDau.add(lblTieuDe, java.awt.BorderLayout.NORTH);
        pnlNhapLieu.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNhapLieu.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 8, 12));
        pnlNhapLieu.setLayout(new java.awt.GridLayout(0, 3, 10, 10));
        pnlMaChi.setBackground(new java.awt.Color(0xFFFFFF));
        pnlMaChi.setLayout(new java.awt.BorderLayout(3, 3));
        lblMaChi.setText("Mã chi");
        lblMaChi.setForeground(new java.awt.Color(0x475569));
        pnlMaChi.add(lblMaChi, java.awt.BorderLayout.NORTH);
        txtMaChi.setPreferredSize(new java.awt.Dimension(170, 35));
        txtMaChi.setEditable(false);
        pnlMaChi.add(txtMaChi, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlMaChi);
        pnlNoiDung.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNoiDung.setLayout(new java.awt.BorderLayout(3, 3));
        lblNoiDung.setText("Nội dung");
        lblNoiDung.setForeground(new java.awt.Color(0x475569));
        pnlNoiDung.add(lblNoiDung, java.awt.BorderLayout.NORTH);
        txtNoiDung.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlNoiDung.add(txtNoiDung, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlNoiDung);
        pnlNgayChi.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNgayChi.setLayout(new java.awt.BorderLayout(3, 3));
        lblNgayChi.setText("Ngày chi (ngày / tháng / năm)");
        lblNgayChi.setForeground(new java.awt.Color(0x475569));
        pnlNgayChi.add(lblNgayChi, java.awt.BorderLayout.NORTH);
        pnlChonNgayChi.setBackground(java.awt.Color.WHITE);
        pnlChonNgayChi.setPreferredSize(new java.awt.Dimension(224, 35));
        pnlChonNgayChi.setLayout(new java.awt.GridLayout(1, 3, 4, 0));
        cboNgayChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Ngày"}));
        pnlChonNgayChi.add(cboNgayChi);
        cboThangChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Tháng"}));
        pnlChonNgayChi.add(cboThangChi);
        cboNamChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Năm"}));
        pnlChonNgayChi.add(cboNamChi);
        pnlNgayChi.add(pnlChonNgayChi, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlNgayChi);
        pnlSoTien.setBackground(new java.awt.Color(0xFFFFFF));
        pnlSoTien.setLayout(new java.awt.BorderLayout(3, 3));
        lblSoTien.setText("Số tiền");
        lblSoTien.setForeground(new java.awt.Color(0x475569));
        pnlSoTien.add(lblSoTien, java.awt.BorderLayout.NORTH);
        txtSoTien.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlSoTien.add(txtSoTien, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlSoTien);
        pnlLoaiChi.setBackground(new java.awt.Color(0xFFFFFF));
        pnlLoaiChi.setLayout(new java.awt.BorderLayout(3, 3));
        lblLoaiChi.setText("Loại chi");
        lblLoaiChi.setForeground(new java.awt.Color(0x475569));
        pnlLoaiChi.add(lblLoaiChi, java.awt.BorderLayout.NORTH);
        cboLoaiChi.setPreferredSize(new java.awt.Dimension(170, 35));
        cboLoaiChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Điện nước", "Sửa chữa", "Vật tư", "Khác" }));
        pnlLoaiChi.add(cboLoaiChi, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlLoaiChi);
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
        cboTieuChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Mã chi", "Nội dung", "Ngày chi", "Số tiền", "Loại chi" }));
        pnlTim.add(cboTieuChi, java.awt.BorderLayout.CENTER);
        txtTim.setPreferredSize(new java.awt.Dimension(290, 34));
        pnlTim.add(txtTim, java.awt.BorderLayout.EAST);
        pnlThaoTac.add(pnlTim);
        pnlDau.add(pnlThaoTac, java.awt.BorderLayout.SOUTH);
        add(pnlDau, java.awt.BorderLayout.NORTH);
        tblKhoanChi.setBackground(new java.awt.Color(0xFFFFFF));
        tblKhoanChi.setForeground(new java.awt.Color(0x1E293B));
        tblKhoanChi.setSelectionBackground(new java.awt.Color(0xDBEAFE));
        tblKhoanChi.setSelectionForeground(new java.awt.Color(0x1E3A8A));
        tblKhoanChi.setGridColor(new java.awt.Color(0xE2E8F0));
        tblKhoanChi.setRowHeight(30);
        tblKhoanChi.setModel(new javax.swing.table.DefaultTableModel(new Object[0][],
                new String[] { "Mã chi", "Nội dung", "Ngày chi", "Số tiền", "Loại chi" }) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblKhoanChi.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblKhoanChiMouseClicked(evt);
            }
        });
        scrKhoanChi.setViewportView(tblKhoanChi);
        add(scrKhoanChi, java.awt.BorderLayout.CENTER);
        lblSoDong.setText("Danh sách");
        lblSoDong.setForeground(new java.awt.Color(0x475569));
        add(lblSoDong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlDau;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JPanel pnlNhapLieu;
    private javax.swing.JPanel pnlMaChi;
    private javax.swing.JLabel lblMaChi;
    private javax.swing.JTextField txtMaChi;
    private javax.swing.JPanel pnlNoiDung;
    private javax.swing.JLabel lblNoiDung;
    private javax.swing.JTextField txtNoiDung;
    private javax.swing.JPanel pnlNgayChi;
    private javax.swing.JLabel lblNgayChi;
    private javax.swing.JPanel pnlChonNgayChi;
    private javax.swing.JComboBox<String> cboNgayChi;
    private javax.swing.JComboBox<String> cboThangChi;
    private javax.swing.JComboBox<String> cboNamChi;
    private javax.swing.JPanel pnlSoTien;
    private javax.swing.JLabel lblSoTien;
    private javax.swing.JTextField txtSoTien;
    private javax.swing.JPanel pnlLoaiChi;
    private javax.swing.JLabel lblLoaiChi;
    private javax.swing.JComboBox<String> cboLoaiChi;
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
    private javax.swing.JScrollPane scrKhoanChi;
    private javax.swing.JTable tblKhoanChi;
    private javax.swing.JLabel lblSoDong;
    // End of variables declaration//GEN-END:variables
}
