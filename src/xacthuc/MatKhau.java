package xacthuc;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class MatKhau {
    private static final int SO_LAN=600000;

    private static byte[] taoKhoa(String mk, byte[] muoi){
        PBEKeySpec spec= new PBEKeySpec(mk.toCharArray(),muoi,SO_LAN,256);
        try{
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        }catch(GeneralSecurityException ex){
            throw new IllegalArgumentException("Không thể xử lý mật khẩu.",ex);
        }finally{
            spec.clearPassword();
        }
    }

    public static String bam(String mk){
        byte[] muoi=new byte[16];
        new SecureRandom().nextBytes(muoi);
        Base64.Encoder enc=Base64.getEncoder();
        return "pbkdf2-sha256:600000:"+enc.encodeToString(muoi)+":"+enc.encodeToString(taoKhoa(mk,muoi));
    }

    public static boolean dung(String mk,String daBam){
        String[] a=daBam.split(":");
        if(a.length!=4 || !a[0].equals("pbkdf2-sha256") || !a[1].equals("600000")) return false;
        try{
            byte[] muoi=Base64.getDecoder().decode(a[2]);
            return MessageDigest.isEqual(Base64.getDecoder().decode(a[3]),taoKhoa(mk,muoi));
        }catch(IllegalArgumentException ex){
            return false;
        }
    }
}
