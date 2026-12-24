/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package nguyenvandong;

import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import static nguyenvandong.XuatBaoCao.NGAY;
import static nguyenvandong.XuatBaoCao.KY;
import nguyenthanhdat.Phong;
import chuducanh.HopDong;
import nguyenducdat.HoaDon;
import nguyenducdat.KhoanChi;
import java.time.LocalDate;
import java.time.YearMonth;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import static chuducanh.QuanLyHopDong.choTrong;
import static chuducanh.QuanLyHopDong.coMat;
import static chuducanh.QuanLyHopDong.dsHopDong;
import static chuducanh.QuanLyHopDong.oTai;
import static nguyenducdat.QuanLyHoaDonVaThanhToan.dsHoaDon;
import static nguyenducdat.QuanLyKhoanChi.dsKhoanChi;
import static nguyenthanhdat.QuanLyPhong.dsPhong;
import static nguyenthanhdat.QuanLyToaNha.dsToaNha;

/**
 *
 * @author Administrator
 */
public class ThongKeKyTucXa extends javax.swing.JPanel {
    private String tien(long n){
        return String.format(Locale.forLanguageTag("vi-VN"), "%,d VNĐ", n);
    }
    private static boolean xacNhan(java.awt.Component cha, String cauHoi){
        return JOptionPane.showConfirmDialog(cha, cauHoi, "Xác nhận",
                JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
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

    private void hienThi(){
        YearMonth ky=layThang();
        LocalDate ngay=ky.equals(YearMonth.now()) ? LocalDate.now() : ky.atEndOfMonth();
        int phong=0, trong=0, dangO=0, hopDong=0;
        long thu=0, chi=0, no=0;
        java.util.List<HopDong> danhSachHD=dsHopDong();
        for(Phong p:dsPhong()){
            if(p.getTrangThai().equals("Hoạt động")){
                phong++;
                trong=Math.addExact(trong, choTrong(p, ngay, danhSachHD));
            }
        }
        for(HopDong h:danhSachHD){
            if(oTai(h, ngay)){
                dangO++;
            }
            if(coMat(h, ky)){
                hopDong++;
            }
        }
        for(HoaDon hd:dsHoaDon()){
            if(!hd.getThang().equals(ky)){
                continue;
            }
            if(hd.getTrangThai().equals("Đã thanh toán")){
                thu=Math.addExact(thu, hd.tongTien());
            }
            else{
                no=Math.addExact(no, hd.tongTien());
            }
        }
        for(KhoanChi kc:dsKhoanChi()){
            if(YearMonth.from(kc.getNgayChi()).equals(ky)){
                chi=Math.addExact(chi, kc.getSoTien());
            }
        }
        DefaultTableModel model= (DefaultTableModel) tblThongKe.getModel();
        model.setRowCount(0);
        model.addRow(new Object[]{ky, "Tòa nhà", dsToaNha().size()});
        model.addRow(new Object[]{ky, "Phòng hoạt động", phong});
        model.addRow(new Object[]{ky, "Sinh viên lưu trú", dangO});
        model.addRow(new Object[]{ky, "Hợp đồng trong tháng", hopDong});
        model.addRow(new Object[]{ky, "Chỗ trống", trong});
        model.addRow(new Object[]{ky, "Doanh thu", tien(thu)});
        model.addRow(new Object[]{ky, "Chi phí", tien(chi)});
        model.addRow(new Object[]{ky, "Công nợ", tien(no)});
        model.addRow(new Object[]{ky, "Chênh lệch", tien(thu-chi)});
        lblSoDong.setText("Số liệu lưu trú ngày "+ngay.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
    }

    /**
     * Creates new form ThongKeKyTucXa
     */
    public ThongKeKyTucXa(){
        initComponents();
        tblThongKe.getTableHeader().setFont(tblThongKe.getFont().deriveFont(java.awt.Font.BOLD, 13f));
        tblThongKe.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 34));
        DefaultTableCellRenderer phai= new DefaultTableCellRenderer();
        phai.setHorizontalAlignment(SwingConstants.RIGHT);
        tblThongKe.getColumnModel().getColumn(2).setCellRenderer(phai);
        hienThiThang(YearMonth.now());
        try{
            hienThi();
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (ArithmeticException ex){
            JOptionPane.showMessageDialog(this, "Số tiền quá lớn.");
        }
    }

    private void btnMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMoiActionPerformed
        try{
            hienThi();
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (ArithmeticException ex){
            JOptionPane.showMessageDialog(this, "Số tiền quá lớn.");
        }
    }//GEN-LAST:event_btnMoiActionPerformed

    private void btnXuatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXuatActionPerformed
        try{
            hienThi();
            String ghichu=lblSoDong.getText();
            TableModel m=tblThongKe.getModel();
            YearMonth ky= (YearMonth) m.getValueAt(0, 0);
            JFileChooser chon= new JFileChooser();
            chon.setDialogTitle("Xuất thống kê tháng "+ky.format(KY));
            chon.setAcceptAllFileFilterUsed(false);
            chon.setFileFilter(new FileNameExtensionFilter("Văn bản (*.txt)", "txt"));
            chon.setSelectedFile(new File("ThongKe_"+ky+".txt"));
            if(chon.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION){
                return;
            }

            File f=chon.getSelectedFile();
            if(!f.getName().toLowerCase(Locale.ROOT).endsWith(".txt")){
                f= new File(f.getPath()+".txt");
            }
            if(f.exists() && !xacNhan(this, "Ghi đè "+f.getName()+"?")){
                return;
            }

            try (FileWriter fw= new FileWriter(f, StandardCharsets.UTF_8);
                 PrintWriter pw= new PrintWriter(fw)){
                // Bốn cột rộng 5, 28, 28 và 12 ký tự. Cộng 5 dấu phân cách là 78 ký tự.
                String ke="+"+lap('-', 5)+"+"+lap('-', 28)+"+"
                        + lap('-', 28)+"+"+lap('-', 12)+"+";
                String vien="+"+lap('=', 76)+"+";
                pw.println(vien);
                pw.println("|"+canGiua("BÁO CÁO THỐNG KÊ KÝ TÚC XÁ", 76)+"|");
                pw.println("|"+canGiua("Kỳ báo cáo: "+ky.format(KY)
                        + "     |     Ngày xuất: "+LocalDate.now().format(NGAY), 76)+"|");
                pw.println("|"+canGiua(ghichu, 76)+"|");
                pw.println(vien);
                pw.println("| STT |"+canGiua("Nội dung thống kê", 28)+"|"
                        + canGiua("Giá trị", 28)+"|"+canGiua("Đơn vị", 12)+"|");

                for(int i=0;i<m.getRowCount();i++){
                    if(i==0 || i==5){
                        pw.println(ke);
                        String nhom=i==0 ? "I. LƯU TRÚ VÀ CƠ SỞ VẬT CHẤT" : "II. TÀI CHÍNH";
                        pw.println("| "+nhom+lap(' ', 75-nhom.length())+"|");
                        pw.println(ke);
                    }
                    if(i==8){
                        pw.println(ke);
                    }
                    String ten=m.getValueAt(i, 1).toString(),
                           giaTri=m.getValueAt(i, 2).toString().replace(" VNĐ", "");
                    pw.println("|"+canGiua(String.valueOf(i+1), 5)
                            + "| "+ten+lap(' ', 27-ten.length())
                            + "|"+lap(' ', 27-giaTri.length())+giaTri
                            + " |"+canGiua(DON_VI[i], 12)+"|");
                }
                pw.println(vien);
                pw.println("  Ghi chú: Chênh lệch = Doanh thu - Chi phí. Công nợ được theo dõi riêng.");
                if(pw.checkError()){
                    throw new IOException("Lỗi ghi dữ liệu.");
                }
            } catch (IOException ex){
                throw new IllegalArgumentException("Không thể lưu báo cáo: "+ex.getMessage());
            }
            JOptionPane.showMessageDialog(this, "Đã xuất "+f.getAbsolutePath());
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (ArithmeticException ex){
            JOptionPane.showMessageDialog(this, "Số tiền quá lớn.");
        }
    }//GEN-LAST:event_btnXuatActionPerformed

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
        pnlThang = new javax.swing.JPanel();
        lblThang = new javax.swing.JLabel();
        pnlChonThang = new javax.swing.JPanel();
        cboThang = new javax.swing.JComboBox<>();
        cboNam = new javax.swing.JComboBox<>();
        pnlThaoTac = new javax.swing.JPanel();
        pnlNut = new javax.swing.JPanel();
        btnMoi = new javax.swing.JButton();
        btnXuat = new javax.swing.JButton();
        scrThongKe = new javax.swing.JScrollPane();
        tblThongKe = new javax.swing.JTable();
        lblSoDong = new javax.swing.JLabel();

        setBackground(new java.awt.Color(0xF1F5F9));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 12, 18));
        setLayout(new java.awt.BorderLayout(10, 10));
        pnlDau.setBackground(new java.awt.Color(0xF1F5F9));
        pnlDau.setLayout(new java.awt.BorderLayout(8, 8));
        lblTieuDe.setText("Thống kê");
        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblTieuDe.setForeground(new java.awt.Color(0x0F172A));
        pnlDau.add(lblTieuDe, java.awt.BorderLayout.NORTH);
        pnlNhapLieu.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNhapLieu.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 8, 12));
        pnlNhapLieu.setLayout(new java.awt.GridLayout(0, 1, 10, 10));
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
        pnlDau.add(pnlNhapLieu, java.awt.BorderLayout.CENTER);
        pnlThaoTac.setBackground(new java.awt.Color(0xFFFFFF));
        pnlThaoTac.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 6, 8, 6));
        pnlThaoTac.setLayout(new java.awt.GridLayout(0, 1, 3, 3));
        pnlNut.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNut.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 5));
        btnMoi.setBackground(new java.awt.Color(0x475569));
        btnMoi.setForeground(java.awt.Color.WHITE);
        btnMoi.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnMoi.setPreferredSize(new java.awt.Dimension(104, 36));
        btnMoi.setText("Cập nhật");
        btnMoi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMoiActionPerformed(evt);
            }
        });
        pnlNut.add(btnMoi);
        btnXuat.setBackground(new java.awt.Color(0x0F766E));
        btnXuat.setForeground(java.awt.Color.WHITE);
        btnXuat.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnXuat.setPreferredSize(new java.awt.Dimension(112, 36));
        btnXuat.setText("Xuất TXT");
        btnXuat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXuatActionPerformed(evt);
            }
        });
        pnlNut.add(btnXuat);
        pnlThaoTac.add(pnlNut);
        pnlDau.add(pnlThaoTac, java.awt.BorderLayout.SOUTH);
        add(pnlDau, java.awt.BorderLayout.NORTH);
        tblThongKe.setBackground(new java.awt.Color(0xFFFFFF));
        tblThongKe.setForeground(new java.awt.Color(0x1E293B));
        tblThongKe.setSelectionBackground(new java.awt.Color(0xDBEAFE));
        tblThongKe.setSelectionForeground(new java.awt.Color(0x1E3A8A));
        tblThongKe.setGridColor(new java.awt.Color(0xE2E8F0));
        tblThongKe.setRowHeight(30);
        tblThongKe.setModel(new javax.swing.table.DefaultTableModel(new Object[0][],
                new String[] { "Tháng", "Nội dung thống kê", "Giá trị" }) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblThongKe.setAutoCreateRowSorter(true);
        tblThongKe.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tblThongKe.setFillsViewportHeight(true);
        tblThongKe.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblThongKe.getTableHeader().setReorderingAllowed(false);
        tblThongKe.getColumnModel().getColumn(0).setPreferredWidth(210);
        tblThongKe.getColumnModel().getColumn(1).setPreferredWidth(470);
        tblThongKe.getColumnModel().getColumn(2).setPreferredWidth(320);
        scrThongKe.setViewportView(tblThongKe);
        add(scrThongKe, java.awt.BorderLayout.CENTER);
        lblSoDong.setText("Danh sách");
        lblSoDong.setForeground(new java.awt.Color(0x475569));
        add(lblSoDong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlDau;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JPanel pnlNhapLieu;
    private javax.swing.JPanel pnlThang;
    private javax.swing.JLabel lblThang;
    private javax.swing.JPanel pnlChonThang;
    private javax.swing.JComboBox<String> cboThang;
    private javax.swing.JComboBox<String> cboNam;
    private javax.swing.JPanel pnlThaoTac;
    private javax.swing.JPanel pnlNut;
    private javax.swing.JButton btnMoi;
    private javax.swing.JButton btnXuat;
    private javax.swing.JScrollPane scrThongKe;
    private javax.swing.JTable tblThongKe;
    private javax.swing.JLabel lblSoDong;
    // End of variables declaration//GEN-END:variables

    private static final String[] DON_VI= {
        "Tòa", "Phòng", "Người", "Hợp đồng", "Chỗ", "VNĐ", "VNĐ", "VNĐ", "VNĐ"
    };

    private static String lap(char kyTu, int soLan){
        String s="";
        for(int i=0;i<soLan;i++){
            s=s+kyTu;
        }
        return s;
    }
    private static String canGiua(String s, int rong){
        int trai= (rong-s.length())/2;
        return lap(' ', trai)+s+lap(' ', rong-s.length()-trai);
    }
}
