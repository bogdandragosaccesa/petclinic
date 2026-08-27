package victor.training.petclinic.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import io.zonky.test.db.AutoConfigureEmbeddedDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.http.MediaType;
import victor.training.petclinic.domain.Vet;
import victor.training.petclinic.repository.VetRepository;
import victor.training.petclinic.rest.dto.VetDto;
import victor.training.petclinic.rest.dto.VetRatingDto;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@TestPropertySource(properties = "petclinic.training.shard=vet-ratings")
@AutoConfigureEmbeddedDatabase(provider = AutoConfigureEmbeddedDatabase.DatabaseProvider.ZONKY)
@AutoConfigureMockMvc
@WithMockUser(roles = "VET_ADMIN")
@Transactional
class VetRatingTest {

    @Autowired
    MockMvc mockMvc;

    ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .setSerializationInclusion(JsonInclude.Include.ALWAYS);

    @Autowired
    VetRepository vetRepository;

    int vetId;

    @BeforeEach
    final void before() {
        Vet vet = new Vet();
        vet.setFirstName("James");
        vet.setLastName("Carter");
        vetRepository.save(vet);
        vetId = vet.getId();
    }

    private VetRatingDto newRating(int stars, String text, String author) {
        VetRatingDto dto = new VetRatingDto();
        dto.setStars(stars);
        dto.setText(text);
        dto.setAuthorName(author);
        return dto;
    }

    @Test
    void addRating_ok() throws Exception {
        mockMvc.perform(post("/api/vets/" + vetId + "/ratings")
                .content(mapper.writeValueAsString(newRating(5, "Excellent!", "Betty Davis")))
                .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isCreated());
    }

    @Test
    void addRating_invalidStars_rejected() throws Exception {
        mockMvc.perform(post("/api/vets/" + vetId + "/ratings")
                .content(mapper.writeValueAsString(newRating(6, "too high", "Betty Davis")))
                .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void listRatings_returnsAllForVet() throws Exception {
        mockMvc.perform(post("/api/vets/" + vetId + "/ratings")
                .content(mapper.writeValueAsString(newRating(4, "Good", "Betty Davis")))
                .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/vets/" + vetId + "/ratings")
                .content(mapper.writeValueAsString(newRating(2, "Meh", "George Franklin")))
                .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isCreated());

        String json = mockMvc.perform(get("/api/vets/" + vetId + "/ratings"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andReturn().getResponse().getContentAsString();
        VetRatingDto[] ratings = mapper.readValue(json, VetRatingDto[].class);

        assertThat(ratings).hasSize(2);
        assertThat(ratings).extracting(VetRatingDto::getStars).containsExactlyInAnyOrder(4, 2);
    }

    @Test
    void listVets_includesAverageRatingAndCount() throws Exception {
        mockMvc.perform(post("/api/vets/" + vetId + "/ratings")
                .content(mapper.writeValueAsString(newRating(5, "Great", "Betty Davis")))
                .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/vets/" + vetId + "/ratings")
                .content(mapper.writeValueAsString(newRating(3, "OK", "George Franklin")))
                .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isCreated());

        String json = mockMvc.perform(get("/api/vets"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        List<VetDto> vets = List.of(mapper.readValue(json, VetDto[].class));
        VetDto vet = vets.stream().filter(v -> v.getId() == vetId).findFirst().orElseThrow();

        assertThat(vet.getRatingCount()).isEqualTo(2);
        assertThat(vet.getAvgRating()).isEqualTo(4.0);
    }

    @Test
    void getVet_unratedYet_hasNullAverageAndZeroCount() throws Exception {
        String json = mockMvc.perform(get("/api/vets/" + vetId))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        VetDto vet = mapper.readValue(json, VetDto.class);

        assertThat(vet.getAvgRating()).isNull();
        assertThat(vet.getRatingCount()).isZero();
    }
}
