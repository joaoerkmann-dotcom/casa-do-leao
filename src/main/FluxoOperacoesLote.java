package main;

import java.time.LocalDate;
import java.util.List;

import bo.LeilaoBO;
import dto.FornecedorDTO;
import dto.LoteGsaDTO;
import dto.ParticipanteDTO;
import dto.TipoItemDTO;
import util.LeitorConsole;

/**
 * Controla o fluxo de operações de lote no menu do sistema Casa do Leão.
 *
 * <p>
 * <b>Papel no sistema:</b> Centraliza as ações de escrita sobre lotes no
 * console (cadastro manual de item/compra/leilão, registro de venda, importação
 * de lote avulso da GSA Auctions API, preenchimento de movimentação anual com
 * dados da GSA e exclusão completa de item), delegando as regras de negócio
 * para {@link LeilaoBO}.
 * </p>
 */
public class FluxoOperacoesLote {

	private FluxoOperacoesLote() {
	}

	public static void gerenciarLotes(LeilaoBO bo) {
		int opcao;
		do {
			System.out.println("\n--- Gerenciar Lotes - Casa do Leão ---");
			System.out.println("1 - Cadastrar novo item, compra e leilão manualmente");
			System.out.println("2 - Registrar venda de um leilão aberto");
			System.out.println("3 - Importar um lote específico da GSA Auctions API");
			System.out.println("4 - Importar/preencher movimentações completas (2026) com dados da GSA");
			System.out.println("5 - Excluir item completo do sistema");
			System.out.println("0 - Voltar ao menu principal");
			opcao = LeitorConsole.lerInteiro("Escolha uma opção: ");

			try {
				switch (opcao) {
				case 1 -> cadastrarManual(bo);
				case 2 -> registrarVenda(bo);
				case 3 -> importarLoteAvulsoGsa(bo);
				case 4 -> preencherMovimentacaoComGsa(bo);
				case 5 -> excluirItem(bo);
				case 0 -> System.out.println("Voltando ao menu principal...");
				default -> System.out.println("Opção inválida.");
				}
			} catch (Exception e) {
				System.out.println("Erro na operação: " + e.getMessage());
			}
		} while (opcao != 0);
	}

	private static void cadastrarManual(LeilaoBO bo) throws Exception {
		System.out.println("\n--- Cadastro Manual de Item, Compra e Leilão ---");
		String nome = LeitorConsole.lerTexto("Nome do item (ou 0 para cancelar): ");
		if ("0".equals(nome)) {
			return;
		}
		String descricao = LeitorConsole.lerTexto("Descrição do item: ");

		exibirTiposItem(bo);
		int tipoId = LeitorConsole.lerInteiro("ID do tipo de item: ");

		exibirFornecedores(bo);
		int fornecedorId = LeitorConsole.lerInteiro("ID do fornecedor: ");

		double valorCusto = LeitorConsole.lerDouble("Valor de custo (R$): ");
		LocalDate dataCompra = LeitorConsole.lerData("Data da compra (dd/MM/yyyy): ");
		LocalDate dataLeilao = LeitorConsole.lerData("Data do leilão (dd/MM/yyyy): ");

		boolean ok = bo.cadastrarItemCompraELeilao(nome, descricao, tipoId, fornecedorId, valorCusto, dataCompra,
				dataLeilao);

		if (ok) {
			System.out.println("Item, compra e leilão cadastrados com sucesso!");
		} else {
			System.out.println("Não foi possível concluir o cadastro.");
		}
	}

	private static void registrarVenda(LeilaoBO bo) throws Exception {
		System.out.println("\n--- Registrar Venda de Leilão ---");
		int leilaoId = LeitorConsole.lerInteiro("ID do leilão (ou 0 para cancelar): ");
		if (leilaoId == 0) {
			return;
		}

		exibirParticipantes(bo);
		int participanteId = LeitorConsole.lerInteiro("ID do participante comprador: ");
		double valorFinal = LeitorConsole.lerDouble("Valor final da venda (R$): ");
		LocalDate dataVenda = LeitorConsole.lerData("Data da venda (dd/MM/yyyy): ");

		boolean ok = bo.registrarVendaLeilao(leilaoId, participanteId, valorFinal, dataVenda);
		if (ok) {
			System.out.println("Venda registrada com sucesso!");
		} else {
			System.out.println("Não foi possível registrar a venda.");
		}
	}

	private static void importarLoteAvulsoGsa(LeilaoBO bo) throws Exception {
		System.out.println("\n--- Importar Lote Individual da GSA Auctions API ---");
		String apiKey = LeitorConsole.lerTexto("Informe sua API Key (deixe vazio para usar DEMO_KEY): ").trim();
		List<LoteGsaDTO> lotes = bo.buscarLotesGsaEstruturados(apiKey, 15);

		if (lotes.isEmpty()) {
			System.out.println("Nenhum lote retornado pela API no momento.");
			return;
		}

		for (int i = 0; i < lotes.size(); i++) {
			LoteGsaDTO l = lotes.get(i);
			System.out.printf("%d - [%s] %s (%s-%s) | Ref: %.2f%n", (i + 1), l.getLote(), l.getNomeItem(),
					l.getCidade(), l.getEstado(), l.getValorReferencia());
		}

		int escolha = LeitorConsole.lerInteiro("Escolha o número do lote para importar (0 para cancelar): ");
		if (escolha <= 0 || escolha > lotes.size()) {
			return;
		}

		exibirTiposItem(bo);
		int tipoId = LeitorConsole.lerInteiro("ID do tipo de item (ou 0 para detectar automaticamente): ");

		exibirFornecedores(bo);
		int fornecedorInput = LeitorConsole.lerInteiro("ID do fornecedor (ou 0 para usar padrão): ");
		Integer fornecedorId = (fornecedorInput > 0) ? fornecedorInput : null;

		boolean ok = bo.importarLoteGsaParaSistema(lotes.get(escolha - 1), tipoId, fornecedorId);
		if (ok) {
			System.out.println("Lote da GSA importado e traduzido para o sistema com sucesso!");
		} else {
			System.out.println("Não foi possível importar o lote selecionado.");
		}
	}

	private static void preencherMovimentacaoComGsa(LeilaoBO bo) throws Exception {
		System.out.println("\n--- Importação/Preenchimento de Movimentações com Dados da GSA ---");
		int inseridos = bo.preencherMovimentacaoComGsa();
		System.out.println("Total de lotes importados/preenchidos no banco (2026): " + inseridos);
	}

	private static void excluirItem(LeilaoBO bo) throws Exception {
		System.out.println("\n--- Excluir Item Completo ---");
		int itemId = LeitorConsole.lerInteiro("ID do item a excluir (ou 0 para cancelar): ");
		if (itemId == 0) {
			return;
		}

		boolean ok = bo.excluirItemCompleto(itemId);
		if (ok) {
			System.out.println("Item e registros vinculados excluídos com sucesso!");
		} else {
			System.out.println("Item não encontrado ou não pôde ser excluído.");
		}
	}

	private static void exibirTiposItem(LeilaoBO bo) throws Exception {
		System.out.println("Tipos de item disponíveis:");
		for (TipoItemDTO t : bo.listarTiposItem()) {
			System.out.println("  " + t.getId() + " - " + t.getNome());
		}
	}

	private static void exibirFornecedores(LeilaoBO bo) throws Exception {
		System.out.println("Fornecedores disponíveis:");
		for (FornecedorDTO f : bo.listarFornecedores()) {
			System.out.println("  " + f.getId() + " - " + f.getNome() + " [" + f.getUf() + "]");
		}
	}

	private static void exibirParticipantes(LeilaoBO bo) throws Exception {
		System.out.println("Participantes disponíveis:");
		for (ParticipanteDTO p : bo.listarParticipantes()) {
			System.out.println("  " + p.getId() + " - " + p.getNome() + " [" + p.getUf() + "]");
		}
	}
}