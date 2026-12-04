package com.classes.DAO;

import com.interfaces.IPersistencia;

public abstract class GenericDAO<T> implements IPersistencia<T> {

	private String nomeDaTabela = "";

	public String getNomeDaTabela() {
		return nomeDaTabela;
	}

	public void setNomeDaTabela(String nomeDaTabela) {
		this.nomeDaTabela = nomeDaTabela;
	}
}
