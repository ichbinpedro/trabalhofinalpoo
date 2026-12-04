package com.classes.DTO;

public abstract class ElementoMusical {

	private int id;
	private int mao;
	private float duracao;
	private int divisions;

	public ElementoMusical(int mao, float duracao, int divisions) {
		setMao(mao);
		setDuracao(duracao);
		setDivisions(divisions);
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getMao() {
		return mao;
	}

	public void setMao(int mao) {
		this.mao = mao;
	}

	public float getDuracao() {
		return duracao;
	}

	public void setDuracao(float duracao) {
		this.duracao = duracao;
	}

	public int getDivisions() {
		return divisions;
	}

	public void setDivisions(int divisions) {
		this.divisions = divisions;
	}

	public float getBeats() {
		return duracao / divisions;
	}

	public abstract ElementoMusical transpor(int deslocamento);
}
