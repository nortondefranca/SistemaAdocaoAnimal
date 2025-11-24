package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {

    private static final String URL = "jdbc:mysql://localhost:3306/sistema_adocao?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";          // ajuste se usar outro usuário
    private static final String PASSWORD = "root";    // ajuste com a sua senha

    public static Connection getConnection() throws SQLException {
        // Em JDBC moderno, o Driver é carregado automaticamente se o JAR estiver no classpath.
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
