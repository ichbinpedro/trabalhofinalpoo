package com.classes.BO;

import com.classes.DAO.PartituraBancoDAO;
import com.classes.DTO.Caracteristicas;
import com.classes.DTO.Classificacao;
import com.classes.DTO.EnumCategoria;
import com.classes.DTO.EnumModoEscala;
import com.classes.DTO.Partitura;

public class ClassificadorBO {

	final float ANDAMENTO_LENTO = 80;
	final float ANDAMENTO_RAPIDO = 120;
	final float FORCA_FRACA = 4.5f;
	final float FORCA_FORTE = 5.5f;
	final float REGISTRO_MELODIA_AGUDO = 62;
	final float REGISTRO_BAIXO_GRAVE = 40;
	final float INTERVALO_PEQUENO = 3;
	final float INTERVALO_GRANDE = 5;
	final float NOTAS_POR_TEMPO_VIRTUOSA = 5;

	public Classificacao classificar(Partitura partitura) {
		Caracteristicas caracteristicas = extrairCaracteristicas(partitura);
		Classificacao classificacao = classificar(caracteristicas);
		classificacao.setPartitura(partitura);
		return classificacao;
	}

	public Caracteristicas extrairCaracteristicas(Partitura partitura) {
		PartituraBO partituraBO = new PartituraBO(new PartituraBancoDAO());
		return new Caracteristicas(
				partituraBO.parseModoEscala(partitura),
				partituraBO.calcAndamentoMedio(partitura),
				partituraBO.calcForcaMedia(partitura),
				partituraBO.calcMediaNotasPorTempo(partitura),
				partituraBO.calcRegistroMelodia(partitura),
				partituraBO.calcRegistroBaixo(partitura),
				partituraBO.calcIntervaloMedio(partitura));
	}

	public Classificacao classificar(Caracteristicas c) {
		int pontosAlegre = 0;
		int pontosTriste = 0;
		int pontosTerna = 0;
		int pontosDramatica = 0;
		int pontosMajestosa = 0;

		if (c.getModoEscala() == EnumModoEscala.MAIOR) {
			pontosAlegre += 2;
			pontosTerna += 2;
			pontosMajestosa += 2;
		} else if (c.getModoEscala() == EnumModoEscala.MENOR) {
			pontosTriste += 2;
			pontosDramatica += 2;
		}

		if (c.getAndamento() > ANDAMENTO_RAPIDO) {
			pontosAlegre += 2;
			pontosDramatica += 1;
		} else if (c.getAndamento() < ANDAMENTO_LENTO) {
			pontosTriste += 2;
			pontosTerna += 1;
			pontosMajestosa += 1;
		} else {
			pontosTerna += 1;
			pontosMajestosa += 1;
		}

		if (c.getForca() > FORCA_FORTE) {
			pontosAlegre += 1;
			pontosDramatica += 2;
			pontosMajestosa += 2;
		} else if (c.getForca() < FORCA_FRACA) {
			pontosTriste += 1;
			pontosTerna += 2;
		}

		if (c.getRegistroMelodia() > REGISTRO_MELODIA_AGUDO) {
			pontosAlegre += 1;
			pontosTerna += 1;
		}

		if (c.getRegistroBaixo() < REGISTRO_BAIXO_GRAVE) {
			pontosTriste += 1;
			pontosDramatica += 1;
			pontosMajestosa += 1;
		}

		if (c.getIntervalo() > INTERVALO_GRANDE) {
			pontosDramatica += 1;
			pontosMajestosa += 1;
		} else if (c.getIntervalo() < INTERVALO_PEQUENO) {
			pontosTriste += 1;
			pontosTerna += 1;
		}

		EnumCategoria categoria = EnumCategoria.ALEGRE;
		int maiorPontuacao = pontosAlegre;
		if (pontosTriste > maiorPontuacao) {
			categoria = EnumCategoria.TRISTE;
			maiorPontuacao = pontosTriste;
		}
		if (pontosTerna > maiorPontuacao) {
			categoria = EnumCategoria.TERNA;
			maiorPontuacao = pontosTerna;
		}
		if (pontosDramatica > maiorPontuacao) {
			categoria = EnumCategoria.DRAMATICA;
			maiorPontuacao = pontosDramatica;
		}
		if (pontosMajestosa > maiorPontuacao) {
			categoria = EnumCategoria.MAJESTOSA;
			maiorPontuacao = pontosMajestosa;
		}

		boolean virtuosa = c.getNotasPorTempo() > NOTAS_POR_TEMPO_VIRTUOSA;

		Classificacao classificacao = new Classificacao(categoria, virtuosa, c);
		classificacao.setPontosAlegre(pontosAlegre);
		classificacao.setPontosTriste(pontosTriste);
		classificacao.setPontosTerna(pontosTerna);
		classificacao.setPontosDramatica(pontosDramatica);
		classificacao.setPontosMajestosa(pontosMajestosa);
		return classificacao;
	}
}
