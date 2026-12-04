package main;

import bo.LeilaoBO;

public class FluxoConsultas {

	/** Pergunta ao usuário se quer consultar vendas ou resumos/cadastros. */
	public static void consultarDados(LeilaoBO bo) throws Exception {
		String[] grupos = { "Consultas de vendas (geral, UF do comprador, ano/mês)",
				"Resumos financeiros (mês/ano) e dados de compradores, fornecedores e cadastros" };

		int escolha = MenuFluxos.perguntarQualDadoVer("Consulta de Dados - Casa do Leão", grupos);
		if (escolha == 1) {
			FluxoConsultasVendas.consultarVendas(bo);
		} else if (escolha == 2) {
			FluxoConsultasCadastros.consultarResumosECadastros(bo);
		} else {
			System.out.println("Opção inválida.");
		}
	}
}