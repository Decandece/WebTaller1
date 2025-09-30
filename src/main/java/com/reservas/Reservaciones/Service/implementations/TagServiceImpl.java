package com.reservas.Reservaciones.Service.implementations;

import com.reservas.Reservaciones.Dto.TagDto;
import com.reservas.Reservaciones.Entities.Tag;
import com.reservas.Reservaciones.Repository.TagRepository;
import com.reservas.Reservaciones.Service.interfaces.TagService;
import com.reservas.Reservaciones.mapper.TagMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;
    private final TagMapper tagMapper;

    @Override
    public TagDto.TagResponse findById(Long id) {
        return tagRepository.findById(id)
                .map(tagMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Tag not found with id: " + id));
    }

    @Override
    public List<TagDto.TagResponse> findAll() {
        return tagRepository.findAll()
                .stream()
                .map(tagMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public TagDto.TagResponse create(TagDto.TagCreateRequest req) {
        Tag tag = tagMapper.toEntity(req);
        Tag savedTag = tagRepository.save(tag);
        return tagMapper.toResponse(savedTag);
    }

    @Override
    public TagDto.TagResponse update(Long id, TagDto.TagUpdateRequest req) {
        Tag existingTag = tagRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tag not found with id: " + id));

        tagMapper.updateEntity(existingTag, req);
        Tag updatedTag = tagRepository.save(existingTag);
        return tagMapper.toResponse(updatedTag);
    }

    @Override
    public void deleteById(Long id) {
        if (!tagRepository.existsById(id)) {
            throw new EntityNotFoundException("Tag not found with id: " + id);
        }
        tagRepository.deleteById(id);
    }
}