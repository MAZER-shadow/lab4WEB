package se.ifmo.spring.mapper;

import org.mapstruct.Mapper;
import se.ifmo.spring.dto.HitResponse;
import se.ifmo.spring.model.Hit;

@Mapper(componentModel = "spring")
public interface HitMapper {

    HitResponse toDto(Hit hit);
}