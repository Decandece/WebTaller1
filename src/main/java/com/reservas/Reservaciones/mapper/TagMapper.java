package com.reservas.Reservaciones.mapper;

import com.reservas.Reservaciones.Dto.TagDto;
import com.reservas.Reservaciones.Entities.Tag;
import org.springframework.stereotype.Component;

@Component
public class TagMapper {

    // DTO → Entity (para crear)
    public Tag toEntity(TagDto.TagCreateRequest dto) {
        if (dto == null)
            return null;

        return Tag.builder()
                .name(dto.name())
                .build();
    }

    // Entity → DTO (respuesta básica sin flights)
    public TagDto.TagBasicResponse toBasicResponse(Tag entity) {
        if (entity == null)
            return null;

        return new TagDto.TagBasicResponse(
                entity.getId(),
                entity.getName());
    }

    // Entity → DTO (respuesta completa - sin flights para evitar ciclos)
    public TagDto.TagResponse toResponse(Tag entity) {
        if (entity == null)
            return null;


        return new TagDto.TagResponse(
                entity.getId(),
                entity.getName(),
                null
        );
    }

    // Para actualizar entidad existente
    public void updateEntity(Tag entity, TagDto.TagUpdateRequest dto) {
        if (entity == null || dto == null)
            return;

        entity.setName(dto.name());
    }
}
