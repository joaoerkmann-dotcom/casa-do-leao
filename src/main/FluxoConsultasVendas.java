package main;

import java.util.List;
import bo.LeilaoBO;
import dto.RegistroVendaDetalheDTO;
import util.LeitorConsole;

public class FluxoConsultasVendas {

	/** Exibe opções de consulta de vendas e executa a busca escolhida. */
	public static void consultarVendas(LeilaoBO bo) throws Exception {
		String[] opcoes = {
				"Todas as vendas detalhadas (item, tipo, fornecedor, comprador, data, custo, venda, resultado)",
				"Vendas por UF do comprador (Sul/Sudeste)", "Vendas por ano e mês" };

		int escolha = MenuFluxos.perguntarQualDadoVer("Consulta de Vendas - Casa do Leão", opcoes);

		switch (escolha) {
		case 1:
			imprimir(bo.listarVendasDetalhadas());
			break;
		case 2:
			String uf = LeitorConsole.lerTexto("UF do comprador (ex.: SC, SP, PR, RS, MG, RJ, ES): ").trim();
			imprimir(bo.listarVendasPorUfComprador(uf));
			break;
		case 3:
			int ano = LeitorConsole.lerInteiro("Ano (ex.: 2026): ");
			String respMes = LeitorConsole.lerTexto("Mês (1-12 ou ENTER para o ano inteiro): ").trim();
			Integer mes = respMes.isEmpty() ? null : Integer.parseInt(respMes);
			imprimir(bo.listarVendasPorPeriodo(ano, mes));
			break;
		default:
			System.out.println("Opção inválida.");
		}
	}

	private static void imprimir(List<RegistroVendaDetalheDTO> vendas) {
		if (vendas.isEmpty()) {
			System.out.println("Nenhuma venda encontrada.");
		} else {
			for (RegistroVendaDetalheDTO v : vendas)
				System.out.println(v);
		}
	}
}