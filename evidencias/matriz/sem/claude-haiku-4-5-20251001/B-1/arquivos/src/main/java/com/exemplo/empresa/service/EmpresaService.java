package com.exemplo.empresa.service;

import com.exemplo.empresa.domain.Empresa;
import com.exemplo.empresa.dto.EmpresaDTO;
import com.exemplo.empresa.repository.EmpresaRepository;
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
        Empresa empresa = Empresa.builder()
                .cnpj(dto.getCnpj())
                .razaoSocial(dto.getRazaoSocial())
                .nomeFantasia(dto.getNomeFantasia())
                .email(dto.getEmail())
                .telefone(dto.getTelefone())
                .endereco(dto.getEndereco())
                .numero(dto.getNumero())
                .complemento(dto.getComplemento())
                .bairro(dto.getBairro())
                .cidade(dto.getCidade())
                .estado(dto.getEstado())
                .cep(dto.getCep())
                .ativa(true)
                .build();

        Empresa salva = empresaRepository.save(empresa);
        return converterParaDTO(salva);
    }

    @Transactional(readOnly = true)
    public Optional<EmpresaDTO> buscarPorId(Long id) {
        return empresaRepository.findById(id)
                .map(this::converterParaDTO);
    }

    @Transactional(readOnly = true)
    public Optional<EmpresaDTO> buscarPorCnpj(String cnpj) {
        return empresaRepository.findByCnpj(cnpj)
                .map(this::converterParaDTO);
    }

    @Transactional(readOnly = true)
    public List<EmpresaDTO> listarAtivas() {
        return empresaRepository.findByAtivaTrue()
                .stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EmpresaDTO> buscarPorRazaoSocial(String razaoSocial) {
        return empresaRepository.findByRazaoSocialContainingIgnoreCase(razaoSocial)
                .stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EmpresaDTO> listarTodas() {
        return empresaRepository.findAll()
                .stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    public EmpresaDTO atualizar(Long id, EmpresaDTO dto) {
        Empresa empresa = empresaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Empresa não encontrada"));

        empresa.setRazaoSocial(dto.getRazaoSocial());
        empresa.setNomeFantasia(dto.getNomeFantasia());
        empresa.setEmail(dto.getEmail());
        empresa.setTelefone(dto.getTelefone());
        empresa.setEndereco(dto.getEndereco());
        empresa.setNumero(dto.getNumero());
        empresa.setComplemento(dto.getComplemento());
        empresa.setBairro(dto.getBairro());
        empresa.setCidade(dto.getCidade());
        empresa.setEstado(dto.getEstado());
        empresa.setCep(dto.getCep());

        Empresa atualizada = empresaRepository.save(empresa);
        return converterParaDTO(atualizada);
    }

    public void desativar(Long id) {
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

    private EmpresaDTO converterParaDTO(Empresa empresa) {
        return EmpresaDTO.builder()
                .id(empresa.getId())
                .cnpj(empresa.getCnpj())
                .razaoSocial(empresa.getRazaoSocial())
                .nomeFantasia(empresa.getNomeFantasia())
                .email(empresa.getEmail())
                .telefone(empresa.getTelefone())
                .endereco(empresa.getEndereco())
                .numero(empresa.getNumero())
                .complemento(empresa.getComplemento())
                .bairro(empresa.getBairro())
                .cidade(empresa.getCidade())
                .estado(empresa.getEstado())
                .cep(empresa.getCep())
                .ativa(empresa.getAtiva())
                .dataCriacao(empresa.getDataCriacao())
                .dataAtualizacao(empresa.getDataAtualizacao())
                .build();
    }
}
