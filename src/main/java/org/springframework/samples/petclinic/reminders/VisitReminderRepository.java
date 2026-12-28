package org.springframework.samples.petclinic.reminders;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

interface VisitReminderRepository extends JpaRepository<VisitReminder, Integer> {

	List<VisitReminder> findBySentAtIsNullOrderById();

}
