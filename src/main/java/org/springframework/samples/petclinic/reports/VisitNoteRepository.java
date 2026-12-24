package org.springframework.samples.petclinic.reports;

import org.springframework.data.jpa.repository.JpaRepository;

interface VisitNoteRepository extends JpaRepository<VisitNote, Long> {

}
