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
public class QuanLyDienNuoc extends javax.swing.JPanel {
    public static void docDuLieu(Statement st) throws SQLException{
        try(ResultSet rs=st.executeQuery("SELECT * FROM DienNuoc ORDER BY MaDienNuoc")){
            dsDienNuoc.clear();
            while(rs.next()){
                DienNuoc x= new DienNuoc(rs.getString("MaDienNuoc"), rs.getString("MaPhong"),
                        YearMonth.from(rs.getDate("Thang").toLocalDate()), rs.getLong("DienCu"),
                        rs.getLong("DienMoi"), rs.getLong("NuocCu"),
                        rs.getLong("NuocMoi"), rs.getLong("GiaDien"),
                        rs.getLong("GiaNuoc"));
                dsDienNuoc.add(x);
                TrangChu.docMa("DN",x.getMaDienNuoc());
            }
        }
    }

    private void themCSDL(DienNuoc x){
        String sql="INSERT INTO DienNuoc (MaDienNuoc,MaPhong,Thang,DienCu,DienMoi,NuocCu,NuocMoi,GiaDien,GiaNuoc) VALUES (?,?,?,?,?,?,?,?,?)";
        try(Connection conn=KetNoiCSDL.ketNoi()){
            try{
                TrangChu.batDauGhi(conn);
                try(PreparedStatement prest=conn.prepareStatement(sql)){
                    prest.setString(1,x.getMaDienNuoc());
                    prest.setString(2,x.getMaPhong());
                    prest.setDate(3,Date.valueOf(x.getThang().atDay(1)));
                    prest.setLong(4,x.getDienCu());
                    prest.setLong(5,x.getDienMoi());
                    prest.setLong(6,x.getNuocCu());
                    prest.setLong(7,x.getNuocMoi());
                    prest.setLong(8,x.getGiaDien());
                    prest.setLong(9,x.getGiaNuoc());
                    if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                }
                nguyenducdat.QuanLyHoaDonVaThanhToan.dongBoHoaDon(conn);
                TrangChu.luuGiaoDich(conn,"DN");
            }catch(SQLException ex){
                conn.rollback();
                throw ex;
            }
        }catch(SQLException ex){
            TrangChu.loiGhi(ex);
        }
    }

    private void suaCSDL(DienNuoc x){
        String sql="UPDATE DienNuoc SET MaPhong=?,Thang=?,DienCu=?,DienMoi=?,NuocCu=?,NuocMoi=?,GiaDien=?,GiaNuoc=? WHERE MaDienNuoc=?";
        try(Connection conn=KetNoiCSDL.ketNoi()){
            try{
                TrangChu.batDauGhi(conn);
                try(PreparedStatement prest=conn.prepareStatement(sql)){
                    prest.setString(1,x.getMaPhong());
                    prest.setDate(2,Date.valueOf(x.getThang().atDay(1)));
                    prest.setLong(3,x.getDienCu());
                    prest.setLong(4,x.getDienMoi());
                    prest.setLong(5,x.getNuocCu());
                    prest.setLong(6,x.getNuocMoi());
                    prest.setLong(7,x.getGiaDien());
                    prest.setLong(8,x.getGiaNuoc());
                    prest.setString(9,x.getMaDienNuoc());
                    if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                }
                nguyenducdat.QuanLyHoaDonVaThanhToan.dongBoHoaDon(conn);
                TrangChu.luuGiaoDich(conn,null);
            }catch(SQLException ex){
                conn.rollback();
                throw ex;
            }
        }catch(SQLException ex){
            TrangChu.loiGhi(ex);
        }
    }

    private void xoaCSDL(DienNuoc x){
        String sql="DELETE FROM DienNuoc WHERE MaDienNuoc=?";
        try(Connection conn=KetNoiCSDL.ketNoi()){
            try{
                TrangChu.batDauGhi(conn);
                try(PreparedStatement prest=conn.prepareStatement(sql)){
                    prest.setString(1,x.getMaDienNuoc());
                    if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                }
                nguyenducdat.QuanLyHoaDonVaThanhToan.dongBoHoaDon(conn);
                TrangChu.luuGiaoDich(conn,null);
            }catch(SQLException ex){
                conn.rollback();
                throw ex;
            }
        }catch(SQLException ex){
            TrangChu.loiGhi(ex);
        }
    }


    private final BoChonNgay boThang;

    private void lamMoi(){
        txtMaDienNuoc.setText(TrangChu.maMoi("DN"));
        if(cboMaPhong.getItemCount()>0){
            cboMaPhong.setSelectedIndex(0);
        }
        boThang.setThang(YearMonth.now());
        txtDienCu.setText("");
        txtDienMoi.setText("");
        txtNuocCu.setText("");
        txtNuocMoi.setText("");
        txtGiaDien.setText("");
        txtGiaNuoc.setText("");

        txtTim.setText("");
        hienThi();
    }
    private void hienThi(){
        DefaultTableModel model= (DefaultTableModel) tblDienNuoc.getModel();
        model.setRowCount(0);
        String tuKhoa=txtTim.getText().trim().toLowerCase(java.util.Locale.ROOT);
        int cot=cboTieuChi.getSelectedIndex();
        for(DienNuoc x:dsDienNuoc){
            Object[] dong= {
                x.getMaDienNuoc(), x.getMaPhong(), x.getThang(), x.getDienCu(), x.getDienMoi(),
                x.getNuocCu(), x.getNuocMoi(), tien(x.getGiaDien()), tien(x.getGiaNuoc()),
                tien(x.tinhTienDien()), tien(x.tinhTienNuoc())
            };
            if(khop(dong, cot, tuKhoa)){
                model.addRow(dong);
            }
        }
        lblSoDong.setText("Số dòng: "+model.getRowCount());
        GiaoDienChung.canCot(tblDienNuoc);
    }
    private DienNuoc daChon(){
        int dong=tblDienNuoc.getSelectedRow();
        kiemTra(dong>=0, "Hãy chọn một dòng trong bảng.");
        return timDienNuoc(tblDienNuoc.getValueAt(dong, 0).toString());
    }
    private void kiemTraXoa(DienNuoc x){
        kiemTra(hoaDonKy(x.getMaPhong(), x.getThang())==null, "Đã lập hóa đơn.");
    }
    private void luu(DienNuoc x, DienNuoc cu){
        if(cu==null){
            kiemTra(timDienNuoc(x.getMaDienNuoc())==null, "Mã đã tồn tại.");
        } else{
            kiemTra(x.getMaDienNuoc().equals(cu.getMaDienNuoc()), "Không đổi mã đã chọn.");
        }
        kiemTra(!x.getThang().isAfter(YearMonth.now()),"Không ghi điện nước cho tháng tương lai.");
        int i=dsDienNuoc.indexOf(cu);
        if(cu==null){
            dsDienNuoc.add(x);
        }
        else{
            dsDienNuoc.set(i, x);
        }
        try{
            kiemTra(x.getDienMoi()>=x.getDienCu() && x.getNuocMoi()>=x.getNuocCu(), "Chỉ số mới phải từ chỉ số cũ trở lên.");
            x.tinhTienDien();
            x.tinhTienNuoc();
            for(DienNuoc d:dsDienNuoc){
                kiemTra(d==x || !d.getMaPhong().equals(x.getMaPhong()) || !d.getThang().equals(x.getThang()), "Đã có chỉ số phòng này trong tháng.");
            }
            if(cu!=null){
                HoaDon hd=hoaDonKy(cu.getMaPhong(), cu.getThang());
                kiemTra(hd==null || (cu.getMaPhong().equals(x.getMaPhong()) && cu.getThang().equals(x.getThang())),
                        "Không đổi phòng hoặc tháng khi đã lập hóa đơn.");
                kiemTra(hd==null || !hd.getTrangThai().equals("Đã thanh toán"), "Kỳ đã thanh toán.");
            }
            capNhatHoaDon();
        } catch (RuntimeException ex){
            if(cu==null){
                dsDienNuoc.remove(x);
            }
            else{
                dsDienNuoc.set(i, cu);
            }
            throw ex;
        }
        if(cu==null) themCSDL(x);
        else suaCSDL(x);
        lamMoi();
        lblSoDong.setText("Đã lưu "+x.getMaDienNuoc()+"   •   "+lblSoDong.getText());
    }

    /**
     * Creates new form QuanLyDienNuoc
     */
    public QuanLyDienNuoc(){
        initComponents();
        boThang= new BoChonNgay(null, cboThang, cboNam);
        for(Phong item:dsPhong){
            cboMaPhong.addItem(item.getMaPhong());
        }
        GiaoDienChung.bang(tblDienNuoc, 7, 8, 9, 10);
        lamMoi();
    }

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        try{
            String madiennuoc=TrangChu.maMoi("DN"),
                   maphong=nhap((String) cboMaPhong.getSelectedItem(), "Tên phòng");
            YearMonth thang=boThang.getThang();
            long diencu=so(txtDienCu.getText().trim(), "Điện cũ"),
                 dienmoi=so(txtDienMoi.getText().trim(), "Điện mới"),
                 nuoccu=so(txtNuocCu.getText().trim(), "Nước cũ"),
                 nuocmoi=so(txtNuocMoi.getText().trim(), "Nước mới"),
                 giadien=so(txtGiaDien.getText().trim(), "Giá điện"),
                 gianuoc=so(txtGiaNuoc.getText().trim(), "Giá nước");
            DienNuoc x= new DienNuoc(madiennuoc, maphong, thang, diencu, dienmoi, nuoccu, nuocmoi, giadien, gianuoc);
            luu(x, null);
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (ArithmeticException ex){
            JOptionPane.showMessageDialog(this, "Số tiền quá lớn.");
        }
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        try{
            DienNuoc cu=daChon();
            String madiennuoc=nhap(txtMaDienNuoc.getText().trim(), "Mã điện nước"),
                   maphong=nhap((String) cboMaPhong.getSelectedItem(), "Tên phòng");
            YearMonth thang=boThang.getThang();
            long diencu=so(txtDienCu.getText().trim(), "Điện cũ"),
                 dienmoi=so(txtDienMoi.getText().trim(), "Điện mới"),
                 nuoccu=so(txtNuocCu.getText().trim(), "Nước cũ"),
                 nuocmoi=so(txtNuocMoi.getText().trim(), "Nước mới"),
                 giadien=so(txtGiaDien.getText().trim(), "Giá điện"),
                 gianuoc=so(txtGiaNuoc.getText().trim(), "Giá nước");
            DienNuoc x= new DienNuoc(madiennuoc, maphong, thang, diencu, dienmoi, nuoccu, nuocmoi, giadien, gianuoc);
            luu(x, cu);
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (ArithmeticException ex){
            JOptionPane.showMessageDialog(this, "Số tiền quá lớn.");
        }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        try{
            DienNuoc x=daChon();
            kiemTraXoa(x);
            if(!xacNhan(this, "Xóa "+x.getMaDienNuoc()+"?")){
                return;
            }
            int i=dsDienNuoc.indexOf(x);
            dsDienNuoc.remove(i);
            try{
                capNhatHoaDon();
            } catch (RuntimeException ex){
                dsDienNuoc.add(i, x);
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


    private void tblDienNuocMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblDienNuocMouseClicked
        int k=tblDienNuoc.getSelectedRow();
        if(k<0){
            return;
        }
        txtMaDienNuoc.setText(tblDienNuoc.getValueAt(k, 0)+"");
        cboMaPhong.setSelectedItem(tblDienNuoc.getValueAt(k, 1));
        boThang.setThang((YearMonth) tblDienNuoc.getValueAt(k, 2));
        txtDienCu.setText(tblDienNuoc.getValueAt(k, 3)+"");
        txtDienMoi.setText(tblDienNuoc.getValueAt(k, 4)+"");
        txtNuocCu.setText(tblDienNuoc.getValueAt(k, 5)+"");
        txtNuocMoi.setText(tblDienNuoc.getValueAt(k, 6)+"");
        txtGiaDien.setText(tblDienNuoc.getValueAt(k, 7).toString().replace(".", "").replace(" VNĐ", ""));
        txtGiaNuoc.setText(tblDienNuoc.getValueAt(k, 8).toString().replace(".", "").replace(" VNĐ", ""));
        txtMaDienNuoc.setEditable(false);
    }//GEN-LAST:event_tblDienNuocMouseClicked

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
        pnlMaDienNuoc = new javax.swing.JPanel();
        lblMaDienNuoc = new javax.swing.JLabel();
        txtMaDienNuoc = new javax.swing.JTextField();
        pnlMaPhong = new javax.swing.JPanel();
        lblMaPhong = new javax.swing.JLabel();
        cboMaPhong = new javax.swing.JComboBox<String>();
        pnlThang = new javax.swing.JPanel();
        lblThang = new javax.swing.JLabel();
        pnlChonThang = new javax.swing.JPanel();
        cboThang = new javax.swing.JComboBox<>();
        cboNam = new javax.swing.JComboBox<>();
        pnlDienCu = new javax.swing.JPanel();
        lblDienCu = new javax.swing.JLabel();
        txtDienCu = new javax.swing.JTextField();
        pnlDienMoi = new javax.swing.JPanel();
        lblDienMoi = new javax.swing.JLabel();
        txtDienMoi = new javax.swing.JTextField();
        pnlNuocCu = new javax.swing.JPanel();
        lblNuocCu = new javax.swing.JLabel();
        txtNuocCu = new javax.swing.JTextField();
        pnlNuocMoi = new javax.swing.JPanel();
        lblNuocMoi = new javax.swing.JLabel();
        txtNuocMoi = new javax.swing.JTextField();
        pnlGiaDien = new javax.swing.JPanel();
        lblGiaDien = new javax.swing.JLabel();
        txtGiaDien = new javax.swing.JTextField();
        pnlGiaNuoc = new javax.swing.JPanel();
        lblGiaNuoc = new javax.swing.JLabel();
        txtGiaNuoc = new javax.swing.JTextField();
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
        scrDienNuoc = new javax.swing.JScrollPane();
        tblDienNuoc = new javax.swing.JTable();
        lblSoDong = new javax.swing.JLabel();

        setBackground(new java.awt.Color(0xF1F5F9));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 12, 18));
        setLayout(new java.awt.BorderLayout(10, 10));
        pnlDau.setBackground(new java.awt.Color(0xF1F5F9));
        pnlDau.setLayout(new java.awt.BorderLayout(8, 8));
        lblTieuDe.setText("Quản lý điện nước");
        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblTieuDe.setForeground(new java.awt.Color(0x0F172A));
        pnlDau.add(lblTieuDe, java.awt.BorderLayout.NORTH);
        pnlNhapLieu.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNhapLieu.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 8, 12));
        pnlNhapLieu.setLayout(new java.awt.GridLayout(0, 3, 10, 10));
        pnlMaDienNuoc.setBackground(new java.awt.Color(0xFFFFFF));
        pnlMaDienNuoc.setLayout(new java.awt.BorderLayout(3, 3));
        lblMaDienNuoc.setText("Mã điện nước");
        lblMaDienNuoc.setForeground(new java.awt.Color(0x475569));
        pnlMaDienNuoc.add(lblMaDienNuoc, java.awt.BorderLayout.NORTH);
        txtMaDienNuoc.setPreferredSize(new java.awt.Dimension(170, 35));
        txtMaDienNuoc.setEditable(false);
        pnlMaDienNuoc.add(txtMaDienNuoc, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlMaDienNuoc);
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
        pnlDienCu.setBackground(new java.awt.Color(0xFFFFFF));
        pnlDienCu.setLayout(new java.awt.BorderLayout(3, 3));
        lblDienCu.setText("Điện cũ");
        lblDienCu.setForeground(new java.awt.Color(0x475569));
        pnlDienCu.add(lblDienCu, java.awt.BorderLayout.NORTH);
        txtDienCu.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlDienCu.add(txtDienCu, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlDienCu);
        pnlDienMoi.setBackground(new java.awt.Color(0xFFFFFF));
        pnlDienMoi.setLayout(new java.awt.BorderLayout(3, 3));
        lblDienMoi.setText("Điện mới");
        lblDienMoi.setForeground(new java.awt.Color(0x475569));
        pnlDienMoi.add(lblDienMoi, java.awt.BorderLayout.NORTH);
        txtDienMoi.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlDienMoi.add(txtDienMoi, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlDienMoi);
        pnlNuocCu.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNuocCu.setLayout(new java.awt.BorderLayout(3, 3));
        lblNuocCu.setText("Nước cũ");
        lblNuocCu.setForeground(new java.awt.Color(0x475569));
        pnlNuocCu.add(lblNuocCu, java.awt.BorderLayout.NORTH);
        txtNuocCu.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlNuocCu.add(txtNuocCu, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlNuocCu);
        pnlNuocMoi.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNuocMoi.setLayout(new java.awt.BorderLayout(3, 3));
        lblNuocMoi.setText("Nước mới");
        lblNuocMoi.setForeground(new java.awt.Color(0x475569));
        pnlNuocMoi.add(lblNuocMoi, java.awt.BorderLayout.NORTH);
        txtNuocMoi.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlNuocMoi.add(txtNuocMoi, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlNuocMoi);
        pnlGiaDien.setBackground(new java.awt.Color(0xFFFFFF));
        pnlGiaDien.setLayout(new java.awt.BorderLayout(3, 3));
        lblGiaDien.setText("Giá điện");
        lblGiaDien.setForeground(new java.awt.Color(0x475569));
        pnlGiaDien.add(lblGiaDien, java.awt.BorderLayout.NORTH);
        txtGiaDien.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlGiaDien.add(txtGiaDien, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlGiaDien);
        pnlGiaNuoc.setBackground(new java.awt.Color(0xFFFFFF));
        pnlGiaNuoc.setLayout(new java.awt.BorderLayout(3, 3));
        lblGiaNuoc.setText("Giá nước");
        lblGiaNuoc.setForeground(new java.awt.Color(0x475569));
        pnlGiaNuoc.add(lblGiaNuoc, java.awt.BorderLayout.NORTH);
        txtGiaNuoc.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlGiaNuoc.add(txtGiaNuoc, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlGiaNuoc);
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
        cboTieuChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Mã điện nước", "Tên phòng" }));
        pnlTim.add(cboTieuChi, java.awt.BorderLayout.CENTER);
        txtTim.setPreferredSize(new java.awt.Dimension(290, 34));
        pnlTim.add(txtTim, java.awt.BorderLayout.EAST);
        pnlThaoTac.add(pnlTim);
        pnlDau.add(pnlThaoTac, java.awt.BorderLayout.SOUTH);
        add(pnlDau, java.awt.BorderLayout.NORTH);
        tblDienNuoc.setBackground(new java.awt.Color(0xFFFFFF));
        tblDienNuoc.setForeground(new java.awt.Color(0x1E293B));
        tblDienNuoc.setSelectionBackground(new java.awt.Color(0xDBEAFE));
        tblDienNuoc.setSelectionForeground(new java.awt.Color(0x1E3A8A));
        tblDienNuoc.setGridColor(new java.awt.Color(0xE2E8F0));
        tblDienNuoc.setRowHeight(30);
        tblDienNuoc.setModel(new javax.swing.table.DefaultTableModel(new Object[0][],
                new String[] { "Mã điện nước", "Tên phòng", "Tháng", "Điện cũ", "Điện mới", "Nước cũ", "Nước mới", "Giá điện", "Giá nước", "Tiền điện", "Tiền nước" }) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblDienNuoc.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblDienNuocMouseClicked(evt);
            }
        });
        scrDienNuoc.setViewportView(tblDienNuoc);
        add(scrDienNuoc, java.awt.BorderLayout.CENTER);
        lblSoDong.setText("Danh sách");
        lblSoDong.setForeground(new java.awt.Color(0x475569));
        add(lblSoDong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlDau;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JPanel pnlNhapLieu;
    private javax.swing.JPanel pnlMaDienNuoc;
    private javax.swing.JLabel lblMaDienNuoc;
    private javax.swing.JTextField txtMaDienNuoc;
    private javax.swing.JPanel pnlMaPhong;
    private javax.swing.JLabel lblMaPhong;
    private javax.swing.JComboBox<String> cboMaPhong;
    private javax.swing.JPanel pnlThang;
    private javax.swing.JLabel lblThang;
    private javax.swing.JPanel pnlChonThang;
    private javax.swing.JComboBox<String> cboThang;
    private javax.swing.JComboBox<String> cboNam;
    private javax.swing.JPanel pnlDienCu;
    private javax.swing.JLabel lblDienCu;
    private javax.swing.JTextField txtDienCu;
    private javax.swing.JPanel pnlDienMoi;
    private javax.swing.JLabel lblDienMoi;
    private javax.swing.JTextField txtDienMoi;
    private javax.swing.JPanel pnlNuocCu;
    private javax.swing.JLabel lblNuocCu;
    private javax.swing.JTextField txtNuocCu;
    private javax.swing.JPanel pnlNuocMoi;
    private javax.swing.JLabel lblNuocMoi;
    private javax.swing.JTextField txtNuocMoi;
    private javax.swing.JPanel pnlGiaDien;
    private javax.swing.JLabel lblGiaDien;
    private javax.swing.JTextField txtGiaDien;
    private javax.swing.JPanel pnlGiaNuoc;
    private javax.swing.JLabel lblGiaNuoc;
    private javax.swing.JTextField txtGiaNuoc;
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
    private javax.swing.JScrollPane scrDienNuoc;
    private javax.swing.JTable tblDienNuoc;
    private javax.swing.JLabel lblSoDong;
    // End of variables declaration//GEN-END:variables
}
