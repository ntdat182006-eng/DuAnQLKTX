/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package chuducanh;

import java.util.Locale;
import nguyenthanhdat.SinhVien;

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
import static chuducanh.QuanLyHopDong.dsHopDong;
import static chuducanh.QuanLyHopDong.oTai;
import static nguyenthanhdat.QuanLySinhVien.dsSinhVien;
import static nguyenthanhdat.QuanLySinhVien.timSinhVien;

/**
 *
 * @author Administrator
 */
public class QuanLyViPham extends javax.swing.JPanel {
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
    private static String maSinhVien(javax.swing.JComboBox<String> cbo){
        String ma=nhap((String)cbo.getEditor().getItem(),"Mã sinh viên");
        SinhVien sv=timSinhVien(ma);
        kiemTra(sv!=null,"Mã sinh viên không tồn tại.");
        return sv.getMaSV();
    }

    private static ViPham docViPham(ResultSet rs) throws SQLException{
        ViPham x= new ViPham(rs.getString("MaVP"), rs.getString("MaSV"),
                rs.getString("TenPhong"), rs.getDate("NgayViPham").toLocalDate(),
                rs.getString("NoiDung"), rs.getString("HinhThuc"));
        return x;
    }

    public static java.util.List<ViPham> dsViPham(){
        return KetNoiCSDL.truyVan("SELECT * FROM ViPham ORDER BY MaVP", QuanLyViPham::docViPham);
    }

    public static ViPham timViPham(String ma){
        return KetNoiCSDL.timMot("SELECT * FROM ViPham WHERE MaVP=?", QuanLyViPham::docViPham, ma);
    }

    private LocalDate layNgay(){
        if(cboNgayViPham.getSelectedIndex()<0){
            throw new IllegalArgumentException("Hãy chọn ngày.");
        }
        if(cboThangViPham.getSelectedIndex()<0 || cboNamViPham.getSelectedIndex()<0){
            throw new IllegalArgumentException("Hãy chọn tháng và năm.");
        }
        int thang=Integer.parseInt(cboThangViPham.getSelectedItem()+""),
            nam=Integer.parseInt(cboNamViPham.getSelectedItem()+"");
        int ngay=Integer.parseInt(cboNgayViPham.getSelectedItem()+"");
        if(!YearMonth.of(nam,thang).isValidDay(ngay)){
            throw new IllegalArgumentException("Ngày "+ngay+" không hợp lệ trong tháng "+thang+"/"+nam+".");
        }
        return LocalDate.of(nam,thang,ngay);
    }
    private void hienThiNgay(LocalDate x){
        String nam=x.getYear()+"";
        cboNamViPham.setSelectedItem(nam);
        if(!nam.equals(cboNamViPham.getSelectedItem())){
            cboNamViPham.addItem(nam);
            cboNamViPham.setSelectedItem(nam);
        }
        cboThangViPham.setSelectedIndex(x.getMonthValue()-1);
        cboNgayViPham.setSelectedIndex(x.getDayOfMonth()-1);
    }

    private void thongTin(){
        txtThongTin.setText("");
        try{
            String ma=maSinhVien(cboMaSV);
            txtThongTin.setText(timSinhVien(ma).getHoTen()+" • "+phongNgay(ma, layNgay()));
        }catch(IllegalArgumentException ex){
            // Các ô ngày có thể tạm trống khi đổi tháng.
        }
    }
    private void lamMoi(){
        txtMaVP.setText(TrangChu.maMoi("VP"));
        if(cboMaSV.getItemCount()>0){
            cboMaSV.setSelectedIndex(0);
        }
        txtNoiDung.setText("");
        txtHinhThuc.setText("");
        hienThiNgay(LocalDate.now());
        txtTim.setText("");
        hienThi();
    }
    private void hienThi(){
        DefaultTableModel model= (DefaultTableModel) tblViPham.getModel();
        tblViPham.clearSelection();
        tblViPham.getSelectionModel().setAnchorSelectionIndex(-1);
        tblViPham.getSelectionModel().setLeadSelectionIndex(-1);
        model.setRowCount(0);
        String tuKhoa=txtTim.getText().trim().toLowerCase(java.util.Locale.ROOT);
        int cot=cboTieuChi.getSelectedIndex()-1;
        java.util.Map<String,String> hoTen=new java.util.HashMap<>();
        for(SinhVien sv:dsSinhVien()) hoTen.put(sv.getMaSV(),sv.getHoTen());
        for(ViPham x:dsViPham()){
            Object[] dong= {
                x.getMaVP(), x.getMaSV(), hoTen.get(x.getMaSV()), x.getTenPhong(), x.getNgayViPham(), x.getNoiDung(), x.getHinhThuc()
            };
            if(khop(dong, cot, tuKhoa)){
                model.addRow(dong);
            }
        }
        lblSoDong.setText("Số dòng: "+model.getRowCount());
    }
    private ViPham daChon(){
        int dong=tblViPham.getSelectedRow();
        kiemTra(dong>=0, "Hãy chọn một dòng trong bảng.");
        ViPham banGhi=timViPham(tblViPham.getValueAt(dong, 0).toString());
        kiemTra(banGhi!=null, "Bản ghi không còn tồn tại. Hãy làm mới danh sách.");
        return banGhi;
    }
    private void kiemTraLuu(ViPham x, ViPham cu){
        if(cu==null){
            kiemTra(timViPham(x.getMaVP())==null, "Mã đã tồn tại.");
        } else{
            kiemTra(x.getMaVP().equals(cu.getMaVP()), "Không đổi mã đã chọn.");
        }
        kiemTra(!x.getNgayViPham().isAfter(LocalDate.now()), "Ngày vi phạm không được ở tương lai.");
        for(ViPham vp:dsViPham()){
            if((cu==null || !vp.getMaVP().equalsIgnoreCase(cu.getMaVP())) && vp.getMaSV().equals(x.getMaSV()) && vp.getNgayViPham().equals(x.getNgayViPham())){
                kiemTra(!trungTen(vp.getNoiDung(),x.getNoiDung()),"Đã ghi vi phạm này trong ngày cho sinh viên.");
            }
        }
        if(cu!=null && cu.getMaSV().equals(x.getMaSV()) && cu.getNgayViPham().equals(x.getNgayViPham())){
            x.setTenPhong(cu.getTenPhong());
        }
    }

    private void sauKhiLuu(ViPham x){
        lamMoi();
        lblSoDong.setText("Đã lưu "+x.getMaVP()+"   •   "+lblSoDong.getText());
    }

    /**
     * Creates new form QuanLyViPham
     */
    public QuanLyViPham(){
        initComponents();
        for(SinhVien item:dsSinhVien()){
            cboMaSV.addItem(item.getMaSV());
        }
        tblViPham.getTableHeader().setFont(tblViPham.getFont().deriveFont(java.awt.Font.BOLD, 13f));
        tblViPham.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 34));
        cboMaSV.addActionListener(e -> thongTin());
        JTextField oMa=(JTextField)cboMaSV.getEditor().getEditorComponent();
        oMa.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            public void insertUpdate(javax.swing.event.DocumentEvent e){ thongTin(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e){ thongTin(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e){ thongTin(); }
        });
        cboNgayViPham.addActionListener(e -> thongTin());
        cboThangViPham.addActionListener(e -> thongTin());
        cboNamViPham.addActionListener(e -> thongTin());
        lamMoi();
    }

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        try{
            String mavp=TrangChu.maMoi("VP"),
                   masv=maSinhVien(cboMaSV),
                   noidung=nhap(txtNoiDung.getText().trim(), "Nội dung"),
                   hinhthuc=nhap(txtHinhThuc.getText().trim(), "Hình thức xử lý");
            LocalDate ngayvipham=layNgay();
            ViPham x= new ViPham(mavp, masv, phongNgay(masv, ngayvipham), ngayvipham, noidung, hinhthuc);
            kiemTraLuu(x, null);

            String sql="INSERT INTO ViPham (MaVP,MaSV,TenPhong,NgayViPham,NoiDung,HinhThuc) VALUES (?,?,?,?,?,?)";
            try(Connection conn=KetNoiCSDL.ketNoi()){
                conn.setAutoCommit(false);
                try{
                    try(PreparedStatement prest=conn.prepareStatement(sql)){
                        prest.setString(1,x.getMaVP());
                        prest.setString(2,x.getMaSV());
                        prest.setString(3,x.getTenPhong());
                        prest.setDate(4,Date.valueOf(x.getNgayViPham()));
                        prest.setString(5,x.getNoiDung());
                        prest.setString(6,x.getHinhThuc());
                        if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                    }
                    TrangChu.capNhatSoThuTu(conn,"VP");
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
            ViPham cu=daChon();
            String mavp=cu.getMaVP(),
                   masv=maSinhVien(cboMaSV),
                   noidung=nhap(txtNoiDung.getText().trim(), "Nội dung"),
                   hinhthuc=nhap(txtHinhThuc.getText().trim(), "Hình thức xử lý");
            LocalDate ngayvipham=layNgay();
            ViPham x= new ViPham(mavp, masv, phongNgay(masv, ngayvipham), ngayvipham, noidung, hinhthuc);
            kiemTraLuu(x, cu);

            String sql="UPDATE ViPham SET MaSV=?,TenPhong=?,NgayViPham=?,NoiDung=?,HinhThuc=? WHERE MaVP=?";
            try(Connection conn=KetNoiCSDL.ketNoi();
                PreparedStatement prest=conn.prepareStatement(sql)){
                prest.setString(1,x.getMaSV());
                prest.setString(2,x.getTenPhong());
                prest.setDate(3,Date.valueOf(x.getNgayViPham()));
                prest.setString(4,x.getNoiDung());
                prest.setString(5,x.getHinhThuc());
                prest.setString(6,x.getMaVP());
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
            ViPham x=daChon();
            if(!xacNhan(this, "Xóa "+x.getMaVP()+"?")){
                return;
            }
            String sql="DELETE FROM ViPham WHERE MaVP=?";
            try(Connection conn=KetNoiCSDL.ketNoi();
                PreparedStatement prest=conn.prepareStatement(sql)){
                prest.setString(1,x.getMaVP());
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


    private void tblViPhamMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblViPhamMouseClicked
        int k=tblViPham.getSelectedRow();
        if(k<0){
            return;
        }
        ViPham x=daChon();
        txtMaVP.setText(x.getMaVP());
        cboMaSV.setSelectedItem(x.getMaSV());
        txtNoiDung.setText(x.getNoiDung());
        txtHinhThuc.setText(x.getHinhThuc());
        hienThiNgay(x.getNgayViPham());
        txtThongTin.setText(timSinhVien(x.getMaSV()).getHoTen()+" • "+x.getTenPhong());
    }//GEN-LAST:event_tblViPhamMouseClicked

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlThongTin = new javax.swing.JPanel();
        lblThongTin = new javax.swing.JLabel();
        txtThongTin = new javax.swing.JTextField();
        pnlHinhThuc = new javax.swing.JPanel();
        lblHinhThuc = new javax.swing.JLabel();
        txtHinhThuc = new javax.swing.JTextField();
        pnlNoiDung = new javax.swing.JPanel();
        lblNoiDung = new javax.swing.JLabel();
        txtNoiDung = new javax.swing.JTextField();
        pnlDau = new javax.swing.JPanel();
        lblTieuDe = new javax.swing.JLabel();
        pnlNhapLieu = new javax.swing.JPanel();
        pnlMaVP = new javax.swing.JPanel();
        lblMaVP = new javax.swing.JLabel();
        txtMaVP = new javax.swing.JTextField();
        pnlMaSV = new javax.swing.JPanel();
        lblMaSV = new javax.swing.JLabel();
        cboMaSV = new javax.swing.JComboBox<String>();
        pnlNgayViPham = new javax.swing.JPanel();
        lblNgayViPham = new javax.swing.JLabel();
        pnlChonNgayViPham = new javax.swing.JPanel();
        cboNgayViPham = new javax.swing.JComboBox<>();
        cboThangViPham = new javax.swing.JComboBox<>();
        cboNamViPham = new javax.swing.JComboBox<>();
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
        scrViPham = new javax.swing.JScrollPane();
        tblViPham = new javax.swing.JTable();
        lblSoDong = new javax.swing.JLabel();

        setBackground(new java.awt.Color(0xF1F5F9));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 12, 18));
        setLayout(new java.awt.BorderLayout(10, 10));
        pnlDau.setBackground(new java.awt.Color(0xF1F5F9));
        pnlDau.setLayout(new java.awt.BorderLayout(8, 8));
        lblTieuDe.setText("Quản lý vi phạm nội quy");
        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblTieuDe.setForeground(new java.awt.Color(0x0F172A));
        pnlDau.add(lblTieuDe, java.awt.BorderLayout.NORTH);
        pnlNhapLieu.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNhapLieu.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 8, 12));
        pnlNhapLieu.setLayout(new java.awt.GridLayout(0, 3, 10, 10));
        pnlMaVP.setBackground(new java.awt.Color(0xFFFFFF));
        pnlMaVP.setLayout(new java.awt.BorderLayout(3, 3));
        lblMaVP.setText("Mã vi phạm");
        lblMaVP.setForeground(new java.awt.Color(0x475569));
        pnlMaVP.add(lblMaVP, java.awt.BorderLayout.NORTH);
        txtMaVP.setEditable(false);
        txtMaVP.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlMaVP.add(txtMaVP, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlMaVP);
        pnlMaSV.setBackground(new java.awt.Color(0xFFFFFF));
        pnlMaSV.setLayout(new java.awt.BorderLayout(3, 3));
        lblMaSV.setText("Mã SV");
        lblMaSV.setForeground(new java.awt.Color(0x475569));
        pnlMaSV.add(lblMaSV, java.awt.BorderLayout.NORTH);
        cboMaSV.setPreferredSize(new java.awt.Dimension(170, 35));
        cboMaSV.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {  }));
        cboMaSV.setEditable(true);
        pnlMaSV.add(cboMaSV, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlMaSV);
        pnlNgayViPham.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNgayViPham.setLayout(new java.awt.BorderLayout(3, 3));
        lblNgayViPham.setText("Ngày vi phạm (ngày / tháng / năm)");
        lblNgayViPham.setForeground(new java.awt.Color(0x475569));
        pnlNgayViPham.add(lblNgayViPham, java.awt.BorderLayout.NORTH);
        pnlChonNgayViPham.setBackground(java.awt.Color.WHITE);
        pnlChonNgayViPham.setPreferredSize(new java.awt.Dimension(224, 35));
        pnlChonNgayViPham.setLayout(new java.awt.GridLayout(1, 3, 4, 0));
        cboNgayViPham.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31"}));
        pnlChonNgayViPham.add(cboNgayViPham);
        cboThangViPham.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"}));
        pnlChonNgayViPham.add(cboThangViPham);
        cboNamViPham.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"2126", "2125", "2124", "2123", "2122", "2121", "2120", "2119", "2118", "2117", "2116", "2115", "2114", "2113", "2112", "2111", "2110", "2109", "2108", "2107", "2106", "2105", "2104", "2103", "2102", "2101", "2100", "2099", "2098", "2097", "2096", "2095", "2094", "2093", "2092", "2091", "2090", "2089", "2088", "2087", "2086", "2085", "2084", "2083", "2082", "2081", "2080", "2079", "2078", "2077", "2076", "2075", "2074", "2073", "2072", "2071", "2070", "2069", "2068", "2067", "2066", "2065", "2064", "2063", "2062", "2061", "2060", "2059", "2058", "2057", "2056", "2055", "2054", "2053", "2052", "2051", "2050", "2049", "2048", "2047", "2046", "2045", "2044", "2043", "2042", "2041", "2040", "2039", "2038", "2037", "2036", "2035", "2034", "2033", "2032", "2031", "2030", "2029", "2028", "2027", "2026", "2025", "2024", "2023", "2022", "2021", "2020", "2019", "2018", "2017", "2016", "2015", "2014", "2013", "2012", "2011", "2010", "2009", "2008", "2007", "2006", "2005", "2004", "2003", "2002", "2001", "2000", "1999", "1998", "1997", "1996", "1995", "1994", "1993", "1992", "1991", "1990", "1989", "1988", "1987", "1986", "1985", "1984", "1983", "1982", "1981", "1980", "1979", "1978", "1977", "1976", "1975", "1974", "1973", "1972", "1971", "1970", "1969", "1968", "1967", "1966", "1965", "1964", "1963", "1962", "1961", "1960", "1959", "1958", "1957", "1956", "1955", "1954", "1953", "1952", "1951", "1950", "1949", "1948", "1947", "1946", "1945", "1944", "1943", "1942", "1941", "1940", "1939", "1938", "1937", "1936", "1935", "1934", "1933", "1932", "1931", "1930", "1929", "1928", "1927", "1926", "1925", "1924", "1923", "1922", "1921", "1920", "1919", "1918", "1917", "1916", "1915", "1914", "1913", "1912", "1911", "1910", "1909", "1908", "1907", "1906", "1905", "1904", "1903", "1902", "1901", "1900"}));
        pnlChonNgayViPham.add(cboNamViPham);
        pnlNgayViPham.add(pnlChonNgayViPham, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlNgayViPham);
        pnlNoiDung.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNoiDung.setLayout(new java.awt.BorderLayout(3, 3));
        lblNoiDung.setText("Nội dung vi phạm");
        lblNoiDung.setForeground(new java.awt.Color(0x475569));
        pnlNoiDung.add(lblNoiDung, java.awt.BorderLayout.NORTH);
        txtNoiDung.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlNoiDung.add(txtNoiDung, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlNoiDung);
        pnlHinhThuc.setBackground(new java.awt.Color(0xFFFFFF));
        pnlHinhThuc.setLayout(new java.awt.BorderLayout(3, 3));
        lblHinhThuc.setText("Hình thức xử lý");
        lblHinhThuc.setForeground(new java.awt.Color(0x475569));
        pnlHinhThuc.add(lblHinhThuc, java.awt.BorderLayout.NORTH);
        txtHinhThuc.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlHinhThuc.add(txtHinhThuc, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlHinhThuc);
        pnlThongTin.setBackground(new java.awt.Color(0xFFFFFF));
        pnlThongTin.setLayout(new java.awt.BorderLayout(3, 3));
        lblThongTin.setText("Tên sinh viên • Phòng tại ngày vi phạm");
        lblThongTin.setForeground(new java.awt.Color(0x475569));
        pnlThongTin.add(lblThongTin, java.awt.BorderLayout.NORTH);
        txtThongTin.setPreferredSize(new java.awt.Dimension(170, 35));
        txtThongTin.setEditable(false);
        pnlThongTin.add(txtThongTin, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlThongTin);
        pnlDau.add(pnlNhapLieu, java.awt.BorderLayout.CENTER);
        pnlThaoTac.setBackground(new java.awt.Color(0xFFFFFF));
        pnlThaoTac.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 6, 8, 6));
        pnlThaoTac.setLayout(new java.awt.GridLayout(0, 1, 3, 3));
        pnlNut.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNut.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 5));
        btnThem.setBackground(new java.awt.Color(0x047857));
        btnThem.setForeground(java.awt.Color.WHITE);
        btnThem.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnThem.setPreferredSize(new java.awt.Dimension(145, 36));
        btnThem.setText("Thêm vi phạm");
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
        cboTieuChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Mã vi phạm", "Mã SV", "Tên sinh viên", "Tên phòng", "Ngày vi phạm", "Nội dung", "Hình thức xử lý" }));
        pnlTim.add(cboTieuChi, java.awt.BorderLayout.CENTER);
        txtTim.setPreferredSize(new java.awt.Dimension(290, 34));
        pnlTim.add(txtTim, java.awt.BorderLayout.EAST);
        pnlThaoTac.add(pnlTim);
        pnlDau.add(pnlThaoTac, java.awt.BorderLayout.SOUTH);
        add(pnlDau, java.awt.BorderLayout.NORTH);
        tblViPham.setBackground(new java.awt.Color(0xFFFFFF));
        tblViPham.setForeground(new java.awt.Color(0x1E293B));
        tblViPham.setSelectionBackground(new java.awt.Color(0xDBEAFE));
        tblViPham.setSelectionForeground(new java.awt.Color(0x1E3A8A));
        tblViPham.setGridColor(new java.awt.Color(0xE2E8F0));
        tblViPham.setRowHeight(30);
        tblViPham.setModel(new javax.swing.table.DefaultTableModel(new Object[0][],
                new String[] { "Mã vi phạm", "Mã SV", "Tên sinh viên", "Tên phòng", "Ngày vi phạm", "Nội dung", "Hình thức xử lý" }) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblViPham.setAutoCreateRowSorter(true);
        tblViPham.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tblViPham.setFillsViewportHeight(true);
        tblViPham.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblViPham.getTableHeader().setReorderingAllowed(false);
        tblViPham.getColumnModel().getColumn(0).setPreferredWidth(137);
        tblViPham.getColumnModel().getColumn(1).setPreferredWidth(96);
        tblViPham.getColumnModel().getColumn(2).setPreferredWidth(194);
        tblViPham.getColumnModel().getColumn(3).setPreferredWidth(120);
        tblViPham.getColumnModel().getColumn(4).setPreferredWidth(145);
        tblViPham.getColumnModel().getColumn(5).setPreferredWidth(260);
        tblViPham.getColumnModel().getColumn(6).setPreferredWidth(190);
        tblViPham.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblViPhamMouseClicked(evt);
            }
        });
        scrViPham.setViewportView(tblViPham);
        add(scrViPham, java.awt.BorderLayout.CENTER);
        lblSoDong.setText("Danh sách");
        lblSoDong.setForeground(new java.awt.Color(0x475569));
        add(lblSoDong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlThongTin;
    private javax.swing.JLabel lblThongTin;
    private javax.swing.JTextField txtThongTin;
    private javax.swing.JPanel pnlHinhThuc;
    private javax.swing.JLabel lblHinhThuc;
    private javax.swing.JTextField txtHinhThuc;
    private javax.swing.JPanel pnlNoiDung;
    private javax.swing.JLabel lblNoiDung;
    private javax.swing.JTextField txtNoiDung;
    private javax.swing.JPanel pnlDau;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JPanel pnlNhapLieu;
    private javax.swing.JPanel pnlMaVP;
    private javax.swing.JLabel lblMaVP;
    private javax.swing.JTextField txtMaVP;
    private javax.swing.JPanel pnlMaSV;
    private javax.swing.JLabel lblMaSV;
    private javax.swing.JComboBox<String> cboMaSV;
    private javax.swing.JPanel pnlNgayViPham;
    private javax.swing.JLabel lblNgayViPham;
    private javax.swing.JPanel pnlChonNgayViPham;
    private javax.swing.JComboBox<String> cboNgayViPham;
    private javax.swing.JComboBox<String> cboThangViPham;
    private javax.swing.JComboBox<String> cboNamViPham;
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
    private javax.swing.JScrollPane scrViPham;
    private javax.swing.JTable tblViPham;
    private javax.swing.JLabel lblSoDong;
    // End of variables declaration//GEN-END:variables

    public static String phongNgay(String ma, LocalDate ngay){
        for(HopDong h:dsHopDong()){
            if(h.getMaSV().equals(ma) && oTai(h,ngay)) return h.getMaPhong();
        }
        return "Chưa có phòng";
    }

}
