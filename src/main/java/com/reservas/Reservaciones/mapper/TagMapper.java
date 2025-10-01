package com.reservas.Reservaciones.mapper;

import com.reservas.Reservaciones.Dto.TagDto;
import com.reservas.Reservaciones.Entities.Tag;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;


@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface TagMapper {


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "flights", ignore = true)
    Tag toEntity(TagDto.TagCreateRequest dto);


    TagDto.TagBasicResponse toBasicResponse(Tag entity);

    @Mapping(target = "flights", ignore = true)
    TagDto.TagResponse toResponse(Tag entity);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "flights", ignore = true)
    void updateEntity(@MappingTarget Tag entity, TagDto.TagUpdateRequest dto);
}
