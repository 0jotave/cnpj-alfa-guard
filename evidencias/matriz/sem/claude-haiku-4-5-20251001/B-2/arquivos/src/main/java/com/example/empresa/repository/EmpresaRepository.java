package com.example.empresa.repository;

import com.example.empresa.entity.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmpresaRepository extends JpaRepository<Empresa, Long> {

    Optional<Empresa> findByCnpj(String cnpj);

    List<Empresa> findByAtivaTrue();

    List<Empresa> findByNomeContainingIgnoreCase(String nome);

    @Query("SELECT e FROM Empresa e WHERE e.cnpj = :cnpj")
    Optional<Empresa> buscarPorCnpj(@Param("cnpj") String cnpj);

    @Query("SELECT e FROM Empresa e WHERE e.ativa = true ORDER BY e.nome")
    List<Empresa> buscarTodosAtivos();

    @Query("SELECT COUNT(e) FROM Empresa e WHERE e.ativa = true")
    long contarAtivas();
}
