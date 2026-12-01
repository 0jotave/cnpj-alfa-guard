package com.example.empresa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Locale;

@Entity
@Table(
        name = "empresa",
        uniqueConstraints = @UniqueConstraint(name = "uk_empresa_cnpj", columnNames = "cnpj")
)
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** CNPJ sem máscara, numérico ou alfanumérico: 12 posições [A-Z0-9] + 2 dígitos verificadores. */
    @NotNull
    @Pattern(regexp = "[A-Z0-9]{12}[0-9]{2}", message = "CNPJ em formato inválido")
    @Column(name = "cnpj", nullable = false, length = 14)
    private String cnpj;

    @NotBlank
    @Size(max = 255)
    @Column(name = "razao_social", nullable = false, length = 255)
    private String razaoSocial;

    @Size(max = 255)
    @Column(name = "nome_fantasia", length = 255)
    private String nomeFantasia;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    /** Exigido pelo JPA. */
    protected Empresa() {
    }

    public Empresa(String cnpj, String razaoSocial, String nomeFantasia) {
        this.cnpj = normalizarCnpj(cnpj);
        this.razaoSocial = razaoSocial;
        this.nomeFantasia = nomeFantasia;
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

    /** Remove apenas a máscara; não use \D aqui, pois descartaria as letras do CNPJ. */
    private static String normalizarCnpj(String valor) {
        return valor == null ? null : valor.replaceAll("[./\\-\\s]", "").toUpperCase(Locale.ROOT);
    }

    public Long getId() {
        return id;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = normalizarCnpj(cnpj);
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public void setRazaoSocial(String razaoSocial) {
        this.razaoSocial = razaoSocial;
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
