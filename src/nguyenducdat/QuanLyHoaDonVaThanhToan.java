/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package nguyenducdat;

import java.util.Locale;
import javax.swing.table.DefaultTableCellRenderer;
import chuducanh.HopDong;
import chuducanh.PhuongTien;
import vuvietdung.DangKyDichVu;
import java.util.ArrayList;
import static nguyenvandong.XuatBaoCao.KE;
import static nguyenvandong.XuatBaoCao.giua;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import btnhom.KetNoiCSDL;
import btnhom.TrangChu;
import java.sql.Date;
import nguyenvandong.XuatBaoCao;
import nguyenthanhdat.Phong;
import java.time.YearMonth;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import static chuducanh.QuanLyHopDong.coMat;
import static chuducanh.QuanLyHopDong.hopDongSinhVien;
import static chuducanh.QuanLyHopDong.phongTinhPhi;
import static chuducanh.QuanLyHopDong.trongKy;
import static nguyenthanhdat.QuanLyPhong.dsPhong;

/**
 *
 * @author Administrator
 */
public class QuanLyHoaDonVaThanhToan extends javax.swing.JPanel {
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

    static HoaDon docHoaDon(ResultSet rs) throws SQLException{
        HoaDon x= new HoaDon(rs.getString("MaHD"), rs.getString("MaPhong"),
                YearMonth.from(rs.getDate("Thang").toLocalDate()), rs.getLong("TienPhong"),
                rs.getLong("TienDien"), rs.getLong("TienNuoc"),
                rs.getLong("TienDV"), rs.getString("TrangThai"));
        return x;
    }

    public static java.util.List<HoaDon> dsHoaDon(){
        return KetNoiCSDL.truyVan("SELECT * FROM HoaDon ORDER BY MaHD", QuanLyHoaDonVaThanhToan::docHoaDon);
    }

    public static HoaDon timHoaDon(String ma){
        return KetNoiCSDL.timMot("SELECT * FROM HoaDon WHERE MaHD=?", QuanLyHoaDonVaThanhToan::docHoaDon, ma);
    }

    public static void dongBoHoaDon(Connection conn) throws SQLException{
        try(PreparedStatement p=conn.prepareStatement("UPDATE HoaDon SET TienPhong=?,TienDien=?,TienNuoc=?,TienDV=? WHERE MaHD=? AND TrangThai='Chưa thanh toán'")){
            java.util.List<HoaDon> no=KetNoiCSDL.truyVan(conn,"SELECT * FROM HoaDon WHERE TrangThai='Chưa thanh toán'",
                    QuanLyHoaDonVaThanhToan::docHoaDon);
            if(no.isEmpty()) return;
            TinhPhi tinh=new TinhPhi(conn);
            for(HoaDon cu:no){
                HoaDon h=tinh.lap(cu.getMaHD(),cu.getMaPhong(),cu.getThang(),cu);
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
        cboTrangThai.setSelectedIndex(0);
        txtMaHD.setText(TrangChu.maMoi("BILL"));
        if(cboMaPhong.getItemCount()>0){
            cboMaPhong.setSelectedIndex(0);
        }
        hienThiThang(YearMonth.now());

        txtTim.setText("");
        hienThi();
    }
    private void hienThi(){
        DefaultTableModel model= (DefaultTableModel) tblHoaDon.getModel();
        model.setRowCount(0);
        String tuKhoa=txtTim.getText().trim().toLowerCase(java.util.Locale.ROOT);
        int cot=cboTieuChi.getSelectedIndex()-1;
        for(HoaDon x:dsHoaDon()){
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
    }
    private HoaDon daChon(){
        int dong=tblHoaDon.getSelectedRow();
        kiemTra(dong>=0, "Hãy chọn một dòng trong bảng.");
        HoaDon banGhi=timHoaDon(tblHoaDon.getValueAt(dong, 0).toString());
        kiemTra(banGhi!=null, "Bản ghi không còn tồn tại. Hãy làm mới danh sách.");
        return banGhi;
    }
    private void kiemTraLuu(HoaDon x, HoaDon cu){
        if(cu==null){
            kiemTra(timHoaDon(x.getMaHD())==null, "Mã đã tồn tại.");
        } else{
            kiemTra(x.getMaHD().equals(cu.getMaHD()), "Không đổi mã đã chọn.");
        }
        if(cu!=null && cu.getTrangThai().equals("Đã thanh toán")){
            kiemTra(x.getMaPhong().equals(cu.getMaPhong()) && x.getThang().equals(cu.getThang()), "Không đổi phòng, kỳ của hóa đơn đã trả.");
            kiemTra(!x.getTrangThai().equals("Đã thanh toán"), "Hóa đơn đã thanh toán.");
        }
        for(HoaDon hd:dsHoaDon()){
            kiemTra(hd.getMaHD().equalsIgnoreCase(x.getMaHD()) || !hd.getMaPhong().equals(x.getMaPhong()) || !hd.getThang().equals(x.getThang()), "Phòng đã có hóa đơn tháng này.");
        }
    }

    private void sauKhiLuu(HoaDon x){
        lamMoi();
        lblSoDong.setText("Đã lưu "+x.getMaHD()+"   •   "+lblSoDong.getText());
    }

    /**
     * Creates new form QuanLyHoaDonVaThanhToan
     */
    public QuanLyHoaDonVaThanhToan(){
        initComponents();
        for(Phong item:dsPhong()){
            cboMaPhong.addItem(item.getMaPhong());
        }
        tblHoaDon.getTableHeader().setFont(tblHoaDon.getFont().deriveFont(java.awt.Font.BOLD, 13f));
        tblHoaDon.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 34));
        DefaultTableCellRenderer phai= new DefaultTableCellRenderer();
        phai.setHorizontalAlignment(SwingConstants.RIGHT);
        tblHoaDon.getColumnModel().getColumn(3).setCellRenderer(phai);
        tblHoaDon.getColumnModel().getColumn(4).setCellRenderer(phai);
        tblHoaDon.getColumnModel().getColumn(5).setCellRenderer(phai);
        tblHoaDon.getColumnModel().getColumn(6).setCellRenderer(phai);
        tblHoaDon.getColumnModel().getColumn(8).setCellRenderer(phai);
        lamMoi();
    }

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        try{
            String mahd=TrangChu.maMoi("BILL"),
                   maphong=nhap((String) cboMaPhong.getSelectedItem(), "Tên phòng");
            YearMonth thang=layThang();
            HoaDon x= lapHoaDon(mahd, maphong, thang);
            x.setTrangThai((String) cboTrangThai.getSelectedItem());
            kiemTraLuu(x, null);

            String sql="INSERT INTO HoaDon (MaHD,MaPhong,Thang,TienPhong,TienDien,TienNuoc,TienDV,TrangThai) VALUES (?,?,?,?,?,?,?,?)";
            try(Connection conn=KetNoiCSDL.ketNoi()){
                conn.setAutoCommit(false);
                try{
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
                    TrangChu.capNhatSoThuTu(conn,"BILL");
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
            HoaDon cu=daChon();
            String mahd=nhap(txtMaHD.getText().trim(), "Mã hóa đơn"),
                   maphong=nhap((String) cboMaPhong.getSelectedItem(), "Tên phòng");
            YearMonth thang=layThang();
            HoaDon x= lapHoaDon(mahd, maphong, thang);
            x.setTrangThai((String) cboTrangThai.getSelectedItem());
            if(!cu.getTrangThai().equals(x.getTrangThai()) && !xacNhan(this,"Chuyển hóa đơn sang "+x.getTrangThai()+"?")){
                return;
            }
            kiemTraLuu(x, cu);

            String sql="UPDATE HoaDon SET MaPhong=?,Thang=?,TienPhong=?,TienDien=?,TienNuoc=?,TienDV=?,TrangThai=? WHERE MaHD=?";
            try(Connection conn=KetNoiCSDL.ketNoi();
                PreparedStatement prest=conn.prepareStatement(sql)){
                prest.setString(1,x.getMaPhong());
                prest.setDate(2,Date.valueOf(x.getThang().atDay(1)));
                prest.setLong(3,x.getTienPhong());
                prest.setLong(4,x.getTienDien());
                prest.setLong(5,x.getTienNuoc());
                prest.setLong(6,x.getTienDV());
                prest.setString(7,x.getTrangThai());
                prest.setString(8,x.getMaHD());
                if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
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
            HoaDon x=daChon();
            kiemTra(!x.getTrangThai().equals("Đã thanh toán"), "Hóa đơn đã trả.");
            if(!xacNhan(this, "Xóa "+x.getMaHD()+"?")){
                return;
            }
            String sql="DELETE FROM HoaDon WHERE MaHD=?";
            try(Connection conn=KetNoiCSDL.ketNoi();
                PreparedStatement prest=conn.prepareStatement(sql)){
                prest.setString(1,x.getMaHD());
                if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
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

    private void btnBillActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBillActionPerformed
        try{
            HoaDon hd=daChon();
            int i=tblHoaDon.getSelectedRow();
            kiemTra(i>=0, "Chọn hóa đơn cần xuất.");
            StringBuilder s= new StringBuilder(KE+giua("HÓA ĐƠN KÝ TÚC XÁ")+KE);
            for(int j=0;j<tblHoaDon.getColumnCount();j++){
                if(j==tblHoaDon.getColumnCount()-1){
                    s.append(KE);
                }
                s.append(String.format("  %-26s %s\n", tblHoaDon.getColumnName(j), tblHoaDon.getValueAt(i, j)));
            }
            s.append("\n       Người nộp tiền                         Người thu tiền\n");
            XuatBaoCao.luu(this, "HoaDon_"+hd.getMaHD(), ".txt", s.toString());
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
        hienThiThang((YearMonth) tblHoaDon.getValueAt(k, 2));
        cboTrangThai.setSelectedItem(tblHoaDon.getValueAt(k, 7));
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
        cboThang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"}));
        pnlChonThang.add(cboThang);
        cboNam.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"2126", "2125", "2124", "2123", "2122", "2121", "2120", "2119", "2118", "2117", "2116", "2115", "2114", "2113", "2112", "2111", "2110", "2109", "2108", "2107", "2106", "2105", "2104", "2103", "2102", "2101", "2100", "2099", "2098", "2097", "2096", "2095", "2094", "2093", "2092", "2091", "2090", "2089", "2088", "2087", "2086", "2085", "2084", "2083", "2082", "2081", "2080", "2079", "2078", "2077", "2076", "2075", "2074", "2073", "2072", "2071", "2070", "2069", "2068", "2067", "2066", "2065", "2064", "2063", "2062", "2061", "2060", "2059", "2058", "2057", "2056", "2055", "2054", "2053", "2052", "2051", "2050", "2049", "2048", "2047", "2046", "2045", "2044", "2043", "2042", "2041", "2040", "2039", "2038", "2037", "2036", "2035", "2034", "2033", "2032", "2031", "2030", "2029", "2028", "2027", "2026", "2025", "2024", "2023", "2022", "2021", "2020", "2019", "2018", "2017", "2016", "2015", "2014", "2013", "2012", "2011", "2010", "2009", "2008", "2007", "2006", "2005", "2004", "2003", "2002", "2001", "2000", "1999", "1998", "1997", "1996", "1995", "1994", "1993", "1992", "1991", "1990", "1989", "1988", "1987", "1986", "1985", "1984", "1983", "1982", "1981", "1980", "1979", "1978", "1977", "1976", "1975", "1974", "1973", "1972", "1971", "1970", "1969", "1968", "1967", "1966", "1965", "1964", "1963", "1962", "1961", "1960", "1959", "1958", "1957", "1956", "1955", "1954", "1953", "1952", "1951", "1950", "1949", "1948", "1947", "1946", "1945", "1944", "1943", "1942", "1941", "1940", "1939", "1938", "1937", "1936", "1935", "1934", "1933", "1932", "1931", "1930", "1929", "1928", "1927", "1926", "1925", "1924", "1923", "1922", "1921", "1920", "1919", "1918", "1917", "1916", "1915", "1914", "1913", "1912", "1911", "1910", "1909", "1908", "1907", "1906", "1905", "1904", "1903", "1902", "1901", "1900"}));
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
        tblHoaDon.setAutoCreateRowSorter(true);
        tblHoaDon.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tblHoaDon.setFillsViewportHeight(true);
        tblHoaDon.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblHoaDon.getTableHeader().setReorderingAllowed(false);
        tblHoaDon.getColumnModel().getColumn(0).setPreferredWidth(132);
        tblHoaDon.getColumnModel().getColumn(1).setPreferredWidth(115);
        tblHoaDon.getColumnModel().getColumn(2).setPreferredWidth(90);
        tblHoaDon.getColumnModel().getColumn(3).setPreferredWidth(153);
        tblHoaDon.getColumnModel().getColumn(4).setPreferredWidth(132);
        tblHoaDon.getColumnModel().getColumn(5).setPreferredWidth(132);
        tblHoaDon.getColumnModel().getColumn(6).setPreferredWidth(145);
        tblHoaDon.getColumnModel().getColumn(7).setPreferredWidth(170);
        tblHoaDon.getColumnModel().getColumn(8).setPreferredWidth(162);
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

    public static HoaDon lapHoaDon(String ma, String phong, YearMonth ky){
        try(Connection conn=KetNoiCSDL.ketNoi()){
            HoaDon cu=KetNoiCSDL.truyVan(conn,"SELECT * FROM HoaDon WHERE MaHD=?",
                    QuanLyHoaDonVaThanhToan::docHoaDon,ma).stream().findFirst().orElse(null);
            return new TinhPhi(conn).lap(ma,phong,ky,cu);
        }catch(SQLException ex){
            throw new IllegalArgumentException("Không lập được hóa đơn. "+ex.getMessage(),ex);
        }
    }

    // Chỉ đọc một lần cho mỗi giao dịch tính phí, kể cả khi có nhiều hóa đơn.
    private static class TinhPhi{
        private final java.util.List<DienNuoc> dienNuoc;
        private final java.util.List<HopDong> hopDong;
        private final java.util.List<DangKyDichVu> dangKy;
        private final java.util.List<PhuongTien> phuongTien;
        private final java.util.Map<String,Long> giaPhong=new java.util.HashMap<>();

        TinhPhi(Connection conn) throws SQLException{
            dienNuoc=KetNoiCSDL.truyVan(conn,"SELECT * FROM DienNuoc",QuanLyDienNuoc::docDienNuoc);
            hopDong=KetNoiCSDL.truyVan(conn,"SELECT * FROM HopDong ORDER BY MaHD",chuducanh.QuanLyHopDong::docHopDong);
            dangKy=KetNoiCSDL.truyVan(conn,"SELECT * FROM DangKyDichVu",vuvietdung.QuanLyDangKyDichVu::docDangKyDichVu);
            phuongTien=KetNoiCSDL.truyVan(conn,"SELECT * FROM PhuongTien",chuducanh.QuanLyPhuongTien::docPhuongTien);
            try(PreparedStatement p=conn.prepareStatement("SELECT MaPhong,TienPhong FROM Phong");
                    ResultSet rs=p.executeQuery()){
                while(rs.next()) giaPhong.put(rs.getString(1),rs.getLong(2));
            }
        }

        HoaDon lap(String ma,String phong,YearMonth ky,HoaDon cu){
            kiemTra(!ky.isAfter(YearMonth.now()), "Không lập hóa đơn tương lai.");
            DienNuoc dn=null;
            for(DienNuoc d:dienNuoc){
                if(d.getMaPhong().equals(phong) && d.getThang().equals(ky)){
                    dn=d;
                }
            }
            kiemTra(dn!=null, "Thiếu chỉ số điện nước "+phong+" tháng "+ky);
            ArrayList<String> sinhVien= new ArrayList<>();
            long phi=0;
            // Dịch vụ theo phòng chỉ tính một lần, kể cả khi phòng có nhiều sinh viên.
            for(DangKyDichVu d:dangKy){
                if(phong.equals(d.getMaPhong()) && trongKy(ky,d.getTuThang(),d.getDenThang())){
                    phi=Math.addExact(phi,d.getDonGia());
                }
            }
            for(HopDong h:hopDong){
                String sv=h.getMaSV();
                if(!h.getMaPhong().equals(phong) || !coMat(h, ky) || sinhVien.contains(sv)){
                    continue;
                }
                sinhVien.add(sv);
                if(!phong.equals(phongTinhPhi(sv, ky, hopDong))){
                    continue;
                }
                for(DangKyDichVu d:dangKy){
                    if(sv.equals(d.getMaSV()) && trongKy(ky, d.getTuThang(), d.getDenThang())){
                        phi=Math.addExact(phi, d.getDonGia());
                    }
                }
                for(PhuongTien xe:phuongTien){
                    if(sv.equals(xe.getMaSV()) && trongKy(ky, xe.getTuThang(), xe.getDenThang())){
                        phi=Math.addExact(phi, xe.getDonGia());
                    }
                }
            }
            // Phòng đã trả hết chỗ vẫn có thể thanh toán hóa đơn đã lập.
            if(sinhVien.isEmpty()){
                kiemTra(cu!=null && phong.equals(cu.getMaPhong()) && ky.equals(cu.getThang()),
                        "Phòng "+phong+" thiếu hợp đồng tháng "+ky);
                return new HoaDon(ma,phong,ky,cu.getTienPhong(),cu.getTienDien(),cu.getTienNuoc(),cu.getTienDV(),cu.getTrangThai());
            }
            HoaDon hd= new HoaDon(ma, phong, ky, giaPhong.get(phong),
                    dn.tinhTienDien(), dn.tinhTienNuoc(), phi, "Chưa thanh toán");
            hd.tongTien();
            return hd;
        }

    }

    public static boolean daTra(String sv, YearMonth tu, YearMonth den){
        java.util.List<HopDong> hopDong=hopDongSinhVien(sv);
        for(HoaDon hd:KetNoiCSDL.truyVan("SELECT * FROM HoaDon WHERE TrangThai='Đã thanh toán' AND Thang BETWEEN ? AND ?",
                QuanLyHoaDonVaThanhToan::docHoaDon,tu.atDay(1),den.atEndOfMonth())){
            if(!hd.getTrangThai().equals("Đã thanh toán") || !trongKy(hd.getThang(), tu, den)){
                continue;
            }
            for(HopDong h:hopDong){
                if(h.getMaPhong().equals(hd.getMaPhong()) && h.getMaSV().equals(sv) && coMat(h, hd.getThang())){
                    return true;
                }
            }
        }
        return false;
    }

}
