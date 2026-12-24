/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package nguyenducdat;

import java.util.Locale;
import javax.swing.table.DefaultTableCellRenderer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import btnhom.KetNoiCSDL;
import btnhom.TrangChu;
import java.sql.Date;
import nguyenthanhdat.Phong;
import java.time.YearMonth;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import static nguyenthanhdat.QuanLyPhong.dsPhong;

/**
 *
 * @author Administrator
 */
public class QuanLyDienNuoc extends javax.swing.JPanel {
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

    public static DienNuoc docDienNuoc(ResultSet rs) throws SQLException{
        DienNuoc x= new DienNuoc(rs.getString("MaDienNuoc"), rs.getString("MaPhong"),
                YearMonth.from(rs.getDate("Thang").toLocalDate()), rs.getLong("DienCu"),
                rs.getLong("DienMoi"), rs.getLong("NuocCu"),
                rs.getLong("NuocMoi"), rs.getLong("GiaDien"),
                rs.getLong("GiaNuoc"));
        return x;
    }

    public static java.util.List<DienNuoc> dsDienNuoc(){
        return KetNoiCSDL.truyVan("SELECT * FROM DienNuoc ORDER BY MaDienNuoc", QuanLyDienNuoc::docDienNuoc);
    }

    public static DienNuoc timDienNuoc(String ma){
        return KetNoiCSDL.timMot("SELECT * FROM DienNuoc WHERE MaDienNuoc=?", QuanLyDienNuoc::docDienNuoc, ma);
    }

    private YearMonth layThang(){
        if(cboThang.getSelectedIndex()<0 || cboNam.getSelectedIndex()<0){
            throw new IllegalArgumentException("Hãy chọn tháng và năm.");
        }
        int thang=Integer.parseInt(cboThang.getSelectedItem()+""),
            nam=Integer.parseInt(cboNam.getSelectedItem()+"");
        return YearMonth.of(nam,thang);
    }
    private void hienThiThang(YearMonth x){
        String nam=x.getYear()+"";
        cboNam.setSelectedItem(nam);
        if(!nam.equals(cboNam.getSelectedItem())){
            cboNam.addItem(nam);
            cboNam.setSelectedItem(nam);
        }
        cboThang.setSelectedIndex(x.getMonthValue()-1);
    }

    private void lamMoi(){
        txtMaDienNuoc.setText(TrangChu.maMoi("DN"));
        if(cboMaPhong.getItemCount()>0){
            cboMaPhong.setSelectedIndex(0);
        }
        hienThiThang(YearMonth.now());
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
        for(DienNuoc x:dsDienNuoc()){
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
    }
    private DienNuoc daChon(){
        int dong=tblDienNuoc.getSelectedRow();
        kiemTra(dong>=0, "Hãy chọn một dòng trong bảng.");
        DienNuoc banGhi=timDienNuoc(tblDienNuoc.getValueAt(dong, 0).toString());
        kiemTra(banGhi!=null, "Bản ghi không còn tồn tại. Hãy làm mới danh sách.");
        return banGhi;
    }
    private void kiemTraLuu(DienNuoc x, DienNuoc cu){
        if(cu==null){
            kiemTra(timDienNuoc(x.getMaDienNuoc())==null, "Mã đã tồn tại.");
        } else{
            kiemTra(x.getMaDienNuoc().equals(cu.getMaDienNuoc()), "Không đổi mã đã chọn.");
        }
        kiemTra(!x.getThang().isAfter(YearMonth.now()),"Không ghi điện nước cho tháng tương lai.");
        kiemTra(x.getDienMoi()>=x.getDienCu() && x.getNuocMoi()>=x.getNuocCu(), "Chỉ số mới phải từ chỉ số cũ trở lên.");
        x.tinhTienDien();
        x.tinhTienNuoc();
        for(DienNuoc d:dsDienNuoc()){
            kiemTra(d.getMaDienNuoc().equalsIgnoreCase(x.getMaDienNuoc()) || !d.getMaPhong().equals(x.getMaPhong()) || !d.getThang().equals(x.getThang()), "Đã có chỉ số phòng này trong tháng.");
        }
        if(cu!=null){
            HoaDon hd=hoaDonKy(cu.getMaPhong(), cu.getThang());
            kiemTra(hd==null || (cu.getMaPhong().equals(x.getMaPhong()) && cu.getThang().equals(x.getThang())),
                    "Không đổi phòng hoặc tháng khi đã lập hóa đơn.");
            kiemTra(hd==null || !hd.getTrangThai().equals("Đã thanh toán"), "Kỳ đã thanh toán.");
        }
    }

    private void sauKhiLuu(DienNuoc x){
        lamMoi();
        lblSoDong.setText("Đã lưu "+x.getMaDienNuoc()+"   •   "+lblSoDong.getText());
    }

    /**
     * Creates new form QuanLyDienNuoc
     */
    public QuanLyDienNuoc(){
        initComponents();
        for(Phong item:dsPhong()){
            cboMaPhong.addItem(item.getMaPhong());
        }
        tblDienNuoc.getTableHeader().setFont(tblDienNuoc.getFont().deriveFont(java.awt.Font.BOLD, 13f));
        tblDienNuoc.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 34));
        DefaultTableCellRenderer phai= new DefaultTableCellRenderer();
        phai.setHorizontalAlignment(SwingConstants.RIGHT);
        tblDienNuoc.getColumnModel().getColumn(7).setCellRenderer(phai);
        tblDienNuoc.getColumnModel().getColumn(8).setCellRenderer(phai);
        tblDienNuoc.getColumnModel().getColumn(9).setCellRenderer(phai);
        tblDienNuoc.getColumnModel().getColumn(10).setCellRenderer(phai);
        lamMoi();
    }

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        try{
            String madiennuoc=TrangChu.maMoi("DN"),
                   maphong=nhap((String) cboMaPhong.getSelectedItem(), "Tên phòng");
            YearMonth thang=layThang();
            long diencu=so(txtDienCu.getText().trim(), "Điện cũ"),
                 dienmoi=so(txtDienMoi.getText().trim(), "Điện mới"),
                 nuoccu=so(txtNuocCu.getText().trim(), "Nước cũ"),
                 nuocmoi=so(txtNuocMoi.getText().trim(), "Nước mới"),
                 giadien=so(txtGiaDien.getText().trim(), "Giá điện"),
                 gianuoc=so(txtGiaNuoc.getText().trim(), "Giá nước");
            DienNuoc x= new DienNuoc(madiennuoc, maphong, thang, diencu, dienmoi, nuoccu, nuocmoi, giadien, gianuoc);
            kiemTraLuu(x, null);

            String sql="INSERT INTO DienNuoc (MaDienNuoc,MaPhong,Thang,DienCu,DienMoi,NuocCu,NuocMoi,GiaDien,GiaNuoc) VALUES (?,?,?,?,?,?,?,?,?)";
            try(Connection conn=KetNoiCSDL.ketNoi()){
                conn.setAutoCommit(false);
                try{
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
                    TrangChu.capNhatSoThuTu(conn,"DN");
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
            DienNuoc cu=daChon();
            String madiennuoc=nhap(txtMaDienNuoc.getText().trim(), "Mã điện nước"),
                   maphong=nhap((String) cboMaPhong.getSelectedItem(), "Tên phòng");
            YearMonth thang=layThang();
            long diencu=so(txtDienCu.getText().trim(), "Điện cũ"),
                 dienmoi=so(txtDienMoi.getText().trim(), "Điện mới"),
                 nuoccu=so(txtNuocCu.getText().trim(), "Nước cũ"),
                 nuocmoi=so(txtNuocMoi.getText().trim(), "Nước mới"),
                 giadien=so(txtGiaDien.getText().trim(), "Giá điện"),
                 gianuoc=so(txtGiaNuoc.getText().trim(), "Giá nước");
            DienNuoc x= new DienNuoc(madiennuoc, maphong, thang, diencu, dienmoi, nuoccu, nuocmoi, giadien, gianuoc);
            kiemTraLuu(x, cu);

            String sql="UPDATE DienNuoc SET MaPhong=?,Thang=?,DienCu=?,DienMoi=?,NuocCu=?,NuocMoi=?,GiaDien=?,GiaNuoc=? WHERE MaDienNuoc=?";
            try(Connection conn=KetNoiCSDL.ketNoi()){
                conn.setAutoCommit(false);
                try{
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
            DienNuoc x=daChon();
            kiemTra(hoaDonKy(x.getMaPhong(), x.getThang())==null, "Đã lập hóa đơn.");
            if(!xacNhan(this, "Xóa "+x.getMaDienNuoc()+"?")){
                return;
            }
            String sql="DELETE FROM DienNuoc WHERE MaDienNuoc=?";
            try(Connection conn=KetNoiCSDL.ketNoi()){
                conn.setAutoCommit(false);
                try{
                    try(PreparedStatement prest=conn.prepareStatement(sql)){
                        prest.setString(1,x.getMaDienNuoc());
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


    private void tblDienNuocMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblDienNuocMouseClicked
        int k=tblDienNuoc.getSelectedRow();
        if(k<0){
            return;
        }
        txtMaDienNuoc.setText(tblDienNuoc.getValueAt(k, 0)+"");
        cboMaPhong.setSelectedItem(tblDienNuoc.getValueAt(k, 1));
        hienThiThang((YearMonth) tblDienNuoc.getValueAt(k, 2));
        txtDienCu.setText(tblDienNuoc.getValueAt(k, 3)+"");
        txtDienMoi.setText(tblDienNuoc.getValueAt(k, 4)+"");
        txtNuocCu.setText(tblDienNuoc.getValueAt(k, 5)+"");
        txtNuocMoi.setText(tblDienNuoc.getValueAt(k, 6)+"");
        txtGiaDien.setText(tblDienNuoc.getValueAt(k, 7).toString().replace(".", "").replace(" VNĐ", ""));
        txtGiaNuoc.setText(tblDienNuoc.getValueAt(k, 8).toString().replace(".", "").replace(" VNĐ", ""));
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
        cboThang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"}));
        pnlChonThang.add(cboThang);
        cboNam.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"2126", "2125", "2124", "2123", "2122", "2121", "2120", "2119", "2118", "2117", "2116", "2115", "2114", "2113", "2112", "2111", "2110", "2109", "2108", "2107", "2106", "2105", "2104", "2103", "2102", "2101", "2100", "2099", "2098", "2097", "2096", "2095", "2094", "2093", "2092", "2091", "2090", "2089", "2088", "2087", "2086", "2085", "2084", "2083", "2082", "2081", "2080", "2079", "2078", "2077", "2076", "2075", "2074", "2073", "2072", "2071", "2070", "2069", "2068", "2067", "2066", "2065", "2064", "2063", "2062", "2061", "2060", "2059", "2058", "2057", "2056", "2055", "2054", "2053", "2052", "2051", "2050", "2049", "2048", "2047", "2046", "2045", "2044", "2043", "2042", "2041", "2040", "2039", "2038", "2037", "2036", "2035", "2034", "2033", "2032", "2031", "2030", "2029", "2028", "2027", "2026", "2025", "2024", "2023", "2022", "2021", "2020", "2019", "2018", "2017", "2016", "2015", "2014", "2013", "2012", "2011", "2010", "2009", "2008", "2007", "2006", "2005", "2004", "2003", "2002", "2001", "2000", "1999", "1998", "1997", "1996", "1995", "1994", "1993", "1992", "1991", "1990", "1989", "1988", "1987", "1986", "1985", "1984", "1983", "1982", "1981", "1980", "1979", "1978", "1977", "1976", "1975", "1974", "1973", "1972", "1971", "1970", "1969", "1968", "1967", "1966", "1965", "1964", "1963", "1962", "1961", "1960", "1959", "1958", "1957", "1956", "1955", "1954", "1953", "1952", "1951", "1950", "1949", "1948", "1947", "1946", "1945", "1944", "1943", "1942", "1941", "1940", "1939", "1938", "1937", "1936", "1935", "1934", "1933", "1932", "1931", "1930", "1929", "1928", "1927", "1926", "1925", "1924", "1923", "1922", "1921", "1920", "1919", "1918", "1917", "1916", "1915", "1914", "1913", "1912", "1911", "1910", "1909", "1908", "1907", "1906", "1905", "1904", "1903", "1902", "1901", "1900"}));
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
        tblDienNuoc.setAutoCreateRowSorter(true);
        tblDienNuoc.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tblDienNuoc.setFillsViewportHeight(true);
        tblDienNuoc.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblDienNuoc.getTableHeader().setReorderingAllowed(false);
        tblDienNuoc.getColumnModel().getColumn(0).setPreferredWidth(155);
        tblDienNuoc.getColumnModel().getColumn(1).setPreferredWidth(120);
        tblDienNuoc.getColumnModel().getColumn(2).setPreferredWidth(100);
        tblDienNuoc.getColumnModel().getColumn(3).setPreferredWidth(98);
        tblDienNuoc.getColumnModel().getColumn(4).setPreferredWidth(110);
        tblDienNuoc.getColumnModel().getColumn(5).setPreferredWidth(110);
        tblDienNuoc.getColumnModel().getColumn(6).setPreferredWidth(118);
        tblDienNuoc.getColumnModel().getColumn(7).setPreferredWidth(120);
        tblDienNuoc.getColumnModel().getColumn(8).setPreferredWidth(120);
        tblDienNuoc.getColumnModel().getColumn(9).setPreferredWidth(145);
        tblDienNuoc.getColumnModel().getColumn(10).setPreferredWidth(145);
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


    public static HoaDon hoaDonKy(String ma, YearMonth ky){
        return KetNoiCSDL.timMot("SELECT * FROM HoaDon WHERE MaPhong=? AND Thang BETWEEN ? AND ?",
                QuanLyHoaDonVaThanhToan::docHoaDon,ma,ky.atDay(1),ky.atEndOfMonth());
    }
}
