package com.reservas.Reservaciones.Service.interfaces;

import com.reservas.Reservaciones.Dto.TagDto;
import java.util.List;

public interface TagService {
    List<TagDto.TagResponse> findAll();
    TagDto.TagResponse findById(Long id);
    TagDto.TagResponse create(TagDto.TagCreateRequest req);
    TagDto.TagResponse update(Long id, TagDto.TagUpdateRequest req);
    void deleteById(Long id);
}
