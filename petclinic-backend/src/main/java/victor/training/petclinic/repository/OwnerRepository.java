package victor.training.petclinic.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import victor.training.petclinic.domain.Owner;

public interface OwnerRepository extends Repository<Owner, Integer> {

    List<Owner> findByLastNameStartingWith(String lastName);

    /**
     * Case-insensitive "contains" search across every column shown in the owners
     * grid: first name, last name, address, city and telephone.
     */
    @Query("SELECT o FROM Owner o WHERE " +
            "LOWER(o.firstName) LIKE LOWER(CONCAT('%', :term, '%')) OR " +
            "LOWER(o.lastName) LIKE LOWER(CONCAT('%', :term, '%')) OR " +
            "LOWER(o.address) LIKE LOWER(CONCAT('%', :term, '%')) OR " +
            "LOWER(o.city) LIKE LOWER(CONCAT('%', :term, '%')) OR " +
            "LOWER(o.telephone) LIKE LOWER(CONCAT('%', :term, '%'))")
    List<Owner> search(@Param("term") String term);

    Optional<Owner> findById(int id);

    @Query("SELECT o FROM Owner o LEFT JOIN FETCH o.pets WHERE o.id = :id")
    Optional<Owner> findByIdFetchingPets(int id);

    Owner save(Owner owner);

    void delete(Owner owner);

    long count();

}
