package org.springframework.samples.petclinic.reminders;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Sends the reminders that are still waiting. One with a wrong telephone number stays
 * waiting, so the next run finds it again.
 */
@Component
@EnableScheduling
class VisitReminderJob {

	private static final Logger LOG = LoggerFactory.getLogger(VisitReminderJob.class);

	private final VisitReminderRepository reminders;

	VisitReminderJob(VisitReminderRepository reminders) {
		this.reminders = reminders;
	}

	@Scheduled(initialDelayString = "${petclinic.reminders.initial-delay:30s}",
			fixedDelayString = "${petclinic.reminders.delay:5m}")
	@Transactional
	public void sendReminders() {
		List<VisitReminder> waiting = reminders.findBySentAtIsNullOrderById();
		int sent = 0;
		for (VisitReminder reminder : waiting) {
			if (reminder.getTelephone().matches("\\d{10}")) {
				reminder.sent(LocalDateTime.now());
				sent++;
			}
		}
		LOG.info("Visit reminders: {} waiting, {} sent", waiting.size(), sent);
	}

}
