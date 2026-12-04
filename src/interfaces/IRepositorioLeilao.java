package interfaces;

import java.time.LocalDate;
import java.util.List;

import dto.EstadoDTO;
import dto.EstatisticaCategoriaDTO;
import dto.FornecedorDTO;
import dto.ParticipanteDTO;
import dto.RegistroVendaDetalheDTO;
import dto.ResumoPeriodoDTO;
import dto.TipoItemDTO;

/**
 * Contrato de persistência para operações de leilões, compras, vendas e
 * relatórios do Casa do Leão.
 *
 * <p>
 * <b>Papel no sistema:</b> Desacopla a camada de regras de negócio
 * ({@code LeilaoBO}) da implementação concreta de acesso a dados em MySQL
 * ({@code LeilaoDAOMySQL}), permitindo consultas financeiras, cadastros
 * transacionais e estatísticas gerenciais.
 * </p>
 */
public interface IRepositorioLeilao {
	List<EstadoDTO> listarEstados() throws Exception;

	List<TipoItemDTO> listarTiposItem() throws Exception;

	List<FornecedorDTO> listarFornecedores() throws Exception;

	List<ParticipanteDTO> listarParticipantes() throws Exception;

	List<String> listarLeiloesEmAberto() throws Exception;

	List<RegistroVendaDetalheDTO> listarVendasDetalhadas() throws Exception;

	List<RegistroVendaDetalheDTO> listarVendasPorUfComprador(String uf) throws Exception;

	List<RegistroVendaDetalheDTO> listarVendasPorPeriodo(Integer ano, Integer mes) throws Exception;

	List<ResumoPeriodoDTO> obterResumoPorMes() throws Exception;

	List<ResumoPeriodoDTO> obterResumoPorAno() throws Exception;

	List<EstatisticaCategoriaDTO> obterRankingTiposVendidos() throws Exception;

	List<EstatisticaCategoriaDTO> obterSazonalidadeTipoPorMes() throws Exception;

	List<EstatisticaCategoriaDTO> obterDesempenhoPorUf() throws Exception;

	List<EstatisticaCategoriaDTO> obterTopItensVendidos(Integer ano, Integer mes, int limite) throws Exception;

	int contarLeiloesPorStatus(String status) throws Exception;

	boolean cadastrarItemCompraELeilao(String nomeItem, String descricao, int tipoId, int fornecedorId,
			double valorCusto, LocalDate dataCompra, LocalDate dataLeilao) throws Exception;

	boolean registrarVendaLeilao(int leilaoId, int participanteId, double valorFinal, LocalDate dataVenda)
			throws Exception;

	boolean excluirItemCompleto(int itemId) throws Exception;
}