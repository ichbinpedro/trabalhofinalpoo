package com.classes.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.classes.DTO.Compasso;
import com.classes.DTO.ElementoMusical;
import com.classes.DTO.Nota;
import com.classes.DTO.Pausa;

public class ElementoMusicalDAO {

	public List<ElementoMusical> pesquisarPorCompasso(Connection conn, int idCompasso) throws SQLException {
		String sql = "SELECT 'NOTA' AS tipo, n.id, n.sequencia, n.nome::text AS nome, n.oitava, n.mao, n.duracao, n.acorde, c.divisions"
				+ " FROM nota n JOIN compasso c ON c.id = n.id_compasso WHERE n.id_compasso = ?"
				+ " UNION ALL"
				+ " SELECT 'PAUSA', p.id, p.sequencia, NULL, NULL, p.mao, p.duracao, NULL, c.divisions"
				+ " FROM pausa p JOIN compasso c ON c.id = p.id_compasso WHERE p.id_compasso = ?"
				+ " ORDER BY sequencia;";
		PreparedStatement ps = conn.prepareStatement(sql);
		ps.setInt(1, idCompasso);
		ps.setInt(2, idCompasso);
		ResultSet rs = ps.executeQuery();

		NotaDAO notaDAO = new NotaDAO();
		PausaDAO pausaDAO = new PausaDAO();
		List<ElementoMusical> listObj = new ArrayList<ElementoMusical>();
		while (rs.next()) {
			if (rs.getString("tipo").equals("NOTA")) {
				listObj.add(notaDAO.montarNota(rs));
			} else {
				listObj.add(pausaDAO.montarPausa(rs));
			}
		}
		rs.close();
		ps.close();
		return listObj;
	}

	public void inserirTodos(Connection conn, Compasso compasso) throws SQLException {
		NotaDAO notaDAO = new NotaDAO();
		PausaDAO pausaDAO = new PausaDAO();
		List<ElementoMusical> elementos = compasso.getElementos();
		for (int i = 0; i < elementos.size(); i++) {
			ElementoMusical elemento = elementos.get(i);
			if (elemento instanceof Nota) {
				notaDAO.inserir(conn, (Nota) elemento, compasso.getId(), i + 1);
			} else {
				pausaDAO.inserir(conn, (Pausa) elemento, compasso.getId(), i + 1);
			}
		}
	}
}
