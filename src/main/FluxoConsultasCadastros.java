package main;

import java.util.List;
import bo.LeilaoBO;
import dto.EstadoDTO;
import dto.FornecedorDTO;
import dto.ParticipanteDTO;
import dto.ResumoPeriodoDTO;
import dto.TipoItemDTO;

public class FluxoConsultasCadastros {

	/** Exibe opções de resumos financeiros e cadastros e executa a escolha. */
	public static void consultarResumosECadastros(LeilaoBO bo) throws Exception {
		String[] opcoes = { "Resumo financeiro por mês", "Resumo financeiro por ano",
				"Compradores e Fornecedores cadastrados", "Estados (Sul/Sudeste) e Tipos de item cadastrados" };

		int escolha = MenuFluxos.perguntarQualDadoVer("Resumos e Cadastros - Casa do Leão", opcoes);

		switch (escolha) {
		case 1:
			imprimirResumos(bo.obterResumoPorMes());
			break;
		case 2:
			imprimirResumos(bo.obterResumoPorAno());
			break;
		case 3:
			System.out.println("\n--- Compradores ---");
			for (ParticipanteDTO p : bo.listarParticipantes())
				System.out.println(p);
			System.out.println("\n--- Fornecedores ---");
			for (FornecedorDTO f : bo.listarFornecedores())
				System.out.println(f);
			break;
		case 4:
			System.out.println("\n--- Estados ---");
			for (EstadoDTO e : bo.listarEstados())
				System.out.println(e);
			System.out.println("\n--- Tipos de Item ---");
			for (TipoItemDTO t : bo.listarTiposItem())
				System.out.println(t);
			break;
		default:
			System.out.println("Opção inválida.");
		}
	}

	private static void imprimirResumos(List<ResumoPeriodoDTO> resumos) {
		if (resumos.isEmpty()) {
			System.out.println("Nenhum resumo encontrado.");
		} else {
			for (ResumoPeriodoDTO r : resumos)
				System.out.println(r);
		}
	}
}