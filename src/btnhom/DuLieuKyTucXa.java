/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package btnhom;

import nguyenthanhdat.Phong;
import vuvietdung.ThietBi;
import nguyenthanhdat.ToaNha;
import chuducanh.HopDong;
import nguyenthanhdat.SinhVien;
import chuducanh.ViPham;
import vuvietdung.DangKyDichVu;
import vuvietdung.DichVu;
import chuducanh.PhuongTien;
import vuvietdung.YeuCauSuaChua;
import nguyenducdat.DienNuoc;
import nguyenducdat.HoaDon;
import nguyenducdat.KhoanChi;
import nguyenvandong.NhanVien;
import nguyenvandong.TaiKhoan;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import static btnhom.XuLyDuLieu.*;

/**
 *
 * @author Administrator
 */
public class DuLieuKyTucXa {
    public static TaiKhoan nguoiDungHienTai;
    public static final ArrayList<ToaNha> dsToaNha= new ArrayList<>();
    public static final ArrayList<Phong> dsPhong= new ArrayList<>();
    public static final ArrayList<ThietBi> dsThietBi= new ArrayList<>();
    public static final ArrayList<SinhVien> dsSinhVien= new ArrayList<>();
    public static final ArrayList<HopDong> dsHopDong= new ArrayList<>();
    public static final ArrayList<NhanVien> dsNhanVien= new ArrayList<>();
    public static final ArrayList<DichVu> dsDichVu= new ArrayList<>();
    public static final ArrayList<DienNuoc> dsDienNuoc= new ArrayList<>();
    public static final ArrayList<TaiKhoan> dsTaiKhoan= new ArrayList<>();
    public static final ArrayList<HoaDon> dsHoaDon= new ArrayList<>();
    public static final ArrayList<ViPham> dsViPham= new ArrayList<>();
    public static final ArrayList<KhoanChi> dsKhoanChi= new ArrayList<>();
    public static final ArrayList<YeuCauSuaChua> dsSuaChua= new ArrayList<>();
    public static final ArrayList<PhuongTien> dsPhuongTien= new ArrayList<>();
    public static final ArrayList<DangKyDichVu> dsDangKyDV= new ArrayList<>();

    public static ToaNha timToaNha(String ma){
        for(ToaNha x:dsToaNha){
            if(x.getMaToa().equalsIgnoreCase(ma)){
                return x;
            }
        }
        return null;
    }
    public static Phong timPhong(String ma){
        for(Phong x:dsPhong){
            if(x.getMaPhong().equalsIgnoreCase(ma)){
                return x;
            }
        }
        return null;
    }
    public static ThietBi timThietBi(String ma){
        for(ThietBi x:dsThietBi){
            if(x.getMaTB().equalsIgnoreCase(ma)){
                return x;
            }
        }
        return null;
    }
    public static SinhVien timSinhVien(String ma){
        for(SinhVien x:dsSinhVien){
            if(x.getMaSV().equalsIgnoreCase(ma)){
                return x;
            }
        }
        return null;
    }
    public static HopDong timHopDong(String ma){
        for(HopDong x:dsHopDong){
            if(x.getMaHD().equalsIgnoreCase(ma)){
                return x;
            }
        }
        return null;
    }
    public static NhanVien timNhanVien(String ma){
        for(NhanVien x:dsNhanVien){
            if(x.getMaNV().equalsIgnoreCase(ma)){
                return x;
            }
        }
        return null;
    }
    public static DichVu timDichVu(String ma){
        for(DichVu x:dsDichVu){
            if(x.getMaDV().equalsIgnoreCase(ma)){
                return x;
            }
        }
        return null;
    }
    public static DienNuoc timDienNuoc(String ma){
        for(DienNuoc x:dsDienNuoc){
            if(x.getMaDienNuoc().equalsIgnoreCase(ma)){
                return x;
            }
        }
        return null;
    }
    public static TaiKhoan timTaiKhoan(String ma){
        for(TaiKhoan x:dsTaiKhoan){
            if(x.getTenDangNhap().equalsIgnoreCase(ma)){
                return x;
            }
        }
        return null;
    }
    public static HoaDon timHoaDon(String ma){
        for(HoaDon x:dsHoaDon){
            if(x.getMaHD().equalsIgnoreCase(ma)){
                return x;
            }
        }
        return null;
    }
    public static ViPham timViPham(String ma){
        for(ViPham x:dsViPham){
            if(x.getMaVP().equalsIgnoreCase(ma)){
                return x;
            }
        }
        return null;
    }
    public static KhoanChi timKhoanChi(String ma){
        for(KhoanChi x:dsKhoanChi){
            if(x.getMaChi().equalsIgnoreCase(ma)){
                return x;
            }
        }
        return null;
    }
    public static YeuCauSuaChua timSuaChua(String ma){
        for(YeuCauSuaChua x:dsSuaChua){
            if(x.getMaYC().equalsIgnoreCase(ma)){
                return x;
            }
        }
        return null;
    }
    public static PhuongTien timPhuongTien(String ma){
        for(PhuongTien x:dsPhuongTien){
            if(x.getMaPT().equalsIgnoreCase(ma)){
                return x;
            }
        }
        return null;
    }
    public static DangKyDichVu timDangKyDV(String ma){
        for(DangKyDichVu x:dsDangKyDV){
            if(x.getMaDK().equalsIgnoreCase(ma)){
                return x;
            }
        }
        return null;
    }
    public static String maSinhVien(javax.swing.JComboBox<String> cbo){
        String ma=nhap((String)cbo.getEditor().getItem(),"Mã sinh viên");
        SinhVien sv=timSinhVien(ma);
        kiemTra(sv!=null,"Mã sinh viên không tồn tại.");
        return sv.getMaSV();
    }
    public static String phongNgay(String ma, LocalDate ngay){
        for(HopDong h:dsHopDong){
            if(h.getMaSV().equals(ma) && oTai(h,ngay)) return h.getMaPhong();
        }
        return "Chưa có phòng";
    }
    public static String kyHieuToa(String ten){
        return ten.trim().replaceFirst("(?iu)^(tòa|toà|toa)\\s+(nhà\\s+)?","").trim();
    }
    public static void kiemTraTenPhong(Phong p, ToaNha toa){
        String ten=p.getMaPhong(), kyhieu=kyHieuToa(toa.getTenToa());
        kiemTra(ten.length()<=50 && ten.regionMatches(true,0,kyhieu,0,kyhieu.length())
                && ten.substring(kyhieu.length()).matches("[0-9]+"),
                "Tên phòng phải bắt đầu bằng "+kyhieu+" và theo sau là số phòng, ví dụ "+kyhieu+"101.");
    }
    public static void kiemTraGioiTinh(SinhVien sv, ToaNha toa){
        kiemTra(sv.getGioiTinh().equalsIgnoreCase(toa.getGhiChu()),
                toa.getTenToa()+" chỉ dành cho sinh viên "+toa.getGhiChu()+".");
    }
    public static void kiemTraGioiTinhPhong(Phong p, ToaNha toa){
        for(HopDong h:dsHopDong){
            if(h.getMaPhong().equals(p.getMaPhong()) && HopDong.HIEU_LUC.equals(h.getTrangThai())){
                kiemTraGioiTinh(timSinhVien(h.getMaSV()),toa);
            }
        }
    }
    public static ToaNha timTheoTenToa(String ten){
        for(ToaNha t:dsToaNha){
            if(t.getTenToa().equalsIgnoreCase(ten)) return t;
        }
        return null;
    }
    public static boolean daTra(DangKyDichVu d, YearMonth tu, YearMonth den){
        if(d.getMaPhong().isEmpty()) return daTra(d.getMaSV(),tu,den);
        for(HoaDon hd:dsHoaDon){
            if(hd.getMaPhong().equals(d.getMaPhong()) && trongKy(hd.getThang(),tu,den)
                    && hd.getTrangThai().equals("Đã thanh toán")) return true;
        }
        return false;
    }
    public static void dangNhap(String ten, String mk){
        TrangChu.taiDuLieu();
        TaiKhoan tk=timTaiKhoan(ten.trim());
        kiemTra(tk!=null && MatKhau.dung(mk,tk.getMatKhau()), "Sai tên đăng nhập hoặc mật khẩu.");
        kiemTra(tk.getTrangThai().equals("Hoạt động"), "Tài khoản đã khóa.");
        nguoiDungHienTai=tk;
    }
    public static void dangXuat(){
        nguoiDungHienTai=null;
    }
    public static void kiemTraTaiKhoan(TaiKhoan x, TaiKhoan cu){
        kiemTra(x.getTenDangNhap().length()<=100,"Tên đăng nhập tối đa 100 ký tự.");
        kiemTra(x.getHoTen().length()<=150,"Họ tên tối đa 150 ký tự.");
        kiemTra(x.getTenDangNhap().matches("(?U)\\S+"), "Tên đăng nhập không được chứa khoảng trắng.");
        kiemTra(!x.getHoTen().isBlank(), "Nhập họ tên.");
        kiemTra(x.getMatKhau().length()>=6 && !x.getMatKhau().isBlank(), "Mật khẩu cần ít nhất 6 ký tự.");
        kiemTra(timTaiKhoan(x.getTenDangNhap())==cu, "Tên đăng nhập đã tồn tại.");
        if(cu!=null && x.getTrangThai().equals("Đã khóa")){
            choPhepKhoa(cu);
        }
    }
    public static void choPhepKhoa(TaiKhoan cu){
        kiemTra(cu!=nguoiDungHienTai, "Đang đăng nhập bằng tài khoản này.");
        for(TaiKhoan tk:dsTaiKhoan){
            if(tk!=cu && tk.getTrangThai().equals("Hoạt động")){
                return;
            }
        }
        throw new IllegalArgumentException("Phải còn một tài khoản hoạt động.");
    }
    public static boolean oTai(HopDong h, LocalDate ngay){
        if(ngay.isBefore(h.getNgayBatDau()) || ngay.isAfter(h.getNgayKetThuc())) return false;
        if(h.getNgayNgung()!=null) return ngay.isBefore(h.getNgayNgung());
        return HopDong.HIEU_LUC.equals(h.getTrangThai())
                || (HopDong.HET_HAN.equals(h.getTrangThai()) && h.getNgayKetThuc().isBefore(LocalDate.now()));
    }
    public static String phongHienTai(String sv){
        for(HopDong h:dsHopDong){
            if(h.getMaSV().equals(sv) && oTai(h, LocalDate.now())){
                return h.getMaPhong();
            }
        }
        return "";
    }
    public static int choTrong(Phong p, LocalDate ngay){
        if(!p.getTrangThai().equals("Hoạt động")){
            return 0;
        }
        int soCho=p.getSucChua();
        for(HopDong h:dsHopDong){
            if(h.getMaPhong().equals(p.getMaPhong()) && oTai(h, ngay)){
                soCho--;
            }
        }
        return soCho;
    }

    // Số người chỉ có thể tăng vào ngày bắt đầu một hợp đồng.
    public static void kiemTraPhong(Phong p){
        for(HopDong h:dsHopDong){
            if(!h.getMaPhong().equals(p.getMaPhong()) || !HopDong.HIEU_LUC.equals(h.getTrangThai())) continue;
            kiemTra(p.getTrangThai().equals("Hoạt động"), "Phòng còn hợp đồng.");
            LocalDate ngay=h.getNgayBatDau();
            if(ngay.isBefore(LocalDate.now())) ngay=LocalDate.now();
            kiemTra(choTrong(p,ngay)>=0, "Vượt sức chứa phòng vào "+ngay);
        }
    }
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
        for(HopDong h:dsHopDong){
            if(h==x) continue;
            // Nếu hai kỳ ở trùng nhau thì cả hai cùng có mặt vào ngày bắt đầu muộn hơn.
            LocalDate ngay=x.getNgayBatDau();
            if(h.getNgayBatDau().isAfter(ngay)) ngay=h.getNgayBatDau();
            if(!oTai(x,ngay) || !oTai(h,ngay)) continue;
            kiemTra(!x.getMaSV().equals(h.getMaSV()), "Sinh viên đã có hợp đồng "+h.getMaHD()+" vào "+ngay+".");
            if(p.getMaPhong().equals(h.getMaPhong()) && p.getTrangThai().equals("Hoạt động")){
                kiemTra(choTrong(p,ngay)>=0, "Vượt sức chứa phòng vào "+ngay);
            }
        }
    }
    public static String tinhTrangTB(String ma){
        String tt="Tốt";
        for(YeuCauSuaChua yc:dsSuaChua){
            if(!yc.getMaTB().equals(ma)){
                continue;
            }
            if(yc.getTrangThai().equals("Đang sửa")){
                return "Đang sửa";
            }
            if(yc.getTrangThai().equals("Chờ xử lý")){
                tt="Hỏng";
            }
        }
        return tt;
    }
    public static boolean trongKy(YearMonth ky, YearMonth tu, YearMonth den){
        return !ky.isBefore(tu) && !ky.isAfter(den);
    }
    public static String trangThaiKy(YearMonth tu, YearMonth den){
        if(YearMonth.now().isBefore(tu)){
            return "Chưa bắt đầu";
        }
        if(YearMonth.now().isAfter(den)){
            return "Đã kết thúc";
        }
        return "Đang sử dụng";
    }
    public static HoaDon hoaDonKy(String ma, YearMonth ky){
        for(HoaDon hd:dsHoaDon){
            if(hd.getMaPhong().equals(ma) && hd.getThang().equals(ky)){
                return hd;
            }
        }
        return null;
    }
    public static boolean coMat(HopDong h, YearMonth ky){
        LocalDate ngay=ky.atDay(1);
        if(ngay.isBefore(h.getNgayBatDau())) ngay=h.getNgayBatDau();
        return !ngay.isAfter(ky.atEndOfMonth()) && oTai(h,ngay);
    }
    public static boolean daTra(String sv, YearMonth tu, YearMonth den){
        for(HoaDon hd:dsHoaDon){
            if(!hd.getTrangThai().equals("Đã thanh toán") || !trongKy(hd.getThang(), tu, den)){
                continue;
            }
            for(HopDong h:dsHopDong){
                if(h.getMaPhong().equals(hd.getMaPhong()) && h.getMaSV().equals(sv) && coMat(h, hd.getThang())){
                    return true;
                }
            }
        }
        return false;
    }

    // Khi chuyển phòng trong tháng, phí theo sinh viên thuộc phòng ở đầu tiên.
    public static String phongTinhPhi(String sv, YearMonth ky){
        HopDong dau=null;
        for(HopDong h:dsHopDong){
            if(!sv.equals(h.getMaSV()) || !coMat(h, ky)){
                continue;
            }
            if(dau==null || h.getNgayBatDau().isBefore(dau.getNgayBatDau())){
                dau=h;
            }
        }
        return dau==null ? "" : dau.getMaPhong();
    }
    public static HoaDon lapHoaDon(String ma, String phong, YearMonth ky){
        kiemTra(!ky.isAfter(YearMonth.now()), "Không lập hóa đơn tương lai.");
        DienNuoc dn=null;
        for(DienNuoc d:dsDienNuoc){
            if(d.getMaPhong().equals(phong) && d.getThang().equals(ky)){
                dn=d;
            }
        }
        kiemTra(dn!=null, "Thiếu chỉ số điện nước "+phong+" tháng "+ky);
        ArrayList<String> sinhVien= new ArrayList<>();
        long phi=0;
        // Dịch vụ theo phòng chỉ tính một lần, kể cả khi phòng có nhiều sinh viên.
        for(DangKyDichVu d:dsDangKyDV){
            if(phong.equals(d.getMaPhong()) && trongKy(ky,d.getTuThang(),d.getDenThang())){
                phi=Math.addExact(phi,d.getDonGia());
            }
        }
        for(HopDong h:dsHopDong){
            String sv=h.getMaSV();
            if(!h.getMaPhong().equals(phong) || !coMat(h, ky) || sinhVien.contains(sv)){
                continue;
            }
            sinhVien.add(sv);
            if(!phong.equals(phongTinhPhi(sv, ky))){
                continue;
            }
            for(DangKyDichVu d:dsDangKyDV){
                if(sv.equals(d.getMaSV()) && trongKy(ky, d.getTuThang(), d.getDenThang())){
                    phi=Math.addExact(phi, d.getDonGia());
                }
            }
            for(PhuongTien xe:dsPhuongTien){
                if(sv.equals(xe.getMaSV()) && trongKy(ky, xe.getTuThang(), xe.getDenThang())){
                    phi=Math.addExact(phi, xe.getDonGia());
                }
            }
        }
        // Phòng đã trả hết chỗ vẫn có thể thanh toán hóa đơn đã lập.
        if(sinhVien.isEmpty()){
            HoaDon cu=timHoaDon(ma);
            kiemTra(cu!=null && phong.equals(cu.getMaPhong()) && ky.equals(cu.getThang()),
                    "Phòng "+phong+" thiếu hợp đồng tháng "+ky);
            return new HoaDon(ma,phong,ky,cu.getTienPhong(),cu.getTienDien(),cu.getTienNuoc(),cu.getTienDV(),cu.getTrangThai());
        }
        HoaDon hd= new HoaDon(ma, phong, ky, timPhong(phong).getGiaThang(),
                dn.tinhTienDien(), dn.tinhTienNuoc(), phi, "Chưa thanh toán");
        hd.tongTien();
        return hd;
    }

    // Chỉ cập nhật sau khi tất cả kỳ còn nợ đều tính được.
    public static void capNhatHoaDon(){
        ArrayList<HoaDon> moi= new ArrayList<>();
        for(HoaDon hd:dsHoaDon){
            if(hd.getTrangThai().equals("Đã thanh toán")){
                moi.add(hd);
            }
            else{
                moi.add(lapHoaDon(hd.getMaHD(), hd.getMaPhong(), hd.getThang()));
            }
        }
        for(int i=0;i<moi.size();i++){
            dsHoaDon.set(i, moi.get(i));
        }
    }
}
