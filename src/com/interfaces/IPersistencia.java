package com.interfaces;

import java.util.List;

public interface IPersistencia<T> {
	public boolean inserir(T t);
	public T procurarPorCodigo(T t);
	public T procurarPorDescricao(T t);
	public boolean existe(T t);
	public List<T> pesquisarTodos();
}
