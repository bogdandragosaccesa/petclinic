package victor.training.petclinic.rest;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import victor.training.petclinic.mapper.VetRatingMapper;
import victor.training.petclinic.mapper.SpecialtyMapper;
import victor.training.petclinic.mapper.VetMapper;
import victor.training.petclinic.domain.Specialty;
import victor.training.petclinic.domain.Vet;
import victor.training.petclinic.domain.VetRating;
import victor.training.petclinic.repository.SpecialtyRepository;
import victor.training.petclinic.repository.VetRepository;
import victor.training.petclinic.repository.VetRatingRepository;
import victor.training.petclinic.rest.dto.VetDto;
import victor.training.petclinic.rest.dto.VetRatingDto;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/vets")
@RequiredArgsConstructor
@PreAuthorize("hasRole(@roles.VET_ADMIN)")
public class VetRestController {

    private final VetMapper vetMapper;
    private final SpecialtyMapper specialtyMapper;
    private final VetRepository vetRepository;
    private final SpecialtyRepository specialtyRepository;
    private final VetRatingRepository vetRatingRepository;
    private final VetRatingMapper vetRatingMapper;

    @GetMapping
    @ApiResponse(responseCode = "200", description = "OK",
            content = @Content(mediaType = "application/json",
                    array = @ArraySchema(schema = @Schema(implementation = VetDto.class)),
                    examples = @ExampleObject(name = "sample", value = ApiExamples.VETS)))
    public List<VetDto> listVets() {
        List<Vet> allVets = vetRepository.findAll();
        List<VetDto> vetDtos = vetMapper.toVetDtos(allVets);
        vetDtos.forEach(this::withRatingSummary);
        return vetDtos;
    }

    @GetMapping("{vetId}")
    public VetDto getVet(@PathVariable int vetId) {
        Vet vet = vetRepository.findById(vetId).orElseThrow();
        return withRatingSummary(vetMapper.toVetDto(vet));
    }

    private VetDto withRatingSummary(VetDto vetDto) {
        vetDto.setAvgRating(vetRatingRepository.findAverageStarsByVetId(vetDto.getId()));
        vetDto.setRatingCount(vetRatingRepository.countByVetId(vetDto.getId()));
        return vetDto;
    }

    @GetMapping("{vetId}/ratings")
    @PreAuthorize("permitAll()")
    public List<VetRatingDto> listRatings(@PathVariable int vetId) {
        List<VetRating> ratings = vetRatingRepository.findByVetId(vetId);
        return vetRatingMapper.toVetRatingDtos(ratings);
    }

    @PostMapping("{vetId}/ratings")
    @PreAuthorize("permitAll()")
    public ResponseEntity<Void> addRating(@PathVariable int vetId,
            @RequestBody @Validated @NotNull VetRatingDto ratingDto) {
        Vet vet = vetRepository.findById(vetId).orElseThrow();
        VetRating vetRating = vetRatingMapper.toVetRating(ratingDto);
        vetRating.setVet(vet);
        vetRatingRepository.save(vetRating);
        URI createdUri = UriComponentsBuilder.fromPath("/api/vets/{vetId}/ratings/{id}")
                .buildAndExpand(vetId, vetRating.getId()).toUri();
        return ResponseEntity.created(createdUri).build();
    }

    @PostMapping
    public ResponseEntity<Void> addVet(@RequestBody @Validated VetDto vetDto) {
        Vet vet = vetMapper.toVet(vetDto);
        updateSpecialties(vet);
        URI createdVetUri = UriComponentsBuilder.fromPath("/api/vets/{id}")
                .buildAndExpand(vet.getId()).toUri();
        return ResponseEntity.created(createdVetUri).build();
    }

    @PutMapping("{vetId}")
    public void updateVet(@PathVariable int vetId, @RequestBody VetDto vetDto) {
        Vet currentVet = vetRepository.findById(vetId).orElseThrow();
        currentVet.setFirstName(vetDto.getFirstName());
        currentVet.setLastName(vetDto.getLastName());
        currentVet.clearSpecialties();
        for (Specialty spec : specialtyMapper.toSpecialty(vetDto.getSpecialties())) {
            currentVet.addSpecialty(spec);
        }
        updateSpecialties(currentVet);
    }

    private void updateSpecialties(Vet currentVet) {
        if (currentVet.getNrOfSpecialties() > 0) {
            Set<String> names = currentVet.getSpecialties().stream().map(Specialty::getName)
                    .collect(Collectors.toSet());
            List<Specialty> vetSpecialities = specialtyRepository.findSpecialtiesByNameIn(names);
            currentVet.setSpecialties(vetSpecialities);
        }
        vetRepository.save(currentVet);
    }

    @Transactional
    @DeleteMapping("{vetId}")
    public void deleteVet(@PathVariable int vetId) {
        Vet vet = vetRepository.findById(vetId).orElseThrow();
        vetRepository.delete(vet);
    }
}
