package com.danielfontz.gerenciamento_eventos.service;

import com.danielfontz.gerenciamento_eventos.dto.LocalRequest;
import com.danielfontz.gerenciamento_eventos.dto.LocalResponse;
import com.danielfontz.gerenciamento_eventos.exception.ConflictException;
import com.danielfontz.gerenciamento_eventos.exception.LocalNotFoundException;
import com.danielfontz.gerenciamento_eventos.model.Local;
import com.danielfontz.gerenciamento_eventos.repository.LocalRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LocalService {

    private final LocalRepository repository;

    public LocalService(LocalRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<LocalResponse> listar(Pageable pageable) {
        return repository.findAll(pageable).map(LocalResponse::from);
    }

    @Transactional(readOnly = true)
    public LocalResponse buscarPorId(Long id) {
        Local local = repository.findById(id)
                .orElseThrow(() -> new LocalNotFoundException(id));
        return LocalResponse.from(local);
    }

    public LocalResponse criar(LocalRequest request) {
        if (repository.existsByNomeIgnoreCase(request.nome())) {
            throw new ConflictException("Já existe um local com o nome '" + request.nome() + "'");
        }
        Local local = new Local(request.nome(), request.endereco(), request.cidade());
        return LocalResponse.from(repository.save(local));
    }

    public LocalResponse atualizarOuCriar(Long id, LocalRequest request) {
        Local saved = repository.findById(id)
                .map(local -> {
                    boolean nomeAlterado = !local.getNome().equalsIgnoreCase(request.nome());
                    if (nomeAlterado && repository.existsByNomeIgnoreCase(request.nome())) {
                        throw new ConflictException("Já existe um local com o nome '" + request.nome() + "'");
                    }
                    local.setNome(request.nome());
                    local.setEndereco(request.endereco());
                    local.setCidade(request.cidade());
                    return repository.save(local);
                })
                .orElseGet(() -> {
                    if (repository.existsByNomeIgnoreCase(request.nome())) {
                        throw new ConflictException("Já existe um local com o nome '" + request.nome() + "'");
                    }
                    return repository.save(new Local(request.nome(), request.endereco(), request.cidade()));
                });
        return LocalResponse.from(saved);
    }

    public void deletar(Long id) {
        Local local = repository.findById(id)
                .orElseThrow(() -> new LocalNotFoundException(id));

        if (local.getEvento() != null) {
            local.getEvento().setLocal(null);
            local.setEvento(null);
        }

        repository.delete(local);
    }

    @Transactional(readOnly = true)
    public Page<LocalResponse> buscarPorCidade(String cidade, Pageable pageable) {
        return repository.findByCidadeIgnoreCase(cidade, pageable).map(LocalResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<LocalResponse> buscarPorNome(String nome, Pageable pageable) {
        return repository.findByNomeContainingIgnoreCase(nome, pageable).map(LocalResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<LocalResponse> buscarPorEndereco(String endereco, Pageable pageable) {
        return repository.findByEnderecoContainingIgnoreCase(endereco, pageable).map(LocalResponse::from);
    }
}
