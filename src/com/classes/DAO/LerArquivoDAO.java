package com.classes.DAO;

import java.io.File;
import java.io.StringReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.xml.sax.InputSource;

public class LerArquivoDAO {

	final static String PASTA_XML = "src/xml";

	public static Document lerArquivo(String caminho) {
		File arquivo = new File(caminho);
		if (!arquivo.isFile() || !arquivo.getName().toLowerCase().endsWith(".xml")) {
			System.out.println("Arquivo nao encontrado ou nao e .xml: " + caminho);
			return null;
		}
		try {
			DocumentBuilderFactory fac = DocumentBuilderFactory.newInstance();
			DocumentBuilder builder = fac.newDocumentBuilder();
			builder.setEntityResolver((publicId, systemId) -> new InputSource(new StringReader("")));
			return builder.parse(arquivo);
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	private static File pastaXml() {
		File pasta = new File(PASTA_XML);
		if (pasta.isDirectory()) {
			return pasta;
		}
		URL url = LerArquivoDAO.class.getClassLoader().getResource("xml");
		if (url != null) {
			try {
				return new File(url.toURI());
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		return pasta;
	}

	public static List<File> listarArquivos() {
		List<File> lista = new ArrayList<File>();
		File[] arquivos = pastaXml().listFiles();
		if (arquivos == null) {
			return lista;
		}
		Arrays.sort(arquivos);
		for (File arquivo : arquivos) {
			if (arquivo.isFile() && arquivo.getName().toLowerCase().endsWith(".xml")) {
				lista.add(arquivo);
			}
		}
		return lista;
	}
}
