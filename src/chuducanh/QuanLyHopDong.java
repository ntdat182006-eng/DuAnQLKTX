/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package chuducanh;

import java.util.Locale;
import nguyenthanhdat.ToaNha;
import vuvietdung.DangKyDichVu;
import vuvietdung.DichVu;
import java.time.format.DateTimeParseException;
import static xacthuc.PhienDangNhap.nguoiDungHienTai;
import static nguyenvandong.XuatBaoCao.NGAY;
import static nguyenvandong.XuatBaoCao.KY;
import static nguyenvandong.XuatBaoCao.KE;
import static nguyenvandong.XuatBaoCao.giua;
import nguyenthanhdat.SinhVien;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import btnhom.KetNoiCSDL;
import btnhom.TrangChu;
import java.sql.Date;
import nguyenvandong.XuatBaoCao;
import nguyenthanhdat.Phong;
import java.time.LocalDate;
import java.time.YearMonth;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import static chuducanh.QuanLyPhuongTien.dsPhuongTien;
import static nguyenducdat.QuanLyHoaDonVaThanhToan.daTra;
import static nguyenthanhdat.QuanLyPhong.dsPhong;
import static nguyenthanhdat.QuanLyPhong.timPhong;
import static nguyenthanhdat.QuanLySinhVien.dsSinhVien;
import static nguyenthanhdat.QuanLySinhVien.timSinhVien;
import static nguyenthanhdat.QuanLyToaNha.timToaNha;
import static vuvietdung.QuanLyDangKyDichVu.dsDangKyDV;
import static vuvietdung.QuanLyDichVu.timDichVu;

/**
 *
 * @author Administrator
 */
public class QuanLyHopDong extends javax.swing.JPanel {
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
    private static String tien(long n){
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
    private static String maSinhVien(javax.swing.JComboBox<String> cbo){
        String ma=nhap((String)cbo.getEditor().getItem(),"Mã sinh viên");
        SinhVien sv=timSinhVien(ma);
        kiemTra(sv!=null,"Mã sinh viên không tồn tại.");
        return sv.getMaSV();
    }
    private static void kiemTraGioiTinh(SinhVien sv, ToaNha toa){
        kiemTra(sv.getGioiTinh().equalsIgnoreCase(toa.getGhiChu()),
                toa.getTenToa()+" chỉ dành cho sinh viên "+toa.getGhiChu()+".");
    }

    public static HopDong docHopDong(ResultSet rs) throws SQLException{
        HopDong x= new HopDong(rs.getString("MaHD"), rs.getString("MaSV"),
                rs.getString("MaPhong"), rs.getDate("NgayBatDau").toLocalDate(),
                rs.getDate("NgayKetThuc").toLocalDate(), rs.getString("TrangThai"));
        Date ngayNgung=rs.getDate("NgayNgung");
        if(ngayNgung!=null) x.setNgayNgung(ngayNgung.toLocalDate());
        x.setNgayLap(rs.getDate("NgayLap").toLocalDate());
        x.setDaiDien(rs.getString("DaiDien"));
        x.setTienCoc(rs.getLong("TienCoc"));
        return x;
    }

    public static java.util.List<HopDong> dsHopDong(){
        return KetNoiCSDL.truyVan("SELECT * FROM HopDong ORDER BY MaHD", QuanLyHopDong::docHopDong);
    }

    public static HopDong timHopDong(String ma){
        return KetNoiCSDL.timMot("SELECT * FROM HopDong WHERE MaHD=?", QuanLyHopDong::docHopDong, ma);
    }

    private LocalDate layNgay(JComboBox<String> cboNgay, JComboBox<String> cboThang, JComboBox<String> cboNam){
        if(cboNgay.getSelectedIndex()<0){
            throw new IllegalArgumentException("Hãy chọn ngày.");
        }
        if(cboThang.getSelectedIndex()<0 || cboNam.getSelectedIndex()<0){
            throw new IllegalArgumentException("Hãy chọn tháng và năm.");
        }
        int thang=Integer.parseInt(cboThang.getSelectedItem()+""),
            nam=Integer.parseInt(cboNam.getSelectedItem()+"");
        int ngay=Integer.parseInt(cboNgay.getSelectedItem()+"");
        if(!YearMonth.of(nam,thang).isValidDay(ngay)){
            throw new IllegalArgumentException("Ngày "+ngay+" không hợp lệ trong tháng "+thang+"/"+nam+".");
        }
        return LocalDate.of(nam,thang,ngay);
    }
    private void hienThiNgay(JComboBox<String> cboNgay, JComboBox<String> cboThang, JComboBox<String> cboNam, LocalDate x){
        String nam=x.getYear()+"";
        cboNam.setSelectedItem(nam);
        if(!nam.equals(cboNam.getSelectedItem())){
            cboNam.addItem(nam);
            cboNam.setSelectedItem(nam);
        }
        cboThang.setSelectedIndex(x.getMonthValue()-1);
        cboNgay.setSelectedIndex(x.getDayOfMonth()-1);
    }

    private void lamMoi(){
        txtTim.setText("");
        chuanBiThem();
        hienThi();
    }

    private void chuanBiThem(){
        btnThem.setEnabled(true);
        btnSua.setEnabled(false);
        cboTrangThai.setSelectedIndex(0);
        cboTrangThai.setEnabled(false);
        cboMaSV.setEnabled(true);
        cboMaPhong.setEnabled(true);
        txtTienCoc.setText("0");
        txtMaHD.setText(TrangChu.maMoi("HD"));
        if(cboMaSV.getItemCount()>0){
            cboMaSV.setSelectedIndex(0);
        }
        if(cboMaPhong.getItemCount()>0){
            cboMaPhong.setSelectedIndex(0);
        }
        hienThiNgay(cboNgayBatDau, cboThangBatDau, cboNamBatDau, LocalDate.now());
        hienThiNgay(cboNgayKetThuc, cboThangKetThuc, cboNamKetThuc, LocalDate.now());
    }
    private void hienThi(){
        DefaultTableModel model= (DefaultTableModel) tblHopDong.getModel();
        model.setRowCount(0);
        String tuKhoa=txtTim.getText().trim().toLowerCase(java.util.Locale.ROOT);
        int cot=cboTieuChi.getSelectedIndex()-1;
        for(HopDong x:dsHopDong()){
            Object[] dong= {
                x.getMaHD(), x.getMaSV(), x.getMaPhong(), x.getNgayBatDau(), x.getNgayKetThuc(),
                x.getTrangThai()
            };
            boolean trongThoiGian=false;
            if(cot<0 && tuKhoa.matches("[0-9]{4}-[0-9]{2}(-[0-9]{2})?")){
                try{
                    if(tuKhoa.length()==7){
                        trongThoiGian=coMat(x, thang(tuKhoa));
                    }
                    else{
                        trongThoiGian=oTai(x, ngay(tuKhoa));
                    }
                } catch (IllegalArgumentException ex){
                    // Vẫn tìm theo phần chữ của mã hợp đồng, mã phòng hoặc mã SV.
                }
            }
            if(trongThoiGian || khop(dong, cot, tuKhoa)){
                model.addRow(dong);
            }
        }
        lblSoDong.setText("Số dòng: "+model.getRowCount());
    }
    private HopDong daChon(){
        int dong=tblHopDong.getSelectedRow();
        kiemTra(dong>=0, "Hãy chọn một dòng trong bảng.");
        HopDong banGhi=timHopDong(tblHopDong.getValueAt(dong, 0).toString());
        kiemTra(banGhi!=null, "Bản ghi không còn tồn tại. Hãy làm mới danh sách.");
        return banGhi;
    }
    private void kiemTraLuu(HopDong x, HopDong cu){
        if(cu==null){
            kiemTra(timHopDong(x.getMaHD())==null, "Mã đã tồn tại.");
        } else{
            kiemTra(x.getMaHD().equals(cu.getMaHD()), "Không đổi mã đã chọn.");
        }
        kiemTra(!x.getNgayKetThuc().isBefore(x.getNgayBatDau()),"Ngày hết hạn phải từ ngày bắt đầu.");
        if(cu!=null && !HopDong.HIEU_LUC.equals(x.getTrangThai())){
            x.setNgayNgung(cu.getNgayNgung()==null ? LocalDate.now() : cu.getNgayNgung());
        }
        if(cu!=null){
            x.setNgayLap(cu.getNgayLap());
            x.setDaiDien(cu.getDaiDien());
        } else if(nguoiDungHienTai!=null){
            x.setDaiDien(nguoiDungHienTai.getHoTen());
        }
        kiemTraHopDong(x);
    }

    private void sauKhiLuu(HopDong x){
        lamMoi();
        lblSoDong.setText("Đã lưu "+x.getMaHD()+"   •   "+lblSoDong.getText());
    }

    /**
     * Creates new form QuanLyHopDong
     */
    public QuanLyHopDong(){
        initComponents();
        for(SinhVien item:dsSinhVien()){
            cboMaSV.addItem(item.getMaSV());
        }
        for(Phong item:dsPhong()){
            cboMaPhong.addItem(item.getMaPhong());
        }
        tblHopDong.getTableHeader().setFont(tblHopDong.getFont().deriveFont(java.awt.Font.BOLD, 13f));
        tblHopDong.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 34));
        lamMoi();
    }

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        try{
            String mahd=TrangChu.maMoi("HD"),
                   masv=maSinhVien(cboMaSV),
                   maphong=nhap((String) cboMaPhong.getSelectedItem(), "Tên phòng");
            LocalDate ngaybatdau=layNgay(cboNgayBatDau, cboThangBatDau, cboNamBatDau),
                      ngayketthuc=layNgay(cboNgayKetThuc, cboThangKetThuc, cboNamKetThuc);
            kiemTra(!ngayketthuc.isBefore(LocalDate.now()),"Hợp đồng mới không được có ngày hết hạn trong quá khứ.");
            HopDong x= new HopDong(mahd, masv, maphong, ngaybatdau, ngayketthuc, HopDong.HIEU_LUC);
            x.setTienCoc(so(txtTienCoc.getText().trim(), "Tiền cọc"));
            kiemTraLuu(x, null);

            String sql="INSERT INTO HopDong (MaHD,MaSV,MaPhong,NgayBatDau,NgayKetThuc,TrangThai,NgayLap,DaiDien,TienCoc) VALUES (?,?,?,?,?,?,?,?,?)";
            try(Connection conn=KetNoiCSDL.ketNoi()){
                conn.setAutoCommit(false);
                try{
                    try(PreparedStatement prest=conn.prepareStatement(sql)){
                        prest.setString(1,x.getMaHD());
                        prest.setString(2,x.getMaSV());
                        prest.setString(3,x.getMaPhong());
                        prest.setDate(4,Date.valueOf(x.getNgayBatDau()));
                        prest.setDate(5,Date.valueOf(x.getNgayKetThuc()));
                        prest.setString(6,x.getTrangThai());
                        prest.setDate(7,Date.valueOf(x.getNgayLap()));
                        prest.setString(8,x.getDaiDien());
                        prest.setLong(9,x.getTienCoc());
                        if(prest.executeUpdate()!=1) throw new SQLException("Không tìm thấy bản ghi.");
                    }
                    nguyenducdat.QuanLyHoaDonVaThanhToan.dongBoHoaDon(conn);
                    TrangChu.capNhatSoThuTu(conn,"HD");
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
            HopDong cu=daChon();
            kiemTra(cu.getMaHD().equals(txtMaHD.getText()),"Hãy chọn lại hợp đồng cần sửa.");
            String trangthai=(String)cboTrangThai.getSelectedItem();
            LocalDate ngaybatdau=layNgay(cboNgayBatDau, cboThangBatDau, cboNamBatDau),
                      ngayketthuc=layNgay(cboNgayKetThuc, cboThangKetThuc, cboNamKetThuc);
            HopDong x=new HopDong(cu.getMaHD(),cu.getMaSV(),cu.getMaPhong(),ngaybatdau,ngayketthuc,trangthai);
            x.setTienCoc(so(txtTienCoc.getText().trim(), "Tiền cọc"));
            kiemTraLuu(x, cu);

            String sql="UPDATE HopDong SET NgayBatDau=?,NgayKetThuc=?,TienCoc=?,TrangThai=?,NgayNgung=? WHERE MaHD=?";
            try(Connection conn=KetNoiCSDL.ketNoi()){
                conn.setAutoCommit(false);
                try{
                    try(PreparedStatement prest=conn.prepareStatement(sql)){
                        prest.setDate(1,Date.valueOf(x.getNgayBatDau()));
                        prest.setDate(2,Date.valueOf(x.getNgayKetThuc()));
                        prest.setLong(3,x.getTienCoc());
                        prest.setString(4,x.getTrangThai());
                        prest.setDate(5,x.getNgayNgung()==null ? null : Date.valueOf(x.getNgayNgung()));
                        prest.setString(6,x.getMaHD());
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
            HopDong x=daChon();
            kiemTra(!daTra(x.getMaSV(), YearMonth.from(x.getNgayBatDau()), YearMonth.from(x.getNgayKetThuc())), "Có hóa đơn đã trả.");
            if(!xacNhan(this, "Xóa "+x.getMaHD()+"?")){
                return;
            }
            String sql="DELETE FROM HopDong WHERE MaHD=?";
            try(Connection conn=KetNoiCSDL.ketNoi()){
                conn.setAutoCommit(false);
                try{
                    try(PreparedStatement prest=conn.prepareStatement(sql)){
                        prest.setString(1,x.getMaHD());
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
        chuanBiThem();
        hienThi();
    }//GEN-LAST:event_btnTimActionPerformed

    private void btnMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMoiActionPerformed
        lamMoi();
    }//GEN-LAST:event_btnMoiActionPerformed

    private void btnXuatHopDongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXuatHopDongActionPerformed
        try{
            HopDong hd=daChon();
            SinhVien sv=timSinhVien(hd.getMaSV());
            Phong p=timPhong(hd.getMaPhong());
            kiemTra(sv!=null && p!=null, "Không tìm thấy sinh viên hoặc phòng của hợp đồng.");
            ToaNha toa=timToaNha(p.getMaToa());
            kiemTra(toa!=null, "Không tìm thấy tòa nhà của phòng.");
            StringBuilder s= new StringBuilder();
            s.append(giua("CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM"))
             .append(giua("Độc lập - Tự do - Hạnh phúc")).append(giua("-------------------------"))
             .append("\n").append(giua("HỢP ĐỒNG THUÊ CHỖ Ở KÝ TÚC XÁ"))
             .append(giua("Mã hợp đồng: "+hd.getMaHD())).append(KE)
             .append("Ngày lập: ").append(hd.getNgayLap().format(NGAY))
             .append("                  Trạng thái: ").append(hd.getTrangThai()).append("\n\n")
             .append("BÊN A • BAN QUẢN LÝ KÝ TÚC XÁ\n")
             .append("  Đại diện: ").append(hd.getDaiDien()).append("\n")
             .append("  Khu nhà quản lý: ").append(toa.getTenToa()).append("\n\n")
             .append("BÊN B • SINH VIÊN THUÊ CHỖ Ở\n")
             .append("  Họ và tên: ").append(sv.getHoTen()).append("     Mã sinh viên: ").append(sv.getMaSV())
             .append("\n  Ngày sinh: ").append(sv.getNgaySinh().format(NGAY)).append("     Lớp: ").append(sv.getLop())
             .append("\n  CCCD: ").append(sv.getCCCD()).append("       Điện thoại: ").append(sv.getDienThoai())
             .append("\n  Địa chỉ: ").append(sv.getDiaChi()).append("\n\n")
             .append("Hai bên thống nhất các điều khoản sau đây:\n\n")
             .append("Điều 1. Chỗ ở và thời gian thuê\n")
             .append("  Bên A bố trí cho Bên B một chỗ ở tại phòng ").append(p.getMaPhong())
             .append(", tầng ").append(p.getTang()).append(",\n  ").append(toa.getTenToa())
             .append(". Sức chứa: ").append(p.getSucChua()).append(" người/phòng.\n")
             .append("  Thời gian thuê từ ").append(hd.getNgayBatDau().format(NGAY))
             .append(" đến hết ").append(hd.getNgayKetThuc().format(NGAY)).append(".\n\n")
             .append("Điều 2. Tiền phòng, đặt cọc và thanh toán\n")
             .append("  Đơn giá phòng: ").append(tien(p.getGiaThang())).append("/phòng/tháng.\n")
             .append("  Chu kỳ thanh toán: hằng tháng, theo hóa đơn phòng do Bên A lập.\n")
             .append("  Tiền điện, nước tính theo chỉ số tiêu thụ và đơn giá của kỳ.\n")
             .append("  Tiền cọc: ").append(tien(hd.getTienCoc())).append("\n");
            s.append("\nĐiều 3. Dịch vụ đăng ký và phí hằng tháng\n");
            int dau=s.length();
            for(DangKyDichVu d:dsDangKyDV()){
                if(d.getMaSV().equals(sv.getMaSV()) || hd.getMaPhong().equals(d.getMaPhong())){
                    ghiDichVu(s, hd, d.getMaDV(), d.getMaPhong().isEmpty() ? " (sinh viên)" : " (cả phòng)", d.getTuThang(), d.getDenThang(), d.getDonGia());
                }
            }
            for(PhuongTien xe:dsPhuongTien()){
                if(xe.getMaSV().equals(sv.getMaSV())){
                    ghiDichVu(s, hd, "Gửi xe", " ("+xe.getBienSo()+")",
                            xe.getTuThang(), xe.getDenThang(), xe.getDonGia());
                }
            }
            if(s.length()==dau){
                s.append("  Chưa ghi nhận dịch vụ trong kỳ thuê.\n");
            }
            s.append("\nĐiều 4. Trách nhiệm của hai bên\n")
             .append("  Bên A bàn giao chỗ ở, tiếp nhận yêu cầu sửa chữa và thông báo các khoản\n")
             .append("  phải thanh toán. Bên B tuân thủ nội quy, bảo quản tài sản, thanh toán\n")
             .append("  theo hóa đơn và bàn giao lại chỗ ở khi kết thúc hợp đồng.\n\n")
             .append("Điều 5. Kết thúc hợp đồng\n")
             .append("  Khi trả phòng, hai bên kiểm tra tài sản, đối chiếu công nợ và tiền cọc.\n")
             .append("  Việc gia hạn hoặc kết thúc trước hạn do hai bên thỏa thuận.\n")
             .append("  Hợp đồng được lập thành hai bản, mỗi bên giữ một bản.\n\n")
             .append(KE).append("          ĐẠI DIỆN BÊN A                              BÊN B\n")
             .append("         (Ký, ghi rõ họ tên)                  (Ký, ghi rõ họ tên)\n\n\n\n")
             .append(String.format("         %-37s%s%n", hd.getDaiDien(), sv.getHoTen()));
            XuatBaoCao.luu(this, "HopDong_"+hd.getMaHD(), ".txt", s.toString());
        } catch (IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btnXuatHopDongActionPerformed


    private void tblHopDongMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblHopDongMouseClicked
        int k=tblHopDong.getSelectedRow();
        if(k<0){
            return;
        }
        txtMaHD.setText(tblHopDong.getValueAt(k, 0)+"");
        btnThem.setEnabled(false);
        btnSua.setEnabled(true);
        cboTrangThai.setEnabled(true);
        cboTrangThai.setSelectedItem(daChon().getTrangThai());
        cboMaSV.setEnabled(false);
        cboMaPhong.setEnabled(false);
        cboMaSV.setSelectedItem(tblHopDong.getValueAt(k, 1));
        cboMaPhong.setSelectedItem(tblHopDong.getValueAt(k, 2));
        hienThiNgay(cboNgayBatDau, cboThangBatDau, cboNamBatDau, (LocalDate) tblHopDong.getValueAt(k, 3));
        hienThiNgay(cboNgayKetThuc, cboThangKetThuc, cboNamKetThuc, (LocalDate) tblHopDong.getValueAt(k, 4));
        txtTienCoc.setText(String.valueOf(daChon().getTienCoc()));
    }//GEN-LAST:event_tblHopDongMouseClicked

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
        btnXuatHopDong = new javax.swing.JButton();
        pnlTienCoc = new javax.swing.JPanel();
        lblTienCoc = new javax.swing.JLabel();
        txtTienCoc = new javax.swing.JTextField();
        pnlDau = new javax.swing.JPanel();
        lblTieuDe = new javax.swing.JLabel();
        pnlNhapLieu = new javax.swing.JPanel();
        pnlMaHD = new javax.swing.JPanel();
        lblMaHD = new javax.swing.JLabel();
        txtMaHD = new javax.swing.JTextField();
        pnlMaSV = new javax.swing.JPanel();
        lblMaSV = new javax.swing.JLabel();
        cboMaSV = new javax.swing.JComboBox<String>();
        pnlMaPhong = new javax.swing.JPanel();
        lblMaPhong = new javax.swing.JLabel();
        cboMaPhong = new javax.swing.JComboBox<String>();
        pnlNgayBatDau = new javax.swing.JPanel();
        lblNgayBatDau = new javax.swing.JLabel();
        pnlChonNgayBatDau = new javax.swing.JPanel();
        cboNgayBatDau = new javax.swing.JComboBox<>();
        cboThangBatDau = new javax.swing.JComboBox<>();
        cboNamBatDau = new javax.swing.JComboBox<>();
        pnlNgayKetThuc = new javax.swing.JPanel();
        lblNgayKetThuc = new javax.swing.JLabel();
        pnlChonNgayKetThuc = new javax.swing.JPanel();
        cboNgayKetThuc = new javax.swing.JComboBox<>();
        cboThangKetThuc = new javax.swing.JComboBox<>();
        cboNamKetThuc = new javax.swing.JComboBox<>();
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
        scrHopDong = new javax.swing.JScrollPane();
        tblHopDong = new javax.swing.JTable();
        lblSoDong = new javax.swing.JLabel();

        setBackground(new java.awt.Color(0xF1F5F9));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 12, 18));
        setLayout(new java.awt.BorderLayout(10, 10));
        pnlDau.setBackground(new java.awt.Color(0xF1F5F9));
        pnlDau.setLayout(new java.awt.BorderLayout(8, 8));
        lblTieuDe.setText("Quản lý hợp đồng");
        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 23));
        lblTieuDe.setForeground(new java.awt.Color(0x0F172A));
        pnlDau.add(lblTieuDe, java.awt.BorderLayout.NORTH);
        pnlNhapLieu.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNhapLieu.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 8, 12));
        pnlNhapLieu.setLayout(new java.awt.GridLayout(0, 3, 10, 10));
        pnlMaHD.setBackground(new java.awt.Color(0xFFFFFF));
        pnlMaHD.setLayout(new java.awt.BorderLayout(3, 3));
        lblMaHD.setText("Mã hợp đồng");
        lblMaHD.setForeground(new java.awt.Color(0x475569));
        pnlMaHD.add(lblMaHD, java.awt.BorderLayout.NORTH);
        txtMaHD.setPreferredSize(new java.awt.Dimension(170, 35));
        txtMaHD.setEditable(false);
        pnlMaHD.add(txtMaHD, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlMaHD);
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
        pnlMaPhong.setBackground(new java.awt.Color(0xFFFFFF));
        pnlMaPhong.setLayout(new java.awt.BorderLayout(3, 3));
        lblMaPhong.setText("Tên phòng");
        lblMaPhong.setForeground(new java.awt.Color(0x475569));
        pnlMaPhong.add(lblMaPhong, java.awt.BorderLayout.NORTH);
        cboMaPhong.setPreferredSize(new java.awt.Dimension(170, 35));
        cboMaPhong.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {  }));
        pnlMaPhong.add(cboMaPhong, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlMaPhong);
        pnlNgayBatDau.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNgayBatDau.setLayout(new java.awt.BorderLayout(3, 3));
        lblNgayBatDau.setText("Ngày bắt đầu (ngày / tháng / năm)");
        lblNgayBatDau.setForeground(new java.awt.Color(0x475569));
        pnlNgayBatDau.add(lblNgayBatDau, java.awt.BorderLayout.NORTH);
        pnlChonNgayBatDau.setBackground(java.awt.Color.WHITE);
        pnlChonNgayBatDau.setPreferredSize(new java.awt.Dimension(224, 35));
        pnlChonNgayBatDau.setLayout(new java.awt.GridLayout(1, 3, 4, 0));
        cboNgayBatDau.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31"}));
        pnlChonNgayBatDau.add(cboNgayBatDau);
        cboThangBatDau.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"}));
        pnlChonNgayBatDau.add(cboThangBatDau);
        cboNamBatDau.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"2126", "2125", "2124", "2123", "2122", "2121", "2120", "2119", "2118", "2117", "2116", "2115", "2114", "2113", "2112", "2111", "2110", "2109", "2108", "2107", "2106", "2105", "2104", "2103", "2102", "2101", "2100", "2099", "2098", "2097", "2096", "2095", "2094", "2093", "2092", "2091", "2090", "2089", "2088", "2087", "2086", "2085", "2084", "2083", "2082", "2081", "2080", "2079", "2078", "2077", "2076", "2075", "2074", "2073", "2072", "2071", "2070", "2069", "2068", "2067", "2066", "2065", "2064", "2063", "2062", "2061", "2060", "2059", "2058", "2057", "2056", "2055", "2054", "2053", "2052", "2051", "2050", "2049", "2048", "2047", "2046", "2045", "2044", "2043", "2042", "2041", "2040", "2039", "2038", "2037", "2036", "2035", "2034", "2033", "2032", "2031", "2030", "2029", "2028", "2027", "2026", "2025", "2024", "2023", "2022", "2021", "2020", "2019", "2018", "2017", "2016", "2015", "2014", "2013", "2012", "2011", "2010", "2009", "2008", "2007", "2006", "2005", "2004", "2003", "2002", "2001", "2000", "1999", "1998", "1997", "1996", "1995", "1994", "1993", "1992", "1991", "1990", "1989", "1988", "1987", "1986", "1985", "1984", "1983", "1982", "1981", "1980", "1979", "1978", "1977", "1976", "1975", "1974", "1973", "1972", "1971", "1970", "1969", "1968", "1967", "1966", "1965", "1964", "1963", "1962", "1961", "1960", "1959", "1958", "1957", "1956", "1955", "1954", "1953", "1952", "1951", "1950", "1949", "1948", "1947", "1946", "1945", "1944", "1943", "1942", "1941", "1940", "1939", "1938", "1937", "1936", "1935", "1934", "1933", "1932", "1931", "1930", "1929", "1928", "1927", "1926", "1925", "1924", "1923", "1922", "1921", "1920", "1919", "1918", "1917", "1916", "1915", "1914", "1913", "1912", "1911", "1910", "1909", "1908", "1907", "1906", "1905", "1904", "1903", "1902", "1901", "1900"}));
        pnlChonNgayBatDau.add(cboNamBatDau);
        pnlNgayBatDau.add(pnlChonNgayBatDau, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlNgayBatDau);
        pnlNgayKetThuc.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNgayKetThuc.setLayout(new java.awt.BorderLayout(3, 3));
        lblNgayKetThuc.setText("Ngày hết hạn (ngày / tháng / năm)");
        lblNgayKetThuc.setForeground(new java.awt.Color(0x475569));
        pnlNgayKetThuc.add(lblNgayKetThuc, java.awt.BorderLayout.NORTH);
        pnlChonNgayKetThuc.setBackground(java.awt.Color.WHITE);
        pnlChonNgayKetThuc.setPreferredSize(new java.awt.Dimension(224, 35));
        pnlChonNgayKetThuc.setLayout(new java.awt.GridLayout(1, 3, 4, 0));
        cboNgayKetThuc.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31"}));
        pnlChonNgayKetThuc.add(cboNgayKetThuc);
        cboThangKetThuc.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"}));
        pnlChonNgayKetThuc.add(cboThangKetThuc);
        cboNamKetThuc.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"2126", "2125", "2124", "2123", "2122", "2121", "2120", "2119", "2118", "2117", "2116", "2115", "2114", "2113", "2112", "2111", "2110", "2109", "2108", "2107", "2106", "2105", "2104", "2103", "2102", "2101", "2100", "2099", "2098", "2097", "2096", "2095", "2094", "2093", "2092", "2091", "2090", "2089", "2088", "2087", "2086", "2085", "2084", "2083", "2082", "2081", "2080", "2079", "2078", "2077", "2076", "2075", "2074", "2073", "2072", "2071", "2070", "2069", "2068", "2067", "2066", "2065", "2064", "2063", "2062", "2061", "2060", "2059", "2058", "2057", "2056", "2055", "2054", "2053", "2052", "2051", "2050", "2049", "2048", "2047", "2046", "2045", "2044", "2043", "2042", "2041", "2040", "2039", "2038", "2037", "2036", "2035", "2034", "2033", "2032", "2031", "2030", "2029", "2028", "2027", "2026", "2025", "2024", "2023", "2022", "2021", "2020", "2019", "2018", "2017", "2016", "2015", "2014", "2013", "2012", "2011", "2010", "2009", "2008", "2007", "2006", "2005", "2004", "2003", "2002", "2001", "2000", "1999", "1998", "1997", "1996", "1995", "1994", "1993", "1992", "1991", "1990", "1989", "1988", "1987", "1986", "1985", "1984", "1983", "1982", "1981", "1980", "1979", "1978", "1977", "1976", "1975", "1974", "1973", "1972", "1971", "1970", "1969", "1968", "1967", "1966", "1965", "1964", "1963", "1962", "1961", "1960", "1959", "1958", "1957", "1956", "1955", "1954", "1953", "1952", "1951", "1950", "1949", "1948", "1947", "1946", "1945", "1944", "1943", "1942", "1941", "1940", "1939", "1938", "1937", "1936", "1935", "1934", "1933", "1932", "1931", "1930", "1929", "1928", "1927", "1926", "1925", "1924", "1923", "1922", "1921", "1920", "1919", "1918", "1917", "1916", "1915", "1914", "1913", "1912", "1911", "1910", "1909", "1908", "1907", "1906", "1905", "1904", "1903", "1902", "1901", "1900"}));
        pnlChonNgayKetThuc.add(cboNamKetThuc);
        pnlNgayKetThuc.add(pnlChonNgayKetThuc, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlNgayKetThuc);
        pnlTienCoc.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTienCoc.setLayout(new java.awt.BorderLayout(3, 3));
        lblTienCoc.setText("Tiền cọc (VNĐ)");
        lblTienCoc.setForeground(new java.awt.Color(0x475569));
        pnlTienCoc.add(lblTienCoc, java.awt.BorderLayout.NORTH);
        txtTienCoc.setPreferredSize(new java.awt.Dimension(170, 35));
        pnlTienCoc.add(txtTienCoc, java.awt.BorderLayout.CENTER);
        pnlNhapLieu.add(pnlTienCoc);
        pnlTrangThai.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTrangThai.setLayout(new java.awt.BorderLayout(3, 3));
        lblTrangThai.setText("Trạng thái");
        lblTrangThai.setForeground(new java.awt.Color(0x475569));
        pnlTrangThai.add(lblTrangThai, java.awt.BorderLayout.NORTH);
        cboTrangThai.setPreferredSize(new java.awt.Dimension(170, 35));
        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Đang hiệu lực", "Đã hết hạn", "Đã hủy" }));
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
        btnXuatHopDong.setBackground(new java.awt.Color(0x0F766E));
        btnXuatHopDong.setForeground(java.awt.Color.WHITE);
        btnXuatHopDong.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnXuatHopDong.setPreferredSize(new java.awt.Dimension(115, 36));
        btnXuatHopDong.setText("Xuất TXT");
        btnXuatHopDong.addActionListener(this::btnXuatHopDongActionPerformed);
        pnlNut.add(btnXuatHopDong);
        pnlTim.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTim.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 6, 0, 6));
        pnlTim.setLayout(new java.awt.BorderLayout(8, 8));
        lblTim.setText("Tìm theo");
        pnlTim.add(lblTim, java.awt.BorderLayout.WEST);
        cboTieuChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Mã hợp đồng", "Mã SV", "Tên phòng", "Ngày bắt đầu", "Ngày hết hạn", "Trạng thái" }));
        pnlTim.add(cboTieuChi, java.awt.BorderLayout.CENTER);
        txtTim.setPreferredSize(new java.awt.Dimension(290, 34));
        pnlTim.add(txtTim, java.awt.BorderLayout.EAST);
        pnlThaoTac.add(pnlTim);
        pnlDau.add(pnlThaoTac, java.awt.BorderLayout.SOUTH);
        add(pnlDau, java.awt.BorderLayout.NORTH);
        tblHopDong.setBackground(new java.awt.Color(0xFFFFFF));
        tblHopDong.setForeground(new java.awt.Color(0x1E293B));
        tblHopDong.setSelectionBackground(new java.awt.Color(0xDBEAFE));
        tblHopDong.setSelectionForeground(new java.awt.Color(0x1E3A8A));
        tblHopDong.setGridColor(new java.awt.Color(0xE2E8F0));
        tblHopDong.setRowHeight(30);
        tblHopDong.setModel(new javax.swing.table.DefaultTableModel(new Object[0][],
                new String[] { "Mã hợp đồng", "Mã SV", "Tên phòng", "Ngày bắt đầu", "Ngày hết hạn", "Trạng thái" }) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblHopDong.setAutoCreateRowSorter(true);
        tblHopDong.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tblHopDong.setFillsViewportHeight(true);
        tblHopDong.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblHopDong.getTableHeader().setReorderingAllowed(false);
        tblHopDong.getColumnModel().getColumn(0).setPreferredWidth(175);
        tblHopDong.getColumnModel().getColumn(1).setPreferredWidth(130);
        tblHopDong.getColumnModel().getColumn(2).setPreferredWidth(155);
        tblHopDong.getColumnModel().getColumn(3).setPreferredWidth(165);
        tblHopDong.getColumnModel().getColumn(4).setPreferredWidth(165);
        tblHopDong.getColumnModel().getColumn(5).setPreferredWidth(210);
        tblHopDong.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblHopDongMouseClicked(evt);
            }
        });
        scrHopDong.setViewportView(tblHopDong);
        add(scrHopDong, java.awt.BorderLayout.CENTER);
        lblSoDong.setText("Danh sách");
        lblSoDong.setForeground(new java.awt.Color(0x475569));
        add(lblSoDong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlTrangThai;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JButton btnXuatHopDong;
    private javax.swing.JPanel pnlTienCoc;
    private javax.swing.JLabel lblTienCoc;
    private javax.swing.JTextField txtTienCoc;
    private javax.swing.JPanel pnlDau;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JPanel pnlNhapLieu;
    private javax.swing.JPanel pnlMaHD;
    private javax.swing.JLabel lblMaHD;
    private javax.swing.JTextField txtMaHD;
    private javax.swing.JPanel pnlMaSV;
    private javax.swing.JLabel lblMaSV;
    private javax.swing.JComboBox<String> cboMaSV;
    private javax.swing.JPanel pnlMaPhong;
    private javax.swing.JLabel lblMaPhong;
    private javax.swing.JComboBox<String> cboMaPhong;
    private javax.swing.JPanel pnlNgayBatDau;
    private javax.swing.JLabel lblNgayBatDau;
    private javax.swing.JPanel pnlChonNgayBatDau;
    private javax.swing.JComboBox<String> cboNgayBatDau;
    private javax.swing.JComboBox<String> cboThangBatDau;
    private javax.swing.JComboBox<String> cboNamBatDau;
    private javax.swing.JPanel pnlNgayKetThuc;
    private javax.swing.JLabel lblNgayKetThuc;
    private javax.swing.JPanel pnlChonNgayKetThuc;
    private javax.swing.JComboBox<String> cboNgayKetThuc;
    private javax.swing.JComboBox<String> cboThangKetThuc;
    private javax.swing.JComboBox<String> cboNamKetThuc;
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
    private javax.swing.JScrollPane scrHopDong;
    private javax.swing.JTable tblHopDong;
    private javax.swing.JLabel lblSoDong;
    // End of variables declaration//GEN-END:variables


    public static void kiemTraHopDong(HopDong x){
        kiemTra(!x.getNgayKetThuc().isBefore(x.getNgayBatDau()), "Ngày hết hạn phải từ ngày bắt đầu.");
        Phong p=timPhong(x.getMaPhong());
        SinhVien sv=timSinhVien(x.getMaSV());
        kiemTra(sv!=null && p!=null, "Sinh viên hoặc phòng không tồn tại.");
        if(HopDong.HIEU_LUC.equals(x.getTrangThai())){
            kiemTra(p.getTrangThai().equals("Hoạt động"), "Phòng đã ngừng hoạt động.");
            kiemTraGioiTinh(sv,timToaNha(p.getMaToa()));
        }
        if(!oTai(x,x.getNgayBatDau())) return;
        // Kiểm tra sức chứa với hợp đồng dự kiến thay cho bản cũ.
        java.util.List<HopDong> hopDong=dsHopDong();
        hopDong.removeIf(h -> h.getMaHD().equalsIgnoreCase(x.getMaHD()));
        hopDong.add(x);
        for(HopDong h:hopDong){
            if(h==x) continue;
            // Nếu hai kỳ ở trùng nhau thì cả hai cùng có mặt vào ngày bắt đầu muộn hơn.
            LocalDate ngay=x.getNgayBatDau();
            if(h.getNgayBatDau().isAfter(ngay)) ngay=h.getNgayBatDau();
            if(!oTai(x,ngay) || !oTai(h,ngay)) continue;
            kiemTra(!x.getMaSV().equals(h.getMaSV()), "Sinh viên đã có hợp đồng "+h.getMaHD()+" vào "+ngay+".");
            if(p.getMaPhong().equals(h.getMaPhong()) && p.getTrangThai().equals("Hoạt động")){
                kiemTra(choTrong(p,ngay,hopDong)>=0, "Vượt sức chứa phòng vào "+ngay);
            }
        }
    }

    public static LocalDate ngay(String s){
        try{
            kiemTra(s.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}"), "Ngày theo dạng yyyy-MM-dd.");
            LocalDate d=LocalDate.parse(s);
            kiemTra(d.getYear()>0, "Năm phải lớn hơn 0.");
            return d;
        } catch (DateTimeParseException ex){
            throw new IllegalArgumentException("Ngày không hợp lệ: "+s);
        }
    }

    public static YearMonth thang(String s){
        try{
            kiemTra(s.matches("[0-9]{4}-[0-9]{2}"), "Tháng theo dạng yyyy-MM.");
            YearMonth ky=YearMonth.parse(s);
            kiemTra(ky.getYear()>0, "Năm phải lớn hơn 0.");
            return ky;
        } catch (DateTimeParseException ex){
            throw new IllegalArgumentException("Tháng không hợp lệ: "+s);
        }
    }

    private static void ghiDichVu(StringBuilder s, HopDong hd, String ma, String ghichu,
                                  YearMonth tu, YearMonth den, long gia){
        YearMonth dau=YearMonth.from(hd.getNgayBatDau()),
                  cuoi=YearMonth.from(hd.getNgayKetThuc());
        if(tu.isBefore(dau)){
            tu=dau;
        }
        if(den.isAfter(cuoi)){
            den=cuoi;
        }
        if(tu.isAfter(den)){
            return;
        }
        DichVu dv=ma.equals("Gửi xe") ? null : timDichVu(ma);
        s.append("  • ").append(dv==null ? ma : dv.getTenDV()).append(ghichu)
         .append(": ").append(tien(gia)).append("/tháng")
         .append(" (").append(tu.format(KY)).append(" - ").append(den.format(KY)).append(")\n");
    }

    public static boolean oTai(HopDong h, LocalDate ngay){
        if(ngay.isBefore(h.getNgayBatDau()) || ngay.isAfter(h.getNgayKetThuc())) return false;
        if(h.getNgayNgung()!=null) return ngay.isBefore(h.getNgayNgung());
        return HopDong.HIEU_LUC.equals(h.getTrangThai())
                || (HopDong.HET_HAN.equals(h.getTrangThai()) && h.getNgayKetThuc().isBefore(LocalDate.now()));
    }
    public static String phongHienTai(String sv){
        for(HopDong h:hopDongSinhVien(sv)){
            if(h.getMaSV().equals(sv) && oTai(h, LocalDate.now())){
                return h.getMaPhong();
            }
        }
        return "";
    }
    public static int choTrong(Phong p, LocalDate ngay){
        return choTrong(p,ngay,KetNoiCSDL.truyVan("SELECT * FROM HopDong WHERE MaPhong=?", QuanLyHopDong::docHopDong,p.getMaPhong()));
    }

    public static int choTrong(Phong p, LocalDate ngay, java.util.List<HopDong> hopDong){
        if(!p.getTrangThai().equals("Hoạt động")){
            return 0;
        }
        int soCho=p.getSucChua();
        for(HopDong h:hopDong){
            if(h.getMaPhong().equals(p.getMaPhong()) && oTai(h, ngay)){
                soCho--;
            }
        }
        return soCho;
    }

    public static boolean trongKy(YearMonth ky, YearMonth tu, YearMonth den){
        return !ky.isBefore(tu) && !ky.isAfter(den);
    }
    public static boolean coMat(HopDong h, YearMonth ky){
        LocalDate ngay=ky.atDay(1);
        if(ngay.isBefore(h.getNgayBatDau())) ngay=h.getNgayBatDau();
        return !ngay.isAfter(ky.atEndOfMonth()) && oTai(h,ngay);
    }
    // Khi chuyển phòng trong tháng, phí theo sinh viên thuộc phòng ở đầu tiên.
    public static String phongTinhPhi(String sv, YearMonth ky){
        return phongTinhPhi(sv,ky,hopDongSinhVien(sv));
    }

    public static java.util.List<HopDong> hopDongSinhVien(String sv){
        return KetNoiCSDL.truyVan("SELECT * FROM HopDong WHERE MaSV=? ORDER BY MaHD", QuanLyHopDong::docHopDong, sv);
    }

    public static String phongTinhPhi(String sv, YearMonth ky, java.util.List<HopDong> hopDong){
        HopDong dau=null;
        for(HopDong h:hopDong){
            if(!sv.equals(h.getMaSV()) || !coMat(h, ky)){
                continue;
            }
            if(dau==null || h.getNgayBatDau().isBefore(dau.getNgayBatDau())){
                dau=h;
            }
        }
        return dau==null ? "" : dau.getMaPhong();
    }
}
