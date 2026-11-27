package com.danielfontz.gerenciamento_eventos.assembler;

import com.danielfontz.gerenciamento_eventos.controller.InscricaoController;
import com.danielfontz.gerenciamento_eventos.controller.ParticipanteController;
import com.danielfontz.gerenciamento_eventos.dto.ParticipanteResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class ParticipanteModelAssembler implements RepresentationModelAssembler<ParticipanteResponse, EntityModel<ParticipanteResponse>> {

    @Override
    public EntityModel<ParticipanteResponse> toModel(ParticipanteResponse participante) {
        return EntityModel.of(participante,
                linkTo(methodOn(ParticipanteController.class).getParticipanteById(participante.id())).withSelfRel(),
                linkTo(methodOn(ParticipanteController.class).getAllParticipantes(Pageable.unpaged())).withRel("participantes"),
                linkTo(methodOn(ParticipanteController.class).updateOrCreateParticipante(null, participante.id())).withRel("update"),
                linkTo(methodOn(ParticipanteController.class).deleteParticipante(participante.id())).withRel("delete"),
                linkTo(methodOn(InscricaoController.class).buscarPorParticipante(participante.id(), Pageable.unpaged())).withRel("inscricoes")
        );
    }

    public void attachLinks(EntityModel<ParticipanteResponse> model) {
        if (model == null || model.getContent() == null || model.hasLinks()) {
            return;
        }
        ParticipanteResponse p = model.getContent();
        model.add(
                linkTo(methodOn(ParticipanteController.class).getParticipanteById(p.id())).withSelfRel(),
                linkTo(methodOn(ParticipanteController.class).getAllParticipantes(Pageable.unpaged())).withRel("participantes"),
                linkTo(methodOn(ParticipanteController.class).updateOrCreateParticipante(null, p.id())).withRel("update"),
                linkTo(methodOn(ParticipanteController.class).deleteParticipante(p.id())).withRel("delete")
        );
    }
}
