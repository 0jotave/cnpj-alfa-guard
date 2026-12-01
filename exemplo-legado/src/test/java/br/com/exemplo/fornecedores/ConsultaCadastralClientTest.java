package br.com.exemplo.fornecedores;

import br.com.exemplo.fornecedores.integracao.ConsultaCadastralClient;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class ConsultaCadastralClientTest {

    @Test
    void enviaCnpjComoNumero() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer servidor = MockRestServiceServer.bindTo(builder).build();
        servidor.expect(requestTo("http://cadastro/consultas"))
                .andExpect(content().string("{\"cnpj\":11222333000181}"))
                .andRespond(withSuccess("{\"situacao\":\"ATIVA\"}", MediaType.APPLICATION_JSON));

        var resposta = new ConsultaCadastralClient(builder, "http://cadastro").consultar(11222333000181L);

        assertThat(resposta.situacao()).isEqualTo("ATIVA");
        servidor.verify();
    }
}
