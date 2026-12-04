package com.classes.BO;

import java.util.ArrayList;
import java.util.List;

import com.classes.DAO.PartituraBancoDAO;
import com.classes.DTO.Classificacao;
import com.classes.DTO.Partitura;
import com.interfaces.IPersistencia;

public class ClassificacaoBO extends GenericBO<Classificacao> {

	public ClassificacaoBO(IPersistencia<Classificacao> p) {
		super(p);
	}

	@Override
	public boolean inserir(Classificacao classificacao) {
		if (classificacao.getPartitura() == null || classificacao.getPartitura().getId() == 0) {
			return false;
		}
		return super.inserir(classificacao);
	}

	public Classificacao salvarMusica(String caminho) {
		PartituraBO partituraBO = new PartituraBO(new PartituraBancoDAO());
		Partitura partitura = partituraBO.parsePartitura(caminho);
		if (partitura == null || !partituraBO.inserir(partitura)) {
			return null;
		}
		ClassificadorBO classificadorBO = new ClassificadorBO();
		Classificacao classificacao = classificadorBO.classificar(partitura);
		if (!inserir(classificacao)) {
			return null;
		}
		return classificacao;
	}

	public List<Classificacao> pesquisarPorPartitura(Partitura partitura) {
		List<Classificacao> resultado = new ArrayList<Classificacao>();
		List<Classificacao> todas = pesquisarTodos();
		if (todas == null) {
			return resultado;
		}
		for (Classificacao classificacao : todas) {
			if (classificacao.getPartitura().getId() == partitura.getId()) {
				resultado.add(classificacao);
			}
		}
		return resultado;
	}
}
