package victor.training.petclinic.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.lang.Nullable;
import victor.training.petclinic.domain.VetRating;

import java.util.List;

public interface VetRatingRepository extends Repository<VetRating, Integer> {

    @Query("SELECT r FROM VetRating r WHERE r.vet.id = :vetId ORDER BY r.createdDate DESC")
    List<VetRating> findByVetId(int vetId);

    VetRating save(VetRating vetRating);

    @Nullable
    @Query("SELECT AVG(r.stars) FROM VetRating r WHERE r.vet.id = :vetId")
    Double findAverageStarsByVetId(int vetId);

    @Query("SELECT COUNT(r) FROM VetRating r WHERE r.vet.id = :vetId")
    long countByVetId(int vetId);
}
