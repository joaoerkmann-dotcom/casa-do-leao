package enums;

/**
 * Enumeração que representa o ciclo de vida de um leilão no sistema Casa do
 * Leão.
 *
 * <p>
 * <b>Papel no sistema:</b> Padroniza os estados operacionais de um lote em
 * leilão ({@code EM_LEILAO}, {@code VENDIDO} e {@code NAO_VENDIDO}) utilizados
 * nas regras de negócio, validações de venda e gráficos de distribuição de
 * status.
 * </p>
 */
public enum StatusLeilao {
	EM_LEILAO("Em Leilão"), VENDIDO("Vendido"), NAO_VENDIDO("Não Vendido");

	private final String descricao;

	/** Define o rótulo legível associado ao status do leilão. */
	StatusLeilao(String descricao) {
		this.descricao = descricao;
	}

	/** Retorna a descrição amigável do status para exibição em menus e gráficos. */
	public String getDescricao() {
		return descricao;
	}
}