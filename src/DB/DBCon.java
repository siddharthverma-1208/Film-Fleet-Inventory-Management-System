//Code for Database Connection
package DB;

import java.sql.*;

/**
 *
 * @author siddharth
 */
public class DBCon {
    public Statement stmt = null;
    public PreparedStatement pstmt = null;
    public Connection con = null;
    public ResultSet rst = null;
    public DBCon(){
        try{
            Class.forName("com.mysql.jdbc.Driver");
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/film_fleet","root","root@123");
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }
}
