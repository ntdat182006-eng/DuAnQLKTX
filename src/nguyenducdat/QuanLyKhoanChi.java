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
import nguyenvandong.XuatBaoCao;
import java.time.LocalDate;
import java.time.YearMonth;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;


/**
 *
 * @author Administrator
 */
public class QuanLyKhoanChi extends javax.swing.JPanel {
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
    private static boolean trungTen(String a,String b){
        return a.trim().replaceAll("\\s+"," ").equalsIgnoreCase(b.trim().replaceAll("\\s+"," "));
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

    private static KhoanChi docKhoanChi(ResultSet rs) throws SQLException{
        KhoanChi x= new KhoanChi(rs.getString("MaChi"), rs.getString("NoiDung"),
                rs.getDate("NgayChi").toLocalDate(), rs.getLong("SoTien"),
                rs.getString("LoaiChi"));
        return x;
    }

    public static java.util.List<KhoanChi> dsKhoanChi(){
        return KetNoiCSDL.truyVan("SELECT * FROM KhoanChi ORDER BY MaChi", QuanLyKhoanChi::docKhoanChi);
    }

    public static KhoanChi timKhoanChi(String ma){
        return KetNoiCSDL.timMot("SELECT * FROM KhoanChi WHERE MaChi=?", QuanLyKhoanChi::docKhoanChi, ma);
    }

    private LocalDate layNgay(){
        if(cboNgayChi.getSelectedIndex()<0){
            throw new IllegalArgumentException("Hãy chọn ngày.");
        }
        if(cboThangChi.getSelectedIndex()<0 || cboNamChi.getSelectedIndex()<0){
            throw new IllegalArgumentException("Hãy chọn tháng và năm.");
        }
        int thang=Integer.parseInt(cboThangChi.getSelectedItem()+""),
            nam=Integer.parseInt(cboNamChi.getSelectedItem()+"");
        int ngay=Integer.parseInt(cboNgayChi.getSelectedItem()+"");
        if(!YearMonth.of(nam,thang).isValidDay(ngay)){
            throw new IllegalArgumentException("Ngày "+ngay+" không hợp lệ trong tháng "+thang+"/"+nam+".");
        }
        return LocalDate.of(nam,thang,ngay);
    }
    private void hienThiNgay(LocalDate x){
        String nam=x.getYear()+"";
        cboNamChi.setSelectedItem(nam);
        if(!nam.equals(cboNamChi.getSelectedItem())){
            cboNamChi.addItem(nam);
            cboNamChi.setSelectedItem(nam);
        }
        cboThangChi.setSelectedIndex(x.getMonthValue()-1);
        cboNgayChi.setSelectedIndex(x.getDayOfMonth()-1);
    }

    private void lamMoi(){
        txtMaChi.setText(TrangChu.maMoi("KC"));
        txtNoiDung.setText("");
        hienThiNgay(LocalDate.now());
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
        for(KhoanChi x:dsKhoanChi()){
            Object[] dong= {
                x.getMaChi(), x.getNoiDung(), x.getNgayChi(), tien(x.getSoTien()), x.getLoaiChi()
            };
            if(khop(dong, cot, tuKhoa)){
                model.addRow(dong);
            }
        }
        lblSoDong.setText("Số dòng: "+model.getRowCount());
    }
    private KhoanChi daChon(){
        int dong=tblKhoanChi.getSelectedRow();
        kiemTra(dong>=0, "Hãy chọn một dòng trong bảng.");
        KhoanChi banGhi=timKhoanChi(tblKhoanChi.getValueAt(dong, 0).toString());
        kiemTra(banGhi!=null, "Bản ghi không còn tồn tại. Hãy làm mới danh sách.");
        return banGhi;
    }
    private boolean kiemTraLuu(KhoanChi x, KhoanChi cu){
        if(cu==null){
            kiemTra(timKhoanChi(x.getMaChi())==null, "Mã đã tồn tại.");
        } else{
            kiemTra(x.getMaChi().equals(cu.getMaChi()), "Không đổi mã đã chọn.");
        }
        kiemTra(x.getSoTien()>0, "Tiền chi phải dương.");
        kiemTra(!x.getNgayChi().isAfter(LocalDate.now()),"Ngày chi không được ở tương lai.");
        for(KhoanChi kc:dsKhoanChi()){
            if((cu==null || !kc.getMaChi().equalsIgnoreCase(cu.getMaChi())) && kc.getNgayChi().equals(x.getNgayChi()) && kc.getSoTien()==x.getSoTien()
                    && kc.getLoaiChi().equals(x.getLoaiChi()) && trungTen(kc.getNoiDung(),x.getNoiDung())){
                if(!xacNhan(this,"Trùng khoản chi "+kc.getMaChi()+". Bạn vẫn muốn lưu?")) return false;
                break;
            }
        }
        return true;
    }

    private void sauKhiLuu(KhoanChi x){
        lamMoi();
        lblSoDong.setText("Đã lưu "+x.getMaChi()+"   •   "+lblSoDong.getText());
    }

    /**
     * Creates new form QuanLyKhoanChi
     */
    public QuanLyKhoanChi(){
        initComponents();
        tblKhoanChi.getTableHeader().setFont(tblKhoanChi.getFont().deriveFont(java.awt.Font.BOLD, 13f));
        tblKhoanChi.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 34));
        DefaultTableCellRenderer phai= new DefaultTableCellRenderer();
        phai.setHorizontalAlignment(SwingConstants.RIGHT);
        tblKhoanChi.getColumnModel().getColumn(3).setCellRenderer(phai);
        lamMoi();
    }

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        try{
            String machi=TrangChu.maMoi("KC"),
                   noidung=nhap(txtNoiDung.getText().trim(), "Nội dung");
            LocalDate ngaychi=layNgay();
            long sotien=so(txtSoTien.getText().trim(), "Số tiền");
            String loaichi=nhap((String) cboLoaiChi.getSelectedItem(), "Loại chi");
            KhoanChi x= new KhoanChi(machi, noidung, ngaychi, sotien, loaichi);
            if(!kiemTraLuu(x, null)) return;

            String sql="INSERT INTO KhoanChi (MaChi,NoiDung,NgayChi,SoTien,LoaiChi) VALUES (?,?,?,?,?)";
            try(Connection conn=KetNoiCSDL.ketNoi()){
                conn.setAutoCommit(false);
                try{
                    try(PreparedStatement prest=conn.prepareStatement(sql)){
                        prest.setString(1,x.getMaChi());
                        prest.setString(2,x.getNoiDung());
                        prest.setDate(3,Date.valueOf(x.getNgayChi()));
                        prest.setLong(4,x.getSoTien());
                        prest.setString(5,x.getLoaiChi());
                        if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                    }
                    TrangChu.capNhatSoThuTu(conn,"KC");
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
            KhoanChi cu=daChon();
            String machi=nhap(txtMaChi.getText().trim(), "Mã chi"),
                   noidung=nhap(txtNoiDung.getText().trim(), "Nội dung");
            LocalDate ngaychi=layNgay();
            long sotien=so(txtSoTien.getText().trim(), "Số tiền");
            String loaichi=nhap((String) cboLoaiChi.getSelectedItem(), "Loại chi");
            KhoanChi x= new KhoanChi(machi, noidung, ngaychi, sotien, loaichi);
            if(!kiemTraLuu(x, cu)) return;

            String sql="UPDATE KhoanChi SET NoiDung=?,NgayChi=?,SoTien=?,LoaiChi=? WHERE MaChi=?";
            try(Connection conn=KetNoiCSDL.ketNoi();
                PreparedStatement prest=conn.prepareStatement(sql)){
                prest.setString(1,x.getNoiDung());
                prest.setDate(2,Date.valueOf(x.getNgayChi()));
                prest.setLong(3,x.getSoTien());
                prest.setString(4,x.getLoaiChi());
                prest.setString(5,x.getMaChi());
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
            KhoanChi x=daChon();
            if(!xacNhan(this, "Xóa "+x.getMaChi()+"?")){
                return;
            }
            String sql="DELETE FROM KhoanChi WHERE MaChi=?";
            try(Connection conn=KetNoiCSDL.ketNoi();
                PreparedStatement prest=conn.prepareStatement(sql)){
                prest.setString(1,x.getMaChi());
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
        hienThiNgay((LocalDate) tblKhoanChi.getValueAt(k, 2));
        txtSoTien.setText(tblKhoanChi.getValueAt(k, 3).toString().replace(".", "").replace(" VNĐ", ""));
        cboLoaiChi.setSelectedItem(tblKhoanChi.getValueAt(k, 4));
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
        cboNgayChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31"}));
        pnlChonNgayChi.add(cboNgayChi);
        cboThangChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"}));
        pnlChonNgayChi.add(cboThangChi);
        cboNamChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"2126", "2125", "2124", "2123", "2122", "2121", "2120", "2119", "2118", "2117", "2116", "2115", "2114", "2113", "2112", "2111", "2110", "2109", "2108", "2107", "2106", "2105", "2104", "2103", "2102", "2101", "2100", "2099", "2098", "2097", "2096", "2095", "2094", "2093", "2092", "2091", "2090", "2089", "2088", "2087", "2086", "2085", "2084", "2083", "2082", "2081", "2080", "2079", "2078", "2077", "2076", "2075", "2074", "2073", "2072", "2071", "2070", "2069", "2068", "2067", "2066", "2065", "2064", "2063", "2062", "2061", "2060", "2059", "2058", "2057", "2056", "2055", "2054", "2053", "2052", "2051", "2050", "2049", "2048", "2047", "2046", "2045", "2044", "2043", "2042", "2041", "2040", "2039", "2038", "2037", "2036", "2035", "2034", "2033", "2032", "2031", "2030", "2029", "2028", "2027", "2026", "2025", "2024", "2023", "2022", "2021", "2020", "2019", "2018", "2017", "2016", "2015", "2014", "2013", "2012", "2011", "2010", "2009", "2008", "2007", "2006", "2005", "2004", "2003", "2002", "2001", "2000", "1999", "1998", "1997", "1996", "1995", "1994", "1993", "1992", "1991", "1990", "1989", "1988", "1987", "1986", "1985", "1984", "1983", "1982", "1981", "1980", "1979", "1978", "1977", "1976", "1975", "1974", "1973", "1972", "1971", "1970", "1969", "1968", "1967", "1966", "1965", "1964", "1963", "1962", "1961", "1960", "1959", "1958", "1957", "1956", "1955", "1954", "1953", "1952", "1951", "1950", "1949", "1948", "1947", "1946", "1945", "1944", "1943", "1942", "1941", "1940", "1939", "1938", "1937", "1936", "1935", "1934", "1933", "1932", "1931", "1930", "1929", "1928", "1927", "1926", "1925", "1924", "1923", "1922", "1921", "1920", "1919", "1918", "1917", "1916", "1915", "1914", "1913", "1912", "1911", "1910", "1909", "1908", "1907", "1906", "1905", "1904", "1903", "1902", "1901", "1900"}));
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
        tblKhoanChi.setAutoCreateRowSorter(true);
        tblKhoanChi.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tblKhoanChi.setFillsViewportHeight(true);
        tblKhoanChi.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblKhoanChi.getTableHeader().setReorderingAllowed(false);
        tblKhoanChi.getColumnModel().getColumn(0).setPreferredWidth(125);
        tblKhoanChi.getColumnModel().getColumn(1).setPreferredWidth(335);
        tblKhoanChi.getColumnModel().getColumn(2).setPreferredWidth(150);
        tblKhoanChi.getColumnModel().getColumn(3).setPreferredWidth(170);
        tblKhoanChi.getColumnModel().getColumn(4).setPreferredWidth(220);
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
