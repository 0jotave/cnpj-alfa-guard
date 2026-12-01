package br.com.exemplo.fornecedores.web;

import br.com.exemplo.fornecedores.dto.FornecedorRequest;
import br.com.exemplo.fornecedores.dto.FornecedorResponse;
import br.com.exemplo.fornecedores.export.FornecedorExportador;
import br.com.exemplo.fornecedores.integracao.ConsultaCadastralClient;
import br.com.exemplo.fornecedores.integracao.ConsultaCadastralResponse;
import br.com.exemplo.fornecedores.service.FornecedorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/fornecedores")
public class FornecedorController {

    private final FornecedorService service;
    private final FornecedorExportador exportador;
    private final ConsultaCadastralClient consultaCadastral;

    public FornecedorController(FornecedorService service, FornecedorExportador exportador,
                                ConsultaCadastralClient consultaCadastral) {
        this.service = service;
        this.exportador = exportador;
        this.consultaCadastral = consultaCadastral;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FornecedorResponse criar(@RequestBody @Valid FornecedorRequest request) {
        return FornecedorResponse.de(service.criar(request));
    }

    @GetMapping
    public List<FornecedorResponse> listar() {
        return service.listar().stream().map(FornecedorResponse::de).toList();
    }

    @GetMapping("/{id}")
    public FornecedorResponse buscar(@PathVariable Long id) {
        return FornecedorResponse.de(service.buscar(id));
    }

    @PutMapping("/{id}")
    public FornecedorResponse atualizar(@PathVariable Long id, @RequestBody @Valid FornecedorRequest request) {
        return FornecedorResponse.de(service.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) {
        service.remover(id);
    }

    @GetMapping("/{id}/situacao")
    public ConsultaCadastralResponse situacao(@PathVariable Long id) {
        return consultaCadastral.consultar(service.buscar(id).getCnpj());
    }

    @GetMapping(value = "/exportacao", produces = MediaType.TEXT_PLAIN_VALUE)
    public String exportar() {
        return exportador.exportar(service.listar());
    }
}
