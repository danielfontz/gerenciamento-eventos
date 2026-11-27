package com.danielfontz.gerenciamento_eventos.service;

import com.danielfontz.gerenciamento_eventos.dto.ApiKeyResponse;
import com.danielfontz.gerenciamento_eventos.exception.BusinessException;
import com.danielfontz.gerenciamento_eventos.exception.ResourceNotFoundException;
import com.danielfontz.gerenciamento_eventos.exception.UnauthorizedException;
import com.danielfontz.gerenciamento_eventos.model.ApiKey;
import com.danielfontz.gerenciamento_eventos.repository.ApiKeyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class ApiKeyService {

    private final ApiKeyRepository repository;

    public ApiKeyService(ApiKeyRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ApiKeyResponse> listarTodas() {
        return repository.findAll().stream()
                .map(ApiKeyResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<ApiKey> validarChave(String chave) {
        if (chave == null || chave.isBlank()) {
            return Optional.empty();
        }
        return repository.findByChaveAndAtivaTrue(chave);
    }

    @Transactional(readOnly = true)
    public ApiKeyResponse validarChaveOuFalhar(String chave) {
        return validarChave(chave)
                .map(ApiKeyResponse::from)
                .orElseThrow(() -> new UnauthorizedException("Chave de API inválida ou revogada."));
    }

    public ApiKeyResponse gerarChave(String proprietario, String nivelAcesso) {
        String nivel = (nivelAcesso == null || nivelAcesso.isBlank())
                ? "USER"
                : nivelAcesso.trim().toUpperCase();

        if (!nivel.equals("USER") && !nivel.equals("ADMIN")) {
            throw new BusinessException("Nível de acesso inválido. Use 'USER' ou 'ADMIN'.");
        }

        String novaChave = "evk_" + UUID.randomUUID().toString().replace("-", "");
        ApiKey apiKey = new ApiKey(proprietario, novaChave, nivel);
        return ApiKeyResponse.from(repository.save(apiKey));
    }

    public void revogarChave(Long id) {
        ApiKey apiKey = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Chave de API não encontrada com id " + id));
        apiKey.setAtiva(false);
        repository.save(apiKey);
    }
}
