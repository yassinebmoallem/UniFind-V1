package tn.unifind.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

 
public final class Database {

    private Database() { }

    public static Connection getConnection() throws SQLException {
        String url = AppConfig.dbUrl();
         
        String driver = url.startsWith("jdbc:mysql:") ? "com.mysql.cj.jdbc.Driver" : "org.mariadb.jdbc.Driver";
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Pilote JDBC introuvable dans le classpath : " + driver, e);
        }
        return DriverManager.getConnection(url, AppConfig.dbUser(), AppConfig.dbPassword());
    }
}
