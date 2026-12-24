package org.springframework.samples.petclinic.reports;

import java.time.LocalDate;

import org.springframework.samples.petclinic.model.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * A visit as the reports need it: with the id of the pet, without the pet itself.
 */
@Entity
@Table(name = "visits")
public class ReportVisit extends BaseEntity {

	@Column(name = "pet_id")
	private Integer petId;

	@Column(name = "visit_date")
	private LocalDate date;

	private String description;

	protected ReportVisit() {
	}

	public ReportVisit(Integer petId, LocalDate date, String description) {
		this.petId = petId;
		this.date = date;
		this.description = description;
	}

	public Integer getPetId() {
		return petId;
	}

	public LocalDate getDate() {
		return date;
	}

	public String getDescription() {
		return description;
	}

}
