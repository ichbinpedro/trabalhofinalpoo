package com.classes.BO;

import java.io.File;
import java.util.List;

import com.classes.DAO.CompositorDAO;
import com.classes.DAO.LerArquivoDAO;
import com.classes.DAO.PartituraDAO;
import com.classes.DTO.Compasso;
import com.classes.DTO.Compositor;
import com.classes.DTO.ElementoMusical;
import com.classes.DTO.EnumEscala;
import com.classes.DTO.EnumModoEscala;
import com.classes.DTO.Nota;
import com.classes.DTO.Partitura;
import com.interfaces.IPersistencia;

public class PartituraBO extends GenericBO<Partitura> {

	public PartituraBO(IPersistencia<Partitura> p) {
		super(p);
	}

	public Partitura parsePartitura(String caminho) {
		PartituraDAO partituraDAO = new PartituraDAO();
		return partituraDAO.parsePartitura(caminho);
	}

	public List<File> listarArquivosXml() {
		return LerArquivoDAO.listarArquivos();
	}

	public boolean inserir(Partitura partitura) {
		if (existe(partitura)) {
			return false;
		}

		if (partitura.getCompositor() != null) {
			CompositorBO compositorBO = new CompositorBO(new CompositorDAO());
			Compositor compositorSalvo = compositorBO.procurarPorDescricao(partitura.getCompositor());
			if (compositorSalvo == null) {
				if (!compositorBO.inserir(partitura.getCompositor())) {
					return false;
				}
			} else {
				partitura.setCompositor(compositorSalvo);
			}
		}

		return super.inserir(partitura);
	}

	public float calcMediaNotasPorTempo(Partitura partitura) {
		int qtdNotas = 0;
		int qtdTempos = 0;
		for (Compasso compasso : partitura.getCompassos()) {
			for (Nota nota : compasso.getNotas()) {
				if (!nota.isAcorde()) {
					qtdNotas++;
				}
			}
			qtdTempos += compasso.getTempos();
		}
		if (qtdTempos == 0) {
			return 0;
		}
		return (float) qtdNotas / qtdTempos;
	}

	public float calcAndamentoMedio(Partitura partitura) {
		if (partitura.getCompassos().isEmpty()) {
			return 0;
		}
		float soma = 0;
		for (Compasso compasso : partitura.getCompassos()) {
			soma += compasso.getAndamento();
		}
		return soma / partitura.getCompassos().size();
	}

	public float calcForcaMedia(Partitura partitura) {
		if (partitura.getCompassos().isEmpty()) {
			return 0;
		}
		float soma = 0;
		for (Compasso compasso : partitura.getCompassos()) {
			soma += compasso.getForca().getIntensidade();
		}
		return soma / partitura.getCompassos().size();
	}

	public float calcRegistroMelodia(Partitura partitura) {
		return calcRegistro(partitura, false);
	}

	public float calcRegistroBaixo(Partitura partitura) {
		float registro = calcRegistro(partitura, true);
		if (registro == 0) {
			return calcRegistroMelodia(partitura);
		}
		return registro;
	}

	private float calcRegistro(Partitura partitura, boolean maoEsquerda) {
		float somaAlturas = 0;
		float somaBeats = 0;
		for (Compasso compasso : partitura.getCompassos()) {
			for (Nota nota : compasso.getNotas()) {
				boolean notaDaMaoEsquerda = nota.getMao() == 2;
				if (notaDaMaoEsquerda == maoEsquerda) {
					somaAlturas += nota.getAltura() * nota.getBeats();
					somaBeats += nota.getBeats();
				}
			}
		}
		if (somaBeats == 0) {
			return 0;
		}
		return somaAlturas / somaBeats;
	}

	public float calcIntervaloMedio(Partitura partitura) {
		int[] ultimaAltura = new int[2];
		boolean[] maoJaTocou = new boolean[2];
		int somaIntervalos = 0;
		int qtdIntervalos = 0;

		for (Compasso compasso : partitura.getCompassos()) {
			for (Nota nota : compasso.getNotas()) {
				if (nota.isAcorde() || nota.getMao() == 2) {
					continue;
				}
				int mao = nota.getMao();
				if (maoJaTocou[mao]) {
					somaIntervalos += Math.abs(nota.getAltura() - ultimaAltura[mao]);
					qtdIntervalos++;
				}
				ultimaAltura[mao] = nota.getAltura();
				maoJaTocou[mao] = true;
			}
		}
		if (qtdIntervalos == 0) {
			return 0;
		}
		return (float) somaIntervalos / qtdIntervalos;
	}

	public EnumEscala parseEscalaMusical(Compasso compasso) {
		return EnumEscala.deAcidentes(compasso.getAcidentes());
	}

	public EnumModoEscala parseModoEscala(Partitura partitura) {
		if (partitura.getCompassos().isEmpty()) {
			return null;
		}
		int tonicaMaior = ajustarSemitom(partitura.getCompassos().get(0).getAcidentes() * 7);
		int dominanteMaior = ajustarSemitom(tonicaMaior + 7);
		int tonicaMenor = ajustarSemitom(tonicaMaior + 9);
		int sensivelMenor = ajustarSemitom(tonicaMenor + 11);
		float pesoMaior = 0;
		float pesoMenor = 0;
		for (Compasso compasso : partitura.getCompassos()) {
			for (Nota nota : compasso.getNotas()) {
				int semitom = ajustarSemitom(nota.getAltura());
				if (semitom == dominanteMaior) {
					pesoMaior += nota.getBeats();
				} else if (semitom == tonicaMenor || semitom == sensivelMenor) {
					pesoMenor += nota.getBeats();
				}
			}
		}
		if (pesoMenor > pesoMaior) {
			return EnumModoEscala.MENOR;
		}
		return EnumModoEscala.MAIOR;
	}

	private int ajustarSemitom(int semitom) {
		while (semitom > 11) {
			semitom -= 12;
		}
		while (semitom < 0) {
			semitom += 12;
		}
		return semitom;
	}

	public Compasso compassoTransposto(Compasso compasso, String escalaDesejada) {
		EnumEscala escala = EnumEscala.valueOf(escalaDesejada);
		int diferenca = escala.getAcidentes() - compasso.getAcidentes();

		int deslocamento = ajustarSemitom(diferenca * 7);
		if (deslocamento > 6) {
			deslocamento -= 12;
		}

		Compasso compassoTransposto = new Compasso(compasso.getDivisions(), escala.getAcidentes(), compasso.getModoEscala());
		compassoTransposto.setAndamento(compasso.getAndamento());
		compassoTransposto.setForca(compasso.getForca());
		compassoTransposto.setTempos(compasso.getTempos());
		for (ElementoMusical elemento : compasso.getElementos()) {
			compassoTransposto.addElemento(elemento.transpor(deslocamento));
		}
		return compassoTransposto;
	}
}
