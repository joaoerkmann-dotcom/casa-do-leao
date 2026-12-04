package connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {
	private static final String URL = "jdbc:mysql://localhost:3306/casa_do_leao?useTimezone=true&serverTimezone=America/Sao_Paulo";
	private static final String USER = "root";
	// Defina sua senha aqui ou via variável de ambiente DB_PASS
	private static final String SENHA_PADRAO = "1234";

	/**
	 * Abre uma conexão JDBC usando DB_PASS do ambiente ou a senha padrão
	 * configurada.
	 */
	public static Connection conectar() throws SQLException {
		String envSenha = System.getenv("DB_PASS");
		String senha = (envSenha != null && !envSenha.isEmpty()) ? envSenha : SENHA_PADRAO;
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			return DriverManager.getConnection(URL, USER, senha);
		} catch (ClassNotFoundException e) {
			throw new SQLException("Driver JDBC do MySQL não encontrado no Build Path.", e);
		}
	}
}