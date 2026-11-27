package com.danielfontz.gerenciamento_eventos.assembler;

import com.danielfontz.gerenciamento_eventos.controller.EventoController;
import com.danielfontz.gerenciamento_eventos.controller.InscricaoController;
import com.danielfontz.gerenciamento_eventos.controller.LocalController;
import com.danielfontz.gerenciamento_eventos.controller.PalestranteController;
import com.danielfontz.gerenciamento_eventos.dto.EventoResponse;
import com.danielfontz.gerenciamento_eventos.dto.EventoV2Response;
import com.danielfontz.gerenciamento_eventos.dto.PalestranteResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class EventoModelAssembler implements RepresentationModelAssembler<EventoResponse, EntityModel<EventoResponse>> {

    private final LocalModelAssembler localAssembler;
    private final PalestranteModelAssembler palestranteAssembler;

    public EventoModelAssembler(LocalModelAssembler localAssembler,
                                PalestranteModelAssembler palestranteAssembler) {
        this.localAssembler = localAssembler;
        this.palestranteAssembler = palestranteAssembler;
    }

    @Override
    public EntityModel<EventoResponse> toModel(EventoResponse evento) {
        attachNestedLinks(evento);

        EntityModel<EventoResponse> model = EntityModel.of(evento,
                linkTo(methodOn(EventoController.class).getEventoById(evento.id())).withSelfRel(),
                linkTo(methodOn(EventoController.class).getAllEventos(Pageable.unpaged())).withRel("eventos"),
                linkTo(methodOn(EventoController.class).updateOrCreateEvento(null, evento.id())).withRel("update"),
                linkTo(methodOn(EventoController.class).deleteEvento(evento.id())).withRel("delete"),
                linkTo(methodOn(InscricaoController.class).buscarPorEvento(evento.id(), Pageable.unpaged())).withRel("inscricoes")
        );

        if (evento.local() != null && evento.local().getContent() != null) {
            model.add(linkTo(methodOn(LocalController.class)
                    .getLocalById(evento.local().getContent().id())).withRel("local"));
        }

        if (evento.palestrantes() != null) {
            for (EntityModel<PalestranteResponse> pModel : evento.palestrantes()) {
                if (pModel.getContent() != null) {
                    model.add(linkTo(methodOn(PalestranteController.class)
                            .getPalestranteById(pModel.getContent().id())).withRel("palestrantes"));
                }
            }
        }

        return model;
    }

    public EntityModel<EventoV2Response> toModelV2(EventoV2Response evento) {
        localAssembler.attachLinks(evento.local());
        if (evento.palestrantes() != null) {
            evento.palestrantes().forEach(palestranteAssembler::attachLinks);
        }

        EntityModel<EventoV2Response> model = EntityModel.of(evento,
                linkTo(methodOn(EventoController.class).getEventoByIdV2("2", evento.id())).withSelfRel(),
                linkTo(methodOn(EventoController.class).getAllEventosV2("2", Pageable.unpaged())).withRel("eventos"),
                linkTo(methodOn(EventoController.class).updateOrCreateEvento(null, evento.id())).withRel("update"),
                linkTo(methodOn(EventoController.class).deleteEvento(evento.id())).withRel("delete"),
                linkTo(methodOn(InscricaoController.class).buscarPorEvento(evento.id(), Pageable.unpaged())).withRel("inscricoes")
        );

        if (evento.local() != null && evento.local().getContent() != null) {
            model.add(linkTo(methodOn(LocalController.class)
                    .getLocalById(evento.local().getContent().id())).withRel("local"));
        }

        if (evento.palestrantes() != null) {
            for (EntityModel<PalestranteResponse> pModel : evento.palestrantes()) {
                if (pModel.getContent() != null) {
                    model.add(linkTo(methodOn(PalestranteController.class)
                            .getPalestranteById(pModel.getContent().id())).withRel("palestrantes"));
                }
            }
        }

        return model;
    }

    public void attachNestedLinks(EventoResponse evento) {
        if (evento == null) return;
        localAssembler.attachLinks(evento.local());
        if (evento.palestrantes() != null) {
            evento.palestrantes().forEach(palestranteAssembler::attachLinks);
        }
    }

    public void attachLinks(EntityModel<EventoResponse> model) {
        if (model == null || model.getContent() == null || model.hasLinks()) {
            return;
        }
        EventoResponse evento = model.getContent();
        attachNestedLinks(evento);
        model.add(
                linkTo(methodOn(EventoController.class).getEventoById(evento.id())).withSelfRel(),
                linkTo(methodOn(EventoController.class).getAllEventos(Pageable.unpaged())).withRel("eventos"),
                linkTo(methodOn(EventoController.class).updateOrCreateEvento(null, evento.id())).withRel("update"),
                linkTo(methodOn(EventoController.class).deleteEvento(evento.id())).withRel("delete")
        );
    }
}
