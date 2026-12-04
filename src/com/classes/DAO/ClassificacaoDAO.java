package com.classes.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.classes.Conexao.ConexaoBanco;
import com.classes.DTO.Caracteristicas;
import com.classes.DTO.Classificacao;
import com.classes.DTO.EnumCategoria;
import com.classes.DTO.EnumModoEscala;
import com.classes.DTO.Partitura;
import com.interfaces.IPersistencia;

public class ClassificacaoDAO extends GenericDAO<Classificacao> implements IPersistencia<Classificacao> {

	final String SELECT = "SELECT c.*, p.titulo FROM classificacao c JOIN partitura p ON p.id = c.id_partitura";

	public ClassificacaoDAO() {
		setNomeDaTabela("classificacao");
	}

	public boolean inserir(Classificacao classificacao) {
		try {
			Connection conn = ConexaoBanco.conectar();
			String sql = "INSERT INTO " + getNomeDaTabela()
					+ " (id_partitura, categoria, virtuosa, pontos_alegre, pontos_triste, pontos_terna,"
					+ " pontos_dramatica, pontos_majestosa, modo_escala, andamento, forca, notas_por_tempo,"
					+ " registro_melodia, registro_baixo, intervalo)"
					+ " VALUES (?, ?::tipo_categoria, ?, ?, ?, ?, ?, ?, ?::tipo_modo_escala, ?, ?, ?, ?, ?, ?) RETURNING id;";
			PreparedStatement ps = conn.prepareStatement(sql);
			preencherCampos(ps, classificacao);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				classificacao.setId(rs.getInt(1));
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

	public Classificacao procurarPorCodigo(Classificacao classificacao) {
		try {
			Connection conn = ConexaoBanco.conectar();
			String sql = SELECT + " WHERE c.id = ?;";
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setInt(1, classificacao.getId());
			ResultSet rs = ps.executeQuery();
			Classificacao obj = null;
			if (rs.next()) {
				obj = montarClassificacao(rs);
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

	public Classificacao procurarPorDescricao(Classificacao classificacao) {
		try {
			Connection conn = ConexaoBanco.conectar();
			String sql = SELECT + " WHERE c.categoria = ?::tipo_categoria ORDER BY c.id LIMIT 1;";
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, classificacao.getCategoria().toString());
			ResultSet rs = ps.executeQuery();
			Classificacao obj = null;
			if (rs.next()) {
				obj = montarClassificacao(rs);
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

	public boolean existe(Classificacao classificacao) {
		if (classificacao.getId() == 0) {
			return false;
		}
		return procurarPorCodigo(classificacao) != null;
	}

	public List<Classificacao> pesquisarTodos() {
		try {
			Connection conn = ConexaoBanco.conectar();
			String sql = SELECT + " ORDER BY c.id;";
			PreparedStatement ps = conn.prepareStatement(sql);
			ResultSet rs = ps.executeQuery();
			List<Classificacao> listObj = montarLista(rs);
			rs.close();
			ps.close();
			conn.close();
			return listObj;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	private void preencherCampos(PreparedStatement ps, Classificacao classificacao) throws SQLException {
		Caracteristicas c = classificacao.getCaracteristicas();
		ps.setInt(1, classificacao.getPartitura().getId());
		ps.setString(2, classificacao.getCategoria().toString());
		ps.setBoolean(3, classificacao.isVirtuosa());
		ps.setInt(4, classificacao.getPontosAlegre());
		ps.setInt(5, classificacao.getPontosTriste());
		ps.setInt(6, classificacao.getPontosTerna());
		ps.setInt(7, classificacao.getPontosDramatica());
		ps.setInt(8, classificacao.getPontosMajestosa());
		if (c.getModoEscala() == null) {
			ps.setNull(9, Types.VARCHAR);
		} else {
			ps.setString(9, c.getModoEscala().toString());
		}
		ps.setFloat(10, c.getAndamento());
		ps.setFloat(11, c.getForca());
		ps.setFloat(12, c.getNotasPorTempo());
		ps.setFloat(13, c.getRegistroMelodia());
		ps.setFloat(14, c.getRegistroBaixo());
		ps.setFloat(15, c.getIntervalo());
	}

	public List<Classificacao> montarLista(ResultSet rs) {
		List<Classificacao> listObj = new ArrayList<Classificacao>();
		try {
			while (rs.next()) {
				listObj.add(montarClassificacao(rs));
			}
			return listObj;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	private Classificacao montarClassificacao(ResultSet rs) throws SQLException {
		EnumModoEscala modoEscala = null;
		if (rs.getString("modo_escala") != null) {
			modoEscala = EnumModoEscala.valueOf(rs.getString("modo_escala"));
		}
		Caracteristicas caracteristicas = new Caracteristicas(modoEscala, rs.getFloat("andamento"), rs.getFloat("forca"),
				rs.getFloat("notas_por_tempo"), rs.getFloat("registro_melodia"), rs.getFloat("registro_baixo"),
				rs.getFloat("intervalo"));

		Classificacao obj = new Classificacao(EnumCategoria.valueOf(rs.getString("categoria")),
				rs.getBoolean("virtuosa"), caracteristicas);
		obj.setId(rs.getInt("id"));
		obj.setPontosAlegre(rs.getInt("pontos_alegre"));
		obj.setPontosTriste(rs.getInt("pontos_triste"));
		obj.setPontosTerna(rs.getInt("pontos_terna"));
		obj.setPontosDramatica(rs.getInt("pontos_dramatica"));
		obj.setPontosMajestosa(rs.getInt("pontos_majestosa"));

		Partitura partitura = new Partitura();
		partitura.setId(rs.getInt("id_partitura"));
		partitura.setTitulo(rs.getString("titulo"));
		obj.setPartitura(partitura);
		return obj;
	}
}
