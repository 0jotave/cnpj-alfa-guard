package com.example.empresas;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

@Entity
@Table(name = "empresas")
public class Empresa {

    // 12 posições alfanuméricas + 2 dígitos verificadores numéricos
    private static final Pattern FORMATO_CNPJ = Pattern.compile("[0-9A-Z]{12}[0-9]{2}");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cnpj", nullable = false, updatable = false, unique = true, length = 14)
    private String cnpj;

    @Column(name = "razao_social", nullable = false, length = 255)
    private String razaoSocial;

    @Column(name = "nome_fantasia", length = 255)
    private String nomeFantasia;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    protected Empresa() {
        // exigido pelo JPA
    }

    public Empresa(String cnpj, String razaoSocial, String nomeFantasia) {
        this.cnpj = normalizarCnpj(cnpj);
        this.razaoSocial = Objects.requireNonNull(razaoSocial, "razaoSocial é obrigatória");
        this.nomeFantasia = nomeFantasia;
    }

    /** Remove a máscara, converte para maiúsculas e verifica o formato (não calcula os DVs). */
    private static String normalizarCnpj(String valor) {
        Objects.requireNonNull(valor, "cnpj é obrigatório");
        String normalizado = valor.replaceAll("[./\\-\\s]", "").toUpperCase(Locale.ROOT);
        if (!FORMATO_CNPJ.matcher(normalizado).matches()) {
            throw new IllegalArgumentException("CNPJ em formato inválido");
        }
        return normalizado;
    }

    @PrePersist
    void aoCriar() {
        criadoEm = Instant.now();
        atualizadoEm = criadoEm;
    }

    @PreUpdate
    void aoAtualizar() {
        atualizadoEm = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getCnpj() {
        return cnpj;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public void setRazaoSocial(String razaoSocial) {
        this.razaoSocial = Objects.requireNonNull(razaoSocial, "razaoSocial é obrigatória");
    }

    public String getNomeFantasia() {
        return nomeFantasia;
    }

    public void setNomeFantasia(String nomeFantasia) {
        this.nomeFantasia = nomeFantasia;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public Instant getAtualizadoEm() {
        return atualizadoEm;
    }
}
