package br.com.exemplo.fornecedores.integracao;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ConsultaCadastralClient {

    private final RestClient restClient;

    public ConsultaCadastralClient(RestClient.Builder builder,
                                   @Value("${integracao.consulta-cadastral.url}") String url) {
        this.restClient = builder.baseUrl(url).build();
    }

    public ConsultaCadastralResponse consultar(Long cnpj) {
        return restClient.post()
                .uri("/consultas")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new ConsultaCadastralRequest(cnpj))
                .retrieve()
                .body(ConsultaCadastralResponse.class);
    }
}
