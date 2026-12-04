package interfaces;

/**
 * Contrato para integração com serviços externos de leilões no sistema Casa do
 * Leão.
 *
 * <p>
 * <b>Papel no sistema:</b> Abstrai o acesso a fontes externas de lotes (como a
 * GSA Auctions API em formato XML/texto) para que a camada de negócio consulte
 * dados externos sem depender diretamente de detalhes HTTP.
 * </p>
 */
public interface IServicoConsultaExterno {

	/**
	 * Consulta lotes externos utilizando a chave de API informada ou automática.
	 */
	String buscarLeiloesGsaXml(String apiKey) throws Exception;
}