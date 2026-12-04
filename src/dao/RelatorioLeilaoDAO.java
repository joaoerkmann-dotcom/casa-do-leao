package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import connection.Conexao;
import dto.EstadoDTO;
import dto.EstatisticaCategoriaDTO;
import dto.FornecedorDTO;
import dto.ParticipanteDTO;
import dto.ResumoPeriodoDTO;
import dto.TipoItemDTO;

public class RelatorioLeilaoDAO {

    public List<EstadoDTO> listarEstados() throws Exception {
        String sql = "SELECT uf, nome, regiao FROM estado ORDER BY regiao, uf";
        List<EstadoDTO> lista = new ArrayList<>();
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(new EstadoDTO(rs.getString("uf"), rs.getString("nome"), rs.getString("regiao")));
        }
        return lista;
    }

    public List<TipoItemDTO> listarTiposItem() throws Exception {
        String sql = "SELECT id, nome FROM tipo_item ORDER BY id";
        List<TipoItemDTO> lista = new ArrayList<>();
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(new TipoItemDTO(rs.getInt("id"), rs.getString("nome")));
        }
        return lista;
    }

    public List<FornecedorDTO> listarFornecedores() throws Exception {
        String sql = "SELECT id, nome, uf FROM fornecedor ORDER BY id";
        List<FornecedorDTO> lista = new ArrayList<>();
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(new FornecedorDTO(rs.getInt("id"), rs.getString("nome"), rs.getString("uf")));
        }
        return lista;
    }

    public List<ParticipanteDTO> listarParticipantes() throws Exception {
        String sql = "SELECT id, nome, uf FROM participante ORDER BY id";
        List<ParticipanteDTO> lista = new ArrayList<>();
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(new ParticipanteDTO(rs.getInt("id"), rs.getString("nome"), rs.getString("uf")));
        }
        return lista;
    }

    public List<ResumoPeriodoDTO> obterResumoPorMes() throws Exception {
        String sql = "SELECT DATE_FORMAT(v.data_venda, '%Y-%m') AS periodo, "
                   + "SUM(v.valor_final) AS faturamento, "
                   + "SUM(c.valor_custo) AS custo_itens_vendidos, "
                   + "SUM(v.valor_final - c.valor_custo) AS lucro_ou_perda "
                   + "FROM venda v JOIN leilao l ON v.leilao_id = l.id JOIN compra c ON c.item_id = l.item_id "
                   + "GROUP BY DATE_FORMAT(v.data_venda, '%Y-%m') ORDER BY periodo";
        return executarResumo(sql);
    }

    public List<ResumoPeriodoDTO> obterResumoPorAno() throws Exception {
        String sql = "SELECT YEAR(v.data_venda) AS periodo, "
                   + "SUM(v.valor_final) AS faturamento, "
                   + "SUM(c.valor_custo) AS custo_itens_vendidos, "
                   + "SUM(v.valor_final - c.valor_custo) AS lucro_ou_perda "
                   + "FROM venda v JOIN leilao l ON v.leilao_id = l.id JOIN compra c ON c.item_id = l.item_id "
                   + "GROUP BY YEAR(v.data_venda) ORDER BY periodo";
        return executarResumo(sql);
    }

    /** Ranking de tipos de item mais vendidos (quantidade, faturamento e lucro). */
    public List<EstatisticaCategoriaDTO> obterRankingTiposVendidos() throws Exception {
        String sql = "SELECT t.nome AS categoria, '' AS subcategoria, COUNT(v.id) AS qtd, "
                   + "SUM(v.valor_final) AS faturamento, SUM(v.valor_final - c.valor_custo) AS lucro "
                   + "FROM venda v "
                   + "JOIN leilao l ON v.leilao_id = l.id "
                   + "JOIN item i ON l.item_id = i.id "
                   + "JOIN tipo_item t ON i.tipo_id = t.id "
                   + "JOIN compra c ON c.item_id = i.id "
                   + "GROUP BY t.id, t.nome "
                   + "ORDER BY faturamento DESC, qtd DESC";
        return executarEstatistica(sql);
    }

    /** Sazonalidade: vendas agrupadas por mês (YYYY-MM) e tipo de item. */
    public List<EstatisticaCategoriaDTO> obterSazonalidadeTipoPorMes() throws Exception {
        String sql = "SELECT DATE_FORMAT(v.data_venda, '%Y-%m') AS categoria, t.nome AS subcategoria, "
                   + "COUNT(v.id) AS qtd, SUM(v.valor_final) AS faturamento, "
                   + "SUM(v.valor_final - c.valor_custo) AS lucro "
                   + "FROM venda v "
                   + "JOIN leilao l ON v.leilao_id = l.id "
                   + "JOIN item i ON l.item_id = i.id "
                   + "JOIN tipo_item t ON i.tipo_id = t.id "
                   + "JOIN compra c ON c.item_id = i.id "
                   + "GROUP BY DATE_FORMAT(v.data_venda, '%Y-%m'), t.id, t.nome "
                   + "ORDER BY categoria, faturamento DESC";
        return executarEstatistica(sql);
    }

    /** Ranking de desempenho por UF do comprador (Sul e Sudeste). */
    public List<EstatisticaCategoriaDTO> obterDesempenhoPorUf() throws Exception {
        String sql = "SELECT p.uf AS categoria, e.nome AS subcategoria, COUNT(v.id) AS qtd, "
                   + "SUM(v.valor_final) AS faturamento, SUM(v.valor_final - c.valor_custo) AS lucro "
                   + "FROM venda v "
                   + "JOIN participante p ON v.participante_id = p.id "
                   + "JOIN estado e ON p.uf = e.uf "
                   + "JOIN leilao l ON v.leilao_id = l.id "
                   + "JOIN compra c ON c.item_id = l.item_id "
                   + "GROUP BY p.uf, e.nome "
                   + "ORDER BY faturamento DESC";
        return executarEstatistica(sql);
    }

    /** Top itens mais valiosos vendidos (opcionalmente filtrado por ano e mês). */
    public List<EstatisticaCategoriaDTO> obterTopItensVendidos(Integer ano, Integer mes, int limite) throws Exception {
        StringBuilder sb = new StringBuilder(
                "SELECT i.nome AS categoria, DATE_FORMAT(v.data_venda, '%Y-%m') AS subcategoria, "
              + "1 AS qtd, v.valor_final AS faturamento, (v.valor_final - c.valor_custo) AS lucro "
              + "FROM venda v "
              + "JOIN leilao l ON v.leilao_id = l.id "
              + "JOIN item i ON l.item_id = i.id "
              + "JOIN compra c ON c.item_id = i.id WHERE 1=1 ");
        if (ano != null) sb.append("AND YEAR(v.data_venda) = ? ");
        if (mes != null) sb.append("AND MONTH(v.data_venda) = ? ");
        sb.append("ORDER BY v.valor_final DESC LIMIT ?");

        List<EstatisticaCategoriaDTO> lista = new ArrayList<>();
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            int idx = 1;
            if (ano != null) ps.setInt(idx++, ano);
            if (mes != null) ps.setInt(idx++, mes);
            ps.setInt(idx, limite);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new EstatisticaCategoriaDTO(
                            rs.getString("categoria"),
                            rs.getString("subcategoria"),
                            rs.getInt("qtd"),
                            rs.getDouble("faturamento"),
                            rs.getDouble("lucro")
                    ));
                }
            }
        }
        return lista;
    }

    private List<ResumoPeriodoDTO> executarResumo(String sql) throws Exception {
        List<ResumoPeriodoDTO> lista = new ArrayList<>();
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new ResumoPeriodoDTO(
                        rs.getString("periodo"),
                        rs.getDouble("faturamento"),
                        rs.getDouble("custo_itens_vendidos"),
                        rs.getDouble("lucro_ou_perda")
                ));
            }
        }
        return lista;
    }

    private List<EstatisticaCategoriaDTO> executarEstatistica(String sql) throws Exception {
        List<EstatisticaCategoriaDTO> lista = new ArrayList<>();
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new EstatisticaCategoriaDTO(
                        rs.getString("categoria"),
                        rs.getString("subcategoria"),
                        rs.getInt("qtd"),
                        rs.getDouble("faturamento"),
                        rs.getDouble("lucro")
                ));
            }
        }
        return lista;
    }

    public int contarLeiloesPorStatus(String status) throws Exception {
        String sql = "SELECT COUNT(*) AS total FROM leilao WHERE status = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("total");
            }
        }
        return 0;
    }
}