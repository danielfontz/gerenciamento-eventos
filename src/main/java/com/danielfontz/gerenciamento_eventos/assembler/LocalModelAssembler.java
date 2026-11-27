package com.danielfontz.gerenciamento_eventos.assembler;

import com.danielfontz.gerenciamento_eventos.controller.EventoController;
import com.danielfontz.gerenciamento_eventos.controller.LocalController;
import com.danielfontz.gerenciamento_eventos.dto.LocalResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class LocalModelAssembler implements RepresentationModelAssembler<LocalResponse, EntityModel<LocalResponse>> {

    @Override
    public EntityModel<LocalResponse> toModel(LocalResponse local) {
        EntityModel<LocalResponse> model = EntityModel.of(local,
                linkTo(methodOn(LocalController.class).getLocalById(local.id())).withSelfRel(),
                linkTo(methodOn(LocalController.class).getAllLocais(Pageable.unpaged())).withRel("locais"),
                linkTo(methodOn(LocalController.class).updateOrCreateLocal(null, local.id())).withRel("update"),
                linkTo(methodOn(LocalController.class).deleteLocal(local.id())).withRel("delete")
        );

        if (local.eventoId() != null) {
            model.add(linkTo(methodOn(EventoController.class).getEventoById(local.eventoId())).withRel("evento"));
        }

        return model;
    }

    public void attachLinks(EntityModel<LocalResponse> model) {
        if (model == null || model.getContent() == null || model.hasLinks()) {
            return;
        }
        LocalResponse local = model.getContent();
        model.add(
                linkTo(methodOn(LocalController.class).getLocalById(local.id())).withSelfRel(),
                linkTo(methodOn(LocalController.class).getAllLocais(Pageable.unpaged())).withRel("locais"),
                linkTo(methodOn(LocalController.class).updateOrCreateLocal(null, local.id())).withRel("update"),
                linkTo(methodOn(LocalController.class).deleteLocal(local.id())).withRel("delete")
        );
    }
}
