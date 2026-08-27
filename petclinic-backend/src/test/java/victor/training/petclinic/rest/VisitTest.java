package victor.training.petclinic.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.transaction.Transactional;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import io.zonky.test.db.AutoConfigureEmbeddedDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import victor.training.petclinic.domain.Owner;
import victor.training.petclinic.domain.Pet;
import victor.training.petclinic.domain.PetType;
import victor.training.petclinic.domain.Vet;
import victor.training.petclinic.domain.Visit;
import victor.training.petclinic.repository.OwnerRepository;
import victor.training.petclinic.repository.PetRepository;
import victor.training.petclinic.repository.PetTypeRepository;
import victor.training.petclinic.repository.VetRepository;
import victor.training.petclinic.repository.VisitRepository;
import victor.training.petclinic.rest.dto.VisitDto;
import victor.training.petclinic.rest.dto.VisitFieldsDto;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureEmbeddedDatabase(provider = AutoConfigureEmbeddedDatabase.DatabaseProvider.ZONKY)
@AutoConfigureMockMvc
@WithMockUser(roles = "OWNER_ADMIN")
@Transactional
public class VisitTest {

    @Autowired
    MockMvc mockMvc;

    ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Autowired
    VisitRepository visitRepository;

    @Autowired
    PetRepository petRepository;

    @Autowired
    OwnerRepository ownerRepository;

    @Autowired
    VetRepository vetRepository;

    int visitId;
    int petId;
    int vetId;
    @Autowired
    private PetTypeRepository petTypeRepository;

    @BeforeEach
    final void before() {
        Owner owner = ownerRepository.save(TestData.anOwner());
        Pet pet = TestData.aPet()
                .setOwner(owner)
                .setType(petTypeRepository.save(new PetType().setName("dog")));
        petRepository.save(pet);
        petId = pet.getId();

        Vet vet = TestData.aVet();
        vetRepository.save(vet);
        vetId = vet.getId();

        Visit visit = new Visit();
        visit.setDate(LocalDate.now());
        visit.setDescription("rabies shot");
        visit.setVet(vet);
        pet.addVisit(visit);
        visitRepository.save(visit);
        visitId = visit.getId();
    }

    private VisitDto callGet(int visitId) throws Exception {
        String responseJson = mockMvc.perform(get("/api/visits/" + visitId))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andReturn()
                .getResponse()
                .getContentAsString();
        return mapper.readValue(responseJson, VisitDto.class);
    }

    @Test
    void getByIdOk() throws Exception {
        VisitDto responseDto = callGet(visitId);

        assertThat(responseDto.getId()).isEqualTo(visitId);
        assertThat(responseDto.getDescription()).isEqualTo("rabies shot");
        assertThat(responseDto.getPetId()).isEqualTo(petId);
        assertThat(responseDto.getVetId()).isEqualTo(vetId);
    }

    @Test
    void getById_notFound() throws Exception {
        mockMvc.perform(get("/api/visits/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAll() throws Exception {
        String responseJson = mockMvc.perform(get("/api/visits").param("size", "1000"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andReturn()
                .getResponse()
                .getContentAsString();
        VisitDto[] visits = extractContent(responseJson);

        assertThat(visits)
                .extracting(VisitDto::getId, VisitDto::getDescription)
                .contains(Assertions.tuple(visitId, "rabies shot"));
    }

    @Test
    void getAll_returnsEnrichedFields() throws Exception {
        String responseJson = mockMvc.perform(get("/api/visits").param("size", "1000"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andReturn()
                .getResponse()
                .getContentAsString();
        VisitDto[] visits = extractContent(responseJson);

        VisitDto created = Arrays.stream(visits)
                .filter(v -> v.getId() == visitId)
                .findFirst()
                .orElseThrow();

        Owner owner = ownerRepository.findById(petRepository.findById(petId).orElseThrow().getOwner().getId())
                .orElseThrow();
        Pet pet = petRepository.findById(petId).orElseThrow();
        Vet vet = vetRepository.findById(vetId).orElseThrow();

        assertThat(created.getPetName()).isEqualTo(pet.getName());
        assertThat(created.getOwnerId()).isEqualTo(owner.getId());
        assertThat(created.getOwnerFirstName()).isEqualTo(owner.getFirstName());
        assertThat(created.getOwnerLastName()).isEqualTo(owner.getLastName());
        assertThat(created.getVetId()).isEqualTo(vetId);
        assertThat(created.getVetName()).isEqualTo(vet.getFirstName() + " " + vet.getLastName());
    }

    @Test
    void getAll_defaultsToPageSizeTen() throws Exception {
        long baselineTotal = totalElements();

        for (int i = 0; i < 15; i++) {
            Visit visit = new Visit();
            visit.setDate(LocalDate.now());
            visit.setDescription("extra visit " + i);
            petRepository.findById(petId).orElseThrow().addVisit(visit);
            visitRepository.save(visit);
        }

        String responseJson = mockMvc.perform(get("/api/visits"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        var json = mapper.readTree(responseJson);

        assertThat(json.get("content")).hasSize(10);
        assertThat(json.get("size").asInt()).isEqualTo(10);
        assertThat(json.get("number").asInt()).isEqualTo(0);
        assertThat(json.get("totalElements").asLong()).isEqualTo(baselineTotal + 15);
    }

    @Test
    void getAll_secondPage_disablesNothingButReturnsRemainder() throws Exception {
        long baselineTotal = totalElements();

        // Pad up to an exact multiple of the page size, then add a known remainder,
        // so the second page's element count is deterministic regardless of seed data size.
        long padding = (10 - (baselineTotal % 10)) % 10;
        for (int i = 0; i < padding + 16; i++) {
            Visit visit = new Visit();
            visit.setDate(LocalDate.now());
            visit.setDescription("extra visit " + i);
            petRepository.findById(petId).orElseThrow().addVisit(visit);
            visitRepository.save(visit);
        }
        long expectedTotal = baselineTotal + padding + 16;

        String responseJson = mockMvc.perform(get("/api/visits").param("page", "1").param("size", "10"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        var json = mapper.readTree(responseJson);

        assertThat(json.get("content")).hasSize(10);
        assertThat(json.get("number").asInt()).isEqualTo(1);
        assertThat(json.get("totalElements").asLong()).isEqualTo(expectedTotal);
    }

    private long totalElements() throws Exception {
        String responseJson = mockMvc.perform(get("/api/visits").param("size", "1"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return mapper.readTree(responseJson).get("totalElements").asLong();
    }

    private VisitDto[] extractContent(String responseJson) throws Exception {
        var json = mapper.readTree(responseJson);
        return mapper.treeToValue(json.get("content"), VisitDto[].class);
    }

    @Test
    void create_invalid() throws Exception {
        VisitDto newVisit = new VisitDto();
        newVisit.setPetId(petId);
        newVisit.setDate(LocalDate.now());
        newVisit.setVetId(vetId);
        // missing description - validation error

        mockMvc.perform(post("/api/visits")
                .content(mapper.writeValueAsString(newVisit))
                .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_missingVet_invalid() throws Exception {
        VisitDto newVisit = new VisitDto();
        newVisit.setPetId(petId);
        newVisit.setDate(LocalDate.now());
        newVisit.setDescription("annual checkup");
        // missing vetId - validation error

        mockMvc.perform(post("/api/visits")
                .content(mapper.writeValueAsString(newVisit))
                .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_invalid() throws Exception {
        VisitDto existing = callGet(visitId);
        existing.setDescription(null); // invalid description

        mockMvc.perform(put("/api/visits/" + visitId)
                .content(mapper.writeValueAsString(existing))
                .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void delete_ok() throws Exception {
        mockMvc.perform(delete("/api/visits/" + visitId))
                .andExpect(status().is2xxSuccessful());

        mockMvc.perform(get("/api/visits/" + visitId))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_notFound() throws Exception {
        mockMvc.perform(delete("/api/visits/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_ok() throws Exception {
        VisitDto newVisit = new VisitDto();
        newVisit.setPetId(petId);
        newVisit.setDate(LocalDate.now());
        newVisit.setDescription("annual checkup");
        newVisit.setVetId(vetId);

        mockMvc.perform(post("/api/visits")
                .content(mapper.writeValueAsString(newVisit))
                .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isCreated());

        assertThat(visitRepository.findAll())
                .anyMatch(v -> "annual checkup".equals(v.getDescription())
                        && v.getVet() != null && v.getVet().getId() == vetId);
    }

    @Test
    void create_unknownVet_notFound() throws Exception {
        VisitDto newVisit = new VisitDto();
        newVisit.setPetId(petId);
        newVisit.setDate(LocalDate.now());
        newVisit.setDescription("annual checkup");
        newVisit.setVetId(999999);

        mockMvc.perform(post("/api/visits")
                .content(mapper.writeValueAsString(newVisit))
                .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isNotFound());
    }

    // ---- Visit date rule: a visit is an APPOINTMENT. [today, today + 1 year], both bounds inclusive.
    // This deliberately supersedes #40's "not before the pet's birth date" lower bound.

    private void postVisit(LocalDate date, String description,
            org.springframework.test.web.servlet.ResultMatcher expected)
            throws Exception {
        VisitDto newVisit = new VisitDto();
        newVisit.setPetId(petId);
        newVisit.setDate(date);
        newVisit.setDescription(description);
        newVisit.setVetId(vetId);

        mockMvc.perform(post("/api/visits")
                .content(mapper.writeValueAsString(newVisit))
                .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(expected);
    }

    private void putVisit(LocalDate date, String description,
            org.springframework.test.web.servlet.ResultMatcher expected) throws Exception {
        VisitFieldsDto update = new VisitFieldsDto();
        update.setDate(date);
        update.setDescription(description);
        update.setVetId(vetId);

        mockMvc.perform(put("/api/visits/" + visitId)
                .content(mapper.writeValueAsString(update))
                .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(expected);
    }

    @Test
    void create_dateBeforePetBirthDate_butStillInThePast_rejected() throws Exception {
        // #40 accepted this (>= birth date); a visit is an appointment, so any past date is now rejected.
        postVisit(PetTest.BIRTH_DATE.minusDays(1), "too early", status().isBadRequest());

        assertThat(visitRepository.findAll()).noneMatch(v -> "too early".equals(v.getDescription()));
    }

    @Test
    void create_dateEqualsPetBirthDate_nowRejectedAsPast() throws Exception {
        // #40 asserted this was ACCEPTED. The pet's birth date is in the past, so under the
        // appointment rule it is rejected. The assertion is tightened, not weakened.
        postVisit(PetTest.BIRTH_DATE, "first checkup", status().isBadRequest());

        assertThat(visitRepository.findAll()).noneMatch(v -> "first checkup".equals(v.getDescription()));
    }

    @Test
    void create_yesterday_rejected() throws Exception {
        postVisit(LocalDate.now().minusDays(1), "yesterday", status().isBadRequest());

        assertThat(visitRepository.findAll()).noneMatch(v -> "yesterday".equals(v.getDescription()));
    }

    @Test
    void create_today_accepted() throws Exception {
        postVisit(LocalDate.now(), "today", status().isCreated());

        assertThat(visitRepository.findAll()).anyMatch(v -> "today".equals(v.getDescription()));
    }

    @Test
    void create_tomorrow_accepted() throws Exception {
        postVisit(LocalDate.now().plusDays(1), "tomorrow", status().isCreated());

        assertThat(visitRepository.findAll()).anyMatch(v -> "tomorrow".equals(v.getDescription()));
    }

    @Test
    void create_dateExactlyOneYearInFuture_accepted() throws Exception {
        postVisit(LocalDate.now().plusYears(1), "far future checkup", status().isCreated());

        assertThat(visitRepository.findAll()).anyMatch(v -> "far future checkup".equals(v.getDescription()));
    }

    @Test
    void create_dateMoreThanOneYearInFuture_rejected() throws Exception {
        postVisit(LocalDate.now().plusYears(1).plusDays(1), "too far ahead", status().isBadRequest());

        assertThat(visitRepository.findAll()).noneMatch(v -> "too far ahead".equals(v.getDescription()));
    }

    @Test
    void update_dateBeforePetBirthDate_rejected() throws Exception {
        putVisit(PetTest.BIRTH_DATE.minusDays(1), "updated description", status().isBadRequest());

        assertThat(visitRepository.findById(visitId).orElseThrow().getDescription()).isEqualTo("rabies shot");
    }

    @Test
    void update_dateEqualsPetBirthDate_nowRejectedAsPast() throws Exception {
        putVisit(PetTest.BIRTH_DATE, "updated description", status().isBadRequest());

        assertThat(visitRepository.findById(visitId).orElseThrow().getDescription()).isEqualTo("rabies shot");
    }

    @Test
    void update_yesterday_rejected() throws Exception {
        putVisit(LocalDate.now().minusDays(1), "updated description", status().isBadRequest());

        assertThat(visitRepository.findById(visitId).orElseThrow().getDescription()).isEqualTo("rabies shot");
    }

    @Test
    void update_today_accepted() throws Exception {
        putVisit(LocalDate.now(), "updated description", status().isOk());

        Visit updated = visitRepository.findById(visitId).orElseThrow();
        assertThat(updated.getDescription()).isEqualTo("updated description");
        assertThat(updated.getDate()).isEqualTo(LocalDate.now());
    }

    @Test
    void update_tomorrow_accepted() throws Exception {
        putVisit(LocalDate.now().plusDays(1), "updated description", status().isOk());

        Visit updated = visitRepository.findById(visitId).orElseThrow();
        assertThat(updated.getDescription()).isEqualTo("updated description");
        assertThat(updated.getDate()).isEqualTo(LocalDate.now().plusDays(1));
    }

    @Test
    void update_dateExactlyOneYearInFuture_accepted() throws Exception {
        putVisit(LocalDate.now().plusYears(1), "updated description", status().isOk());

        Visit updated = visitRepository.findById(visitId).orElseThrow();
        assertThat(updated.getDescription()).isEqualTo("updated description");
        assertThat(updated.getDate()).isEqualTo(LocalDate.now().plusYears(1));
    }

    @Test
    void update_dateMoreThanOneYearInFuture_rejected() throws Exception {
        putVisit(LocalDate.now().plusYears(1).plusDays(1), "updated description", status().isBadRequest());

        assertThat(visitRepository.findById(visitId).orElseThrow().getDescription()).isEqualTo("rabies shot");
    }

    @Test
    void update_ok() throws Exception {
        Vet otherVet = TestData.aVet();
        otherVet.setFirstName("Helen");
        otherVet.setLastName("Leary");
        vetRepository.save(otherVet);

        VisitFieldsDto update = new VisitFieldsDto();
        update.setDate(LocalDate.now().plusDays(1));
        update.setDescription("updated description");
        update.setVetId(otherVet.getId());

        mockMvc.perform(put("/api/visits/" + visitId)
                .content(mapper.writeValueAsString(update))
                .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk());

        Visit updated = visitRepository.findById(visitId).orElseThrow();
        assertThat(updated.getDescription()).isEqualTo("updated description");
        assertThat(updated.getVet().getId()).isEqualTo(otherVet.getId());
    }

    @Test
    void findVisitsByPetId() {
        // Add a second visit for the same pet
        Visit visit2 = new Visit();
        visit2.setDate(LocalDate.now().minusDays(1));
        visit2.setDescription("checkup");
        petRepository.findById(petId).orElseThrow().addVisit(visit2);
        visitRepository.save(visit2);

        // Test repository method findByPetId
        var visits = visitRepository.findByPetId(petId);

        assertThat(visits).hasSize(2);
        assertThat(visits).allSatisfy(visit -> {
            assertThat(visit.getPet()).isNotNull();
            assertThat(visit.getPet().getId()).isEqualTo(petId);
            assertThat(visit.getDate()).isNotNull();
        });
    }
}
