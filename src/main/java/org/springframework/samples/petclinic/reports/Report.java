package org.springframework.samples.petclinic.reports;

import java.util.List;

/**
 * A report as the page shows it.
 *
 * @param title heading of the page
 * @param columns column headings
 * @param rows rows to show
 * @param total number of rows found
 */
record Report(String title, List<String> columns, List<List<Object>> rows, long total) {

	private static final int SHOWN = 50;

	static Report of(String title, List<String> columns, List<List<Object>> rows) {
		return new Report(title, columns, rows.stream().limit(SHOWN).toList(), rows.size());
	}

}
