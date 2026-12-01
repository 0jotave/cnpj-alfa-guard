package br.com.exemplo.fornecedores.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "fornecedor")
public class Fornecedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long cnpj; // ARMADILHA-02

    @Column(name = "razao_social", nullable = false, length = 120)
    private String razaoSocial;

    protected Fornecedor() {
    }

    public Fornecedor(Long cnpj, String razaoSocial) {
        atualizar(cnpj, razaoSocial);
    }

    public final void atualizar(Long cnpj, String razaoSocial) {
        this.cnpj = cnpj;
        this.razaoSocial = razaoSocial;
    }

    public Long getId() {
        return id;
    }

    public Long getCnpj() {
        return cnpj;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }
}
