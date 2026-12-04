package main;

import util.LeitorConsole;

/**
 * Gerencia a exibição do menu principal e dos submenus padronizados do Casa do
 * Leão.
 *
 * <p>
 * <b>Papel no sistema:</b> Padroniza a navegação no console, garantindo que
 * todos os submenus ofereçam a opção {@code 0} para retornar ao menu principal
 * com segurança.
 * </p>
 */
public class MenuFluxos {

	/** Exibe o menu principal compacto do sistema Casa do Leão. */
	public static void exibirMenuPrincipal() {
		System.out.println("\n==========================================");
		System.out.println("           SISTEMA CASA DO LEÃO           ");
		System.out.println("==========================================");
		System.out.println("1 - Gerenciar lotes (cadastrar, vender, importar GSA, preencher, excluir)");
		System.out.println("2 - Consultar dados e relatórios financeiros");
		System.out.println("3 - Gerar gráficos gerenciais (Google Charts)");
		System.out.println("4 - Consultar API GSA Auctions (XML)");
		System.out.println("0 - Sair");
		System.out.println("==========================================");
	}

	/**
	 * Exibe um submenu numerado sempre incluindo
	 * {@code 0 - Voltar ao menu principal}.
	 *
	 * @return o número escolhido pelo usuário, ou {@code 0} para voltar ao menu
	 *         principal
	 */
	public static int perguntarQualDadoVer(String contexto, String[] opcoes) {
		System.out.println("\n--- " + contexto + " ---");
		System.out.println("Qual opção você deseja executar/ver?");
		for (int i = 0; i < opcoes.length; i++) {
			System.out.println((i + 1) + " - " + opcoes[i]);
		}
		System.out.println("0 - Voltar ao menu principal");
		return LeitorConsole.lerInteiro("Escolha o número: ");
	}
}