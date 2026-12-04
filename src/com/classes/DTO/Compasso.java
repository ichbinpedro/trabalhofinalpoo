package com.classes.DTO;

import java.util.ArrayList;
import java.util.List;

public class Compasso {

	private int id;
	private List<ElementoMusical> elementos = new ArrayList<ElementoMusical>();
	private int divisions;
	private int acidentes;
	private EnumModoEscala modoEscala;
	private float andamento;
	private EnumForca forca;
	private int tempos;

	public Compasso(int divisions, int acidentes, EnumModoEscala modoEscala) {
		setDivisions(divisions);
		setAcidentes(acidentes);
		setModoEscala(modoEscala);
	}

	public void addElemento(ElementoMusical elemento) {
		elementos.add(elemento);
	}

	public List<ElementoMusical> getElementos() {
		return elementos;
	}

	public List<Nota> getNotas() {
		List<Nota> notas = new ArrayList<Nota>();
		for (ElementoMusical elemento : elementos) {
			if (elemento instanceof Nota) {
				notas.add((Nota) elemento);
			}
		}
		return notas;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getDivisions() {
		return divisions;
	}

	public void setDivisions(int divisions) {
		this.divisions = divisions;
	}

	public int getAcidentes() {
		return acidentes;
	}

	public void setAcidentes(int acidentes) {
		this.acidentes = acidentes;
	}

	public EnumModoEscala getModoEscala() {
		return modoEscala;
	}

	public void setModoEscala(EnumModoEscala modoEscala) {
		this.modoEscala = modoEscala;
	}

	public float getAndamento() {
		return andamento;
	}

	public void setAndamento(float andamento) {
		this.andamento = andamento;
	}

	public EnumForca getForca() {
		return forca;
	}

	public void setForca(EnumForca forca) {
		this.forca = forca;
	}

	public int getTempos() {
		return tempos;
	}

	public void setTempos(int tempos) {
		this.tempos = tempos;
	}

	public String getNotasEmTexto() {
		String texto = "";
		for (ElementoMusical elemento : elementos) {
			if (elemento instanceof Nota) {
				Nota nota = (Nota) elemento;
				texto += nota.getNota() + "" + nota.getOitava() + " ";
			} else {
				texto += "(pausa) ";
			}
		}
		return texto;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("Compasso [divisions=");
		builder.append(divisions);
		builder.append(", acidentes=");
		builder.append(acidentes);
		builder.append(", modoEscala=");
		builder.append(modoEscala);
		builder.append(", andamento=");
		builder.append(andamento);
		builder.append(", forca=");
		builder.append(forca);
		builder.append(", tempos=");
		builder.append(tempos);
		builder.append(", elementos=");
		builder.append(elementos);
		builder.append("]");
		return builder.toString();
	}
}
