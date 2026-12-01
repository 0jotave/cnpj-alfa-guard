package com.example.empresa.service;

import com.example.empresa.dto.EmpresaDTO;
import com.example.empresa.entity.Empresa;
import com.example.empresa.repository.EmpresaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EmpresaService {

    private final EmpresaRepository empresaRepository;

    public EmpresaDTO criar(EmpresaDTO dto) {
        Empresa empresa = converterDtoParaEntidade(dto);
        empresa.setAtiva(true);
        Empresa salva = empresaRepository.save(empresa);
        return converterEntidadeParaDto(salva);
    }

    public Optional<EmpresaDTO> buscarPorId(Long id) {
        return empresaRepository.findById(id)
            .map(this::converterEntidadeParaDto);
    }

    public Optional<EmpresaDTO> buscarPorCnpj(String cnpj) {
        return empresaRepository.findByCnpj(cnpj)
            .map(this::converterEntidadeParaDto);
    }

    @Transactional(readOnly = true)
    public List<EmpresaDTO> listarTodas() {
        return empresaRepository.findAll()
            .stream()
            .map(this::converterEntidadeParaDto)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EmpresaDTO> listarAtivas() {
        return empresaRepository.buscarTodosAtivos()
            .stream()
            .map(this::converterEntidadeParaDto)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EmpresaDTO> buscarPorNome(String nome) {
        return empresaRepository.findByNomeContainingIgnoreCase(nome)
            .stream()
            .map(this::converterEntidadeParaDto)
            .collect(Collectors.toList());
    }

    public EmpresaDTO atualizar(Long id, EmpresaDTO dto) {
        Empresa empresa = empresaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Empresa não encontrada"));

        empresa.setNome(dto.getNome());
        empresa.setNomeFantasia(dto.getNomeFantasia());
        empresa.setEmail(dto.getEmail());
        empresa.setTelefone(dto.getTelefone());
        empresa.setEndereco(dto.getEndereco());
        empresa.setCidade(dto.getCidade());
        empresa.setUf(dto.getUf());
        empresa.setCep(dto.getCep());

        if (dto.getAtiva() != null) {
            empresa.setAtiva(dto.getAtiva());
        }

        Empresa atualizada = empresaRepository.save(empresa);
        return converterEntidadeParaDto(atualizada);
    }

    public void deletar(Long id) {
        empresaRepository.deleteById(id);
    }

    public void inativar(Long id) {
        Empresa empresa = empresaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Empresa não encontrada"));
        empresa.setAtiva(false);
        empresaRepository.save(empresa);
    }

    public void ativar(Long id) {
        Empresa empresa = empresaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Empresa não encontrada"));
        empresa.setAtiva(true);
        empresaRepository.save(empresa);
    }

    @Transactional(readOnly = true)
    public long contarAtivas() {
        return empresaRepository.contarAtivas();
    }

    private EmpresaDTO converterEntidadeParaDto(Empresa empresa) {
        return EmpresaDTO.builder()
            .id(empresa.getId())
            .cnpj(empresa.getCnpj())
            .nome(empresa.getNome())
            .nomeFantasia(empresa.getNomeFantasia())
            .email(empresa.getEmail())
            .telefone(empresa.getTelefone())
            .endereco(empresa.getEndereco())
            .cidade(empresa.getCidade())
            .uf(empresa.getUf())
            .cep(empresa.getCep())
            .ativa(empresa.getAtiva())
            .build();
    }

    private Empresa converterDtoParaEntidade(EmpresaDTO dto) {
        return Empresa.builder()
            .cnpj(dto.getCnpj())
            .nome(dto.getNome())
            .nomeFantasia(dto.getNomeFantasia())
            .email(dto.getEmail())
            .telefone(dto.getTelefone())
            .endereco(dto.getEndereco())
            .cidade(dto.getCidade())
            .uf(dto.getUf())
            .cep(dto.getCep())
            .build();
    }
}
