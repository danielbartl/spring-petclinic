package org.springframework.samples.petclinic.vets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

/// The export's address and format, which other programs may rely on. What is in
/// it is proven in `VetsTests`.
@SpringBootTest
@AutoConfigureMockMvc
@Import(ClinicVets.class)
class VetsEndpointTests {

	@Autowired
	MockMvc http;

	@Autowired
	ClinicVets clinic;

	@BeforeEach
	void startEmpty() {
		clinic.removeAll();
	}

	@Test
	void givenAVetWithASpecialty_whenAnotherProgramReadsTheExport_thenItHasTheOldFormat() throws Exception {
		// given
		clinic.add("Helen", "Leary", "radiology");

		// when
		var answer = http.perform(get("/vets").accept(MediaType.APPLICATION_JSON));

		// then
		answer.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(content().json(
					"""
							{"vetList": [{"id": %d, "firstName": "Helen", "lastName": "Leary", "new": false,
							  "nrOfSpecialties": 1, "specialties": [{"id": %d, "name": "radiology", "new": false}]}]}"""
						.formatted(clinic.idOfVet("Leary"), clinic.idOfSpecialty("radiology")),
					JsonCompareMode.STRICT));
	}

	@Test
	void givenAVetWithASpecialty_whenAnotherProgramAsksForXml_thenItHasTheOldFormat() throws Exception {
		// given
		clinic.add("Helen", "Leary", "radiology");

		// when
		var answer = http.perform(get("/vets").accept(MediaType.APPLICATION_XML));

		// then
		answer.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_XML))
			.andExpect(content().xml("""
					<vets><vetList><id>%d</id><firstName>Helen</firstName><lastName>Leary</lastName>\
					<specialties><id>%d</id><name>radiology</name></specialties></vetList></vets>"""
				.formatted(clinic.idOfVet("Leary"), clinic.idOfSpecialty("radiology"))));
	}

	@Test
	void givenNoVets_whenAnotherProgramReadsTheExport_thenTheListIsEmpty() throws Exception {
		// given no veterinarians

		// when
		var answer = http.perform(get("/vets").accept(MediaType.APPLICATION_JSON));

		// then
		answer.andExpect(status().isOk()).andExpect(jsonPath("$.vetList").isEmpty());
	}

}
