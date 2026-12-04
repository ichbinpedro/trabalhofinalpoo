package com.classes.DAO;

import java.io.File;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.classes.DTO.Compasso;
import com.classes.DTO.Compositor;
import com.classes.DTO.ElementoMusical;
import com.classes.DTO.EnumForca;
import com.classes.DTO.EnumModoEscala;
import com.classes.DTO.EnumNotas;
import com.classes.DTO.Nota;
import com.classes.DTO.Partitura;
import com.classes.DTO.Pausa;

public class PartituraDAO {

	final String NOMEDATAG = "measure";

	final float ANDAMENTO_PADRAO = 100;
	final EnumForca FORCA_PADRAO = EnumForca.MF;
	final int TEMPOS_PADRAO = 4;

	public Partitura parsePartitura(String caminho) {
		try {
			Document documento = LerArquivoDAO.lerArquivo(caminho);
			if (documento == null) {
				return null;
			}
			NodeList compassos = documento.getElementsByTagName(NOMEDATAG);
			Partitura partitura = new Partitura();
			partitura.setTitulo(parseTitulo(documento.getDocumentElement(), caminho));
			partitura.setCompositor(parseCompositor(documento.getDocumentElement()));
			int divisions = 1;
			int acidentes = 0;
			EnumModoEscala modoEscala = null;
			float andamento = ANDAMENTO_PADRAO;
			EnumForca forca = FORCA_PADRAO;
			int tempos = TEMPOS_PADRAO;
			for (int i = 0; i < compassos.getLength(); i++) {
				Element compassoXml = (Element) compassos.item(i);
				divisions = parseDivisions(compassoXml, divisions);
				acidentes = parseAcidentes(compassoXml, acidentes);
				modoEscala = parseModoEscala(compassoXml, modoEscala);
				andamento = parseAndamento(compassoXml, andamento);
				forca = parseForca(compassoXml, forca);
				tempos = parseTempos(compassoXml, tempos);

				Compasso compasso = parseCompasso(compassoXml, divisions, acidentes, modoEscala);
				compasso.setAndamento(andamento);
				compasso.setForca(forca);
				compasso.setTempos(tempos);
				partitura.addCompasso(compasso);
			}
			return partitura;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	private String parseTitulo(Element raiz, String caminho) {
		if (exists(raiz, "work-title")) {
			return readText(raiz, "work-title");
		}
		if (exists(raiz, "movement-title")) {
			return readText(raiz, "movement-title");
		}
		String nomeArquivo = new File(caminho).getName();
		return nomeArquivo.substring(0, nomeArquivo.length() - ".xml".length()).trim();
	}

	private Compositor parseCompositor(Element raiz) {
		NodeList criadores = raiz.getElementsByTagName("creator");
		for (int i = 0; i < criadores.getLength(); i++) {
			Element criador = (Element) criadores.item(i);
			if (criador.getAttribute("type").equals("composer")) {
				return new Compositor(criador.getTextContent().trim());
			}
		}
		return null;
	}

	private Compasso parseCompasso(Element compassoXml, int divisions, int acidentes, EnumModoEscala modoEscala) {
		Compasso compasso = new Compasso(divisions, acidentes, modoEscala);
		NodeList elementos = compassoXml.getElementsByTagName("note");
		for (int i = 0; i < elementos.getLength(); i++) {
			ElementoMusical elemento = parseElemento((Element) elementos.item(i), divisions);
			if (elemento != null) {
				compasso.addElemento(elemento);
			}
		}
		return compasso;
	}

	private ElementoMusical parseElemento(Element elemento, int divisions) {
		float duracao = parseDuracao(elemento);

		int mao = 0;
		if (exists(elemento, "staff")) {
			mao = Integer.parseInt(readText(elemento, "staff"));
		}
		if (mao < 0 || mao > 2) {
			return null;
		}

		if (exists(elemento, "rest")) {
			return new Pausa(mao, duracao, divisions);
		}

		int oitava = Integer.parseInt(readText(elemento, "octave"));
		int[] notaTratada = Nota.processOctave(parseSemiTom(elemento), oitava);
		int semiTomTratado = notaTratada[0];
		int oitavaTratada = notaTratada[1];

		if (oitavaTratada < 0 || oitavaTratada >= 10) {
			return null;
		}

		Nota nota = new Nota(EnumNotas.deSemitom(semiTomTratado), oitavaTratada, mao, duracao, divisions);
		nota.setAcorde(exists(elemento, "chord"));
		return nota;
	}

	private int parseSemiTom(Element elemento) {
		String letra = readText(elemento, "step");
		int semiTom = EnumNotas.valueOf(letra).getSemitom();
		if (exists(elemento, "alter")) {
			semiTom += (int) Math.round(Double.parseDouble(readText(elemento, "alter")));
		}
		return semiTom;
	}

	private float parseDuracao(Element elemento) {
		if (exists(elemento, "duration")) {
			return Float.parseFloat(readText(elemento, "duration"));
		}
		return 0;
	}

	private int parseAcidentes(Element elemento, int acidentes) {
		NodeList keys = elemento.getElementsByTagName("key");
		for (int i = 0; i < keys.getLength(); i++) {
			Element key = (Element) keys.item(i);
			if (exists(key, "fifths")) {
				return Integer.parseInt(readText(key, "fifths"));
			}
		}
		return acidentes;
	}

	private EnumModoEscala parseModoEscala(Element elemento, EnumModoEscala modoEscala) {
		if (exists(elemento, "mode")) {
			String texto = readText(elemento, "mode");
			if (texto.equals("major")) {
				return EnumModoEscala.MAIOR;
			}
			if (texto.equals("minor")) {
				return EnumModoEscala.MENOR;
			}
		}
		return modoEscala;
	}

	private float parseAndamento(Element elemento, float andamento) {
		NodeList sons = elemento.getElementsByTagName("sound");
		for (int i = 0; i < sons.getLength(); i++) {
			Element som = (Element) sons.item(i);
			String valor = som.getAttribute("tempo");
			if (!valor.isEmpty()) {
				return Float.parseFloat(valor);
			}
		}

		if (exists(elemento, "per-minute")) {
			try {
				return Float.parseFloat(readText(elemento, "per-minute"));
			} catch (NumberFormatException e) {
			}
		}
		return andamento;
	}

	private EnumForca parseForca(Element elemento, EnumForca forca) {
		NodeList forcas = elemento.getElementsByTagName("dynamics");
		for (int i = 0; i < forcas.getLength(); i++) {
			Element tagForca = (Element) forcas.item(i);
			for (EnumForca valor : EnumForca.values()) {
				if (exists(tagForca, valor.getTag())) {
					forca = valor;
				}
			}
		}
		return forca;
	}

	private int parseTempos(Element elemento, int tempos) {
		if (exists(elemento, "time")) {
			Element time = (Element) elemento.getElementsByTagName("time").item(0);
			if (exists(time, "beats")) {
				return Integer.parseInt(readText(time, "beats"));
			}
		}
		return tempos;
	}

	private int parseDivisions(Element elemento, int divisions) {
		if (exists(elemento, "divisions")) {
			return Integer.parseInt(readText(elemento, "divisions"));
		}
		return divisions;
	}

	private boolean exists(Element elemento, String tag) {
		return elemento.getElementsByTagName(tag).getLength() > 0;
	}

	private String readText(Element elemento, String tag) {
		if (exists(elemento, tag)) {
			return elemento.getElementsByTagName(tag).item(0).getTextContent().trim();
		}
		return null;
	}
}
