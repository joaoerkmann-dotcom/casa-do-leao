package main;

import java.util.ArrayList;
import java.util.List;

import bo.LeilaoBO;
import dto.EstatisticaCategoriaDTO;
import dto.ResumoPeriodoDTO;
import enums.StatusLeilao;
import enums.TipoGrafico;
import service.ExportadorGoogleChartsService;
import util.LeitorConsole;

/**
 * Gerencia a geração de gráficos no Google Charts e consultas à API da GSA
 * Auctions.
 *
 * <p>
 * <b>Papel no sistema:</b> Conecta as opções analíticas e externas do console
 * às camadas de negócio e exportação HTML, respeitando {@code 0} para voltar ao
 * menu.
 * </p>
 */
public class FluxoGraficosGsa {

	/**
	 * Exibe os 7 gráficos disponíveis com opção {@code 0} para voltar ao menu
	 * principal.
	 */
	public static void gerarGrafico(LeilaoBO bo, ExportadorGoogleChartsService googleCharts) throws Exception {
		String[] opcoes = { TipoGrafico.LUCRO_POR_MES.getTitulo(), TipoGrafico.FATURAMENTO_VS_CUSTO_MES.getTitulo(),
				TipoGrafico.STATUS_LEILOES.getTitulo(), TipoGrafico.TIPOS_MAIS_VENDIDOS.getTitulo(),
				TipoGrafico.SAZONALIDADE_TIPO_MES.getTitulo(), TipoGrafico.DESEMPENHO_POR_UF.getTitulo(),
				TipoGrafico.TOP_ITENS_VENDIDOS.getTitulo() };

		int escolha = MenuFluxos.perguntarQualDadoVer("Módulo de Gráficos (Google Charts) - Casa do Leão", opcoes);
		if (escolha == 0) {
			return;
		}

		TipoGrafico tipo = TipoGrafico.fromCodigo(escolha);
		if (tipo == null) {
			System.out.println("Tipo de gráfico inválido.");
			return;
		}

		List<ResumoPeriodoDTO> resumos = new ArrayList<>();
		List<EstatisticaCategoriaDTO> stats = new ArrayList<>();
		int emLeilao = 0, vendido = 0, naoVendido = 0;

		switch (tipo) {
		case LUCRO_POR_MES:
		case FATURAMENTO_VS_CUSTO_MES:
			resumos = bo.obterResumoPorMes();
			break;
		case STATUS_LEILOES:
			emLeilao = bo.contarLeiloesPorStatus(StatusLeilao.EM_LEILAO.name());
			vendido = bo.contarLeiloesPorStatus(StatusLeilao.VENDIDO.name());
			naoVendido = bo.contarLeiloesPorStatus(StatusLeilao.NAO_VENDIDO.name());
			break;
		case TIPOS_MAIS_VENDIDOS:
			stats = bo.obterRankingTiposVendidos();
			break;
		case SAZONALIDADE_TIPO_MES:
			stats = bo.obterSazonalidadeTipoPorMes();
			break;
		case DESEMPENHO_POR_UF:
			stats = bo.obterDesempenhoPorUf();
			break;
		case TOP_ITENS_VENDIDOS:
			String anoTxt = LeitorConsole.lerTexto("Filtrar por ano? (ex.: 2026 ou ENTER para todos): ").trim();
			Integer ano = anoTxt.isEmpty() ? null : Integer.parseInt(anoTxt);
			String mesTxt = LeitorConsole.lerTexto("Filtrar por mês? (1-12 ou ENTER para todos): ").trim();
			Integer mes = mesTxt.isEmpty() ? null : Integer.parseInt(mesTxt);
			stats = bo.obterTopItensVendidos(ano, mes, 10);
			break;
		}

		googleCharts.abrirGrafico(tipo, resumos, stats, emLeilao, vendido, naoVendido);
	}

	/** Consulta a GSA Auctions API em XML/texto com opção {@code 0} para voltar. */
	public static void consultarGsaXml(LeilaoBO bo) throws Exception {
		String[] opcoes = { "Resumo dos lotes", "Resposta bruta completa" };
		int escolha = MenuFluxos.perguntarQualDadoVer("GSA Auctions API", opcoes);
		if (escolha == 0) {
			return;
		}

		String apiKey = LeitorConsole.lerTexto("API Key personalizada (ENTER para automática): ");
		if (escolha == 1) {
			int limite = LeitorConsole.lerInteiro("Quantos itens resumir? (ex.: 10): ");
			System.out.println(bo.resumirGsaXml(apiKey, limite <= 0 ? 10 : limite));
		} else if (escolha == 2) {
			System.out.println(bo.consultarGsaXml(apiKey));
		} else {
			System.out.println("Opção inválida.");
		}
	}
}