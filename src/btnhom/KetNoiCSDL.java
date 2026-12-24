package btnhom;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class KetNoiCSDL {
    public static Connection ketNoi() throws SQLException{
        String url="jdbc:mysql://localhost:3306/duanqlktx";
        String user="root";
        String password="";
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn=DriverManager.getConnection(url,user,password);
            return conn;
        }catch(ClassNotFoundException e){
            throw new SQLException("Không tìm thấy thư viện MySQL Connector/J.",e);
        }
    }

    @FunctionalInterface
    public interface DocDong<T>{
        T doc(ResultSet rs) throws SQLException;
    }

    public static <T> List<T> truyVan(String sql, DocDong<T> docDong, Object... thamSo){
        try(Connection conn=ketNoi()){
            return truyVan(conn, sql, docDong, thamSo);
        }catch(SQLException ex){
            throw new IllegalArgumentException("Không đọc được dữ liệu MySQL. "+ex.getMessage(),ex);
        }
    }

    // Dùng cùng kết nối khi cần đọc các thay đổi chưa commit.
    public static <T> List<T> truyVan(Connection conn, String sql, DocDong<T> docDong,
            Object... thamSo) throws SQLException{
        try(PreparedStatement p=conn.prepareStatement(sql)){
            for(int i=0;i<thamSo.length;i++) p.setObject(i+1,thamSo[i]);
            try(ResultSet rs=p.executeQuery()){
                List<T> ketQua=new ArrayList<>();
                while(rs.next()) ketQua.add(docDong.doc(rs));
                return ketQua;
            }
        }
    }

    public static <T> T timMot(String sql, DocDong<T> docDong, Object... thamSo){
        List<T> ketQua=truyVan(sql,docDong,thamSo);
        return ketQua.isEmpty() ? null : ketQua.get(0);
    }
}
