package com.classes.BO;

import java.util.List;

import com.interfaces.IPersistencia;

public class GenericBO<T> implements IPersistencia<T> {

	private IPersistencia<T> p;

	public GenericBO(IPersistencia<T> p) {
		this.p = p;
	}

	public boolean inserir(T t) {
		if (existe(t) != true) {
			return p.inserir(t);
		}
		return false;
	}

	public T procurarPorCodigo(T t) {
		return p.procurarPorCodigo(t);
	}

	public T procurarPorDescricao(T t) {
		return p.procurarPorDescricao(t);
	}

	public boolean existe(T t) {
		return p.existe(t);
	}

	public List<T> pesquisarTodos() {
		return p.pesquisarTodos();
	}
}
