package org.springframework.samples.petclinic.insurance;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.Year;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Stands for the web service of an insurance company. It needs no network, but answers as
 * slowly as such a service.
 */
@Component
class Insurer {

	private final Duration delay;

	Insurer(@Value("${petclinic.insurer.delay:1200ms}") Duration delay) {
		this.delay = delay;
	}

	BigDecimal monthlyPrice(String petType, LocalDate birthDate) {
		try {
			Thread.sleep(delay.toMillis());
		}
		catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("The insurer did not answer", ex);
		}
		int age = Math.max(0, Year.now().getValue() - birthDate.getYear());
		return BigDecimal.valueOf(("dog".equals(petType) ? 12 : 8) + age);
	}

}
