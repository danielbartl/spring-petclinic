/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.samples.petclinic;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.samples.petclinic.vets.boundary.Vets;
import org.springframework.samples.petclinic.vets.entity.Vet;
import org.springframework.web.client.RestClient;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "logging.level.sql=DEBUG")
public class PetClinicIntegrationTests {

	@LocalServerPort
	int port;

	@Autowired
	private Vets vets;

	@Test
	void givenTheClinicsVets_whenTheFirstPageIsListed_thenItHoldsFiveByName() {
		// given the clinic's veterinarians

		// when
		var page = vets.page(1);

		// then
		assertThat(page.vets()).extracting(Vet::lastName)
			.containsExactly("Carter", "Douglas", "Jenkins", "Leary", "Ortega");
	}

	@ParameterizedTest
	@ValueSource(strings = { "/owners/find", "/owners?lastName=", "/owners/1", "/owners/new", "/owners/1/edit",
			"/owners/1/pets/new", "/owners/1/pets/1/edit", "/owners/1/pets/1/visits/new" })
	void givenTheAddressesOfTheOldApplication_whenOneOpens_thenItShowsAPage(String address) {
		// given
		var client = RestClient.create("http://localhost:" + port);

		// when
		var page = client.get().uri(address).retrieve().toEntity(String.class);

		// then
		assertThat(page.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(page.getBody()).contains("<main");
	}

	@Test
	void givenAPage_whenItsStylesAreAskedFor_thenAllAreThere() {
		// given
		var client = RestClient.create("http://localhost:" + port);
		var page = client.get().uri("/vets.html").retrieve().body(String.class);

		// when
		var styles = Pattern.compile("href=\"\\./([^\"]+\\.css)").matcher(page).results().map(found -> found.group(1));

		// then
		assertThat(styles).anyMatch(address -> address.contains("ClinicPage"))
			.allSatisfy(
					address -> assertThat(client.get().uri("/" + address).retrieve().toBodilessEntity().getStatusCode())
						.isEqualTo(HttpStatus.OK));
	}

	public static void main(String[] args) {
		SpringApplication.run(PetClinicApplication.class, "--spring.docker.compose.lifecycle-management=NONE");
	}

}
