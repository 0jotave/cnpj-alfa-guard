package br.com.projeto.empresa;

import br.com.projeto.cnpj.CnpjAlfanumerico;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "empresa")
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * CNPJ normalizado (14 caracteres, sem máscara, maiúsculas). Pode conter letras nas 12
     * primeiras posições (CNPJ alfanumérico); por isso é {@code String}, nunca número.
     */
    @Column(name = "cnpj", length = 14, nullable = false, unique = true, updatable = false)
    private String cnpj;

    @Column(name = "razao_social", length = 150, nullable = false)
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
        this.cnpj = validarCnpj(cnpj);
        setRazaoSocial(razaoSocial);
        this.nomeFantasia = nomeFantasia;
    }

    private static String validarCnpj(String cnpj) {
        String normalizado = CnpjAlfanumerico.normalizar(cnpj);
        if (!CnpjAlfanumerico.isValido(normalizado)) {
            throw new IllegalArgumentException("CNPJ inválido: " + cnpj);
        }
        return normalizado;
    }

    @PrePersist
    void aoCriar() {
        criadoEm = LocalDateTime.now();
        atualizadoEm = criadoEm;
    }

    @PreUpdate
    void aoAtualizar() {
        atualizadoEm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    /** CNPJ sem máscara, como gravado no banco. */
    public String getCnpj() {
        return cnpj;
    }

    /** CNPJ no formato {@code AA.AAA.AAA/AAAA-DD}. */
    public String getCnpjFormatado() {
        return CnpjAlfanumerico.formatar(cnpj);
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public void setRazaoSocial(String razaoSocial) {
        if (razaoSocial == null || razaoSocial.isBlank()) {
            throw new IllegalArgumentException("Razão social é obrigatória");
        }
        this.razaoSocial = razaoSocial.trim();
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Empresa outra)) {
            return false;
        }
        return Objects.equals(cnpj, outra.cnpj);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(cnpj);
    }
}
