package com.classes.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.classes.Conexao.ConexaoBanco;
import com.classes.DTO.Compasso;
import com.classes.DTO.Compositor;
import com.classes.DTO.Partitura;
import com.interfaces.IPersistencia;

public class PartituraBancoDAO extends GenericDAO<Partitura> implements IPersistencia<Partitura> {

	public PartituraBancoDAO() {
		setNomeDaTabela("partitura");
	}

	public boolean inserir(Partitura partitura) {
		Connection conn = null;
		try {
			conn = ConexaoBanco.conectar();
			conn.setAutoCommit(false); 

			String sql = "INSERT INTO " + getNomeDaTabela() + " (titulo, id_compositor) VALUES (?, ?) RETURNING id;";
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, partitura.getTitulo());
			setIdCompositor(ps, 2, partitura.getCompositor());
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				partitura.setId(rs.getInt(1));
			}
			rs.close();
			ps.close();

			CompassoDAO compassoDAO = new CompassoDAO();
			List<Compasso> compassos = partitura.getCompassos();
			for (int i = 0; i < compassos.size(); i++) {
				compassoDAO.inserir(conn, compassos.get(i), partitura.getId(), i + 1);
			}

			conn.commit();
			conn.close();
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			partitura.setId(0);
			desfazer(conn);
			return false;
		}
	}
	
	public Partitura procurarPorCodigo(Partitura partitura) {
		return procurar("p.id = ?", partitura.getId(), null);
	}

	public Partitura procurarPorDescricao(Partitura partitura) {
		return procurar("p.titulo = ?", 0, partitura.getTitulo());
	}

	private Partitura procurar(String filtro, int id, String titulo) {
		try {
			Connection conn = ConexaoBanco.conectar();
			String sql = "SELECT p.id, p.titulo, c.id AS id_compositor, c.nome AS nome_compositor"
					+ " FROM " + getNomeDaTabela() + " p LEFT JOIN compositor c ON c.id = p.id_compositor"
					+ " WHERE " + filtro + " ORDER BY p.id LIMIT 1;";
			PreparedStatement ps = conn.prepareStatement(sql);
			if (titulo == null) {
				ps.setInt(1, id);
			} else {
				ps.setString(1, titulo);
			}
			ResultSet rs = ps.executeQuery();
			Partitura obj = null;
			if (rs.next()) {
				obj = montarPartitura(rs);
				CompassoDAO compassoDAO = new CompassoDAO();
				for (Compasso compasso : compassoDAO.pesquisarPorPartitura(conn, obj.getId())) {
					obj.addCompasso(compasso);
				}
			}
			rs.close();
			ps.close();
			conn.close();
			return obj;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	public boolean existe(Partitura partitura) {
		try {
			Connection conn = ConexaoBanco.conectar();
			PreparedStatement ps;
			if (partitura.getCompositor() == null) {
				String sql = "SELECT id FROM " + getNomeDaTabela() + " WHERE titulo = ? AND id_compositor IS NULL;";
				ps = conn.prepareStatement(sql);
				ps.setString(1, partitura.getTitulo());
			} else {
				String sql = "SELECT p.id FROM " + getNomeDaTabela() + " p JOIN compositor c ON c.id = p.id_compositor"
						+ " WHERE p.titulo = ? AND c.nome = ?;";
				ps = conn.prepareStatement(sql);
				ps.setString(1, partitura.getTitulo());
				ps.setString(2, partitura.getCompositor().getNome());
			}
			ResultSet rs = ps.executeQuery();
			boolean encontrou = rs.next();
			rs.close();
			ps.close();
			conn.close();
			return encontrou;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	public List<Partitura> pesquisarTodos() {
		try {
			Connection conn = ConexaoBanco.conectar();
			String sql = "SELECT p.id, p.titulo, c.id AS id_compositor, c.nome AS nome_compositor"
					+ " FROM " + getNomeDaTabela() + " p LEFT JOIN compositor c ON c.id = p.id_compositor"
					+ " ORDER BY p.id;";
			PreparedStatement ps = conn.prepareStatement(sql);
			ResultSet rs = ps.executeQuery();
			List<Partitura> listObj = montarLista(rs);
			rs.close();
			ps.close();
			conn.close();
			return listObj;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	public List<Partitura> montarLista(ResultSet rs) {
		List<Partitura> listObj = new ArrayList<Partitura>();
		try {
			while (rs.next()) {
				listObj.add(montarPartitura(rs));
			}
			return listObj;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	private Partitura montarPartitura(ResultSet rs) throws SQLException {
		Partitura obj = new Partitura();
		obj.setId(rs.getInt("id"));
		obj.setTitulo(rs.getString("titulo"));
		if (rs.getString("nome_compositor") != null) {
			obj.setCompositor(new Compositor(rs.getInt("id_compositor"), rs.getString("nome_compositor")));
		}
		return obj;
	}

	private void setIdCompositor(PreparedStatement ps, int posicao, Compositor compositor) throws SQLException {
		if (compositor == null) {
			ps.setNull(posicao, Types.INTEGER);
		} else {
			ps.setInt(posicao, compositor.getId());
		}
	}

	private void desfazer(Connection conn) {
		if (conn == null) {
			return;
		}
		try {
			conn.rollback();
			conn.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
