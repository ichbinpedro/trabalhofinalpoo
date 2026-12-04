package com.classes.DTO;

public class Pausa extends ElementoMusical {

	public Pausa(int mao, float duracao, int divisions) {
		super(mao, duracao, divisions);
	}

	@Override
	public Pausa transpor(int deslocamento) {
		return new Pausa(getMao(), getDuracao(), getDivisions());
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("Pausa [mao=");
		builder.append(getMao());
		builder.append(", duracao=");
		builder.append(getDuracao());
		builder.append(", beats=");
		builder.append(getBeats());
		builder.append("]");
		return builder.toString();
	}
}
