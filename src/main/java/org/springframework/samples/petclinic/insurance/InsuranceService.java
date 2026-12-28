package org.springframework.samples.petclinic.insurance;

import java.math.BigDecimal;

import org.springframework.samples.petclinic.owner.Pet;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class InsuranceService {

	private final InsuredPetRepository pets;

	private final Insurer insurer;

	InsuranceService(InsuredPetRepository pets, Insurer insurer) {
		this.pets = pets;
		this.insurer = insurer;
	}

	@Transactional
	public Offer offer(int petId) {
		Pet pet = pets.findById(petId)
			.orElseThrow(() -> new IllegalArgumentException("Pet not found with id: " + petId));
		BigDecimal price = insurer.monthlyPrice(pet.getType().getName(), pet.getBirthDate());
		return new Offer(pet.getName(), pet.getType().getName(), price);
	}

	record Offer(String pet, String type, BigDecimal monthlyPrice) {
	}

}
