package org.springframework.samples.petclinic.reports;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Every report page opens on the sample data.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ReportPagesTests {

	@Autowired
	private MockMvc mockMvc;

	@ParameterizedTest
	@ValueSource(strings = { "/reports", "/reports/pets-per-owner", "/reports/owners-by-phone?telephone=6085551023",
			"/reports/owners-by-phone", "/reports/owners-by-name", "/reports/visits-after", "/reports/invoices",
			"/insurance", "/reports/owners-by-name?lastName=davis", "/reports/pet-types", "/reports/visits",
			"/reports/visits-after?from=2009-01-01", "/reports/invoices?visitId=1", "/insurance?petId=1" })
	void opens(String url) throws Exception {
		mockMvc.perform(get(url)).andExpect(status().isOk());
	}

	@Test
	void findsOwnerByPhone() throws Exception {
		mockMvc.perform(get("/reports/owners-by-phone").param("telephone", "6085551023"))
			.andExpect(content().string(containsString("Franklin")));
	}

	@Test
	void addsVisitsAndNotes() throws Exception {
		mockMvc.perform(post("/reports/visits/import").param("petId", "1").param("count", "3"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("planned visit")));
		mockMvc.perform(post("/reports/notes/import").param("visitId", "1").param("count", "3"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Note 3")));
	}

}
