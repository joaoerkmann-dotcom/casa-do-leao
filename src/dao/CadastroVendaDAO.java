package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import connection.Conexao;

public class CadastroVendaDAO {

	/** Insere item, compra e leilão em uma única transação atômica. */
	public boolean cadastrarItemCompraELeilao(String nomeItem, String descricao, int tipoId, int fornecedorId,
			double valorCusto, LocalDate dataCompra, LocalDate dataLeilao) throws Exception {

		Connection conn = null;
		PreparedStatement psItem = null, psCompra = null, psLeilao = null;
		ResultSet rsKeys = null;

		try {
			conn = Conexao.conectar();
			conn.setAutoCommit(false);

			psItem = conn.prepareStatement("INSERT INTO item (nome, descricao, tipo_id) VALUES (?, ?, ?)",
					Statement.RETURN_GENERATED_KEYS);
			psItem.setString(1, nomeItem);
			psItem.setString(2, descricao);
			psItem.setInt(3, tipoId);
			psItem.executeUpdate();

			rsKeys = psItem.getGeneratedKeys();
			if (!rsKeys.next())
				throw new SQLException("Falha ao recuperar ID gerado do item.");
			int itemId = rsKeys.getInt(1);

			psCompra = conn.prepareStatement(
					"INSERT INTO compra (item_id, fornecedor_id, valor_custo, data_compra) VALUES (?, ?, ?, ?)");
			psCompra.setInt(1, itemId);
			psCompra.setInt(2, fornecedorId);
			psCompra.setDouble(3, valorCusto);
			psCompra.setDate(4, Date.valueOf(dataCompra));
			psCompra.executeUpdate();

			psLeilao = conn
					.prepareStatement("INSERT INTO leilao (item_id, data_leilao, status) VALUES (?, ?, 'EM_LEILAO')");
			psLeilao.setInt(1, itemId);
			psLeilao.setDate(2, Date.valueOf(dataLeilao));
			psLeilao.executeUpdate();

			conn.commit();
			return true;
		} catch (Exception e) {
			if (conn != null)
				try {
					conn.rollback();
				} catch (SQLException ignored) {
				}
			throw e;
		} finally {
			if (rsKeys != null)
				try {
					rsKeys.close();
				} catch (SQLException ignored) {
				}
			if (psLeilao != null)
				try {
					psLeilao.close();
				} catch (SQLException ignored) {
				}
			if (psCompra != null)
				try {
					psCompra.close();
				} catch (SQLException ignored) {
				}
			if (psItem != null)
				try {
					psItem.close();
				} catch (SQLException ignored) {
				}
			if (conn != null)
				try {
					conn.setAutoCommit(true);
					conn.close();
				} catch (SQLException ignored) {
				}
		}
	}

	/** Registra a venda de um leilão e atualiza o status para VENDIDO. */
	public boolean registrarVendaLeilao(int leilaoId, int participanteId, double valorFinal, LocalDate dataVenda)
			throws Exception {

		Connection conn = null;
		PreparedStatement psVenda = null, psLeilao = null;

		try {
			conn = Conexao.conectar();
			conn.setAutoCommit(false);

			psVenda = conn.prepareStatement(
					"INSERT INTO venda (leilao_id, participante_id, valor_final, data_venda) VALUES (?, ?, ?, ?)");
			psVenda.setInt(1, leilaoId);
			psVenda.setInt(2, participanteId);
			psVenda.setDouble(3, valorFinal);
			psVenda.setDate(4, Date.valueOf(dataVenda));
			psVenda.executeUpdate();

			psLeilao = conn.prepareStatement("UPDATE leilao SET status = 'VENDIDO' WHERE id = ?");
			psLeilao.setInt(1, leilaoId);
			psLeilao.executeUpdate();

			conn.commit();
			return true;
		} catch (Exception e) {
			if (conn != null)
				try {
					conn.rollback();
				} catch (SQLException ignored) {
				}
			throw e;
		} finally {
			if (psLeilao != null)
				try {
					psLeilao.close();
				} catch (SQLException ignored) {
				}
			if (psVenda != null)
				try {
					psVenda.close();
				} catch (SQLException ignored) {
				}
			if (conn != null)
				try {
					conn.setAutoCommit(true);
					conn.close();
				} catch (SQLException ignored) {
				}
		}
	}

	/** Exclui um item e seus vínculos (venda, leilão e compra) por ID do item. */
	public boolean excluirItemCompleto(int itemId) throws Exception {
		Connection conn = null;
		PreparedStatement psDelVenda = null, psDelLeilao = null, psDelCompra = null, psDelItem = null;

		try {
			conn = Conexao.conectar();
			conn.setAutoCommit(false);

			psDelVenda = conn
					.prepareStatement("DELETE v FROM venda v JOIN leilao l ON v.leilao_id = l.id WHERE l.item_id = ?");
			psDelVenda.setInt(1, itemId);
			psDelVenda.executeUpdate();

			psDelLeilao = conn.prepareStatement("DELETE FROM leilao WHERE item_id = ?");
			psDelLeilao.setInt(1, itemId);
			psDelLeilao.executeUpdate();

			psDelCompra = conn.prepareStatement("DELETE FROM compra WHERE item_id = ?");
			psDelCompra.setInt(1, itemId);
			psDelCompra.executeUpdate();

			psDelItem = conn.prepareStatement("DELETE FROM item WHERE id = ?");
			psDelItem.setInt(1, itemId);
			int afetados = psDelItem.executeUpdate();

			conn.commit();
			return afetados > 0;
		} catch (Exception e) {
			if (conn != null)
				try {
					conn.rollback();
				} catch (SQLException ignored) {
				}
			throw e;
		} finally {
			if (psDelItem != null)
				try {
					psDelItem.close();
				} catch (SQLException ignored) {
				}
			if (psDelCompra != null)
				try {
					psDelCompra.close();
				} catch (SQLException ignored) {
				}
			if (psDelLeilao != null)
				try {
					psDelLeilao.close();
				} catch (SQLException ignored) {
				}
			if (psDelVenda != null)
				try {
					psDelVenda.close();
				} catch (SQLException ignored) {
				}
			if (conn != null)
				try {
					conn.setAutoCommit(true);
					conn.close();
				} catch (SQLException ignored) {
				}
		}
	}

	/**
	 * Lista os leilões atualmente em aberto (EM_LEILAO) para facilitar o registro
	 * de venda.
	 */
	public List<String> listarLeiloesEmAberto() throws Exception {
		String sql = "SELECT l.id AS leilao_id, i.id AS item_id, i.nome, c.valor_custo, l.data_leilao "
				+ "FROM leilao l JOIN item i ON l.item_id = i.id JOIN compra c ON c.item_id = i.id "
				+ "WHERE l.status = 'EM_LEILAO' ORDER BY l.id";
		List<String> lista = new ArrayList<>();
		try (Connection conn = Conexao.conectar();
				PreparedStatement ps = conn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				lista.add(String.format("Leilão #%d (Item #%d: %s | Custo: R$ %.2f | Data: %s)", rs.getInt("leilao_id"),
						rs.getInt("item_id"), rs.getString("nome"), rs.getDouble("valor_custo"),
						rs.getDate("data_leilao")));
			}
		}
		return lista;
	}
}
