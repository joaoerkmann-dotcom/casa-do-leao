package dao;

import java.time.LocalDate;
import java.util.List;

import dto.EstadoDTO;
import dto.EstatisticaCategoriaDTO;
import dto.FornecedorDTO;
import dto.ParticipanteDTO;
import dto.RegistroVendaDetalheDTO;
import dto.ResumoPeriodoDTO;
import dto.TipoItemDTO;
import interfaces.IRepositorioLeilao;

public class LeilaoDAOMySQL implements IRepositorioLeilao {

	private final CadastroVendaDAO cadastroDao = new CadastroVendaDAO();
	private final ConsultaLeilaoDAO consultaDao = new ConsultaLeilaoDAO();
	private final RelatorioLeilaoDAO relatorioDao = new RelatorioLeilaoDAO();

	@Override
	public List<EstadoDTO> listarEstados() throws Exception {
		return relatorioDao.listarEstados();
	}

	@Override
	public List<TipoItemDTO> listarTiposItem() throws Exception {
		return relatorioDao.listarTiposItem();
	}

	@Override
	public List<FornecedorDTO> listarFornecedores() throws Exception {
		return relatorioDao.listarFornecedores();
	}

	@Override
	public List<ParticipanteDTO> listarParticipantes() throws Exception {
		return relatorioDao.listarParticipantes();
	}

	@Override
	public List<String> listarLeiloesEmAberto() throws Exception {
		return cadastroDao.listarLeiloesEmAberto();
	}

	@Override
	public List<RegistroVendaDetalheDTO> listarVendasDetalhadas() throws Exception {
		return consultaDao.listarVendasDetalhadas();
	}

	@Override
	public List<RegistroVendaDetalheDTO> listarVendasPorUfComprador(String uf) throws Exception {
		return consultaDao.listarVendasPorUfComprador(uf);
	}

	@Override
	public List<RegistroVendaDetalheDTO> listarVendasPorPeriodo(Integer ano, Integer mes) throws Exception {
		return consultaDao.listarVendasPorPeriodo(ano, mes);
	}

	@Override
	public List<ResumoPeriodoDTO> obterResumoPorMes() throws Exception {
		return relatorioDao.obterResumoPorMes();
	}

	@Override
	public List<ResumoPeriodoDTO> obterResumoPorAno() throws Exception {
		return relatorioDao.obterResumoPorAno();
	}

	@Override
	public List<EstatisticaCategoriaDTO> obterRankingTiposVendidos() throws Exception {
		return relatorioDao.obterRankingTiposVendidos();
	}

	@Override
	public List<EstatisticaCategoriaDTO> obterSazonalidadeTipoPorMes() throws Exception {
		return relatorioDao.obterSazonalidadeTipoPorMes();
	}

	@Override
	public List<EstatisticaCategoriaDTO> obterDesempenhoPorUf() throws Exception {
		return relatorioDao.obterDesempenhoPorUf();
	}

	@Override
	public List<EstatisticaCategoriaDTO> obterTopItensVendidos(Integer ano, Integer mes, int limite) throws Exception {
		return relatorioDao.obterTopItensVendidos(ano, mes, limite);
	}

	@Override
	public int contarLeiloesPorStatus(String status) throws Exception {
		return relatorioDao.contarLeiloesPorStatus(status);
	}

	@Override
	public boolean cadastrarItemCompraELeilao(String nomeItem, String descricao, int tipoId, int fornecedorId,
			double valorCusto, LocalDate dataCompra, LocalDate dataLeilao) throws Exception {
		return cadastroDao.cadastrarItemCompraELeilao(nomeItem, descricao, tipoId, fornecedorId, valorCusto, dataCompra,
				dataLeilao);
	}

	@Override
	public boolean registrarVendaLeilao(int leilaoId, int participanteId, double valorFinal, LocalDate dataVenda)
			throws Exception {
		return cadastroDao.registrarVendaLeilao(leilaoId, participanteId, valorFinal, dataVenda);
	}

	@Override
	public boolean excluirItemCompleto(int itemId) throws Exception {
		return cadastroDao.excluirItemCompleto(itemId);
	}
}