package com.classes.DTO;

public class Classificacao {

	final int MARGEM_MINIMA = 2;

	private int id;
	private Partitura partitura;
	private EnumCategoria categoria;
	private boolean virtuosa;
	private Caracteristicas caracteristicas;
	private int pontosAlegre;
	private int pontosTriste;
	private int pontosTerna;
	private int pontosDramatica;
	private int pontosMajestosa;

	public Classificacao(EnumCategoria categoria, boolean virtuosa, Caracteristicas caracteristicas) {
		setCategoria(categoria);
		setVirtuosa(virtuosa);
		setCaracteristicas(caracteristicas);
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public Partitura getPartitura() {
		return partitura;
	}

	public void setPartitura(Partitura partitura) {
		this.partitura = partitura;
	}

	public EnumCategoria getCategoria() {
		return categoria;
	}

	public void setCategoria(EnumCategoria categoria) {
		this.categoria = categoria;
	}

	public boolean isVirtuosa() {
		return virtuosa;
	}

	public void setVirtuosa(boolean virtuosa) {
		this.virtuosa = virtuosa;
	}

	public Caracteristicas getCaracteristicas() {
		return caracteristicas;
	}

	public void setCaracteristicas(Caracteristicas caracteristicas) {
		this.caracteristicas = caracteristicas;
	}

	public int getPontosAlegre() {
		return pontosAlegre;
	}

	public void setPontosAlegre(int pontosAlegre) {
		this.pontosAlegre = pontosAlegre;
	}

	public int getPontosTriste() {
		return pontosTriste;
	}

	public void setPontosTriste(int pontosTriste) {
		this.pontosTriste = pontosTriste;
	}

	public int getPontosTerna() {
		return pontosTerna;
	}

	public void setPontosTerna(int pontosTerna) {
		this.pontosTerna = pontosTerna;
	}

	public int getPontosDramatica() {
		return pontosDramatica;
	}

	public void setPontosDramatica(int pontosDramatica) {
		this.pontosDramatica = pontosDramatica;
	}

	public int getPontosMajestosa() {
		return pontosMajestosa;
	}

	public void setPontosMajestosa(int pontosMajestosa) {
		this.pontosMajestosa = pontosMajestosa;
	}

	public int getPontos(EnumCategoria categoria) {
		if (categoria == EnumCategoria.ALEGRE) {
			return pontosAlegre;
		}
		if (categoria == EnumCategoria.TRISTE) {
			return pontosTriste;
		}
		if (categoria == EnumCategoria.TERNA) {
			return pontosTerna;
		}
		if (categoria == EnumCategoria.DRAMATICA) {
			return pontosDramatica;
		}
		return pontosMajestosa;
	}

	public EnumCategoria getSegundaCategoria() {
		EnumCategoria segunda = null;
		for (EnumCategoria outra : EnumCategoria.values()) {
			if (outra == categoria) {
				continue;
			}
			if (segunda == null || getPontos(outra) > getPontos(segunda)) {
				segunda = outra;
			}
		}
		return segunda;
	}

	public boolean isIncerta() {
		return getPontos(categoria) - getPontos(getSegundaCategoria()) < MARGEM_MINIMA;
	}

	public String getResumo() {
		String resumo = "    Categoria: " + categoria;
		if (isIncerta()) {
			resumo += " (incerta, quase " + getSegundaCategoria() + ")";
		}
		if (virtuosa) {
			resumo += " (virtuosa)";
		}

		String modo = "nao informado";
		if (caracteristicas.getModoEscala() != null) {
			modo = caracteristicas.getModoEscala().toString();
		}
		resumo += "\n    modo " + modo + " | andamento " + caracteristicas.getAndamento() + " BPM | forca "
				+ caracteristicas.getForca() + " | notas por tempo " + caracteristicas.getNotasPorTempo();
		resumo += "\n    registro melodia " + caracteristicas.getRegistroMelodia() + " | registro baixo "
				+ caracteristicas.getRegistroBaixo() + " | intervalo " + caracteristicas.getIntervalo() + " semitons";
		return resumo;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("Classificacao [id=");
		builder.append(id);
		builder.append(", partitura=");
		if (partitura != null) {
			builder.append(partitura.getTitulo());
		}
		builder.append(", categoria=");
		builder.append(categoria);
		builder.append(", virtuosa=");
		builder.append(virtuosa);
		builder.append(", pontos: alegre=");
		builder.append(pontosAlegre);
		builder.append(", triste=");
		builder.append(pontosTriste);
		builder.append(", terna=");
		builder.append(pontosTerna);
		builder.append(", dramatica=");
		builder.append(pontosDramatica);
		builder.append(", majestosa=");
		builder.append(pontosMajestosa);
		builder.append(", ");
		builder.append(caracteristicas);
		builder.append("]");
		return builder.toString();
	}
}
