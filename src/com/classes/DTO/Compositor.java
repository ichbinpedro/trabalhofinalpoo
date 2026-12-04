package com.classes.DTO;

public class Compositor {

	private int id;
	private String nome;

	public Compositor() {

	}

	public Compositor(int id) {
		setId(id);
	}

	public Compositor(String nome) {
		setNome(nome);
	}

	public Compositor(int id, String nome) {
		setId(id);
		setNome(nome);
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("Compositor [id=");
		builder.append(id);
		builder.append(", nome=");
		builder.append(nome);
		builder.append("]");
		return builder.toString();
	}
}
