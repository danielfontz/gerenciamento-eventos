package com.danielfontz.gerenciamento_eventos.service;

import com.danielfontz.gerenciamento_eventos.dto.ParticipanteRequest;
import com.danielfontz.gerenciamento_eventos.dto.ParticipanteResponse;
import com.danielfontz.gerenciamento_eventos.exception.ConflictException;
import com.danielfontz.gerenciamento_eventos.exception.ParticipanteNotFoundException;
import com.danielfontz.gerenciamento_eventos.model.Participante;
import com.danielfontz.gerenciamento_eventos.repository.ParticipanteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ParticipanteService {

    private final ParticipanteRepository repository;

    public ParticipanteService(ParticipanteRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<ParticipanteResponse> listar(Pageable pageable) {
        return repository.findAll(pageable).map(ParticipanteResponse::from);
    }

    @Transactional(readOnly = true)
    public ParticipanteResponse buscarPorId(Long id) {
        Participante participante = repository.findById(id)
                .orElseThrow(() -> new ParticipanteNotFoundException(id));
        return ParticipanteResponse.from(participante);
    }

    public ParticipanteResponse criar(ParticipanteRequest request) {
        if (repository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("Já existe um participante com o e-mail " + request.email());
        }
        Participante participante = new Participante(request.nome(), request.email(), request.telefone());
        return ParticipanteResponse.from(repository.save(participante));
    }

    public ParticipanteResponse atualizarOuCriar(Long id, ParticipanteRequest request) {
        Participante saved = repository.findById(id)
                .map(participante -> {
                    boolean emailAlterado = !participante.getEmail().equalsIgnoreCase(request.email());
                    if (emailAlterado && repository.existsByEmailIgnoreCase(request.email())) {
                        throw new ConflictException("Já existe um participante com o e-mail " + request.email());
                    }
                    participante.setNome(request.nome());
                    participante.setEmail(request.email());
                    participante.setTelefone(request.telefone());
                    return repository.save(participante);
                })
                .orElseGet(() -> {
                    if (repository.existsByEmailIgnoreCase(request.email())) {
                        throw new ConflictException("Já existe um participante com o e-mail " + request.email());
                    }
                    return repository.save(new Participante(request.nome(), request.email(), request.telefone()));
                });
        return ParticipanteResponse.from(saved);
    }

    public void deletar(Long id) {
        Participante participante = repository.findById(id)
                .orElseThrow(() -> new ParticipanteNotFoundException(id));
        repository.delete(participante);
    }

    @Transactional(readOnly = true)
    public Page<ParticipanteResponse> buscarPorNome(String nome, Pageable pageable) {
        return repository.findByNomeContainingIgnoreCase(nome, pageable).map(ParticipanteResponse::from);
    }
}
