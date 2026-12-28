package org.springframework.samples.petclinic.reports;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

/**
 * A note that the reception adds to a visit.
 */
@Entity
@Table(name = "visit_notes")
public class VisitNote {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "visit_note_seq")
	@SequenceGenerator(name = "visit_note_seq", sequenceName = "visit_note_seq", allocationSize = 50)
	private Long id;

	private Integer visitId;

	private String note;

	protected VisitNote() {
	}

	public VisitNote(Integer visitId, String note) {
		this.visitId = visitId;
		this.note = note;
	}

	public Long getId() {
		return id;
	}

	public Integer getVisitId() {
		return visitId;
	}

	public String getNote() {
		return note;
	}

}
