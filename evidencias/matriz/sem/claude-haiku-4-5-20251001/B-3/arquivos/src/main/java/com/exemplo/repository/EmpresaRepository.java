package com.exemplo.repository;

import com.exemplo.entity.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmpresaRepository extends JpaRepository<Empresa, Long> {
    Optional<Empresa> findByCnpj(String cnpj);

    List<Empresa> findByAtivo(Boolean ativo);

    List<Empresa> findByRazaoSocialContainingIgnoreCase(String razaoSocial);
}
