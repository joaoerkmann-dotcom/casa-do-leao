package service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import interfaces.IServicoConsultaExterno;

public class GsaAuctionsApiService implements IServicoConsultaExterno {

	private static final String ENDPOINT_GSA = "https://api.gsa.gov/assets/gsaauctions/v2/auctions";
	// Chave padrão usada automaticamente se não houver GSA_API_KEY nem chave
	// informada
	private static final String CHAVE_PADRAO = "KDzCwgpgtnfNpBgfhdgCtLLgwqMmgprBkJGPhNpb";

	private final HttpClient httpClient;
	private final ParserXmlGsa parserXml;

	/** Inicializa o cliente HTTP com redirecionamento automático e o parser XML. */
	public GsaAuctionsApiService() {
		this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10))
				.followRedirects(HttpClient.Redirect.NORMAL).build();
		this.parserXml = new ParserXmlGsa();
	}

	/**
	 * Resolve automaticamente a chave: argumento -> variável GSA_API_KEY ->
	 * CHAVE_PADRAO -> DEMO_KEY.
	 */
	public String resolverChaveApi(String apiKeyInformada) {
		if (apiKeyInformada != null && !apiKeyInformada.trim().isEmpty()) {
			return apiKeyInformada.trim();
		}
		String envKey = System.getenv("GSA_API_KEY");
		if (envKey != null && !envKey.trim().isEmpty()) {
			return envKey.trim();
		}
		if (CHAVE_PADRAO != null && !CHAVE_PADRAO.trim().isEmpty()) {
			return CHAVE_PADRAO.trim();
		}
		return "DEMO_KEY";
	}

	/**
	 * Consulta a GSA Auctions API exclusivamente em XML usando chave automática ou
	 * informada.
	 */
	@Override
	public String buscarLeiloesGsaXml(String apiKey) throws Exception {
		String chave = resolverChaveApi(apiKey);
		String url = ENDPOINT_GSA + "?api_key=" + chave + "&format=XML";

		HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).timeout(Duration.ofSeconds(20))
				.header("Accept", "application/xml, text/xml;q=0.9, */*;q=0.8").GET().build();

		HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
		if (response.statusCode() != 200) {
			throw new RuntimeException(
					"Falha na GSA Auctions API (HTTP " + response.statusCode() + "): " + response.body());
		}
		return response.body();
	}

	/** Extrai um resumo textual legível a partir do XML retornado. */
	public String resumirRespostaXml(String xml, int limiteItens) {
		return parserXml.resumirRegistros(xml, limiteItens);
	}
}