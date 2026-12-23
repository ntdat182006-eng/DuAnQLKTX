package btnhom;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class KetNoiCSDL {
    public static Connection ketNoi() throws SQLException{
        String url="jdbc:mysql://localhost:3306/duanqlktx", user="root", password="";

        // Có thể đổi cấu hình khi chạy thử trên cơ sở dữ liệu khác.
        if(System.getenv("KTX_DB_URL")!=null) url=System.getenv("KTX_DB_URL");
        if(System.getenv("KTX_DB_USER")!=null) user=System.getenv("KTX_DB_USER");
        if(System.getenv("KTX_DB_PASSWORD")!=null) password=System.getenv("KTX_DB_PASSWORD");
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(url,user,password);
        }catch(ClassNotFoundException e){
            throw new SQLException("Không tìm thấy thư viện MySQL Connector/J.",e);
        }
    }
}
