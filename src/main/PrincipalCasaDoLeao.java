package main;

import bo.LeilaoBO;
import dao.LeilaoDAOMySQL; // ou o nome da classe DAO que está em src/dao
import service.ExportadorGoogleChartsService;
import service.GsaAuctionsApiService;
import util.LeitorConsole;

/**
 * Ponto de entrada da aplicação Casa do Leão.
 *
 * <p>
 * <b>Papel no sistema:</b> Inicializa as dependências principais
 * ({@link LeilaoBO} e {@link ExportadorGoogleChartsService}) e direciona as
 * escolhas do menu principal para os fluxos de operação, consulta, gráficos e
 * consulta à API GSA Auctions.
 * </p>
 */
public class PrincipalCasaDoLeao {

	public static void main(String[] args) {
		LeilaoBO bo = new LeilaoBO(new LeilaoDAOMySQL(), new GsaAuctionsApiService());
		ExportadorGoogleChartsService googleCharts = new ExportadorGoogleChartsService();

		int opcao;
		do {
			MenuFluxos.exibirMenuPrincipal();
			opcao = LeitorConsole.lerInteiro("Escolha uma opção: ");

			try {
				switch (opcao) {
				case 1 -> FluxoOperacoesLote.gerenciarLotes(bo);
				case 2 -> FluxoConsultas.consultarDados(bo);
				case 3 -> FluxoGraficosGsa.gerarGrafico(bo, googleCharts);
				case 4 -> FluxoGraficosGsa.consultarGsaXml(bo);
				case 0 -> System.out.println("Encerrando Casa do Leão...");
				default -> System.out.println("Opção inválida.");
				}
			} catch (Exception e) {
				System.err.println("\n[Aviso do Sistema]: " + e.getMessage());
			}
		} while (opcao != 0);
	}
}