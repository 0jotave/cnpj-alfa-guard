package br.com.empresa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;

@Entity
@Table(name = "empresa")
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 14 caracteres, sem máscara e em maiúsculas. Pode conter letras. */
    @Column(name = "cnpj", nullable = false, unique = true, updatable = false, length = 14)
    private String cnpj;

    @Column(name = "razao_social", nullable = false, length = 150)
    private String razaoSocial;

    @Column(name = "nome_fantasia", length = 150)
    private String nomeFantasia;

    /** Exigido pelo JPA. */
    protected Empresa() {
    }

    public Empresa(String cnpj, String razaoSocial, String nomeFantasia) {
        String normalizado = CnpjAlfanumerico.normalizar(cnpj);
        if (!CnpjAlfanumerico.isValido(normalizado)) {
            throw new IllegalArgumentException("CNPJ inválido");
        }
        this.cnpj = normalizado;
        setRazaoSocial(razaoSocial);
        this.nomeFantasia = nomeFantasia;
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
        this.razaoSocial = Objects.requireNonNull(razaoSocial, "razaoSocial");
    }

    public String getNomeFantasia() {
        return nomeFantasia;
    }

    public void setNomeFantasia(String nomeFantasia) {
        this.nomeFantasia = nomeFantasia;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Empresa outra && cnpj != null && cnpj.equals(outra.getCnpj()));
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getCnpj());
    }
}
