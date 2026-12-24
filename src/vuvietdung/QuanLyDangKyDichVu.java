/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package vuvietdung;

import java.util.Locale;
import javax.swing.table.DefaultTableCellRenderer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import nguyenducdat.QuanLyHoaDonVaThanhToan;
import nguyenducdat.HoaDon;
import btnhom.KetNoiCSDL;
import btnhom.TrangChu;
import java.sql.Date;
import nguyenthanhdat.SinhVien;
import java.time.YearMonth;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import static chuducanh.QuanLyHopDong.phongHienTai;
import static chuducanh.QuanLyHopDong.phongTinhPhi;
import static chuducanh.QuanLyHopDong.trongKy;
import static nguyenducdat.QuanLyHoaDonVaThanhToan.dsHoaDon;
import static nguyenthanhdat.QuanLyPhong.dsPhong;
import static nguyenthanhdat.QuanLyPhong.timPhong;
import static nguyenthanhdat.QuanLySinhVien.dsSinhVien;
import static nguyenthanhdat.QuanLySinhVien.timSinhVien;
import static vuvietdung.QuanLyDichVu.dsDichVu;
import static vuvietdung.QuanLyDichVu.timDichVu;

/**
 *
 * @author Administrator
 */
public class QuanLyDangKyDichVu extends javax.swing.JPanel {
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
    private static String maSinhVien(javax.swing.JComboBox<String> cbo){
        String ma=nhap((String)cbo.getEditor().getItem(),"Mã sinh viên");
        SinhVien sv=timSinhVien(ma);
        kiemTra(sv!=null,"Mã sinh viên không tồn tại.");
        return sv.getMaSV();
    }

    public static DangKyDichVu docDangKyDichVu(ResultSet rs) throws SQLException{
        DangKyDichVu x= new DangKyDichVu(rs.getString("MaDK"), (rs.getString("MaSV")==null ? "" : rs.getString("MaSV")),
                (rs.getString("MaPhong")==null ? "" : rs.getString("MaPhong")), rs.getString("MaDV"),
                YearMonth.from(rs.getDate("TuThang").toLocalDate()), YearMonth.from(rs.getDate("DenThang").toLocalDate()),
                rs.getLong("DonGia"));
        x.setDaNgung(rs.getBoolean("DaNgung"));
        return x;
    }

    public static java.util.List<DangKyDichVu> dsDangKyDV(){
        return KetNoiCSDL.truyVan("SELECT * FROM DangKyDichVu ORDER BY MaDK", QuanLyDangKyDichVu::docDangKyDichVu);
    }

    public static DangKyDichVu timDangKyDV(String ma){
        return KetNoiCSDL.timMot("SELECT * FROM DangKyDichVu WHERE MaDK=?", QuanLyDangKyDichVu::docDangKyDichVu, ma);
    }

    private YearMonth layThang(JComboBox<String> cboThang, JComboBox<String> cboNam){
        if(cboThang.getSelectedIndex()<0 || cboNam.getSelectedIndex()<0){
            throw new IllegalArgumentException("Hãy chọn tháng và năm.");
        }
        int thang=Integer.parseInt(cboThang.getSelectedItem()+""),
            nam=Integer.parseInt(cboNam.getSelectedItem()+"");
        return YearMonth.of(nam,thang);
    }
    private void hienThiThang(JComboBox<String> cboThang, JComboBox<String> cboNam, YearMonth x){
        String nam=x.getYear()+"";
        cboNam.setSelectedItem(nam);
        if(!nam.equals(cboNam.getSelectedItem())){
            cboNam.addItem(nam);
            cboNam.setSelectedItem(nam);
        }
        cboThang.setSelectedIndex(x.getMonthValue()-1);
    }

    private String tenDichVu(String ma){
        DichVu dv=timDichVu(ma);
        return dv==null ? "" : dv.getTenDV();
    }

    public void napDichVu(){
        Object ma=cboMaDV.getSelectedItem();
        cboMaDV.removeAllItems();
        java.util.Map<String,String> ten=new java.util.HashMap<>();
        for(DichVu dv:dsDichVu()){
            ten.put(dv.getMaDV(),dv.getTenDV());
            cboMaDV.addItem(dv.getMaDV());
        }
        cboMaDV.setRenderer(new DefaultListCellRenderer(){
            @Override public java.awt.Component getListCellRendererComponent(JList<?> list,Object value,
                    int index,boolean selected,boolean focus){
                return super.getListCellRendererComponent(list,value==null ? "" : ten.getOrDefault(value.toString(),""),
                        index,selected,focus);
            }
        });
        if(ma!=null && ten.containsKey(ma)) cboMaDV.setSelectedItem(ma);
        hienThi();
    }

    private String phongDangKy(String maSV){
        YearMonth ky=layThang(cboTuThang, cboTuNam);
        if(ky.equals(YearMonth.now())) return phongHienTai(maSV);
        return phongTinhPhi(maSV,ky);
    }

    private void capNhatPhong(){
        String ma=(String)cboMaSV.getEditor().getItem();
        boolean caPhong="Cả phòng".equals(ma);
        cboPhong.setEnabled(caPhong);
        if(caPhong){
            if(cboPhong.getSelectedIndex()<0 && cboPhong.getItemCount()>0) cboPhong.setSelectedIndex(0);
        }else{
            String phong=timSinhVien(ma)==null ? "" : phongDangKy(ma);
            cboPhong.setSelectedIndex(-1);
            cboPhong.setSelectedItem(phong);
        }
    }

    private DangKyDichVu docForm(DangKyDichVu cu){
        String maSV="", phong="";
        YearMonth tu=layThang(cboTuThang, cboTuNam), den=layThang(cboDenThang, cboDenNam);
        if("Cả phòng".equals(cboMaSV.getEditor().getItem())){
            phong=nhap((String)cboPhong.getSelectedItem(),"Tên phòng");
        }else{
            maSV=maSinhVien(cboMaSV);
            String tenPhong=cu==null ? phongDangKy(maSV) : phongTinhPhi(maSV,tu);
            kiemTra(timPhong(tenPhong)!=null,"Sinh viên chưa có phòng trong tháng bắt đầu.");
        }
        String maDV=nhap((String)cboMaDV.getSelectedItem(),"Tên dịch vụ");
        boolean ngung=cboTrangThai.getSelectedIndex()==1;
        if(ngung){
            if(den.isAfter(YearMonth.now())) den=YearMonth.now();
            kiemTra(!den.isBefore(tu),"Không thể ngừng trước tháng bắt đầu.");
            if((cu==null || !cu.isDaNgung() || !den.equals(cu.getDenThang()))
                    && !xacNhan(this,"Ngừng "+tenDichVu(maDV)+" và tính phí đến hết tháng "+den+"?")) return null;
        }else{
            kiemTra(!den.isBefore(YearMonth.now()),"Chọn Đến tháng từ tháng hiện tại để đăng ký hoạt động.");
        }
        String maDK=cu==null ? TrangChu.maMoi("DK") : cu.getMaDK();
        long gia=cu==null ? timDichVu(maDV).getDonGia() : cu.getDonGia();
        DangKyDichVu x=new DangKyDichVu(maDK,maSV,phong,maDV,tu,den,gia);
        x.setDaNgung(ngung);
        return x;
    }

    private void lamMoi(){
        if(cboPhong.getItemCount()>0) cboPhong.setSelectedIndex(0);
        txtMaDK.setText(TrangChu.maMoi("DK"));
        cboTrangThai.setSelectedIndex(0);
        if(cboMaSV.getItemCount()>0){
            cboMaSV.setSelectedIndex(0);
        }
        if(cboMaDV.getItemCount()>0){
            cboMaDV.setSelectedIndex(0);
        }
        hienThiThang(cboTuThang, cboTuNam, YearMonth.now());
        hienThiThang(cboDenThang, cboDenNam, YearMonth.now());
        capNhatPhong();
        txtTim.setText("");
        hienThi();
    }
    private void hienThi(){
        DefaultTableModel model= (DefaultTableModel) tblDangKyDV.getModel();
        model.setRowCount(0);
        String tuKhoa=txtTim.getText().trim().toLowerCase(java.util.Locale.ROOT);
        int cot=cboTieuChi.getSelectedIndex()-1;
        java.util.List<chuducanh.HopDong> hopDong=chuducanh.QuanLyHopDong.dsHopDong();
        java.util.Map<String,String> tenDV=new java.util.HashMap<>();
        for(DichVu dv:dsDichVu()) tenDV.put(dv.getMaDV(),dv.getTenDV());
        for(DangKyDichVu x:dsDangKyDV()){
            Object[] dong= {
                x.getMaDK(), x.getMaSV().isEmpty() ? "Cả phòng" : x.getMaSV(), tenDV.get(x.getMaDV()), x.getTuThang(), x.getDenThang(),
                tien(x.getDonGia()), x.isDaNgung() ? "Ngừng hoạt động" : "Đang hoạt động",
                x.getMaSV().isEmpty() ? x.getMaPhong() : phongTinhPhi(x.getMaSV(),x.getTuThang(),hopDong)
            };
            if(khop(dong, cot, tuKhoa)){
                model.addRow(dong);
            }
        }
        lblSoDong.setText("Số dòng: "+model.getRowCount());
    }
    private DangKyDichVu daChon(){
        int dong=tblDangKyDV.getSelectedRow();
        kiemTra(dong>=0, "Hãy chọn một dòng trong bảng.");
        DangKyDichVu banGhi=timDangKyDV(tblDangKyDV.getValueAt(dong, 0).toString());
        kiemTra(banGhi!=null, "Bản ghi không còn tồn tại. Hãy làm mới danh sách.");
        return banGhi;
    }
    private void kiemTraLuu(DangKyDichVu x, DangKyDichVu cu){
        if(cu==null){
            kiemTra(timDangKyDV(x.getMaDK())==null, "Mã đã tồn tại.");
        } else{
            kiemTra(x.getMaDK().equals(cu.getMaDK()), "Không đổi mã đã chọn.");
        }
        kiemTra(!x.getDenThang().isBefore(x.getTuThang()), "Kỳ kết thúc phải từ kỳ bắt đầu.");
        DichVu dv=timDichVu(x.getMaDV());
        if(cu==null || (cu.isDaNgung() && !x.isDaNgung()) || x.getDenThang().isAfter(cu.getDenThang())){
            kiemTra(dv.getTrangThai().equals("Hoạt động"), "Dịch vụ ngừng hoạt động.");
        }
        if(cu!=null){
            kiemTra(cu.getMaSV().equals(x.getMaSV()) && cu.getMaPhong().equals(x.getMaPhong()) && cu.getMaDV().equals(x.getMaDV()), "Giữ nguyên đối tượng đăng ký và dịch vụ.");
            if(!x.getTuThang().equals(cu.getTuThang())){
                kiemTra(!daTra(cu, cu.getTuThang(), cu.getDenThang()), "Đã có kỳ thanh toán.");
            }
        }
        for(DangKyDichVu d:dsDangKyDV()){
            if(!d.getMaDK().equalsIgnoreCase(x.getMaDK()) && d.getMaSV().equals(x.getMaSV()) && d.getMaPhong().equals(x.getMaPhong()) && d.getMaDV().equals(x.getMaDV())){
                kiemTra(d.getDenThang().isBefore(x.getTuThang()) || d.getTuThang().isAfter(x.getDenThang()), "Trùng kỳ đăng ký.");
            }
        }
        if(cu==null || !cu.getTuThang().equals(x.getTuThang())){
            kiemTra(!daTra(x, x.getTuThang(), x.getDenThang()), "Kỳ đã thanh toán.");
        } else if(!cu.getDenThang().equals(x.getDenThang())){
            YearMonth dau=cu.getDenThang().isBefore(x.getDenThang()) ? cu.getDenThang() : x.getDenThang(),
                      cuoi=dau.equals(cu.getDenThang()) ? x.getDenThang() : cu.getDenThang();
            kiemTra(!daTra(x, dau.plusMonths(1), cuoi), "Kỳ đã thanh toán.");
        }
    }

    private void sauKhiLuu(DangKyDichVu x){
        lamMoi();
        lblSoDong.setText("Đã lưu "+x.getMaDK()+"   •   "+lblSoDong.getText());
    }

    /**
     * Creates new form QuanLyDangKyDichVu
     */
    public QuanLyDangKyDichVu(){
        initComponents();
        for(nguyenthanhdat.Phong p:dsPhong()){
            cboPhong.addItem(p.getMaPhong());
        }
        for(SinhVien sv:dsSinhVien()) cboMaSV.addItem(sv.getMaSV());
        cboMaSV.addItem("Cả phòng");
        cboMaSV.addActionListener(e -> capNhatPhong());
        napDichVu();
        cboTuThang.addActionListener(e -> capNhatPhong());
        cboTuNam.addActionListener(e -> capNhatPhong());
        tblDangKyDV.getTableHeader().setFont(tblDangKyDV.getFont().deriveFont(java.awt.Font.BOLD, 13f));
        tblDangKyDV.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 34));
        DefaultTableCellRenderer phai= new DefaultTableCellRenderer();
        phai.setHorizontalAlignment(SwingConstants.RIGHT);
        tblDangKyDV.getColumnModel().getColumn(5).setCellRenderer(phai);
        lamMoi();
    }

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        try{
            DangKyDichVu x=docForm(null);
            if(x==null) return;
            kiemTraLuu(x, null);

            String sql="INSERT INTO DangKyDichVu (MaDK,MaSV,MaPhong,MaDV,TuThang,DenThang,DonGia,DaNgung) VALUES (?,?,?,?,?,?,?,?)";
            try(Connection conn=KetNoiCSDL.ketNoi()){
                conn.setAutoCommit(false);
                try{
                    try(PreparedStatement prest=conn.prepareStatement(sql)){
                        prest.setString(1,x.getMaDK());
                        prest.setString(2,x.getMaSV().isEmpty() ? null : x.getMaSV());
                        prest.setString(3,x.getMaPhong().isEmpty() ? null : x.getMaPhong());
                        prest.setString(4,x.getMaDV());
                        prest.setDate(5,Date.valueOf(x.getTuThang().atDay(1)));
                        prest.setDate(6,Date.valueOf(x.getDenThang().atDay(1)));
                        prest.setLong(7,x.getDonGia());
                        prest.setBoolean(8,x.isDaNgung());
                        if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                    }
                    nguyenducdat.QuanLyHoaDonVaThanhToan.dongBoHoaDon(conn);
                    TrangChu.capNhatSoThuTu(conn,"DK");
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
            DangKyDichVu cu=daChon();
            DangKyDichVu x=docForm(cu);
            if(x==null) return;
            kiemTraLuu(x, cu);

            String sql="UPDATE DangKyDichVu SET MaSV=?,MaPhong=?,MaDV=?,TuThang=?,DenThang=?,DonGia=?,DaNgung=? WHERE MaDK=?";
            try(Connection conn=KetNoiCSDL.ketNoi()){
                conn.setAutoCommit(false);
                try{
                    try(PreparedStatement prest=conn.prepareStatement(sql)){
                        prest.setString(1,x.getMaSV().isEmpty() ? null : x.getMaSV());
                        prest.setString(2,x.getMaPhong().isEmpty() ? null : x.getMaPhong());
                        prest.setString(3,x.getMaDV());
                        prest.setDate(4,Date.valueOf(x.getTuThang().atDay(1)));
                        prest.setDate(5,Date.valueOf(x.getDenThang().atDay(1)));
                        prest.setLong(6,x.getDonGia());
                        prest.setBoolean(7,x.isDaNgung());
                        prest.setString(8,x.getMaDK());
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
            DangKyDichVu x=daChon();
            kiemTra(!daTra(x, x.getTuThang(), x.getDenThang()), "Có hóa đơn đã trả.");
            if(!xacNhan(this, "Xóa "+x.getMaDK()+"?")){
                return;
            }
            String sql="DELETE FROM DangKyDichVu WHERE MaDK=?";
            try(Connection conn=KetNoiCSDL.ketNoi()){
                conn.setAutoCommit(false);
                try{
                    try(PreparedStatement prest=conn.prepareStatement(sql)){
                        prest.setString(1,x.getMaDK());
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

    private void tblDangKyDVMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblDangKyDVMouseClicked
        int k=tblDangKyDV.getSelectedRow();
        if(k<0){
            return;
        }
        txtMaDK.setText(tblDangKyDV.getValueAt(k, 0)+"");
        String phong=tblDangKyDV.getValueAt(k, 7).toString();
        if(phong.isEmpty()) cboPhong.setSelectedIndex(-1);
        else cboPhong.setSelectedItem(phong);
        DangKyDichVu dk=daChon();
        cboMaDV.setSelectedItem(dk.getMaDV());
        cboTrangThai.setSelectedIndex(dk.isDaNgung() ? 1 : 0);
        hienThiThang(cboTuThang, cboTuNam, (YearMonth) tblDangKyDV.getValueAt(k, 3));
        hienThiThang(cboDenThang, cboDenNam, (YearMonth) tblDangKyDV.getValueAt(k, 4));
        cboMaSV.setSelectedItem(tblDangKyDV.getValueAt(k, 1));
        capNhatPhong();
        if(dk.getMaSV().isEmpty()) cboPhong.setSelectedItem(phong);
    }//GEN-LAST:event_tblDangKyDVMouseClicked

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlPhong = new javax.swing.JPanel();
        lblPhong = new javax.swing.JLabel();
        cboPhong = new javax.swing.JComboBox<String>();

        pnlDau = new javax.swing.JPanel();
        lblTieuDe = new javax.swing.JLabel();
        pnlNhapLieu = new javax.swing.JPanel();
        pnlMaDK = new javax.swing.JPanel();
        lblMaDK = new javax.swing.JLabel();
        txtMaDK = new javax.swing.JTextField();
        pnlMaSV = new javax.swing.JPanel();
        lblMaSV = new javax.swing.JLabel();
        cboMaSV = new javax.swing.JComboBox<>();
        pnlMaDV = new javax.swing.JPanel();
        lblMaDV = new javax.swing.JLabel();
        cboMaDV = new javax.swing.JComboBox<>();
        pnlTuThang = new javax.swing.JPanel();
        lblTuThang = new javax.swing.JLabel();
        pnlChonTuThang = new javax.swing.JPanel();
        cboTuThang = new javax.swing.JComboBox<>();
        cboTuNam = new javax.swing.JComboBox<>();
        pnlDenThang = new javax.swing.JPanel();
        lblDenThang = new javax.swing.JLabel();
        pnlChonDenThang = new javax.swing.JPanel();
        cboDenThang = new javax.swing.JComboBox<>();
        cboDenNam = new javax.swing.JComboBox<>();
        pnlThaoTac = new javax.swing.JPanel();
        pnlNut = new javax.swing.JPanel();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnTim = new javax.swing.JButton();
        btnMoi = new javax.swing.JButton();
        pnlTacVu = new javax.swing.JPanel();
        cboTrangThai = new javax.swing.JComboBox<>();
        pnlTim = new javax.swing.JPanel();
        lblTim = new javax.swing.JLabel();
        cboTieuChi = new javax.swing.JComboBox<>();
        txtTim = new javax.swing.JTextField();
        scrDangKyDV = new javax.swing.JScrollPane();
        tblDangKyDV = new javax.swing.JTable();
        lblSoDong = new javax.swing.JLabel();

        setBackground(new java.awt.Color(241, 245, 249));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 12, 18));
        setLayout(new java.awt.BorderLayout());

        pnlDau.setBackground(new java.awt.Color(241, 245, 249));
        pnlDau.setLayout(new java.awt.BorderLayout());

        lblTieuDe.setText("Quản lý dịch vụ");
        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 23)); // NOI18N
        lblTieuDe.setForeground(new java.awt.Color(15, 23, 42));
        pnlDau.add(lblTieuDe, java.awt.BorderLayout.NORTH);

        pnlNhapLieu.setBackground(new java.awt.Color(255, 255, 255));
        pnlNhapLieu.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 8, 12));
        pnlNhapLieu.setLayout(new java.awt.GridLayout(0, 3));

        pnlMaDK.setBackground(new java.awt.Color(255, 255, 255));
        pnlMaDK.setLayout(new java.awt.BorderLayout());

        lblMaDK.setText("Mã ĐK");
        lblMaDK.setForeground(new java.awt.Color(71, 85, 105));
        pnlMaDK.add(lblMaDK, java.awt.BorderLayout.NORTH);

        txtMaDK.setEditable(false);
        txtMaDK.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlMaDK.add(txtMaDK, java.awt.BorderLayout.CENTER);

        pnlNhapLieu.add(pnlMaDK);
        pnlPhong.setBackground(new java.awt.Color(0xFFFFFF));
        pnlPhong.setLayout(new java.awt.BorderLayout(3, 3));
        lblPhong.setText("Tên phòng");
        lblPhong.setForeground(new java.awt.Color(0x475569));
        pnlPhong.add(lblPhong, java.awt.BorderLayout.NORTH);
        cboPhong.setPreferredSize(new java.awt.Dimension(170, 35));
        cboPhong.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {  }));
        pnlPhong.add(cboPhong, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlPhong);

        pnlMaSV.setBackground(new java.awt.Color(255, 255, 255));
        pnlMaSV.setLayout(new java.awt.BorderLayout());

        lblMaSV.setText("Mã SV");
        lblMaSV.setForeground(new java.awt.Color(71, 85, 105));
        pnlMaSV.add(lblMaSV, java.awt.BorderLayout.NORTH);

        cboMaSV.setPreferredSize(new java.awt.Dimension(170, 35));
        cboMaSV.setEditable(true);
        pnlMaSV.add(cboMaSV, java.awt.BorderLayout.CENTER);

        pnlNhapLieu.add(pnlMaSV);

        pnlMaDV.setBackground(new java.awt.Color(255, 255, 255));
        pnlMaDV.setLayout(new java.awt.BorderLayout());

        lblMaDV.setText("Tên dịch vụ");
        lblMaDV.setForeground(new java.awt.Color(71, 85, 105));
        pnlMaDV.add(lblMaDV, java.awt.BorderLayout.NORTH);

        cboMaDV.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlMaDV.add(cboMaDV, java.awt.BorderLayout.CENTER);

        pnlNhapLieu.add(pnlMaDV);

        pnlTuThang.setBackground(new java.awt.Color(255, 255, 255));
        pnlTuThang.setLayout(new java.awt.BorderLayout());

        lblTuThang.setText("Từ tháng (tháng / năm)");
        lblTuThang.setForeground(new java.awt.Color(71, 85, 105));
        pnlTuThang.add(lblTuThang, java.awt.BorderLayout.NORTH);

        pnlChonTuThang.setBackground(java.awt.Color.WHITE);
        pnlChonTuThang.setPreferredSize(new java.awt.Dimension(176, 35));
        pnlChonTuThang.setLayout(new java.awt.GridLayout(1, 2, 4, 0));
        cboTuThang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"}));
        pnlChonTuThang.add(cboTuThang);
        cboTuNam.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"2126", "2125", "2124", "2123", "2122", "2121", "2120", "2119", "2118", "2117", "2116", "2115", "2114", "2113", "2112", "2111", "2110", "2109", "2108", "2107", "2106", "2105", "2104", "2103", "2102", "2101", "2100", "2099", "2098", "2097", "2096", "2095", "2094", "2093", "2092", "2091", "2090", "2089", "2088", "2087", "2086", "2085", "2084", "2083", "2082", "2081", "2080", "2079", "2078", "2077", "2076", "2075", "2074", "2073", "2072", "2071", "2070", "2069", "2068", "2067", "2066", "2065", "2064", "2063", "2062", "2061", "2060", "2059", "2058", "2057", "2056", "2055", "2054", "2053", "2052", "2051", "2050", "2049", "2048", "2047", "2046", "2045", "2044", "2043", "2042", "2041", "2040", "2039", "2038", "2037", "2036", "2035", "2034", "2033", "2032", "2031", "2030", "2029", "2028", "2027", "2026", "2025", "2024", "2023", "2022", "2021", "2020", "2019", "2018", "2017", "2016", "2015", "2014", "2013", "2012", "2011", "2010", "2009", "2008", "2007", "2006", "2005", "2004", "2003", "2002", "2001", "2000", "1999", "1998", "1997", "1996", "1995", "1994", "1993", "1992", "1991", "1990", "1989", "1988", "1987", "1986", "1985", "1984", "1983", "1982", "1981", "1980", "1979", "1978", "1977", "1976", "1975", "1974", "1973", "1972", "1971", "1970", "1969", "1968", "1967", "1966", "1965", "1964", "1963", "1962", "1961", "1960", "1959", "1958", "1957", "1956", "1955", "1954", "1953", "1952", "1951", "1950", "1949", "1948", "1947", "1946", "1945", "1944", "1943", "1942", "1941", "1940", "1939", "1938", "1937", "1936", "1935", "1934", "1933", "1932", "1931", "1930", "1929", "1928", "1927", "1926", "1925", "1924", "1923", "1922", "1921", "1920", "1919", "1918", "1917", "1916", "1915", "1914", "1913", "1912", "1911", "1910", "1909", "1908", "1907", "1906", "1905", "1904", "1903", "1902", "1901", "1900"}));
        pnlChonTuThang.add(cboTuNam);
        pnlTuThang.add(pnlChonTuThang, java.awt.BorderLayout.CENTER);

        pnlNhapLieu.add(pnlTuThang);

        pnlDenThang.setBackground(new java.awt.Color(255, 255, 255));
        pnlDenThang.setLayout(new java.awt.BorderLayout());

        lblDenThang.setText("Đến tháng (tháng / năm)");
        lblDenThang.setForeground(new java.awt.Color(71, 85, 105));
        pnlDenThang.add(lblDenThang, java.awt.BorderLayout.NORTH);

        pnlChonDenThang.setBackground(java.awt.Color.WHITE);
        pnlChonDenThang.setPreferredSize(new java.awt.Dimension(176, 35));
        pnlChonDenThang.setLayout(new java.awt.GridLayout(1, 2, 4, 0));
        cboDenThang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"}));
        pnlChonDenThang.add(cboDenThang);
        cboDenNam.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"2126", "2125", "2124", "2123", "2122", "2121", "2120", "2119", "2118", "2117", "2116", "2115", "2114", "2113", "2112", "2111", "2110", "2109", "2108", "2107", "2106", "2105", "2104", "2103", "2102", "2101", "2100", "2099", "2098", "2097", "2096", "2095", "2094", "2093", "2092", "2091", "2090", "2089", "2088", "2087", "2086", "2085", "2084", "2083", "2082", "2081", "2080", "2079", "2078", "2077", "2076", "2075", "2074", "2073", "2072", "2071", "2070", "2069", "2068", "2067", "2066", "2065", "2064", "2063", "2062", "2061", "2060", "2059", "2058", "2057", "2056", "2055", "2054", "2053", "2052", "2051", "2050", "2049", "2048", "2047", "2046", "2045", "2044", "2043", "2042", "2041", "2040", "2039", "2038", "2037", "2036", "2035", "2034", "2033", "2032", "2031", "2030", "2029", "2028", "2027", "2026", "2025", "2024", "2023", "2022", "2021", "2020", "2019", "2018", "2017", "2016", "2015", "2014", "2013", "2012", "2011", "2010", "2009", "2008", "2007", "2006", "2005", "2004", "2003", "2002", "2001", "2000", "1999", "1998", "1997", "1996", "1995", "1994", "1993", "1992", "1991", "1990", "1989", "1988", "1987", "1986", "1985", "1984", "1983", "1982", "1981", "1980", "1979", "1978", "1977", "1976", "1975", "1974", "1973", "1972", "1971", "1970", "1969", "1968", "1967", "1966", "1965", "1964", "1963", "1962", "1961", "1960", "1959", "1958", "1957", "1956", "1955", "1954", "1953", "1952", "1951", "1950", "1949", "1948", "1947", "1946", "1945", "1944", "1943", "1942", "1941", "1940", "1939", "1938", "1937", "1936", "1935", "1934", "1933", "1932", "1931", "1930", "1929", "1928", "1927", "1926", "1925", "1924", "1923", "1922", "1921", "1920", "1919", "1918", "1917", "1916", "1915", "1914", "1913", "1912", "1911", "1910", "1909", "1908", "1907", "1906", "1905", "1904", "1903", "1902", "1901", "1900"}));
        pnlChonDenThang.add(cboDenNam);
        pnlDenThang.add(pnlChonDenThang, java.awt.BorderLayout.CENTER);

        pnlNhapLieu.add(pnlDenThang);

        pnlDau.add(pnlNhapLieu, java.awt.BorderLayout.CENTER);

        pnlThaoTac.setBackground(new java.awt.Color(255, 255, 255));
        pnlThaoTac.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 6, 8, 6));
        pnlThaoTac.setLayout(new java.awt.GridLayout(0, 1));

        pnlNut.setBackground(new java.awt.Color(255, 255, 255));
        pnlNut.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        btnThem.setBackground(new java.awt.Color(0x047857));
        btnThem.setForeground(java.awt.Color.WHITE);
        btnThem.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnThem.setPreferredSize(new java.awt.Dimension(105, 36));
        btnThem.setText("Thêm");
        btnThem.addActionListener(this::btnThemActionPerformed);
        pnlNut.add(btnThem);

        btnSua.setBackground(new java.awt.Color(0x2563EB));
        btnSua.setForeground(java.awt.Color.WHITE);
        btnSua.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnSua.setPreferredSize(new java.awt.Dimension(94, 36));
        btnSua.setText("Sửa");
        btnSua.addActionListener(this::btnSuaActionPerformed);
        pnlNut.add(btnSua);

        btnXoa.setBackground(new java.awt.Color(0xB91C1C));
        btnXoa.setForeground(java.awt.Color.WHITE);
        btnXoa.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnXoa.setPreferredSize(new java.awt.Dimension(94, 36));
        btnXoa.setText("Xóa");
        btnXoa.addActionListener(this::btnXoaActionPerformed);
        pnlNut.add(btnXoa);

        btnTim.setBackground(new java.awt.Color(0x2563EB));
        btnTim.setForeground(java.awt.Color.WHITE);
        btnTim.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnTim.setPreferredSize(new java.awt.Dimension(104, 36));
        btnTim.setText("Tìm kiếm");
        btnTim.addActionListener(this::btnTimActionPerformed);
        pnlNut.add(btnTim);

        btnMoi.setBackground(new java.awt.Color(0x475569));
        btnMoi.setForeground(java.awt.Color.WHITE);
        btnMoi.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnMoi.setPreferredSize(new java.awt.Dimension(96, 36));
        btnMoi.setText("Làm mới");
        btnMoi.addActionListener(this::btnMoiActionPerformed);
        pnlNut.add(btnMoi);

        pnlThaoTac.add(pnlNut);

        pnlTacVu.setBackground(new java.awt.Color(255, 255, 255));
        pnlTacVu.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        cboTrangThai.setPreferredSize(new java.awt.Dimension(180, 36));
        cboTrangThai.setModel(new DefaultComboBoxModel<>(new String[]{"Đang hoạt động","Ngừng hoạt động"}));
        cboTrangThai.setToolTipText("Chọn trạng thái rồi nhấn Thêm hoặc Sửa để lưu");
        pnlTacVu.add(cboTrangThai);

        pnlThaoTac.add(pnlTacVu);

        pnlTim.setBackground(new java.awt.Color(255, 255, 255));
        pnlTim.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 6, 0, 6));
        pnlTim.setLayout(new java.awt.BorderLayout());

        lblTim.setText("Tìm theo");
        pnlTim.add(lblTim, java.awt.BorderLayout.WEST);

        cboTieuChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Mã ĐK", "Mã SV", "Tên dịch vụ", "Từ tháng", "Đến tháng", "Đơn giá", "Trạng thái", "Tên phòng" }));
        pnlTim.add(cboTieuChi, java.awt.BorderLayout.CENTER);

        txtTim.setPreferredSize(new java.awt.Dimension(290, 34));
        pnlTim.add(txtTim, java.awt.BorderLayout.EAST);

        pnlThaoTac.add(pnlTim);

        pnlDau.add(pnlThaoTac, java.awt.BorderLayout.SOUTH);

        add(pnlDau, java.awt.BorderLayout.NORTH);

        tblDangKyDV.setBackground(new java.awt.Color(0xFFFFFF));
        tblDangKyDV.setForeground(new java.awt.Color(0x1E293B));
        tblDangKyDV.setSelectionBackground(new java.awt.Color(0xDBEAFE));
        tblDangKyDV.setSelectionForeground(new java.awt.Color(0x1E3A8A));
        tblDangKyDV.setGridColor(new java.awt.Color(0xE2E8F0));
        tblDangKyDV.setRowHeight(30);
        tblDangKyDV.setModel(new javax.swing.table.DefaultTableModel(new Object[0][],
                new String[] { "Mã ĐK", "Mã SV", "Tên dịch vụ", "Từ tháng", "Đến tháng", "Đơn giá", "Trạng thái", "Tên phòng" }) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblDangKyDV.setAutoCreateRowSorter(true);
        tblDangKyDV.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tblDangKyDV.setFillsViewportHeight(true);
        tblDangKyDV.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblDangKyDV.getTableHeader().setReorderingAllowed(false);
        tblDangKyDV.getColumnModel().getColumn(0).setPreferredWidth(100);
        tblDangKyDV.getColumnModel().getColumn(1).setPreferredWidth(105);
        tblDangKyDV.getColumnModel().getColumn(2).setPreferredWidth(194);
        tblDangKyDV.getColumnModel().getColumn(3).setPreferredWidth(110);
        tblDangKyDV.getColumnModel().getColumn(4).setPreferredWidth(123);
        tblDangKyDV.getColumnModel().getColumn(5).setPreferredWidth(152);
        tblDangKyDV.getColumnModel().getColumn(6).setPreferredWidth(145);
        tblDangKyDV.getColumnModel().getColumn(7).setPreferredWidth(118);
        tblDangKyDV.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblDangKyDVMouseClicked(evt);
            }
        });
        scrDangKyDV.setViewportView(tblDangKyDV);

        add(scrDangKyDV, java.awt.BorderLayout.CENTER);

        lblSoDong.setText("Danh sách");
        lblSoDong.setForeground(new java.awt.Color(71, 85, 105));
        add(lblSoDong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlPhong;
    private javax.swing.JLabel lblPhong;
    private javax.swing.JComboBox<String> cboPhong;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JButton btnMoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnXoa;
    private javax.swing.JComboBox<String> cboMaDV;
    private javax.swing.JComboBox<String> cboMaSV;
    private javax.swing.JComboBox<String> cboTieuChi;
    private javax.swing.JLabel lblDenThang;
    private javax.swing.JLabel lblMaDK;
    private javax.swing.JLabel lblMaDV;
    private javax.swing.JLabel lblMaSV;
    private javax.swing.JLabel lblSoDong;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JLabel lblTim;
    private javax.swing.JLabel lblTuThang;
    private javax.swing.JPanel pnlDau;
    private javax.swing.JPanel pnlDenThang;
    private javax.swing.JPanel pnlMaDK;
    private javax.swing.JPanel pnlMaDV;
    private javax.swing.JPanel pnlMaSV;
    private javax.swing.JPanel pnlNhapLieu;
    private javax.swing.JPanel pnlNut;
    private javax.swing.JPanel pnlTacVu;
    private javax.swing.JPanel pnlThaoTac;
    private javax.swing.JPanel pnlTim;
    private javax.swing.JPanel pnlTuThang;
    private javax.swing.JScrollPane scrDangKyDV;
    private javax.swing.JTable tblDangKyDV;
    private javax.swing.JPanel pnlChonDenThang;
    private javax.swing.JComboBox<String> cboDenThang;
    private javax.swing.JComboBox<String> cboDenNam;
    private javax.swing.JTextField txtMaDK;
    private javax.swing.JTextField txtTim;
    private javax.swing.JPanel pnlChonTuThang;
    private javax.swing.JComboBox<String> cboTuThang;
    private javax.swing.JComboBox<String> cboTuNam;
    // End of variables declaration//GEN-END:variables


    public static boolean daTra(DangKyDichVu d, YearMonth tu, YearMonth den){
        if(d.getMaPhong().isEmpty()) return QuanLyHoaDonVaThanhToan.daTra(d.getMaSV(),tu,den);
        for(HoaDon hd:dsHoaDon()){
            if(hd.getMaPhong().equals(d.getMaPhong()) && trongKy(hd.getThang(),tu,den)
                    && hd.getTrangThai().equals("Đã thanh toán")) return true;
        }
        return false;
    }
}
