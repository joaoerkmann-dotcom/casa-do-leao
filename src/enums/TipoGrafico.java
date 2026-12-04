package enums;

/**
 * Enumeração que define os gráficos gerenciais disponíveis no sistema Casa do
 * Leão.
 *
 * <p>
 * <b>Papel no sistema:</b> Centraliza os tipos de visualização analítica
 * (lucro/perda mensal, faturamento vs. custo, status dos leilões, tipos mais
 * vendidos, sazonalidade por mês, desempenho por UF do comprador e top itens
 * vendidos) exportados via Google Charts.
 * </p>
 */
public enum TipoGrafico {
	LUCRO_POR_MES(1, "Lucro/Perda Líquido por Mês"),
	FATURAMENTO_VS_CUSTO_MES(2, "Faturamento x Custo dos Itens Vendidos por Mês"),
	STATUS_LEILOES(3, "Distribuição de Leilões por Status"),
	TIPOS_MAIS_VENDIDOS(4, "Tipos de Itens Mais Vendidos (Quantidade e Faturamento)"),
	SAZONALIDADE_TIPO_MES(5, "Sazonalidade: Faturamento por Tipo de Item e Mês"),
	DESEMPENHO_POR_UF(6, "Faturamento e Lucro por UF do Comprador (Sul/Sudeste)"),
	TOP_ITENS_VENDIDOS(7, "Top Itens Mais Valiosos Vendidos");

	private final int codigo;
	private final String titulo;

	/** Associa um código numérico e um título descritivo ao tipo de gráfico. */
	TipoGrafico(int codigo, String titulo) {
		this.codigo = codigo;
		this.titulo = titulo;
	}

	/** Retorna o código numérico usado nos menus de seleção. */
	public int getCodigo() {
		return codigo;
	}

	/** Retorna o título legível do gráfico exibido nos menus e relatórios. */
	public String getTitulo() {
		return titulo;
	}

	/**
	 * Localiza o {@link TipoGrafico} correspondente ao código informado, ou
	 * {@code null}.
	 */
	public static TipoGrafico fromCodigo(int codigo) {
		for (TipoGrafico t : values()) {
			if (t.codigo == codigo) {
				return t;
			}
		}
		return null;
	}
}