package victor.training.petclinic.rest;

import victor.training.petclinic.domain.Owner;
import victor.training.petclinic.domain.Pet;
import victor.training.petclinic.domain.Vet;

public class TestData {
    public static Owner anOwner() {
        return new Owner()
                .setCity("London")
                .setAddress("Baker St 221B")
                .setFirstName("Sherlock")
                .setLastName("Holmes")
                .setTelephone("1234567890");
    }

    public static Pet aPet() {
        return new Pet()
                //            .setId(1)
                .setName("Leo")
                .setBirthDate(PetTest.BIRTH_DATE);
    }

    public static Vet aVet() {
        Vet vet = new Vet();
        vet.setFirstName("James");
        vet.setLastName("Carter");
        return vet;
    }
}
