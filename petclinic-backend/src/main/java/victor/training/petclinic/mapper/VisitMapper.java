package victor.training.petclinic.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import victor.training.petclinic.domain.Visit;
import victor.training.petclinic.rest.dto.VisitDto;
import victor.training.petclinic.rest.dto.VisitFieldsDto;

import java.util.List;

@Mapper(componentModel = "spring", uses = PetMapper.class)
public interface VisitMapper {

    @Mapping(source = "petId", target = "pet.id")
    @Mapping(target = "pet.name", ignore = true)
    @Mapping(target = "pet.owner", ignore = true)
    @Mapping(source = "vetId", target = "vet.id")
    Visit toVisit(VisitDto visitDto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "pet", ignore = true)
    @Mapping(source = "vetId", target = "vet.id")
    Visit toVisit(VisitFieldsDto visitFieldsDto);

    @Mapping(source = "pet.id", target = "petId")
    @Mapping(source = "pet.name", target = "petName")
    @Mapping(source = "pet.owner.id", target = "ownerId")
    @Mapping(source = "pet.owner.firstName", target = "ownerFirstName")
    @Mapping(source = "pet.owner.lastName", target = "ownerLastName")
    @Mapping(source = "vet.id", target = "vetId")
    @Mapping(target = "vetName", expression = "java(vetFullName(visit))")
    VisitDto toVisitDto(Visit visit);

    List<VisitDto> toVisitsDto(List<Visit> visits);

    default String vetFullName(Visit visit) {
        if (visit.getVet() == null) {
            return null;
        }
        return visit.getVet().getFirstName() + " " + visit.getVet().getLastName();
    }
}
