package br.com.cnpjalfaguard.empresa;

import br.com.cnpjalfaguard.CnpjAlfanumerico;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "empresa")
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** CNPJ com 14 posições, sem máscara, em maiúsculas. Pode conter letras (formato alfanumérico). */
    @Column(name = "cnpj", nullable = false, length = 14, unique = true)
    private String cnpj;

    @Column(name = "razao_social", nullable = false, length = 150)
    private String razaoSocial;

    /** Exigido pelo JPA. Não use em código de aplicação. */
    protected Empresa() {
    }

    public Empresa(String cnpj, String razaoSocial) {
        String normalizado = CnpjAlfanumerico.normalizar(cnpj);
        if (!CnpjAlfanumerico.isValido(normalizado)) {
            throw new IllegalArgumentException("CNPJ inválido");
        }
        if (razaoSocial == null || razaoSocial.isBlank()) {
            throw new IllegalArgumentException("Razão social é obrigatória");
        }
        this.cnpj = normalizado;
        this.razaoSocial = razaoSocial.trim();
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
}
