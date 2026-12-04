package com.classes.DTO;

public class Caracteristicas {

	private EnumModoEscala modoEscala;
	private float andamento; 
	private float forca;
	private float notasPorTempo;
	private float registroMelodia;
	private float registroBaixo;
	private float intervalo;

	public Caracteristicas(EnumModoEscala modoEscala, float andamento, float forca, float notasPorTempo,float registroMelodia, float registroBaixo, float intervalo) {
		setModoEscala(modoEscala);
		setAndamento(andamento);
		setForca(forca);
		setNotasPorTempo(notasPorTempo);
		setRegistroMelodia(registroMelodia);
		setRegistroBaixo(registroBaixo);
		setIntervalo(intervalo);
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

	public float getForca() {
		return forca;
	}

	public void setForca(float forca) {
		this.forca = forca;
	}

	public float getNotasPorTempo() {
		return notasPorTempo;
	}

	public void setNotasPorTempo(float notasPorTempo) {
		this.notasPorTempo = notasPorTempo;
	}

	public float getRegistroMelodia() {
		return registroMelodia;
	}

	public void setRegistroMelodia(float registroMelodia) {
		this.registroMelodia = registroMelodia;
	}

	public float getRegistroBaixo() {
		return registroBaixo;
	}

	public void setRegistroBaixo(float registroBaixo) {
		this.registroBaixo = registroBaixo;
	}

	public float getIntervalo() {
		return intervalo;
	}

	public void setIntervalo(float intervalo) {
		this.intervalo = intervalo;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("Caracteristicas [modoEscala=");
		builder.append(modoEscala);
		builder.append(", andamento=");
		builder.append(andamento);
		builder.append(", forca=");
		builder.append(forca);
		builder.append(", notasPorTempo=");
		builder.append(notasPorTempo);
		builder.append(", registroMelodia=");
		builder.append(registroMelodia);
		builder.append(", registroBaixo=");
		builder.append(registroBaixo);
		builder.append(", intervalo=");
		builder.append(intervalo);
		builder.append("]");
		return builder.toString();
	}
}
