package com.classes.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.classes.DTO.EnumNotas;
import com.classes.DTO.Nota;

public class NotaDAO {

	final String NOMEDATABELA = "nota";

	public void inserir(Connection conn, Nota nota, int idCompasso, int sequencia) throws SQLException {
		String sql = "INSERT INTO " + NOMEDATABELA + " (id_compasso, sequencia, nome, oitava, mao, duracao, acorde)"
				+ " VALUES (?, ?, ?::nome_nota, ?, ?, ?, ?) RETURNING id;";
		PreparedStatement ps = conn.prepareStatement(sql);
		ps.setInt(1, idCompasso);
		ps.setInt(2, sequencia);
		ps.setString(3, nota.getNota().toString());
		ps.setInt(4, nota.getOitava());
		ps.setInt(5, nota.getMao());
		ps.setFloat(6, nota.getDuracao());
		ps.setBoolean(7, nota.isAcorde());
		ResultSet rs = ps.executeQuery();
		if (rs.next()) {
			nota.setId(rs.getInt(1));
		}
		rs.close();
		ps.close();
	}

	public Nota montarNota(ResultSet rs) throws SQLException {
		Nota nota = new Nota(EnumNotas.valueOf(rs.getString("nome")), rs.getInt("oitava"), rs.getInt("mao"),
				rs.getFloat("duracao"), rs.getInt("divisions"));
		nota.setAcorde(rs.getBoolean("acorde"));
		nota.setId(rs.getInt("id"));
		return nota;
	}
}
