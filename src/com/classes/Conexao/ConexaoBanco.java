package com.classes.Conexao;

import java.sql.Connection;
import java.sql.DriverManager;

public class ConexaoBanco {

	final static String NOME_DO_BANCO = "trabalhopoo";
	final static String USUARIO = "postgres";
	final static String SENHA = "admin";

	public static Connection conectar() {
		try {
			Class.forName("org.postgresql.Driver");
			String url = "jdbc:postgresql://localhost:5432/" + NOME_DO_BANCO;
			return DriverManager.getConnection(url, USUARIO, SENHA);
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}
}
