package com.classes.DTO;

public class Nota extends ElementoMusical {

	private EnumNotas nota;
	private int oitava;
	private boolean acorde;

	public Nota(EnumNotas nota, int oitava, int mao, float duracao, int divisions) {
		super(mao, duracao, divisions);
		setNota(nota);
		setOitava(oitava);
	}

	public EnumNotas getNota() {
		return nota;
	}

	public void setNota(EnumNotas nota) {
		this.nota = nota;
	}

	public int getOitava() {
		return oitava;
	}

	public void setOitava(int oitava) {
		this.oitava = oitava;
	}

	public boolean isAcorde() {
		return acorde;
	}

	public void setAcorde(boolean acorde) {
		this.acorde = acorde;
	}

	public int getAltura() {
		return oitava * 12 + nota.getSemitom();
	}

	@Override
	public Nota transpor(int deslocamento) {
		int[] notaTratada = processOctave(nota.getSemitom() + deslocamento, oitava);
		Nota notaTransposta = new Nota(EnumNotas.deSemitom(notaTratada[0]), notaTratada[1], getMao(), getDuracao(), getDivisions());
		notaTransposta.setAcorde(acorde);
		return notaTransposta;
	}

	public static int[] processOctave(int semiTom, int oitava) {
		while (semiTom > 11) {
			semiTom -= 12;
			oitava += 1;
		}
		while (semiTom < 0) {
			semiTom += 12;
			oitava -= 1;
		}
		return new int[] { semiTom, oitava };
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("Nota [nota=");
		builder.append(nota);
		builder.append(", oitava=");
		builder.append(oitava);
		builder.append(", acorde=");
		builder.append(acorde);
		builder.append(", mao=");
		builder.append(getMao());
		builder.append(", duracao=");
		builder.append(getDuracao());
		builder.append(", beats=");
		builder.append(getBeats());
		builder.append("]");
		return builder.toString();
	}
}
