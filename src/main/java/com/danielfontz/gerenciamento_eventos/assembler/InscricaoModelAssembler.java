package com.danielfontz.gerenciamento_eventos.assembler;

import com.danielfontz.gerenciamento_eventos.controller.EventoController;
import com.danielfontz.gerenciamento_eventos.controller.InscricaoController;
import com.danielfontz.gerenciamento_eventos.controller.ParticipanteController;
import com.danielfontz.gerenciamento_eventos.dto.InscricaoResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class InscricaoModelAssembler implements RepresentationModelAssembler<InscricaoResponse, EntityModel<InscricaoResponse>> {

    private final EventoModelAssembler eventoAssembler;
    private final ParticipanteModelAssembler participanteAssembler;

    public InscricaoModelAssembler(EventoModelAssembler eventoAssembler,
                                   ParticipanteModelAssembler participanteAssembler) {
        this.eventoAssembler = eventoAssembler;
        this.participanteAssembler = participanteAssembler;
    }

    @Override
    public EntityModel<InscricaoResponse> toModel(InscricaoResponse inscricao) {
        eventoAssembler.attachLinks(inscricao.evento());
        participanteAssembler.attachLinks(inscricao.participante());

        EntityModel<InscricaoResponse> model = EntityModel.of(inscricao,
                linkTo(methodOn(InscricaoController.class).getInscricaoById(inscricao.id())).withSelfRel(),
                linkTo(methodOn(InscricaoController.class).getAllInscricoes(Pageable.unpaged())).withRel("inscricoes"),
                linkTo(methodOn(InscricaoController.class).updateOrCreateInscricao(null, inscricao.id())).withRel("update"),
                linkTo(methodOn(InscricaoController.class).deleteInscricao(inscricao.id())).withRel("delete")
        );

        if (inscricao.evento() != null && inscricao.evento().getContent() != null) {
            model.add(linkTo(methodOn(EventoController.class)
                    .getEventoById(inscricao.evento().getContent().id())).withRel("evento"));
        }
        if (inscricao.participante() != null && inscricao.participante().getContent() != null) {
            model.add(linkTo(methodOn(ParticipanteController.class)
                    .getParticipanteById(inscricao.participante().getContent().id())).withRel("participante"));
        }

        return model;
    }
}
