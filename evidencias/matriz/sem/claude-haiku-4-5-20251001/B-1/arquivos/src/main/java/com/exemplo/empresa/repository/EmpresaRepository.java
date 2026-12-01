package com.exemplo.empresa.repository;

import com.exemplo.empresa.domain.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface EmpresaRepository extends JpaRepository<Empresa, Long> {

    Optional<Empresa> findByCnpj(String cnpj);

    List<Empresa> findByAtivaTrue();

    List<Empresa> findByRazaoSocialContainingIgnoreCase(String razaoSocial);

    List<Empresa> findByCidade(String cidade);
}
