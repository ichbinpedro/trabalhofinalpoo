package com.classes.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.classes.DTO.Compasso;
import com.classes.DTO.ElementoMusical;
import com.classes.DTO.EnumForca;
import com.classes.DTO.EnumModoEscala;

public class CompassoDAO {

	final String NOMEDATABELA = "compasso";

	public void inserir(Connection conn, Compasso compasso, int idPartitura, int sequencia) throws SQLException {
		String sql = "INSERT INTO " + NOMEDATABELA + " (divisions, acidentes, modo_escala, andamento, forca, tempos,"
				+ " id_partitura, sequencia)"
				+ " VALUES (?, ?, ?::tipo_modo_escala, ?, ?::tipo_forca, ?, ?, ?) RETURNING id;";
		PreparedStatement ps = conn.prepareStatement(sql);
		ps.setInt(1, compasso.getDivisions());
		ps.setInt(2, compasso.getAcidentes());
		if (compasso.getModoEscala() == null) {
			ps.setNull(3, Types.VARCHAR);
		} else {
			ps.setString(3, compasso.getModoEscala().toString());
		}
		ps.setFloat(4, compasso.getAndamento());
		ps.setString(5, compasso.getForca().toString());
		ps.setInt(6, compasso.getTempos());
		ps.setInt(7, idPartitura);
		ps.setInt(8, sequencia);
		ResultSet rs = ps.executeQuery();
		if (rs.next()) {
			compasso.setId(rs.getInt(1));
		}
		rs.close();
		ps.close();

		ElementoMusicalDAO elementoMusicalDAO = new ElementoMusicalDAO();
		elementoMusicalDAO.inserirTodos(conn, compasso);
	}

	public List<Compasso> pesquisarPorPartitura(Connection conn, int idPartitura) throws SQLException {
		String sql = "SELECT * FROM " + NOMEDATABELA + " WHERE id_partitura = ? ORDER BY sequencia;";
		PreparedStatement ps = conn.prepareStatement(sql);
		ps.setInt(1, idPartitura);
		ResultSet rs = ps.executeQuery();
		List<Compasso> listObj = montarLista(conn, rs);
		rs.close();
		ps.close();
		return listObj;
	}

	public List<Compasso> montarLista(Connection conn, ResultSet rs) throws SQLException {
		List<Compasso> listObj = new ArrayList<Compasso>();
		ElementoMusicalDAO elementoMusicalDAO = new ElementoMusicalDAO();
		while (rs.next()) {
			EnumModoEscala modoEscala = null;
			if (rs.getString("modo_escala") != null) {
				modoEscala = EnumModoEscala.valueOf(rs.getString("modo_escala"));
			}
			Compasso compasso = new Compasso(rs.getInt("divisions"), rs.getInt("acidentes"), modoEscala);
			compasso.setId(rs.getInt("id"));
			compasso.setAndamento(rs.getFloat("andamento"));
			compasso.setForca(EnumForca.valueOf(rs.getString("forca")));
			compasso.setTempos(rs.getInt("tempos"));
			for (ElementoMusical elemento : elementoMusicalDAO.pesquisarPorCompasso(conn, compasso.getId())) {
				compasso.addElemento(elemento);
			}
			listObj.add(compasso);
		}
		return listObj;
	}
}