package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySqlDBConexion {

	// Accede a las clases del mysqlconnectorXXXX.jar
	static {
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		}
	}

	// Metodo para crear conexiones
	public static Connection getConexion() {
		Connection salida = null;
		try {
			salida = DriverManager.getConnection(
					"jdbc:mysql://localhost:3306/redsocial?serverTimezone=America/Lima", 
					"root",
					"Luismiguel36");
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return salida;
	}

}