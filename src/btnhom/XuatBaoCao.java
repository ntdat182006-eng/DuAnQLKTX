/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package btnhom;

import nguyenthanhdat.Phong;
import nguyenthanhdat.ToaNha;
import chuducanh.HopDong;
import nguyenthanhdat.SinhVien;
import vuvietdung.DangKyDichVu;
import vuvietdung.DichVu;
import chuducanh.PhuongTien;
import java.awt.Component;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.TableModel;
import static btnhom.DuLieuKyTucXa.*;
import static btnhom.XuLyDuLieu.*;

/**
 *
 * @author Administrator
 */
public class XuatBaoCao {
    private static final DateTimeFormatter NGAY=DateTimeFormatter.ofPattern("dd/MM/yyyy"),
                                           KY=DateTimeFormatter.ofPattern("MM/yyyy");
    private static final String KE="=".repeat(78)+"\n";

    public static void luu(Component cha, String ten, String duoi, String noidung){
        JFileChooser chon= new JFileChooser();
        chon.setSelectedFile(new File(ten.replaceAll("[^\\p{L}0-9_-]", "_")+duoi));
        chon.setAcceptAllFileFilterUsed(false);
        chon.setFileFilter(new FileNameExtensionFilter("Tệp "+duoi, duoi.substring(1)));
        if(chon.showSaveDialog(cha)!=JFileChooser.APPROVE_OPTION){
            return;
        }
        File f=chon.getSelectedFile();
        if(!f.getName().toLowerCase(Locale.ROOT).endsWith(duoi)){
            f= new File(f.getPath()+duoi);
        }
        if(f.exists() && !xacNhan(cha, "Ghi đè "+f.getName()+"?")){
            return;
        }
        try{
            Files.writeString(f.toPath(), noidung.replace("\r\n", "\n").replace("\n", "\r\n"), StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(cha, "Đã xuất "+f.getAbsolutePath());
        } catch (IOException ex){
            throw new IllegalArgumentException("Lỗi xuất tệp: "+ex.getMessage());
        }
    }
    private static String giua(String s){
        return " ".repeat(Math.max(0, (78-s.length())/2))+s+"\n";
    }
    public static String hopDong(HopDong hd){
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
        for(DangKyDichVu d:dsDangKyDV){
            if(d.getMaSV().equals(sv.getMaSV()) || hd.getMaPhong().equals(d.getMaPhong())){
                ghiDichVu(s, hd, d.getMaDV(), d.getMaPhong().isEmpty() ? " (sinh viên)" : " (cả phòng)", d.getTuThang(), d.getDenThang(), d.getDonGia());
            }
        }
        for(PhuongTien xe:dsPhuongTien){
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
        return s.toString();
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
    public static String hoaDon(JTable bang){
        int i=bang.getSelectedRow();
        kiemTra(i>=0, "Chọn hóa đơn cần xuất.");
        StringBuilder s= new StringBuilder(KE+giua("HÓA ĐƠN KÝ TÚC XÁ")+KE);
        for(int j=0;j<bang.getColumnCount();j++){
            if(j==bang.getColumnCount()-1){
                s.append(KE);
            }
            s.append(String.format("  %-26s %s\n", bang.getColumnName(j), bang.getValueAt(i, j)));
        }
        return s.append("\n       Người nộp tiền                         Người thu tiền\n").toString();
    }
    public static String danhSach(JTable bang, String ten){
        StringBuilder s= new StringBuilder(giua(ten.toUpperCase(Locale.ROOT))+KE);
        s.append("Ngày xuất: ").append(LocalDate.now().format(NGAY))
         .append("     Số dòng: ").append(bang.getRowCount()).append("\n");
        for(int i=0;i<bang.getRowCount();i++){
            s.append("\n").append(i+1).append(". ").append("-".repeat(70)).append("\n");
            for(int j=0;j<bang.getColumnCount();j++){
                s.append(String.format("  %-25s %s\n", bang.getColumnName(j), bang.getValueAt(i, j)));
            }
        }
        return s.toString();
    }
    private static final String[] DON_VI= {
        "Tòa", "Phòng", "Người", "Hợp đồng", "Chỗ", "VNĐ", "VNĐ", "VNĐ", "VNĐ"
    };

    public static void xuatThongKe(Component cha, JTable bang, String ghichu){
        TableModel m=bang.getModel();
        YearMonth ky= (YearMonth) m.getValueAt(0, 0);
        JFileChooser chon= new JFileChooser();
        chon.setDialogTitle("Xuất thống kê tháng "+ky.format(KY));
        chon.setAcceptAllFileFilterUsed(false);
        chon.setFileFilter(new FileNameExtensionFilter("Văn bản (*.txt)", "txt"));
        chon.setSelectedFile(new File("ThongKe_"+ky+".txt"));
        if(chon.showSaveDialog(cha)!=JFileChooser.APPROVE_OPTION){
            return;
        }

        File f=chon.getSelectedFile();
        if(!f.getName().toLowerCase(Locale.ROOT).endsWith(".txt")){
            f= new File(f.getPath()+".txt");
        }
        if(f.exists() && !xacNhan(cha, "Ghi đè "+f.getName()+"?")){
            return;
        }

        try (FileWriter fw= new FileWriter(f, StandardCharsets.UTF_8);
             PrintWriter pw= new PrintWriter(fw)){
            ghiThongKe(pw, m, ky, ghichu);
            if(pw.checkError()){
                throw new IOException("Lỗi ghi dữ liệu.");
            }
        } catch (IOException ex){
            throw new IllegalArgumentException("Không thể lưu báo cáo: "+ex.getMessage());
        }
        JOptionPane.showMessageDialog(cha, "Đã xuất "+f.getAbsolutePath());
    }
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
    private static void ghiThongKe(PrintWriter pw, TableModel m, YearMonth ky, String ghichu){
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
    }
}
