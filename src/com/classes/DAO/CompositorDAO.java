package com.classes.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.classes.Conexao.ConexaoBanco;
import com.classes.DTO.Compositor;
import com.interfaces.IPersistencia;

public class CompositorDAO extends GenericDAO<Compositor> implements IPersistencia<Compositor> {

	public CompositorDAO() {
		setNomeDaTabela("compositor");
	}

	public boolean inserir(Compositor compositor) {
		try {
			Connection conn = ConexaoBanco.conectar();
			String sql = "INSERT INTO " + getNomeDaTabela() + " (nome) VALUES (?) RETURNING id;";
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, compositor.getNome());
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				compositor.setId(rs.getInt(1));
			}
			rs.close();
			ps.close();
			conn.close();
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	public Compositor procurarPorCodigo(Compositor compositor) {
		try {
			Connection conn = ConexaoBanco.conectar();
			String sql = "SELECT * FROM " + getNomeDaTabela() + " WHERE id = ?;";
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setInt(1, compositor.getId());
			ResultSet rs = ps.executeQuery();
			Compositor obj = null;
			if (rs.next()) {
				obj = new Compositor(rs.getInt("id"), rs.getString("nome"));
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

	public Compositor procurarPorDescricao(Compositor compositor) {
		try {
			Connection conn = ConexaoBanco.conectar();
			String sql = "SELECT * FROM " + getNomeDaTabela() + " WHERE nome = ?;";
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, compositor.getNome());
			ResultSet rs = ps.executeQuery();
			Compositor obj = null;
			if (rs.next()) {
				obj = new Compositor(rs.getInt("id"), rs.getString("nome"));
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

	public boolean existe(Compositor compositor) {
		return procurarPorDescricao(compositor) != null;
	}

	public List<Compositor> pesquisarTodos() {
		try {
			Connection conn = ConexaoBanco.conectar();
			String sql = "SELECT * FROM " + getNomeDaTabela() + " ORDER BY id;";
			PreparedStatement ps = conn.prepareStatement(sql);
			ResultSet rs = ps.executeQuery();
			List<Compositor> listObj = montarLista(rs);
			rs.close();
			ps.close();
			conn.close();
			return listObj;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	public List<Compositor> montarLista(ResultSet rs) {
		List<Compositor> listObj = new ArrayList<Compositor>();
		try {
			while (rs.next()) {
				listObj.add(new Compositor(rs.getInt("id"), rs.getString("nome")));
			}
			return listObj;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}
}
