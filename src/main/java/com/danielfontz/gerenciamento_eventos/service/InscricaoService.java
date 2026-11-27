package com.danielfontz.gerenciamento_eventos.service;

import com.danielfontz.gerenciamento_eventos.dto.InscricaoRequest;
import com.danielfontz.gerenciamento_eventos.dto.InscricaoResponse;
import com.danielfontz.gerenciamento_eventos.exception.ConflictException;
import com.danielfontz.gerenciamento_eventos.exception.EventoNotFoundException;
import com.danielfontz.gerenciamento_eventos.exception.InscricaoNotFoundException;
import com.danielfontz.gerenciamento_eventos.exception.ParticipanteNotFoundException;
import com.danielfontz.gerenciamento_eventos.model.Evento;
import com.danielfontz.gerenciamento_eventos.model.Inscricao;
import com.danielfontz.gerenciamento_eventos.model.Participante;
import com.danielfontz.gerenciamento_eventos.repository.EventoRepository;
import com.danielfontz.gerenciamento_eventos.repository.InscricaoRepository;
import com.danielfontz.gerenciamento_eventos.repository.ParticipanteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class InscricaoService {

    private final InscricaoRepository repository;
    private final EventoRepository eventoRepository;
    private final ParticipanteRepository participanteRepository;

    public InscricaoService(InscricaoRepository repository,
                            EventoRepository eventoRepository,
                            ParticipanteRepository participanteRepository) {
        this.repository = repository;
        this.eventoRepository = eventoRepository;
        this.participanteRepository = participanteRepository;
    }

    @Transactional(readOnly = true)
    public Page<InscricaoResponse> listar(Pageable pageable) {
        return repository.findAll(pageable).map(InscricaoResponse::from);
    }

    @Transactional(readOnly = true)
    public InscricaoResponse buscarPorId(Long id) {
        Inscricao inscricao = repository.findById(id)
                .orElseThrow(() -> new InscricaoNotFoundException(id));
        return InscricaoResponse.from(inscricao);
    }

    public InscricaoResponse criar(InscricaoRequest request) {
        Long eventoId = request.evento().id();
        Long participanteId = request.participante().id();

        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new EventoNotFoundException(eventoId));
        Participante participante = participanteRepository.findById(participanteId)
                .orElseThrow(() -> new ParticipanteNotFoundException(participanteId));

        if (repository.existsByEventoIdAndParticipanteId(eventoId, participanteId)) {
            throw new ConflictException(
                    "O participante " + participanteId + " já está inscrito no evento " + eventoId);
        }

        LocalDateTime data = request.dataInscricao() != null ? request.dataInscricao() : LocalDateTime.now();
        Inscricao inscricao = new Inscricao(data, request.status(), evento, participante);

        return InscricaoResponse.from(repository.save(inscricao));
    }

    public InscricaoResponse atualizarOuCriar(Long id, InscricaoRequest request) {
        Long eventoId = request.evento().id();
        Long participanteId = request.participante().id();

        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new EventoNotFoundException(eventoId));
        Participante participante = participanteRepository.findById(participanteId)
                .orElseThrow(() -> new ParticipanteNotFoundException(participanteId));

        Inscricao saved = repository.findById(id)
                .map(inscricao -> {
                    if (request.dataInscricao() != null) {
                        inscricao.setDataInscricao(request.dataInscricao());
                    }
                    inscricao.setStatus(request.status());
                    inscricao.setEvento(evento);
                    inscricao.setParticipante(participante);
                    return repository.save(inscricao);
                })
                .orElseGet(() -> {
                    LocalDateTime data = request.dataInscricao() != null ? request.dataInscricao() : LocalDateTime.now();
                    return repository.save(new Inscricao(data, request.status(), evento, participante));
                });
        return InscricaoResponse.from(saved);
    }

    public void deletar(Long id) {
        if (!repository.existsById(id)) {
            throw new InscricaoNotFoundException(id);
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Page<InscricaoResponse> buscarPorEvento(Long eventoId, Pageable pageable) {
        if (!eventoRepository.existsById(eventoId)) {
            throw new EventoNotFoundException(eventoId);
        }
        return repository.findByEventoId(eventoId, pageable).map(InscricaoResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<InscricaoResponse> buscarPorParticipante(Long participanteId, Pageable pageable) {
        if (!participanteRepository.existsById(participanteId)) {
            throw new ParticipanteNotFoundException(participanteId);
        }
        return repository.findByParticipanteId(participanteId, pageable).map(InscricaoResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<InscricaoResponse> buscarPorStatus(String status, Pageable pageable) {
        return repository.findByStatusIgnoreCase(status, pageable).map(InscricaoResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<InscricaoResponse> buscarPorIntervalo(LocalDateTime inicio, LocalDateTime fim, Pageable pageable) {
        return repository.findByDataInscricaoBetween(inicio, fim, pageable).map(InscricaoResponse::from);
    }
}
