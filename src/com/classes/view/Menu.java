package com.classes.view;

import java.io.File;
import java.util.List;
import java.util.Scanner;

import com.classes.BO.ClassificacaoBO;
import com.classes.BO.PartituraBO;
import com.classes.DAO.ClassificacaoDAO;
import com.classes.DAO.PartituraBancoDAO;
import com.classes.DTO.Classificacao;
import com.classes.DTO.Compasso;
import com.classes.DTO.Partitura;

public class Menu {

	private Scanner scanner = new Scanner(System.in);

	public void exibir() {
		String opcao = "";
		while (!opcao.equals("0")) {
			System.out.println();
			System.out.println("1 - Listar musicas com estatisticas");
			System.out.println("2 - Transpor uma musica");
			System.out.println("3 - Salvar uma musica de um arquivo xml");
			System.out.println("0 - Sair");
			System.out.print("Opcao: ");
			opcao = scanner.nextLine();

			if (opcao.equals("1")) {
				listarMusicas();
			} else if (opcao.equals("2")) {
				transporMusica();
			} else if (opcao.equals("3")) {
				salvarMusica();
			} else if (!opcao.equals("0")) {
				System.out.println("Opcao invalida");
			}
		}
		scanner.close();
	}

	private void listarMusicas() {
		PartituraBO partituraBO = new PartituraBO(new PartituraBancoDAO());
		ClassificacaoBO classificacaoBO = new ClassificacaoBO(new ClassificacaoDAO());
		for (Partitura partitura : partituraBO.pesquisarTodos()) {
			imprimirMusica(partitura);
			for (Classificacao classificacao : classificacaoBO.pesquisarPorPartitura(partitura)) {
				System.out.println(classificacao.getResumo());
			}
		}
	}

	private void imprimirMusica(Partitura partitura) {
		String compositor = "compositor desconhecido";
		if (partitura.getCompositor() != null) {
			compositor = partitura.getCompositor().getNome();
		}
		System.out.println("id " + partitura.getId() + " - " + partitura.getTitulo() + " (" + compositor + ")");
	}

	private void transporMusica() {
		PartituraBO partituraBO = new PartituraBO(new PartituraBancoDAO());
		for (Partitura musica : partituraBO.pesquisarTodos()) {
			imprimirMusica(musica);
		}
		Partitura partitura = new Partitura();
		try {
			System.out.print("Id da musica: ");
			partitura.setId(Integer.parseInt(scanner.nextLine()));
		} catch (NumberFormatException e) {
			System.out.println("Id invalido");
			return;
		}
		partitura = partituraBO.procurarPorCodigo(partitura);
		if (partitura == null) {
			System.out.println("Musica nao encontrada");
			return;
		}

		System.out.println("Escala original: " + partituraBO.parseEscalaMusical(partitura.getCompassos().get(0)));
		System.out.print("Escala desejada (CB GB DB AB EB BB F C G D A E B FS CS): ");
		String escala = scanner.nextLine().toUpperCase();

		try {
			for (int i = 0; i < partitura.getCompassos().size(); i++) {
				Compasso transposto = partituraBO.compassoTransposto(partitura.getCompassos().get(i), escala);
				System.out.println("Compasso " + (i + 1) + ": " + transposto.getNotasEmTexto());
			}
		} catch (IllegalArgumentException e) {
			System.out.println("Escala invalida");
		}
	}

	private String escolherArquivo() {
		PartituraBO partituraBO = new PartituraBO(new PartituraBancoDAO());
		List<File> arquivos = partituraBO.listarArquivosXml();
		for (int i = 0; i < arquivos.size(); i++) {
			System.out.println((i + 1) + " - " + arquivos.get(i).getName());
		}
		System.out.print("Numero do arquivo: ");
		String resposta = scanner.nextLine().trim().replace("\"", "");
		try {
			int numero = Integer.parseInt(resposta);
			if (numero >= 1 && numero <= arquivos.size()) {
				return arquivos.get(numero - 1).getPath();
			}
		} catch (NumberFormatException e) {
		}
		return resposta;
	}

	private void salvarMusica() {
		String caminho = escolherArquivo();
		ClassificacaoBO classificacaoBO = new ClassificacaoBO(new ClassificacaoDAO());
		Classificacao classificacao = classificacaoBO.salvarMusica(caminho);
		if (classificacao == null) {
			System.out.println("Erro ao salvar (ou a musica ja esta no banco)");
		} else {
			System.out.println("Musica salva: " + classificacao.getPartitura().getTitulo());
			System.out.println(classificacao.getResumo());
		}
	}
}
