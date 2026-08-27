package victor.training.petclinic.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import victor.training.petclinic.domain.Owner;

public interface OwnerRepository extends Repository<Owner, Integer> {

    List<Owner> findByLastNameStartingWith(String lastName);

    Page<Owner> findByLastNameStartingWith(String lastName, Pageable pageable);

    /**
     * Single source of truth for the case-insensitive "contains" search across
     * every column shown in the owners grid: first name, last name, address,
     * city and telephone. Shared by both {@link #search(String)} (GH#24) and
     * {@link #search(String, Pageable)} (GH#25) so the predicate can't drift
     * between the two call sites.
     */
    String SEARCH_QUERY = "SELECT o FROM Owner o WHERE " +
            "LOWER(o.firstName) LIKE LOWER(CONCAT('%', :term, '%')) OR " +
            "LOWER(o.lastName) LIKE LOWER(CONCAT('%', :term, '%')) OR " +
            "LOWER(o.address) LIKE LOWER(CONCAT('%', :term, '%')) OR " +
            "LOWER(o.city) LIKE LOWER(CONCAT('%', :term, '%')) OR " +
            "LOWER(o.telephone) LIKE LOWER(CONCAT('%', :term, '%'))";

    /**
     * Case-insensitive "contains" search across every column shown in the owners
     * grid: first name, last name, address, city and telephone.
     */
    @Query(SEARCH_QUERY)
    List<Owner> search(@Param("term") String term);

    /**
     * Paginated + sortable variant of {@link #search(String)}: the owners grid
     * needs both the multi-column search (GH#24) and page/size/sort (GH#25).
     */
    @Query(SEARCH_QUERY)
    Page<Owner> search(@Param("term") String term, Pageable pageable);

    Optional<Owner> findById(int id);

    @Query("SELECT o FROM Owner o LEFT JOIN FETCH o.pets WHERE o.id = :id")
    Optional<Owner> findByIdFetchingPets(int id);

    Owner save(Owner owner);

    void delete(Owner owner);

    long count();

}
