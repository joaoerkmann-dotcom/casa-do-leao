package service;

import java.util.List;

import dto.EstatisticaCategoriaDTO;
import dto.ResumoPeriodoDTO;
import enums.TipoGrafico;

/**
 * Monta os dados tabulares, o tipo de gráfico e os textos explicativos para o
 * Google Charts.
 *
 * <p>
 * <b>Papel no sistema:</b> Evita que {@link ExportadorGoogleChartsService}
 * concentre toda a lógica de formatação dos 7 relatórios visuais do Casa do
 * Leão.
 * </p>
 */
public class MontadorDadosGrafico {

	/**
	 * Retorna o construtor de gráfico Google Charts adequado ao tipo selecionado.
	 */
	public String resolverTipoChart(TipoGrafico tipo) {
		if (tipo == TipoGrafico.STATUS_LEILOES) {
			return "google.visualization.PieChart";
		}
		if (tipo == TipoGrafico.TOP_ITENS_VENDIDOS) {
			return "google.visualization.BarChart";
		}
		return "google.visualization.ColumnChart";
	}

	/**
	 * Retorna o subtítulo contextualizando o recorte exibido (mês, lote, status ou
	 * UF).
	 */
	public String resolverSubtitulo(TipoGrafico tipo, int emLeilao, int vendido, int naoVendido) {
		switch (tipo) {
		case STATUS_LEILOES:
			int total = emLeilao + vendido + naoVendido;
			return "Situação atual de cada lote/leilão cadastrado no sistema (Total: " + total + " lotes).";
		case LUCRO_POR_MES:
			return "Resultado líquido mensal (ano-mês da data de venda) dos lotes vendidos.";
		case FATURAMENTO_VS_CUSTO_MES:
			return "Comparação mensal entre faturamento das vendas e custo dos itens vendidos.";
		case TIPOS_MAIS_VENDIDOS:
			return "Consolidado por categoria/tipo de item dos lotes vendidos no sistema.";
		case SAZONALIDADE_TIPO_MES:
			return "Faturamento por tipo de item em cada mês (YYYY-MM) para análise de sazonalidade.";
		case DESEMPENHO_POR_UF:
			return "Faturamento e lucro líquido agrupados pela UF do comprador (Sul e Sudeste).";
		case TOP_ITENS_VENDIDOS:
			return "Ranking dos lotes/itens individuais com maior valor final de venda.";
		default:
			return "";
		}
	}

	/**
	 * Retorna a explicação legível do que cada coluna, fatia ou marcador
	 * representa.
	 */
	public String resolverExplicacao(TipoGrafico tipo) {
		switch (tipo) {
		case STATUS_LEILOES:
			return "<b>Em Leilão</b> = lotes abertos; <b>Vendido</b> = lotes arrematados; <b>Não Vendido</b> = lotes encerrados sem venda.";
		case LUCRO_POR_MES:
			return "Valores acima de zero indicam <b>lucro líquido</b> (venda menos custo) e abaixo de zero indicam <b>prejuízo</b> no mês.";
		case FATURAMENTO_VS_CUSTO_MES:
			return "<b>Faturamento</b> = soma das vendas no mês; <b>Custo Itens Vendidos</b> = custo de aquisição dos lotes vendidos no mês.";
		case TIPOS_MAIS_VENDIDOS:
			return "O número entre parênteses (ex.: <b>4x</b>) mostra a <b>quantidade de lotes vendidos</b> daquele tipo.";
		case SAZONALIDADE_TIPO_MES:
			return "Cada barra indica o faturamento de um <b>tipo de item</b> dentro de um <b>mês específico (YYYY-MM)</b>.";
		case DESEMPENHO_POR_UF:
			return "Mostra o total arrematado e o lucro líquido por <b>estado (UF) do comprador</b>.";
		case TOP_ITENS_VENDIDOS:
			return "Cada barra representa um <b>lote/item específico</b> e seu mês de venda (YYYY-MM).";
		default:
			return "";
		}
	}

	/** Monta as linhas no formato arrayToDataTable esperado pelo Google Charts. */
	public String montarLinhas(TipoGrafico tipo, List<ResumoPeriodoDTO> resumos, List<EstatisticaCategoriaDTO> stats,
			int emLeilao, int vendido, int naoVendido) {

		StringBuilder sb = new StringBuilder();
		switch (tipo) {
		case STATUS_LEILOES:
			sb.append("['Status do Lote', 'Quantidade de Lotes'],").append("['Em Leilão', ").append(emLeilao)
					.append("],").append("['Vendido', ").append(vendido).append("],").append("['Não Vendido', ")
					.append(naoVendido).append("]");
			break;
		case LUCRO_POR_MES:
			sb.append("['Mês de Venda', 'Lucro/Perda Líquido (R$)'],");
			for (ResumoPeriodoDTO r : resumos) {
				sb.append("['").append(r.getRotuloPeriodo()).append("', ").append(r.getLucroOuPerda()).append("],");
			}
			break;
		case FATURAMENTO_VS_CUSTO_MES:
			sb.append("['Mês de Venda', 'Faturamento (R$)', 'Custo Itens Vendidos (R$)'],");
			for (ResumoPeriodoDTO r : resumos) {
				sb.append("['").append(r.getRotuloPeriodo()).append("', ").append(r.getFaturamento()).append(", ")
						.append(r.getCustoItensVendidos()).append("],");
			}
			break;
		case TIPOS_MAIS_VENDIDOS:
			sb.append("['Tipo de Item', 'Faturamento (R$)', 'Lucro Líquido (R$)'],");
			for (EstatisticaCategoriaDTO e : stats) {
				sb.append("['").append(escapar(e.getCategoria())).append(" (").append(e.getQuantidade()).append("x)', ")
						.append(e.getValorTotal()).append(", ").append(e.getLucroTotal()).append("],");
			}
			break;
		case SAZONALIDADE_TIPO_MES:
			sb.append("['Mês - Tipo de Item', 'Faturamento (R$)'],");
			for (EstatisticaCategoriaDTO e : stats) {
				sb.append("['").append(e.getCategoria()).append(" - ").append(escapar(e.getSubcategoria()))
						.append("', ").append(e.getValorTotal()).append("],");
			}
			break;
		case DESEMPENHO_POR_UF:
			sb.append("['UF do Comprador', 'Faturamento (R$)', 'Lucro Líquido (R$)'],");
			for (EstatisticaCategoriaDTO e : stats) {
				sb.append("['").append(e.getCategoria()).append(" - ").append(escapar(e.getSubcategoria()))
						.append("', ").append(e.getValorTotal()).append(", ").append(e.getLucroTotal()).append("],");
			}
			break;
		case TOP_ITENS_VENDIDOS:
			sb.append("['Lote/Item', 'Valor Final (R$)', 'Lucro (R$)'],");
			for (EstatisticaCategoriaDTO e : stats) {
				sb.append("['").append(escapar(e.getCategoria())).append(" (").append(e.getSubcategoria())
						.append(")', ").append(e.getValorTotal()).append(", ").append(e.getLucroTotal()).append("],");
			}
			break;
		}
		return sb.toString();
	}

	private String escapar(String txt) {
		return txt == null ? "" : txt.replace("'", "\\'");
	}
}