package org.springframework.samples.petclinic.reminders;

import java.time.LocalDateTime;

import org.springframework.samples.petclinic.model.BaseEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "visit_reminders")
public class VisitReminder extends BaseEntity {

	private Integer visitId;

	private String telephone;

	private LocalDateTime sentAt;

	public Integer getVisitId() {
		return visitId;
	}

	public String getTelephone() {
		return telephone;
	}

	public LocalDateTime getSentAt() {
		return sentAt;
	}

	void sent(LocalDateTime at) {
		this.sentAt = at;
	}

}
