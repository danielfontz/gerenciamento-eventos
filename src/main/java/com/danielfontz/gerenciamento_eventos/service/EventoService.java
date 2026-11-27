package com.danielfontz.gerenciamento_eventos.service;

import com.danielfontz.gerenciamento_eventos.dto.EventoRequest;
import com.danielfontz.gerenciamento_eventos.dto.EventoResponse;
import com.danielfontz.gerenciamento_eventos.dto.EventoV2Response;
import com.danielfontz.gerenciamento_eventos.dto.IdRef;
import com.danielfontz.gerenciamento_eventos.exception.ConflictException;
import com.danielfontz.gerenciamento_eventos.exception.EventoNotFoundException;
import com.danielfontz.gerenciamento_eventos.exception.LocalNotFoundException;
import com.danielfontz.gerenciamento_eventos.exception.PalestranteNotFoundException;
import com.danielfontz.gerenciamento_eventos.model.Evento;
import com.danielfontz.gerenciamento_eventos.model.Local;
import com.danielfontz.gerenciamento_eventos.model.Palestrante;
import com.danielfontz.gerenciamento_eventos.model.StatusEvento;
import com.danielfontz.gerenciamento_eventos.repository.EventoRepository;
import com.danielfontz.gerenciamento_eventos.repository.LocalRepository;
import com.danielfontz.gerenciamento_eventos.repository.PalestranteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Service
@Transactional
public class EventoService {

    private final EventoRepository repository;
    private final LocalRepository localRepository;
    private final PalestranteRepository palestranteRepository;

    public EventoService(EventoRepository repository,
                         LocalRepository localRepository,
                         PalestranteRepository palestranteRepository) {
        this.repository = repository;
        this.localRepository = localRepository;
        this.palestranteRepository = palestranteRepository;
    }

    @Transactional(readOnly = true)
    public Page<EventoResponse> listar(Pageable pageable) {
        return repository.findAll(pageable).map(EventoResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<EventoV2Response> listarV2(Pageable pageable) {
        return repository.findAll(pageable).map(EventoV2Response::from);
    }

    @Transactional(readOnly = true)
    public EventoResponse buscarPorId(Long id) {
        Evento evento = repository.findById(id)
                .orElseThrow(() -> new EventoNotFoundException(id));
        return EventoResponse.from(evento);
    }

    @Transactional(readOnly = true)
    public EventoV2Response buscarPorIdV2(Long id) {
        Evento evento = repository.findById(id)
                .orElseThrow(() -> new EventoNotFoundException(id));
        return EventoV2Response.from(evento);
    }

    public EventoResponse criar(EventoRequest request) {
        if (repository.existsByTituloIgnoreCaseAndData(request.titulo(), request.data())) {
            throw new ConflictException(
                    "Já existe um evento com o título '" + request.titulo() + "' na data " + request.data());
        }

        Evento evento = new Evento(request.titulo(), request.data(), request.status());
        evento.setLocal(resolverLocal(request.local(), null));
        evento.setPalestrantes(resolverPalestrantes(request.palestrantes()));

        return EventoResponse.from(repository.save(evento));
    }

    public EventoResponse atualizarOuCriar(Long id, EventoRequest request) {
        Evento saved = repository.findById(id)
                .map(evento -> {
                    evento.setTitulo(request.titulo());
                    evento.setData(request.data());
                    evento.setStatus(request.status());

                    Local novoLocal = resolverLocal(request.local(), evento.getId());
                    if (evento.getLocal() != null && !evento.getLocal().equals(novoLocal)) {
                        evento.getLocal().setEvento(null);
                    }
                    evento.setLocal(novoLocal);

                    Set<Palestrante> novosPalestrantes = resolverPalestrantes(request.palestrantes());
                    evento.getPalestrantes().clear();
                    evento.getPalestrantes().addAll(novosPalestrantes);

                    return repository.save(evento);
                })
                .orElseGet(() -> {
                    Evento novo = new Evento(request.titulo(), request.data(), request.status());
                    novo.setLocal(resolverLocal(request.local(), null));
                    novo.setPalestrantes(resolverPalestrantes(request.palestrantes()));
                    return repository.save(novo);
                });
        return EventoResponse.from(saved);
    }

    public void deletar(Long id) {
        Evento evento = repository.findById(id)
                .orElseThrow(() -> new EventoNotFoundException(id));

        if (evento.getLocal() != null) {
            evento.getLocal().setEvento(null);
            evento.setLocal(null);
        }

        for (Palestrante palestrante : new HashSet<>(evento.getPalestrantes())) {
            palestrante.getEventos().remove(evento);
        }
        evento.getPalestrantes().clear();

        repository.delete(evento);
    }

    private Local resolverLocal(IdRef localRef, Long eventoIdAtual) {
        if (localRef == null || localRef.id() == null) {
            return null;
        }
        Local local = localRepository.findById(localRef.id())
                .orElseThrow(() -> new LocalNotFoundException(localRef.id()));

        if (local.getEvento() != null && !local.getEvento().getId().equals(eventoIdAtual)) {
            throw new ConflictException(
                    "O local '" + local.getNome() + "' (id " + local.getId() + ") já está associado a outro evento");
        }
        return local;
    }

    private Set<Palestrante> resolverPalestrantes(Set<IdRef> palestrantesRef) {
        Set<Palestrante> resolvidos = new HashSet<>();
        if (palestrantesRef == null || palestrantesRef.isEmpty()) {
            return resolvidos;
        }
        for (IdRef ref : palestrantesRef) {
            if (ref != null && ref.id() != null) {
                Palestrante gerenciado = palestranteRepository.findById(ref.id())
                        .orElseThrow(() -> new PalestranteNotFoundException(ref.id()));
                resolvidos.add(gerenciado);
            }
        }
        return resolvidos;
    }

    @Transactional(readOnly = true)
    public Page<EventoResponse> buscarPorTitulo(String titulo, Pageable pageable) {
        return repository.findByTituloContainingIgnoreCase(titulo, pageable).map(EventoResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<EventoResponse> buscarPorStatus(StatusEvento status, Pageable pageable) {
        return repository.findByStatus(status, pageable).map(EventoResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<EventoResponse> buscarPorCidade(String cidade, Pageable pageable) {
        return repository.findByLocalCidadeIgnoreCase(cidade, pageable).map(EventoResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<EventoResponse> buscarPorIntervalo(LocalDate inicio, LocalDate fim, Pageable pageable) {
        return repository.findByDataBetween(inicio, fim, pageable).map(EventoResponse::from);
    }
}
