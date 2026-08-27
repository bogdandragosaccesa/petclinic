package victor.training.petclinic.rest;

import io.opentelemetry.instrumentation.annotations.WithSpan;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import victor.training.petclinic.mapper.VisitMapper;
import victor.training.petclinic.domain.Pet;
import victor.training.petclinic.domain.Vet;
import victor.training.petclinic.domain.Visit;
import victor.training.petclinic.repository.PetRepository;
import victor.training.petclinic.repository.VetRepository;
import victor.training.petclinic.repository.VisitRepository;
import victor.training.petclinic.rest.dto.VisitDto;
import victor.training.petclinic.rest.dto.VisitFieldsDto;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/visits")
@RequiredArgsConstructor
@PreAuthorize("hasRole(@roles.OWNER_ADMIN)")
public class VisitRestController {
    private final VisitRepository visitRepository;
    private final VetRepository vetRepository;
    private final VisitMapper visitMapper;
    private final PetRepository petRepository;

    @GetMapping
    public Page<VisitDto> listVisits(@ParameterObject @PageableDefault(size = 10, sort = {"date", "id"},
            direction = Sort.Direction.DESC) Pageable pageable) {
        Page<Visit> visits = visitRepository.findAllWithPetAndOwner(pageable);
        return visits.map(visitMapper::toVisitDto);
    }

    @GetMapping("{visitId}")
    public VisitDto getVisit(@PathVariable int visitId) {
        Visit visit = visitRepository.findById(visitId).orElseThrow();
        return visitMapper.toVisitDto(visit);
    }

    @PostMapping
    public ResponseEntity<Void> addVisit(@RequestBody @Validated VisitDto visitDto) {
        int id = bookVisit(visitDto);
        return ResponseEntity.created(UriComponentsBuilder.fromPath("/api/visits/{id}")
                .buildAndExpand(id).toUri())
                .build();
    }

    // Explicit span so the booking step shows up in the Tempo trace (and the
    // generated sequence diagram) next to the auto-instrumented SERVER/JDBC spans.
    // The OTel Java agent instruments @WithSpan at the bytecode level, so it works
    // on a private, self-invoked method (Spring AOP would not) — keeping the
    // repository-only, no-service-layer house style.
    @WithSpan("book-visit")
    private int bookVisit(VisitDto visitDto) {
        Pet pet = petRepository.findById(visitDto.getPetId()).orElseThrow();
        requireVisitDateInRange(visitDto.getDate(), pet);
        Visit visit = visitMapper.toVisit(visitDto);
        visit.setVet(vetRepository.findById(visitDto.getVetId()).orElseThrow());
        visitRepository.save(visit);
        return visit.getId();
    }

    @PutMapping("{visitId}")
    public void updateVisit(@PathVariable int visitId, @RequestBody @Validated VisitFieldsDto visitDto) {
        Visit currentVisit = visitRepository.findById(visitId).orElseThrow();
        requireVisitDateInRange(visitDto.getDate(), currentVisit.getPet());
        Vet vet = vetRepository.findById(visitDto.getVetId()).orElseThrow();
        currentVisit.setDate(visitDto.getDate());
        currentVisit.setDescription(visitDto.getDescription());
        currentVisit.setVet(vet);
        visitRepository.save(currentVisit);
    }

    // A visit can't predate the pet's birth, nor be booked more than a year out.
    private static void requireVisitDateInRange(LocalDate date, Pet pet) {
        if (date == null) {
            return;
        }
        if (date.isBefore(pet.getBirthDate())) {
            throw new InvalidVisitDateException(
                    "Visit date " + date + " is before the pet's birth date " + pet.getBirthDate());
        }
        LocalDate maxDate = LocalDate.now().plusYears(1);
        if (date.isAfter(maxDate)) {
            throw new InvalidVisitDateException("Visit date " + date + " is more than 1 year in the future");
        }
    }

    @Transactional
    @DeleteMapping("{visitId}")
    public void deleteVisit(@PathVariable int visitId) {
        Visit visit = visitRepository.findById(visitId).orElseThrow();
        visitRepository.delete(visit);
    }
}
