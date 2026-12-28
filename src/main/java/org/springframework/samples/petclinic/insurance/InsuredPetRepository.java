package org.springframework.samples.petclinic.insurance;

import java.util.Optional;

import org.springframework.data.repository.Repository;
import org.springframework.samples.petclinic.owner.Pet;

interface InsuredPetRepository extends Repository<Pet, Integer> {

	Optional<Pet> findById(Integer id);

}
