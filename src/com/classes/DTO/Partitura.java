package com.classes.DTO;

import java.util.ArrayList;
import java.util.List;

public class Partitura {

	private int id;
	private String titulo;
	private Compositor compositor;
	private List<Compasso> compassos = new ArrayList<Compasso>();

	public void addCompasso(Compasso compasso) {
		compassos.add(compasso);
	}

	public List<Compasso> getCompassos() {
		return compassos;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public Compositor getCompositor() {
		return compositor;
	}

	public void setCompositor(Compositor compositor) {
		this.compositor = compositor;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("Partitura [id=");
		builder.append(id);
		builder.append(", titulo=");
		builder.append(titulo);
		builder.append(", compositor=");
		builder.append(compositor);
		builder.append(", compassos=");
		builder.append(compassos);
		builder.append("]");
		return builder.toString();
	}
}
