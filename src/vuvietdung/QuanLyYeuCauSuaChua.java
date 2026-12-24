/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package vuvietdung;

import java.util.Locale;
import static vuvietdung.QuanLyThietBi.timThietBi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import btnhom.KetNoiCSDL;
import btnhom.TrangChu;
import java.sql.Date;
import java.time.LocalDate;
import java.time.YearMonth;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import static nguyenthanhdat.QuanLyPhong.dsPhong;
import static vuvietdung.QuanLyThietBi.dsThietBi;

/**
 *
 * @author Administrator
 */
public class QuanLyYeuCauSuaChua extends javax.swing.JPanel {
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

    private static YeuCauSuaChua docYeuCauSuaChua(ResultSet rs) throws SQLException{
        YeuCauSuaChua x= new YeuCauSuaChua(rs.getString("MaYC"), rs.getString("MaTB"),
                rs.getString("NoiDung"), rs.getDate("NgayYeuCau").toLocalDate(),
                rs.getString("TrangThai"));
        return x;
    }

    public static java.util.List<YeuCauSuaChua> dsSuaChua(){
        return KetNoiCSDL.truyVan("SELECT * FROM YeuCauSuaChua ORDER BY MaYC", QuanLyYeuCauSuaChua::docYeuCauSuaChua);
    }

    public static YeuCauSuaChua timSuaChua(String ma){
        return KetNoiCSDL.timMot("SELECT * FROM YeuCauSuaChua WHERE MaYC=?", QuanLyYeuCauSuaChua::docYeuCauSuaChua, ma);
    }

    private LocalDate layNgay(){
        if(cboNgayYeuCau.getSelectedIndex()<0){
            throw new IllegalArgumentException("Hãy chọn ngày.");
        }
        if(cboThangYeuCau.getSelectedIndex()<0 || cboNamYeuCau.getSelectedIndex()<0){
            throw new IllegalArgumentException("Hãy chọn tháng và năm.");
        }
        int thang=Integer.parseInt(cboThangYeuCau.getSelectedItem()+""),
            nam=Integer.parseInt(cboNamYeuCau.getSelectedItem()+"");
        int ngay=Integer.parseInt(cboNgayYeuCau.getSelectedItem()+"");
        if(!YearMonth.of(nam,thang).isValidDay(ngay)){
            throw new IllegalArgumentException("Ngày "+ngay+" không hợp lệ trong tháng "+thang+"/"+nam+".");
        }
        return LocalDate.of(nam,thang,ngay);
    }
    private void hienThiNgay(LocalDate x){
        String nam=x.getYear()+"";
        cboNamYeuCau.setSelectedItem(nam);
        if(!nam.equals(cboNamYeuCau.getSelectedItem())){
            cboNamYeuCau.addItem(nam);
            cboNamYeuCau.setSelectedItem(nam);
        }
        cboThangYeuCau.setSelectedIndex(x.getMonthValue()-1);
        cboNgayYeuCau.setSelectedIndex(x.getDayOfMonth()-1);
    }

    private final java.util.ArrayList<ThietBi> thietBiPhong= new java.util.ArrayList<>();

    private boolean coYeuCauMo(String maTB, YeuCauSuaChua cu){
        for(YeuCauSuaChua yc:dsSuaChua()){
            if((cu==null || !yc.getMaYC().equalsIgnoreCase(cu.getMaYC())) && yc.getMaTB().equals(maTB) && !"Hoàn thành".equals(yc.getTrangThai())){
                return true;
            }
        }
        return false;
    }

    private void napThietBi(){
        YeuCauSuaChua cu=tblSuaChua.getSelectedRow()<0 ? null : daChon();
        thietBiPhong.clear();
        DefaultComboBoxModel<String> model= new DefaultComboBoxModel<>();
        java.util.Set<String> dangSua=new java.util.HashSet<>();
        for(YeuCauSuaChua yc:dsSuaChua()){
            if(!"Hoàn thành".equals(yc.getTrangThai())) dangSua.add(yc.getMaTB());
        }
        for(ThietBi tb:dsThietBi()){
            if(tb.getMaPhong().equals(cboPhong.getSelectedItem())){
                if(dangSua.contains(tb.getMaTB()) && (cu==null || !tb.getMaTB().equals(cu.getMaTB()))) continue;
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
        hienThiNgay(LocalDate.now());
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
        java.util.Map<String,ThietBi> thietBi=new java.util.HashMap<>();
        for(ThietBi tb:dsThietBi()) thietBi.put(tb.getMaTB(),tb);
        for(YeuCauSuaChua x:dsSuaChua()){
            ThietBi tb=thietBi.get(x.getMaTB());
            Object[] dong= { x.getMaYC(), tb.getMaPhong(), tb.getTenTB(), x.getNoiDung(), x.getNgayYeuCau(), x.getTrangThai() };
            if(khop(dong, cot, tuKhoa)){
                model.addRow(dong);
            }
        }
        lblSoDong.setText("Số dòng: "+model.getRowCount());
    }
    private YeuCauSuaChua daChon(){
        int dong=tblSuaChua.getSelectedRow();
        kiemTra(dong>=0, "Hãy chọn một dòng trong bảng.");
        YeuCauSuaChua banGhi=timSuaChua(tblSuaChua.getValueAt(dong, 0).toString());
        kiemTra(banGhi!=null, "Bản ghi không còn tồn tại. Hãy làm mới danh sách.");
        return banGhi;
    }
    private void kiemTraLuu(YeuCauSuaChua x, YeuCauSuaChua cu){
        kiemTra(!x.getNgayYeuCau().isAfter(LocalDate.now()), "Ngày yêu cầu không được ở tương lai.");
        if(cu==null){
            kiemTra(timSuaChua(x.getMaYC())==null, "Mã đã tồn tại.");
        } else{
            kiemTra(x.getMaYC().equals(cu.getMaYC()), "Không đổi mã đã chọn.");
        }
        if(cu==null || !"Hoàn thành".equals(x.getTrangThai())){
            kiemTra(!coYeuCauMo(x.getMaTB(),cu), "Thiết bị đã có yêu cầu đang xử lý.");
        }
        for(YeuCauSuaChua yc:dsSuaChua()){
            if((cu==null || !yc.getMaYC().equalsIgnoreCase(cu.getMaYC())) && yc.getMaTB().equals(x.getMaTB()) && yc.getNgayYeuCau().equals(x.getNgayYeuCau())){
                kiemTra(!trungTen(yc.getNoiDung(),x.getNoiDung()),"Yêu cầu sửa chữa đã được ghi trong ngày.");
            }
        }
    }

    private void sauKhiLuu(YeuCauSuaChua x){
        lamMoi();
        lblSoDong.setText("Đã lưu "+x.getMaYC()+"   •   "+lblSoDong.getText());
    }

    /**
     * Creates new form QuanLyYeuCauSuaChua
     */
    public QuanLyYeuCauSuaChua(){
        initComponents();
        for(nguyenthanhdat.Phong phong:dsPhong()){
            cboPhong.addItem(phong.getMaPhong());
        }
        cboPhong.addActionListener(e -> napThietBi());
        tblSuaChua.getTableHeader().setFont(tblSuaChua.getFont().deriveFont(java.awt.Font.BOLD, 13f));
        tblSuaChua.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 34));
        btnThem.setToolTipText("Nhấn Làm mới trước khi tiếp nhận yêu cầu khác.");
        lamMoi();
    }

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        try{
            String mayc=TrangChu.maMoi("YC"),
                   matb=maThietBi(),
                   noidung=nhap(txtNoiDung.getText().trim(), "Nội dung sự cố");
            LocalDate ngayyeucau=layNgay();
            String trangthai=nhap((String) cboTrangThai.getSelectedItem(), "Trạng thái");
            YeuCauSuaChua x= new YeuCauSuaChua(mayc, matb, noidung, ngayyeucau, trangthai);
            kiemTraLuu(x, null);

            String sql="INSERT INTO YeuCauSuaChua (MaYC,MaTB,NoiDung,NgayYeuCau,TrangThai) VALUES (?,?,?,?,?)";
            try(Connection conn=KetNoiCSDL.ketNoi()){
                conn.setAutoCommit(false);
                try{
                    try(PreparedStatement prest=conn.prepareStatement(sql)){
                        prest.setString(1,x.getMaYC());
                        prest.setString(2,x.getMaTB());
                        prest.setString(3,x.getNoiDung());
                        prest.setDate(4,Date.valueOf(x.getNgayYeuCau()));
                        prest.setString(5,x.getTrangThai());
                        if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                    }
                    QuanLyThietBi.dongBoThietBi(conn,x.getMaTB());
                    TrangChu.capNhatSoThuTu(conn,"YC");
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
            YeuCauSuaChua cu=daChon();
            String mayc=nhap(txtMaYC.getText().trim(), "Mã yêu cầu"),
                   matb=maThietBi(),
                   noidung=nhap(txtNoiDung.getText().trim(), "Nội dung sự cố");
            LocalDate ngayyeucau=layNgay();
            String trangthai=nhap((String) cboTrangThai.getSelectedItem(), "Trạng thái");
            YeuCauSuaChua x= new YeuCauSuaChua(mayc, matb, noidung, ngayyeucau, trangthai);
            kiemTraLuu(x, cu);

            String sql="UPDATE YeuCauSuaChua SET MaTB=?,NoiDung=?,NgayYeuCau=?,TrangThai=? WHERE MaYC=?";
            try(Connection conn=KetNoiCSDL.ketNoi()){
                conn.setAutoCommit(false);
                try{
                    try(PreparedStatement prest=conn.prepareStatement(sql)){
                        prest.setString(1,x.getMaTB());
                        prest.setString(2,x.getNoiDung());
                        prest.setDate(3,Date.valueOf(x.getNgayYeuCau()));
                        prest.setString(4,x.getTrangThai());
                        prest.setString(5,x.getMaYC());
                        if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                    }
                    if(!cu.getMaTB().equals(x.getMaTB())) QuanLyThietBi.dongBoThietBi(conn,cu.getMaTB());
                    QuanLyThietBi.dongBoThietBi(conn,x.getMaTB());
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
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        try{
            YeuCauSuaChua x=daChon();
            if(!xacNhan(this, "Xóa "+x.getMaYC()+"?")){
                return;
            }
            String sql="DELETE FROM YeuCauSuaChua WHERE MaYC=?";
            try(Connection conn=KetNoiCSDL.ketNoi()){
                conn.setAutoCommit(false);
                try{
                    try(PreparedStatement prest=conn.prepareStatement(sql)){
                        prest.setString(1,x.getMaYC());
                        if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                    }
                    QuanLyThietBi.dongBoThietBi(conn,x.getMaTB());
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
        }
    }//GEN-LAST:event_btnXoaActionPerformed

    private void btnTimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimActionPerformed
        hienThi();
        napThietBi();
        txtMaYC.setText(TrangChu.maMoi("YC"));
        txtNoiDung.setText("");
        cboTrangThai.setSelectedIndex(0);
        hienThiNgay(LocalDate.now());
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
        cboTenTB.setSelectedIndex(-1);
        for(int i=0;i<thietBiPhong.size();i++){
            if(thietBiPhong.get(i).getMaTB().equals(x.getMaTB())){
                cboTenTB.setSelectedIndex(i);
                break;
            }
        }
        txtNoiDung.setText(x.getNoiDung());
        hienThiNgay(x.getNgayYeuCau());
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
        cboNgayYeuCau.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31"}));
        pnlChonNgayYeuCau.add(cboNgayYeuCau);
        cboThangYeuCau.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"}));
        pnlChonNgayYeuCau.add(cboThangYeuCau);
        cboNamYeuCau.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"2126", "2125", "2124", "2123", "2122", "2121", "2120", "2119", "2118", "2117", "2116", "2115", "2114", "2113", "2112", "2111", "2110", "2109", "2108", "2107", "2106", "2105", "2104", "2103", "2102", "2101", "2100", "2099", "2098", "2097", "2096", "2095", "2094", "2093", "2092", "2091", "2090", "2089", "2088", "2087", "2086", "2085", "2084", "2083", "2082", "2081", "2080", "2079", "2078", "2077", "2076", "2075", "2074", "2073", "2072", "2071", "2070", "2069", "2068", "2067", "2066", "2065", "2064", "2063", "2062", "2061", "2060", "2059", "2058", "2057", "2056", "2055", "2054", "2053", "2052", "2051", "2050", "2049", "2048", "2047", "2046", "2045", "2044", "2043", "2042", "2041", "2040", "2039", "2038", "2037", "2036", "2035", "2034", "2033", "2032", "2031", "2030", "2029", "2028", "2027", "2026", "2025", "2024", "2023", "2022", "2021", "2020", "2019", "2018", "2017", "2016", "2015", "2014", "2013", "2012", "2011", "2010", "2009", "2008", "2007", "2006", "2005", "2004", "2003", "2002", "2001", "2000", "1999", "1998", "1997", "1996", "1995", "1994", "1993", "1992", "1991", "1990", "1989", "1988", "1987", "1986", "1985", "1984", "1983", "1982", "1981", "1980", "1979", "1978", "1977", "1976", "1975", "1974", "1973", "1972", "1971", "1970", "1969", "1968", "1967", "1966", "1965", "1964", "1963", "1962", "1961", "1960", "1959", "1958", "1957", "1956", "1955", "1954", "1953", "1952", "1951", "1950", "1949", "1948", "1947", "1946", "1945", "1944", "1943", "1942", "1941", "1940", "1939", "1938", "1937", "1936", "1935", "1934", "1933", "1932", "1931", "1930", "1929", "1928", "1927", "1926", "1925", "1924", "1923", "1922", "1921", "1920", "1919", "1918", "1917", "1916", "1915", "1914", "1913", "1912", "1911", "1910", "1909", "1908", "1907", "1906", "1905", "1904", "1903", "1902", "1901", "1900"}));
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
        tblSuaChua.setAutoCreateRowSorter(true);
        tblSuaChua.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tblSuaChua.setFillsViewportHeight(true);
        tblSuaChua.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblSuaChua.getTableHeader().setReorderingAllowed(false);
        tblSuaChua.getColumnModel().getColumn(0).setPreferredWidth(138);
        tblSuaChua.getColumnModel().getColumn(1).setPreferredWidth(105);
        tblSuaChua.getColumnModel().getColumn(2).setPreferredWidth(194);
        tblSuaChua.getColumnModel().getColumn(3).setPreferredWidth(297);
        tblSuaChua.getColumnModel().getColumn(4).setPreferredWidth(147);
        tblSuaChua.getColumnModel().getColumn(5).setPreferredWidth(160);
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
