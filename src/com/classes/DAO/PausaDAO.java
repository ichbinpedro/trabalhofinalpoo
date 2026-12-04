package com.classes.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.classes.DTO.Pausa;

public class PausaDAO {

	final String NOMEDATABELA = "pausa";

	public void inserir(Connection conn, Pausa pausa, int idCompasso, int sequencia) throws SQLException {
		String sql = "INSERT INTO " + NOMEDATABELA + " (id_compasso, sequencia, mao, duracao)"
				+ " VALUES (?, ?, ?, ?) RETURNING id;";
		PreparedStatement ps = conn.prepareStatement(sql);
		ps.setInt(1, idCompasso);
		ps.setInt(2, sequencia);
		ps.setInt(3, pausa.getMao());
		ps.setFloat(4, pausa.getDuracao());
		ResultSet rs = ps.executeQuery();
		if (rs.next()) {
			pausa.setId(rs.getInt(1));
		}
		rs.close();
		ps.close();
	}

	public Pausa montarPausa(ResultSet rs) throws SQLException {
		Pausa pausa = new Pausa(rs.getInt("mao"), rs.getFloat("duracao"), rs.getInt("divisions"));
		pausa.setId(rs.getInt("id"));
		return pausa;
	}
}
