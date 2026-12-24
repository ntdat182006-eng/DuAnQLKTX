/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package nguyenvandong;

import java.util.Locale;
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


/**
 *
 * @author Administrator
 */
public class QuanLyNhanVien extends javax.swing.JPanel {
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

    private static NhanVien docNhanVien(ResultSet rs) throws SQLException{
        NhanVien x= new NhanVien(rs.getString("HoTen"), rs.getDate("NgaySinh").toLocalDate(),
                rs.getString("DiaChi"), rs.getString("GioiTinh"),
                rs.getString("MaNV"), rs.getString("ChucVu"),
                rs.getString("DienThoai"), rs.getString("TrangThai"));
        return x;
    }

    public static java.util.List<NhanVien> dsNhanVien(){
        return KetNoiCSDL.truyVan("SELECT * FROM NhanVien ORDER BY MaNV", QuanLyNhanVien::docNhanVien);
    }

    public static NhanVien timNhanVien(String ma){
        return KetNoiCSDL.timMot("SELECT * FROM NhanVien WHERE MaNV=?", QuanLyNhanVien::docNhanVien, ma);
    }

    private LocalDate layNgay(){
        if(cboNgaySinh.getSelectedIndex()<0){
            throw new IllegalArgumentException("Hãy chọn ngày.");
        }
        if(cboThangSinh.getSelectedIndex()<0 || cboNamSinh.getSelectedIndex()<0){
            throw new IllegalArgumentException("Hãy chọn tháng và năm.");
        }
        int thang=Integer.parseInt(cboThangSinh.getSelectedItem()+""),
            nam=Integer.parseInt(cboNamSinh.getSelectedItem()+"");
        int ngay=Integer.parseInt(cboNgaySinh.getSelectedItem()+"");
        if(!YearMonth.of(nam,thang).isValidDay(ngay)){
            throw new IllegalArgumentException("Ngày "+ngay+" không hợp lệ trong tháng "+thang+"/"+nam+".");
        }
        return LocalDate.of(nam,thang,ngay);
    }
    private void hienThiNgay(LocalDate x){
        String nam=x.getYear()+"";
        cboNamSinh.setSelectedItem(nam);
        if(!nam.equals(cboNamSinh.getSelectedItem())){
            cboNamSinh.addItem(nam);
            cboNamSinh.setSelectedItem(nam);
        }
        cboThangSinh.setSelectedIndex(x.getMonthValue()-1);
        cboNgaySinh.setSelectedIndex(x.getDayOfMonth()-1);
    }

    private void lamMoi(){
        txtMaNV.setText("");
        txtHoTen.setText("");
        cboNgaySinh.setSelectedIndex(-1);
        cboThangSinh.setSelectedIndex(-1);
        cboNamSinh.setSelectedIndex(-1);
        txtDiaChi.setText("");
        if(cboGioiTinh.getItemCount()>0){
            cboGioiTinh.setSelectedIndex(0);
        }
        txtChucVu.setText("");
        txtDienThoai.setText("");
        if(cboTrangThai.getItemCount()>0){
            cboTrangThai.setSelectedIndex(0);
        }
        txtMaNV.setEditable(true);
        txtTim.setText("");
        hienThi();
    }
    private void hienThi(){
        DefaultTableModel model= (DefaultTableModel) tblNhanVien.getModel();
        model.setRowCount(0);
        String tuKhoa=txtTim.getText().trim().toLowerCase(java.util.Locale.ROOT);
        int cot=cboTieuChi.getSelectedIndex()-1;
        for(NhanVien x:dsNhanVien()){
            Object[] dong= {
                x.getMaNV(), x.getHoTen(), x.getNgaySinh(), x.getDiaChi(), x.getGioiTinh(),
                x.getChucVu(), x.getDienThoai(), x.getTrangThai()
            };
            if(khop(dong, cot, tuKhoa)){
                model.addRow(dong);
            }
        }
        lblSoDong.setText("Số dòng: "+model.getRowCount());
    }
    private NhanVien daChon(){
        int dong=tblNhanVien.getSelectedRow();
        kiemTra(dong>=0, "Hãy chọn một dòng trong bảng.");
        NhanVien banGhi=timNhanVien(tblNhanVien.getValueAt(dong, 0).toString());
        kiemTra(banGhi!=null, "Bản ghi không còn tồn tại. Hãy làm mới danh sách.");
        return banGhi;
    }
    private void kiemTraLuu(NhanVien x, NhanVien cu){
        if(cu==null){
            kiemTra(timNhanVien(x.getMaNV())==null, "Mã đã tồn tại.");
        } else{
            kiemTra(x.getMaNV().equals(cu.getMaNV()), "Không đổi mã đã chọn.");
        }
        kiemTra(x.getDienThoai().matches("0[0-9]{9}"), "Điện thoại cần 10 chữ số, bắt đầu bằng 0.");
        kiemTra(!x.getNgaySinh().isAfter(LocalDate.now()), "Ngày sinh ở tương lai.");
        for(NhanVien nv:dsNhanVien()){
            if((cu==null || !nv.getMaNV().equalsIgnoreCase(cu.getMaNV())) && nv.getDienThoai().equals(x.getDienThoai()) && nv.getNgaySinh().equals(x.getNgaySinh())){
                kiemTra(!trungTen(nv.getHoTen(),x.getHoTen()),"Nhân viên đã tồn tại với mã "+nv.getMaNV()+".");
            }
        }
    }

    private void sauKhiLuu(NhanVien x){
        lamMoi();
        lblSoDong.setText("Đã lưu "+x.getMaNV()+"   •   "+lblSoDong.getText());
    }

    /**
     * Creates new form QuanLyNhanVien
     */
    public QuanLyNhanVien(){
        initComponents();
        tblNhanVien.getTableHeader().setFont(tblNhanVien.getFont().deriveFont(java.awt.Font.BOLD, 13f));
        tblNhanVien.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 34));
        lamMoi();
    }

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        try{
            String manv=nhap(txtMaNV.getText().trim(), "Mã NV"),
                   hoten=nhap(txtHoTen.getText().trim(), "Họ tên");
            LocalDate ngaysinh=layNgay();
            String diachi=nhap(txtDiaChi.getText().trim(), "Địa chỉ"),
                   gioitinh=nhap((String) cboGioiTinh.getSelectedItem(), "Giới tính"),
                   chucvu=nhap(txtChucVu.getText().trim(), "Chức vụ"),
                   dienthoai=nhap(txtDienThoai.getText().trim(), "Điện thoại"),
                   trangthai=nhap((String) cboTrangThai.getSelectedItem(), "Trạng thái");
            NhanVien x= new NhanVien(hoten, ngaysinh, diachi, gioitinh, manv, chucvu, dienthoai, trangthai);
            kiemTraLuu(x, null);

            String sql="INSERT INTO NhanVien (MaNV,HoTen,NgaySinh,DiaChi,GioiTinh,ChucVu,DienThoai,TrangThai) VALUES (?,?,?,?,?,?,?,?)";
            try(Connection conn=KetNoiCSDL.ketNoi();
                PreparedStatement prest=conn.prepareStatement(sql)){
                prest.setString(1,x.getMaNV());
                prest.setString(2,x.getHoTen());
                prest.setDate(3,Date.valueOf(x.getNgaySinh()));
                prest.setString(4,x.getDiaChi());
                prest.setString(5,x.getGioiTinh());
                prest.setString(6,x.getChucVu());
                prest.setString(7,x.getDienThoai());
                prest.setString(8,x.getTrangThai());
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
            NhanVien cu=daChon();
            String manv=nhap(txtMaNV.getText().trim(), "Mã NV"),
                   hoten=nhap(txtHoTen.getText().trim(), "Họ tên");
            LocalDate ngaysinh=layNgay();
            String diachi=nhap(txtDiaChi.getText().trim(), "Địa chỉ"),
                   gioitinh=nhap((String) cboGioiTinh.getSelectedItem(), "Giới tính"),
                   chucvu=nhap(txtChucVu.getText().trim(), "Chức vụ"),
                   dienthoai=nhap(txtDienThoai.getText().trim(), "Điện thoại"),
                   trangthai=nhap((String) cboTrangThai.getSelectedItem(), "Trạng thái");
            NhanVien x= new NhanVien(hoten, ngaysinh, diachi, gioitinh, manv, chucvu, dienthoai, trangthai);
            kiemTraLuu(x, cu);

            String sql="UPDATE NhanVien SET HoTen=?,NgaySinh=?,DiaChi=?,GioiTinh=?,ChucVu=?,DienThoai=?,TrangThai=? WHERE MaNV=?";
            try(Connection conn=KetNoiCSDL.ketNoi();
                PreparedStatement prest=conn.prepareStatement(sql)){
                prest.setString(1,x.getHoTen());
                prest.setDate(2,Date.valueOf(x.getNgaySinh()));
                prest.setString(3,x.getDiaChi());
                prest.setString(4,x.getGioiTinh());
                prest.setString(5,x.getChucVu());
                prest.setString(6,x.getDienThoai());
                prest.setString(7,x.getTrangThai());
                prest.setString(8,x.getMaNV());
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
            NhanVien x=daChon();
            if(!xacNhan(this, "Xóa "+x.getMaNV()+"?")){
                return;
            }
            String sql="DELETE FROM NhanVien WHERE MaNV=?";
            try(Connection conn=KetNoiCSDL.ketNoi();
                PreparedStatement prest=conn.prepareStatement(sql)){
                prest.setString(1,x.getMaNV());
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


    private void tblNhanVienMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblNhanVienMouseClicked
        int k=tblNhanVien.getSelectedRow();
        if(k<0){
            return;
        }
        txtMaNV.setText(tblNhanVien.getValueAt(k, 0)+"");
        txtHoTen.setText(tblNhanVien.getValueAt(k, 1)+"");
        hienThiNgay((LocalDate) tblNhanVien.getValueAt(k, 2));
        txtDiaChi.setText(tblNhanVien.getValueAt(k, 3)+"");
        cboGioiTinh.setSelectedItem(tblNhanVien.getValueAt(k, 4));
        txtChucVu.setText(tblNhanVien.getValueAt(k, 5)+"");
        txtDienThoai.setText(tblNhanVien.getValueAt(k, 6)+"");
        cboTrangThai.setSelectedItem(tblNhanVien.getValueAt(k, 7));
        txtMaNV.setEditable(false);
    }//GEN-LAST:event_tblNhanVienMouseClicked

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
        pnlMaNV = new javax.swing.JPanel();
        lblMaNV = new javax.swing.JLabel();
        txtMaNV = new javax.swing.JTextField();
        pnlHoTen = new javax.swing.JPanel();
        lblHoTen = new javax.swing.JLabel();
        txtHoTen = new javax.swing.JTextField();
        pnlNgaySinh = new javax.swing.JPanel();
        lblNgaySinh = new javax.swing.JLabel();
        pnlChonNgaySinh = new javax.swing.JPanel();
        cboNgaySinh = new javax.swing.JComboBox<>();
        cboThangSinh = new javax.swing.JComboBox<>();
        cboNamSinh = new javax.swing.JComboBox<>();
        pnlDiaChi = new javax.swing.JPanel();
        lblDiaChi = new javax.swing.JLabel();
        txtDiaChi = new javax.swing.JTextField();
        pnlGioiTinh = new javax.swing.JPanel();
        lblGioiTinh = new javax.swing.JLabel();
        cboGioiTinh = new javax.swing.JComboBox<String>();
        pnlChucVu = new javax.swing.JPanel();
        lblChucVu = new javax.swing.JLabel();
        txtChucVu = new javax.swing.JTextField();
        pnlDienThoai = new javax.swing.JPanel();
        lblDienThoai = new javax.swing.JLabel();
        txtDienThoai = new javax.swing.JTextField();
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
        scrNhanVien = new javax.swing.JScrollPane();
        tblNhanVien = new javax.swing.JTable();
        lblSoDong = new javax.swing.JLabel();

        setBackground(new java.awt.Color(0xF1F5F9));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 12, 18));
        setLayout(new java.awt.BorderLayout(10, 10));
        pnlDau.setBackground(new java.awt.Color(0xF1F5F9));
        pnlDau.setLayout(new java.awt.BorderLayout(8, 8));
        lblTieuDe.setText("Quản lý nhân viên");
        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblTieuDe.setForeground(new java.awt.Color(0x0F172A));
        pnlDau.add(lblTieuDe, java.awt.BorderLayout.NORTH);
        pnlNhapLieu.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNhapLieu.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 8, 12));
        pnlNhapLieu.setLayout(new java.awt.GridLayout(0, 3, 10, 10));
        pnlMaNV.setBackground(new java.awt.Color(0xFFFFFF));
        pnlMaNV.setLayout(new java.awt.BorderLayout(3, 3));
        lblMaNV.setText("Mã NV");
        lblMaNV.setForeground(new java.awt.Color(0x475569));
        pnlMaNV.add(lblMaNV, java.awt.BorderLayout.NORTH);
        txtMaNV.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlMaNV.add(txtMaNV, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlMaNV);
        pnlHoTen.setBackground(new java.awt.Color(0xFFFFFF));
        pnlHoTen.setLayout(new java.awt.BorderLayout(3, 3));
        lblHoTen.setText("Họ tên");
        lblHoTen.setForeground(new java.awt.Color(0x475569));
        pnlHoTen.add(lblHoTen, java.awt.BorderLayout.NORTH);
        txtHoTen.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlHoTen.add(txtHoTen, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlHoTen);
        pnlNgaySinh.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNgaySinh.setLayout(new java.awt.BorderLayout(3, 3));
        lblNgaySinh.setText("Ngày sinh (ngày / tháng / năm)");
        lblNgaySinh.setForeground(new java.awt.Color(0x475569));
        pnlNgaySinh.add(lblNgaySinh, java.awt.BorderLayout.NORTH);
        pnlChonNgaySinh.setBackground(java.awt.Color.WHITE);
        pnlChonNgaySinh.setPreferredSize(new java.awt.Dimension(224, 35));
        pnlChonNgaySinh.setLayout(new java.awt.GridLayout(1, 3, 4, 0));
        cboNgaySinh.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31"}));
        pnlChonNgaySinh.add(cboNgaySinh);
        cboThangSinh.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"}));
        pnlChonNgaySinh.add(cboThangSinh);
        cboNamSinh.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"2126", "2125", "2124", "2123", "2122", "2121", "2120", "2119", "2118", "2117", "2116", "2115", "2114", "2113", "2112", "2111", "2110", "2109", "2108", "2107", "2106", "2105", "2104", "2103", "2102", "2101", "2100", "2099", "2098", "2097", "2096", "2095", "2094", "2093", "2092", "2091", "2090", "2089", "2088", "2087", "2086", "2085", "2084", "2083", "2082", "2081", "2080", "2079", "2078", "2077", "2076", "2075", "2074", "2073", "2072", "2071", "2070", "2069", "2068", "2067", "2066", "2065", "2064", "2063", "2062", "2061", "2060", "2059", "2058", "2057", "2056", "2055", "2054", "2053", "2052", "2051", "2050", "2049", "2048", "2047", "2046", "2045", "2044", "2043", "2042", "2041", "2040", "2039", "2038", "2037", "2036", "2035", "2034", "2033", "2032", "2031", "2030", "2029", "2028", "2027", "2026", "2025", "2024", "2023", "2022", "2021", "2020", "2019", "2018", "2017", "2016", "2015", "2014", "2013", "2012", "2011", "2010", "2009", "2008", "2007", "2006", "2005", "2004", "2003", "2002", "2001", "2000", "1999", "1998", "1997", "1996", "1995", "1994", "1993", "1992", "1991", "1990", "1989", "1988", "1987", "1986", "1985", "1984", "1983", "1982", "1981", "1980", "1979", "1978", "1977", "1976", "1975", "1974", "1973", "1972", "1971", "1970", "1969", "1968", "1967", "1966", "1965", "1964", "1963", "1962", "1961", "1960", "1959", "1958", "1957", "1956", "1955", "1954", "1953", "1952", "1951", "1950", "1949", "1948", "1947", "1946", "1945", "1944", "1943", "1942", "1941", "1940", "1939", "1938", "1937", "1936", "1935", "1934", "1933", "1932", "1931", "1930", "1929", "1928", "1927", "1926", "1925", "1924", "1923", "1922", "1921", "1920", "1919", "1918", "1917", "1916", "1915", "1914", "1913", "1912", "1911", "1910", "1909", "1908", "1907", "1906", "1905", "1904", "1903", "1902", "1901", "1900"}));
        pnlChonNgaySinh.add(cboNamSinh);
        pnlNgaySinh.add(pnlChonNgaySinh, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlNgaySinh);
        pnlDiaChi.setBackground(new java.awt.Color(0xFFFFFF));
        pnlDiaChi.setLayout(new java.awt.BorderLayout(3, 3));
        lblDiaChi.setText("Địa chỉ");
        lblDiaChi.setForeground(new java.awt.Color(0x475569));
        pnlDiaChi.add(lblDiaChi, java.awt.BorderLayout.NORTH);
        txtDiaChi.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlDiaChi.add(txtDiaChi, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlDiaChi);
        pnlGioiTinh.setBackground(new java.awt.Color(0xFFFFFF));
        pnlGioiTinh.setLayout(new java.awt.BorderLayout(3, 3));
        lblGioiTinh.setText("Giới tính");
        lblGioiTinh.setForeground(new java.awt.Color(0x475569));
        pnlGioiTinh.add(lblGioiTinh, java.awt.BorderLayout.NORTH);
        cboGioiTinh.setPreferredSize(new java.awt.Dimension(170, 35));
        cboGioiTinh.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Nam", "Nữ", "Khác" }));
        pnlGioiTinh.add(cboGioiTinh, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlGioiTinh);
        pnlChucVu.setBackground(new java.awt.Color(0xFFFFFF));
        pnlChucVu.setLayout(new java.awt.BorderLayout(3, 3));
        lblChucVu.setText("Chức vụ");
        lblChucVu.setForeground(new java.awt.Color(0x475569));
        pnlChucVu.add(lblChucVu, java.awt.BorderLayout.NORTH);
        txtChucVu.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlChucVu.add(txtChucVu, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlChucVu);
        pnlDienThoai.setBackground(new java.awt.Color(0xFFFFFF));
        pnlDienThoai.setLayout(new java.awt.BorderLayout(3, 3));
        lblDienThoai.setText("Điện thoại");
        lblDienThoai.setForeground(new java.awt.Color(0x475569));
        pnlDienThoai.add(lblDienThoai, java.awt.BorderLayout.NORTH);
        txtDienThoai.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlDienThoai.add(txtDienThoai, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlDienThoai);
        pnlTrangThai.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTrangThai.setLayout(new java.awt.BorderLayout(3, 3));
        lblTrangThai.setText("Trạng thái");
        lblTrangThai.setForeground(new java.awt.Color(0x475569));
        pnlTrangThai.add(lblTrangThai, java.awt.BorderLayout.NORTH);
        cboTrangThai.setPreferredSize(new java.awt.Dimension(170, 35));
        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Đang làm", "Đã nghỉ" }));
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
        cboTieuChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Mã NV", "Họ tên", "Ngày sinh", "Địa chỉ", "Giới tính", "Chức vụ", "Điện thoại", "Trạng thái" }));
        pnlTim.add(cboTieuChi, java.awt.BorderLayout.CENTER);
        txtTim.setPreferredSize(new java.awt.Dimension(290, 34));
        pnlTim.add(txtTim, java.awt.BorderLayout.EAST);
        pnlThaoTac.add(pnlTim);
        pnlDau.add(pnlThaoTac, java.awt.BorderLayout.SOUTH);
        add(pnlDau, java.awt.BorderLayout.NORTH);
        tblNhanVien.setBackground(new java.awt.Color(0xFFFFFF));
        tblNhanVien.setForeground(new java.awt.Color(0x1E293B));
        tblNhanVien.setSelectionBackground(new java.awt.Color(0xDBEAFE));
        tblNhanVien.setSelectionForeground(new java.awt.Color(0x1E3A8A));
        tblNhanVien.setGridColor(new java.awt.Color(0xE2E8F0));
        tblNhanVien.setRowHeight(30);
        tblNhanVien.setModel(new javax.swing.table.DefaultTableModel(new Object[0][],
                new String[] { "Mã NV", "Họ tên", "Ngày sinh", "Địa chỉ", "Giới tính", "Chức vụ", "Điện thoại", "Trạng thái" }) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblNhanVien.setAutoCreateRowSorter(true);
        tblNhanVien.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tblNhanVien.setFillsViewportHeight(true);
        tblNhanVien.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblNhanVien.getTableHeader().setReorderingAllowed(false);
        tblNhanVien.getColumnModel().getColumn(0).setPreferredWidth(95);
        tblNhanVien.getColumnModel().getColumn(1).setPreferredWidth(190);
        tblNhanVien.getColumnModel().getColumn(2).setPreferredWidth(127);
        tblNhanVien.getColumnModel().getColumn(3).setPreferredWidth(192);
        tblNhanVien.getColumnModel().getColumn(4).setPreferredWidth(108);
        tblNhanVien.getColumnModel().getColumn(5).setPreferredWidth(164);
        tblNhanVien.getColumnModel().getColumn(6).setPreferredWidth(137);
        tblNhanVien.getColumnModel().getColumn(7).setPreferredWidth(156);
        tblNhanVien.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblNhanVienMouseClicked(evt);
            }
        });
        scrNhanVien.setViewportView(tblNhanVien);
        add(scrNhanVien, java.awt.BorderLayout.CENTER);
        lblSoDong.setText("Danh sách");
        lblSoDong.setForeground(new java.awt.Color(0x475569));
        add(lblSoDong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlDau;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JPanel pnlNhapLieu;
    private javax.swing.JPanel pnlMaNV;
    private javax.swing.JLabel lblMaNV;
    private javax.swing.JTextField txtMaNV;
    private javax.swing.JPanel pnlHoTen;
    private javax.swing.JLabel lblHoTen;
    private javax.swing.JTextField txtHoTen;
    private javax.swing.JPanel pnlNgaySinh;
    private javax.swing.JLabel lblNgaySinh;
    private javax.swing.JPanel pnlChonNgaySinh;
    private javax.swing.JComboBox<String> cboNgaySinh;
    private javax.swing.JComboBox<String> cboThangSinh;
    private javax.swing.JComboBox<String> cboNamSinh;
    private javax.swing.JPanel pnlDiaChi;
    private javax.swing.JLabel lblDiaChi;
    private javax.swing.JTextField txtDiaChi;
    private javax.swing.JPanel pnlGioiTinh;
    private javax.swing.JLabel lblGioiTinh;
    private javax.swing.JComboBox<String> cboGioiTinh;
    private javax.swing.JPanel pnlChucVu;
    private javax.swing.JLabel lblChucVu;
    private javax.swing.JTextField txtChucVu;
    private javax.swing.JPanel pnlDienThoai;
    private javax.swing.JLabel lblDienThoai;
    private javax.swing.JTextField txtDienThoai;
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
    private javax.swing.JScrollPane scrNhanVien;
    private javax.swing.JTable tblNhanVien;
    private javax.swing.JLabel lblSoDong;
    // End of variables declaration//GEN-END:variables

}
