package com.danielfontz.gerenciamento_eventos.assembler;

import com.danielfontz.gerenciamento_eventos.controller.EventoController;
import com.danielfontz.gerenciamento_eventos.controller.PalestranteController;
import com.danielfontz.gerenciamento_eventos.dto.PalestranteResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class PalestranteModelAssembler implements RepresentationModelAssembler<PalestranteResponse, EntityModel<PalestranteResponse>> {

    @Override
    public EntityModel<PalestranteResponse> toModel(PalestranteResponse palestrante) {
        EntityModel<PalestranteResponse> model = EntityModel.of(palestrante,
                linkTo(methodOn(PalestranteController.class).getPalestranteById(palestrante.id())).withSelfRel(),
                linkTo(methodOn(PalestranteController.class).getAllPalestrantes(Pageable.unpaged())).withRel("palestrantes"),
                linkTo(methodOn(PalestranteController.class).updateOrCreatePalestrante(null, palestrante.id())).withRel("update"),
                linkTo(methodOn(PalestranteController.class).deletePalestrante(palestrante.id())).withRel("delete")
        );

        if (palestrante.eventoIds() != null) {
            for (Long eventoId : palestrante.eventoIds()) {
                model.add(linkTo(methodOn(EventoController.class).getEventoById(eventoId)).withRel("eventos"));
            }
        }

        return model;
    }

    public void attachLinks(EntityModel<PalestranteResponse> model) {
        if (model == null || model.getContent() == null || model.hasLinks()) {
            return;
        }
        PalestranteResponse p = model.getContent();
        model.add(
                linkTo(methodOn(PalestranteController.class).getPalestranteById(p.id())).withSelfRel(),
                linkTo(methodOn(PalestranteController.class).getAllPalestrantes(Pageable.unpaged())).withRel("palestrantes"),
                linkTo(methodOn(PalestranteController.class).updateOrCreatePalestrante(null, p.id())).withRel("update"),
                linkTo(methodOn(PalestranteController.class).deletePalestrante(p.id())).withRel("delete")
        );
    }
}
