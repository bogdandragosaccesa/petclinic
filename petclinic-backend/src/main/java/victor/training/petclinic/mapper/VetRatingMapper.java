package victor.training.petclinic.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import victor.training.petclinic.domain.VetRating;
import victor.training.petclinic.rest.dto.VetRatingDto;

import java.util.List;

@Mapper(componentModel = "spring")
public interface VetRatingMapper {

    VetRatingDto toVetRatingDto(VetRating vetRating);

    List<VetRatingDto> toVetRatingDtos(List<VetRating> vetRatings);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vet", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    VetRating toVetRating(VetRatingDto vetRatingDto);
}
