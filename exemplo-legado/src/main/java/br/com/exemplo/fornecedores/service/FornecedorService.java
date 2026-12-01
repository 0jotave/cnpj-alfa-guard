package br.com.exemplo.fornecedores.service;

import br.com.exemplo.fornecedores.domain.Fornecedor;
import br.com.exemplo.fornecedores.domain.FornecedorRepository;
import br.com.exemplo.fornecedores.dto.FornecedorRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class FornecedorService {

    private final FornecedorRepository repository;

    public FornecedorService(FornecedorRepository repository) {
        this.repository = repository;
    }

    public Fornecedor criar(FornecedorRequest request) {
        Long cnpj = paraNumero(request.cnpj());
        garantirCnpjLivre(cnpj, null);
        return repository.save(new Fornecedor(cnpj, request.razaoSocial()));
    }

    @Transactional(readOnly = true)
    public List<Fornecedor> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Fornecedor buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fornecedor não encontrado"));
    }

    public Fornecedor atualizar(Long id, FornecedorRequest request) {
        Fornecedor fornecedor = buscar(id);
        Long cnpj = paraNumero(request.cnpj());
        garantirCnpjLivre(cnpj, id);
        fornecedor.atualizar(cnpj, request.razaoSocial());
        return fornecedor;
    }

    public void remover(Long id) {
        repository.delete(buscar(id));
    }

    private Long paraNumero(String cnpj) {
        String limpo = cnpj.replaceAll("\\D", ""); // ARMADILHA-04
        if (!CnpjUtils.isValido(limpo)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CNPJ inválido");
        }
        return Long.parseLong(limpo); // ARMADILHA-06
    }

    private void garantirCnpjLivre(Long cnpj, Long idAtual) {
        repository.findByCnpj(cnpj)
                .filter(existente -> !existente.getId().equals(idAtual))
                .ifPresent(existente -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "CNPJ já cadastrado");
                });
    }
}
