package victor.training.petclinic.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "vet_ratings")
@Getter
@Setter
public class VetRating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Integer id;

    @ManyToOne
    @JoinColumn(name = "vet_id")
    private Vet vet;

    @Min(1)
    @Max(5)
    private int stars;

    @Column(name = "text")
    private String text;

    @NotEmpty
    @Column(name = "author_name")
    private String authorName;

    @Column(name = "created_date")
    private LocalDateTime createdDate = LocalDateTime.now();

}
