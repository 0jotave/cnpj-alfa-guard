package com.example.projeto.empresa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

@Entity
@Table(name = "empresa")
public class Empresa {

    private static final int TAMANHO_CNPJ = 14;

    // 12 primeiras posições: dígitos ou letras A-Z (CNPJ alfanumérico); 2 últimas: dígitos verificadores.
    private static final Pattern PADRAO_CNPJ = Pattern.compile("[0-9A-Z]{12}[0-9]{2}");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cnpj", nullable = false, unique = true, length = TAMANHO_CNPJ)
    private String cnpj;

    @Column(name = "razao_social", nullable = false, length = 150)
    private String razaoSocial;

    @Column(name = "nome_fantasia", length = 150)
    private String nomeFantasia;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    protected Empresa() {
        // exigido pelo JPA
    }

    public Empresa(String cnpj, String razaoSocial, String nomeFantasia) {
        this.cnpj = normalizarCnpj(cnpj);
        this.razaoSocial = Objects.requireNonNull(razaoSocial, "razaoSocial é obrigatória");
        this.nomeFantasia = nomeFantasia;
    }

    /**
     * Aceita o CNPJ com ou sem máscara (ex.: "12.ABC.345/01DE-35") e persiste
     * os 14 caracteres em maiúsculas, sem pontuação. Não valida os dígitos verificadores.
     */
    static String normalizarCnpj(String cnpj) {
        Objects.requireNonNull(cnpj, "cnpj é obrigatório");
        String limpo = cnpj.replaceAll("[./\\-\\s]", "").toUpperCase(Locale.ROOT);
        if (!PADRAO_CNPJ.matcher(limpo).matches()) {
            throw new IllegalArgumentException("CNPJ inválido: " + cnpj);
        }
        return limpo;
    }

    @PrePersist
    void aoCriar() {
        LocalDateTime agora = LocalDateTime.now();
        this.criadoEm = agora;
        this.atualizadoEm = agora;
    }

    @PreUpdate
    void aoAtualizar() {
        this.atualizadoEm = LocalDateTime.now();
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

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    /** Igualdade pelo CNPJ, que é a chave de negócio e não muda após a criação. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Empresa other)) return false;
        return cnpj != null && cnpj.equals(other.cnpj);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(cnpj);
    }
}
