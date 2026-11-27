package com.danielfontz.gerenciamento_eventos.service;

import com.danielfontz.gerenciamento_eventos.dto.PalestranteRequest;
import com.danielfontz.gerenciamento_eventos.dto.PalestranteResponse;
import com.danielfontz.gerenciamento_eventos.exception.ConflictException;
import com.danielfontz.gerenciamento_eventos.exception.PalestranteNotFoundException;
import com.danielfontz.gerenciamento_eventos.model.Evento;
import com.danielfontz.gerenciamento_eventos.model.Palestrante;
import com.danielfontz.gerenciamento_eventos.repository.PalestranteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;

@Service
@Transactional
public class PalestranteService {

    private final PalestranteRepository repository;

    public PalestranteService(PalestranteRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<PalestranteResponse> listar(Pageable pageable) {
        return repository.findAll(pageable).map(PalestranteResponse::from);
    }

    @Transactional(readOnly = true)
    public PalestranteResponse buscarPorId(Long id) {
        Palestrante palestrante = repository.findById(id)
                .orElseThrow(() -> new PalestranteNotFoundException(id));
        return PalestranteResponse.from(palestrante);
    }

    public PalestranteResponse criar(PalestranteRequest request) {
        if (repository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("Já existe um palestrante com o e-mail " + request.email());
        }
        Palestrante palestrante = new Palestrante(request.nome(), request.email(), request.especialidade());
        return PalestranteResponse.from(repository.save(palestrante));
    }

    public PalestranteResponse atualizarOuCriar(Long id, PalestranteRequest request) {
        Palestrante saved = repository.findById(id)
                .map(palestrante -> {
                    boolean emailAlterado = !palestrante.getEmail().equalsIgnoreCase(request.email());
                    if (emailAlterado && repository.existsByEmailIgnoreCase(request.email())) {
                        throw new ConflictException("Já existe um palestrante com o e-mail " + request.email());
                    }
                    palestrante.setNome(request.nome());
                    palestrante.setEmail(request.email());
                    palestrante.setEspecialidade(request.especialidade());
                    return repository.save(palestrante);
                })
                .orElseGet(() -> {
                    if (repository.existsByEmailIgnoreCase(request.email())) {
                        throw new ConflictException("Já existe um palestrante com o e-mail " + request.email());
                    }
                    return repository.save(new Palestrante(request.nome(), request.email(), request.especialidade()));
                });
        return PalestranteResponse.from(saved);
    }

    public void deletar(Long id) {
        Palestrante palestrante = repository.findById(id)
                .orElseThrow(() -> new PalestranteNotFoundException(id));

        for (Evento evento : new HashSet<>(palestrante.getEventos())) {
            evento.getPalestrantes().remove(palestrante);
        }
        palestrante.getEventos().clear();

        repository.delete(palestrante);
    }

    @Transactional(readOnly = true)
    public Page<PalestranteResponse> buscarPorNome(String nome, Pageable pageable) {
        return repository.findByNomeContainingIgnoreCase(nome, pageable).map(PalestranteResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<PalestranteResponse> buscarPorEspecialidade(String especialidade, Pageable pageable) {
        return repository.findByEspecialidadeIgnoreCase(especialidade, pageable).map(PalestranteResponse::from);
    }
}
