package br.com.exemplo.fornecedores;

import br.com.exemplo.fornecedores.domain.FornecedorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FornecedorApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private FornecedorRepository repository;

    @BeforeEach
    void limpar() {
        repository.deleteAll();
    }

    @Test
    void criaEDevolveCnpjFormatado() throws Exception {
        criar(CnpjFixtures.CNPJ_A)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cnpj").value("11.222.333/0001-81"));
    }

    @Test
    void recusaDvErradoEDuplicado() throws Exception {
        criar(CnpjFixtures.CNPJ_DV_ERRADO).andExpect(status().isBadRequest());
        criar(CnpjFixtures.CNPJ_A).andExpect(status().isCreated());
        criar(CnpjFixtures.CNPJ_A).andExpect(status().isConflict());
    }

    @Test
    void buscaAtualizaERemove() throws Exception {
        criar(CnpjFixtures.CNPJ_A);
        Long id = repository.findAll().getFirst().getId();

        mvc.perform(get("/fornecedores/" + id)).andExpect(status().isOk());
        mvc.perform(put("/fornecedores/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(corpo(CnpjFixtures.CNPJ_B)))
                .andExpect(jsonPath("$.cnpj").value("11.444.777/0001-61"));
        mvc.perform(delete("/fornecedores/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/fornecedores/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void exportaLayoutFixoComZerosAEsquerda() throws Exception {
        criar(CnpjFixtures.CNPJ_COM_ZEROS);

        mvc.perform(get("/fornecedores/exportacao"))
                .andExpect(content().string(startsWith("100000000000191Fornecedor Teste")));
    }

    private ResultActions criar(String cnpj) throws Exception {
        return mvc.perform(post("/fornecedores").contentType(MediaType.APPLICATION_JSON).content(corpo(cnpj)));
    }

    private String corpo(String cnpj) {
        return "{\"cnpj\": \"%s\", \"razaoSocial\": \"Fornecedor Teste\"}".formatted(cnpj);
    }
}
