package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import connection.Conexao;
import dto.RegistroVendaDetalheDTO;

public class ConsultaLeilaoDAO {

	private static final String SQL_BASE = "SELECT i.nome AS item, t.nome AS tipo_item, "
			+ "f.nome AS fornecedor, f.uf AS uf_fornecedor, " + "p.nome AS comprador, p.uf AS uf_comprador, "
			+ "v.data_venda, c.valor_custo, v.valor_final, " + "(v.valor_final - c.valor_custo) AS resultado_liquido "
			+ "FROM venda v " + "JOIN leilao l ON v.leilao_id = l.id " + "JOIN item i ON l.item_id = i.id "
			+ "JOIN tipo_item t ON i.tipo_id = t.id " + "JOIN compra c ON c.item_id = i.id "
			+ "JOIN fornecedor f ON c.fornecedor_id = f.id " + "JOIN participante p ON v.participante_id = p.id ";

	/**
	 * Retorna todas as vendas concluídas com detalhes de fornecedor, comprador e
	 * resultado.
	 */
	public List<RegistroVendaDetalheDTO> listarVendasDetalhadas() throws Exception {
		String sql = SQL_BASE + "ORDER BY v.data_venda, v.id";
		return buscar(sql, null, null, null);
	}

	/** Filtra as vendas concluídas pela UF do comprador. */
	public List<RegistroVendaDetalheDTO> listarVendasPorUfComprador(String uf) throws Exception {
		String sql = SQL_BASE + "WHERE p.uf = ? ORDER BY v.data_venda";
		return buscar(sql, uf.toUpperCase(), null, null);
	}

	/** Filtra as vendas concluídas por ano e, opcionalmente, por mês (1 a 12). */
	public List<RegistroVendaDetalheDTO> listarVendasPorPeriodo(Integer ano, Integer mes) throws Exception {
		StringBuilder sb = new StringBuilder(SQL_BASE).append("WHERE YEAR(v.data_venda) = ? ");
		if (mes != null) {
			sb.append("AND MONTH(v.data_venda) = ? ");
		}
		sb.append("ORDER BY v.data_venda, v.id");
		return buscar(sb.toString(), null, ano, mes);
	}

	private List<RegistroVendaDetalheDTO> buscar(String sql, String uf, Integer ano, Integer mes) throws Exception {
		List<RegistroVendaDetalheDTO> lista = new ArrayList<>();
		try (Connection conn = Conexao.conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
			int idx = 1;
			if (uf != null)
				ps.setString(idx++, uf);
			if (ano != null)
				ps.setInt(idx++, ano);
			if (mes != null)
				ps.setInt(idx, mes);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					lista.add(mapear(rs));
				}
			}
		}
		return lista;
	}

	private RegistroVendaDetalheDTO mapear(ResultSet rs) throws SQLException {
		RegistroVendaDetalheDTO dto = new RegistroVendaDetalheDTO();
		dto.setItem(rs.getString("item"));
		dto.setTipoItem(rs.getString("tipo_item"));
		dto.setFornecedor(rs.getString("fornecedor"));
		dto.setUfFornecedor(rs.getString("uf_fornecedor"));
		dto.setComprador(rs.getString("comprador"));
		dto.setUfComprador(rs.getString("uf_comprador"));
		Date dt = rs.getDate("data_venda");
		if (dt != null)
			dto.setDataVenda(dt.toLocalDate());
		dto.setValorCusto(rs.getDouble("valor_custo"));
		dto.setValorFinal(rs.getDouble("valor_final"));
		dto.setResultadoLiquido(rs.getDouble("resultado_liquido"));
		return dto;
	}
}