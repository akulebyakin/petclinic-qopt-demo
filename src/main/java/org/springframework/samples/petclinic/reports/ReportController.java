package org.springframework.samples.petclinic.reports;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Reports for the reception desk.
 */
@Controller
class ReportController {

	private static final String VIEW = "reports/report";

	private static final int PAGE_SIZE = 20;

	private static final List<String> OWNER_COLUMNS = List.of("Id", "First name", "Last name", "City");

	private static final List<String> VISIT_COLUMNS = List.of("Visit", "Pet", "Date", "Description");

	private final ReportRepository reports;

	private final VisitNoteRepository notes;

	ReportController(ReportRepository reports, VisitNoteRepository notes) {
		this.reports = reports;
		this.notes = notes;
	}

	@GetMapping("/reports")
	String index() {
		return "reports/index";
	}

	@GetMapping("/reports/pets-per-owner")
	String petsPerOwner(@RequestParam(defaultValue = "1") int page, Model model) {
		List<List<Object>> rows = new ArrayList<>();
		for (Integer ownerId : reports.ownerIds(PAGE_SIZE, (Math.max(page, 1) - 1) * PAGE_SIZE)) {
			rows.add(List.of(ownerId, reports.petCount(ownerId)));
		}
		return show(model, Report.of("Pets per owner", List.of("Owner", "Pets"), rows));
	}

	@GetMapping("/reports/owners-by-phone")
	String ownersByPhone(@RequestParam(defaultValue = "6085551023") String telephone, Model model) {
		return show(model,
				Report.of("Owners by telephone", OWNER_COLUMNS, rows(reports.ownersByTelephone(telephone.strip()))));
	}

	@GetMapping("/reports/owners-by-name")
	String ownersByName(@RequestParam(defaultValue = "Davis") String lastName, Model model) {
		return show(model,
				Report.of("Owners by last name", OWNER_COLUMNS, rows(reports.ownersByName(lastName.strip()))));
	}

	@GetMapping("/reports/pet-types")
	String petTypes(Model model) {
		int count = reports.petTypes().size();
		List<List<Object>> rows = new ArrayList<>();
		for (Object[] type : reports.petTypes()) {
			rows.add(List.of(type[0], type[1]));
		}
		return show(model, new Report("Pet types", List.of("Id", "Name"), rows, count));
	}

	@GetMapping("/reports/visits")
	String visits(@RequestParam(defaultValue = "1") int page, Model model) {
		Page<ReportVisit> visits = reports.findAllByOrderByIdAsc(PageRequest.of(Math.max(page, 1) - 1, PAGE_SIZE));
		return show(model,
				new Report("All visits", VISIT_COLUMNS, visitRows(visits.getContent()), visits.getTotalElements()));
	}

	@GetMapping("/reports/visits-after")
	String visitsAfter(
			@RequestParam(defaultValue = "2025-06-01") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
			Model model) {
		return show(model, Report.of("Visits after " + from, VISIT_COLUMNS,
				visitRows(reports.findByDateAfterOrderByDateAsc(from))));
	}

	@GetMapping("/reports/invoices")
	String invoices(@RequestParam(defaultValue = "3") int visitId, Model model) {
		return show(model, Report.of("Invoices of a visit", List.of("Invoice", "Date", "Amount"),
				rows(reports.invoices(visitId))));
	}

	@PostMapping("/reports/visits/import")
	@Transactional
	public String importVisits(@RequestParam(defaultValue = "1") int petId,
			@RequestParam(defaultValue = "20") int count, Model model) {
		List<ReportVisit> saved = new ArrayList<>();
		for (int i = 1; i <= count; i++) {
			saved.add(reports.save(new ReportVisit(petId, LocalDate.now().plusDays(i), "planned visit")));
		}
		return show(model, Report.of("Planned visits", VISIT_COLUMNS, visitRows(saved)));
	}

	@PostMapping("/reports/notes/import")
	@Transactional
	public String importNotes(@RequestParam(defaultValue = "1") int visitId,
			@RequestParam(defaultValue = "20") int count, Model model) {
		List<List<Object>> rows = new ArrayList<>();
		for (int i = 1; i <= count; i++) {
			VisitNote note = notes.save(new VisitNote(visitId, "Note " + i));
			rows.add(List.of(note.getId(), note.getVisitId(), note.getNote()));
		}
		return show(model, Report.of("Added notes", List.of("Id", "Visit", "Note"), rows));
	}

	private static String show(Model model, Report report) {
		model.addAttribute("report", report);
		return VIEW;
	}

	private static List<List<Object>> rows(List<Object[]> found) {
		return found.stream().map(Arrays::asList).toList();
	}

	private static List<List<Object>> visitRows(List<ReportVisit> visits) {
		return visits.stream()
			.map((v) -> Arrays.<Object>asList(v.getId(), v.getPetId(), v.getDate(), v.getDescription()))
			.toList();
	}

}
