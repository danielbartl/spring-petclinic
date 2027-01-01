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

import java.net.URI;
import java.util.regex.Pattern;

import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.protocol.http.WebApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import dev.jbaby.fullstack4j.springboot.WicketMounts;

/// What people see when something goes wrong, and what nobody sees, in the system as
/// it runs: on a real server, in Wicket's deployment mode.
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "wicket.configuration=deployment")
@Import({ ErrorPageTests.Failures.class, ErrorPageTests.FailingEndpoint.class })
class ErrorPageTests {

	static final String SECRET = "what the system looks like inside";

	@LocalServerPort
	int port;

	RestClient client;

	@BeforeEach
	void visit() {
		client = RestClient.builder()
			.baseUrl("http://localhost:" + port)
			.defaultStatusHandler(HttpStatusCode::isError, (request, response) -> {
			})
			.build();
	}

	@ParameterizedTest
	@CsvSource({ "/nowhere, 404, Page not found", "/owners/1/nowhere, 404, Page not found",
			"/some/where/else, 404, Page not found", "/vets.html?page=abc, 400, can&#039;t be answered",
			"/vets/, 404, Page not found", "/fails/in/a/page, 500, Something went wrong",
			"/fails/in/an/endpoint, 500, Something went wrong" })
	void givenAnAddressThatCannotBeShown_whenABrowserOpensIt_thenAPageOfTheClinicSaysSo(String address, int status,
			String words) {
		// given the addresses above

		// when
		var page = open(address);

		// then
		assertThat(page.getStatusCode().value()).isEqualTo(status);
		assertThat(page.getBody()).contains(words, "Find owners", "Deutsch")
			.doesNotContain(SECRET, "Exception", "at org.");
	}

	@ParameterizedTest
	@CsvSource({ "/nowhere, Seite nicht gefunden", "/vets.html?page=abc, kann nicht beantwortet werden",
			"/fails/in/a/page, Etwas ist schiefgelaufen", "/fails/in/an/endpoint, Etwas ist schiefgelaufen" })
	void givenGermanWasChosen_whenABrowserOpensAnAddressThatCannotBeShown_thenThePageIsInGerman(String address,
			String words) {
		// given
		var chosen = open("/home?lang=de");

		// when
		var page = client.get()
			.uri(address)
			.accept(MediaType.TEXT_HTML)
			.header(HttpHeaders.COOKIE, chosen.getHeaders().getFirst(HttpHeaders.SET_COOKIE).split(";")[0])
			.retrieve()
			.body(String.class);

		// then
		assertThat(page).contains(words, "Besitzer suchen").doesNotContain("Find owners");
	}

	@ParameterizedTest
	@CsvSource({ "/errors/404, Seite nicht gefunden", "/errors/410, war zu lange geöffnet",
			"/errors/500, Etwas ist schiefgelaufen" })
	void givenTheErrorPage_whenTheUserChoosesGerman_thenItSaysTheSameInGerman(String address, String words) {
		// given the error pages above

		// when
		var page = open(address + "?lang=de");

		// then
		assertThat(page.getBody()).contains(words, "Besitzer suchen").doesNotContain("Find owners");
	}

	@ParameterizedTest
	@ValueSource(strings = { "/nowhere", "/some/where/else", "/owners/1/nowhere", "/fails/in/a/page" })
	void givenTheErrorPage_whenTheBrowserFollowsItsLinks_thenStylesAndMenuAreThere(String address) {
		// given
		var page = open(address);

		// when
		var links = Pattern.compile("(?:href|src)=\"([^\"#]+)\"").matcher(page.getBody()).results().map(link -> {
			var target = java.net.URI.create("http://localhost:" + port + address)
				.resolve(link.group(1).replace("&amp;", "&"));
			return target.getPath();
		}).filter(path -> !path.startsWith("/errors/")).distinct().toList();

		// then
		assertThat(links).anyMatch(path -> path.contains("ClinicPage"))
			.anyMatch(path -> path.contains("favicon"))
			.contains("/vets.html")
			.allSatisfy(path -> assertThat(open(path).getStatusCode().value()).isEqualTo(200));
	}

	@Test
	void givenAnotherProgram_whenItAsksForAnAddressThatLeadsNowhere_thenItGetsTheAnswerInItsFormat() {
		// given another program, which reads JSON

		// when
		var answer = client.get().uri("/nowhere").accept(MediaType.APPLICATION_JSON).retrieve().toEntity(String.class);

		// then
		assertThat(answer.getStatusCode().value()).isEqualTo(404);
		assertThat(answer.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_JSON);
		assertThat(answer.getBody()).contains("\"status\":404");
	}

	@Test
	void givenAPageTheSystemHasForgotten_whenTheUserGoesOnWithIt_thenItSaysThatItWasOpenForTooLong() {
		// given a page from a session that has ended

		// when
		var page = open("/wicket/page?3");

		// then
		assertThat(page.getStatusCode().value()).isEqualTo(410);
		assertThat(page.getBody()).contains("This page was open for too long", "Find owners", "errors/410?lang=de");
	}

	@ParameterizedTest
	@CsvSource({ "/owners/new?7-1.0-form-save, Add owner", "/owners/1/edit?7-1.0-form-save, Edit owner",
			"/owners/1/pets/new?7-1.0-form-save, Add pet", "/owners/1/pets/1/visits/new?7-1.0-form-save, Book visit",
			"/owners/1?7-1.0-confirm-confirm, George Franklin" })
	void givenAPageTheSystemHasForgotten_whenTheUserGoesOnWithIt_thenItOpensAgainAndSaysNothingWasRecorded(String click,
			String title) {
		// given a page from a session that has ended

		// when
		var page = click(click);

		// then
		assertThat(page).contains(title, "This page was open for too long.", "was not recorded");
	}

	@Test
	void givenAForgottenPageInGerman_whenTheUserGoesOnWithIt_thenItSaysSoInGerman() {
		// given a page from a session that has ended, with the language in its address

		// when
		var page = click("/owners/new?7-1.0-form-save&lang=de");

		// then
		assertThat(page).contains("Diese Seite war zu lange geöffnet.", "wurde nicht gespeichert");
	}

	@Test
	void givenAPageTheSystemHasForgotten_whenTheUserOnlyOpensItAgain_thenItSaysNothingAboutIt() {
		// given the address of a page from a session that has ended

		// when
		var page = open("/owners/new?7");

		// then
		assertThat(page.getStatusCode().value()).isEqualTo(200);
		assertThat(page.getBody()).contains("Add owner").doesNotContain("open for too long");
	}

	@Test
	void givenASearch_whenTheUserSearchesWithoutASession_thenNothingIsSaidToBeLost() {
		// given the address of the search, which the system answers without a session

		// when
		var page = goOn("/owners/find?-1.-searchForm-search", "lastName:input=Nobody", HttpHeaders.LOCATION);

		// then
		assertThat(page).contains("No owner found").doesNotContain("open for too long");
	}

	@ParameterizedTest
	@ValueSource(strings = { "/oups", "/actuator", "/actuator/env", "/actuator/beans", "/actuator/configprops",
			"/actuator/mappings", "/actuator/heapdump", "/actuator/loggers", "/h2-console" })
	void givenAPageThatShowsHowTheSystemRuns_whenSomebodyOpensIt_thenItIsNotThere(String address) {
		// given the addresses above

		// when
		var answer = client.get().uri(address).accept(MediaType.ALL).retrieve().toBodilessEntity();

		// then
		assertThat(answer.getStatusCode().value()).isEqualTo(404);
	}

	@Test
	void givenThePlatformTheSystemRunsOn_whenItAsksForItsHealth_thenItLearnsNothingElse() {
		// given the platform

		// when
		var health = client.get().uri("/actuator/health").retrieve().body(String.class);

		// then
		assertThat(health).contains("\"status\":\"UP\"").doesNotContain("components", "database", "diskSpace");
	}

	/// Clicks without the cookie of the session that has ended.
	private String click(String address) {
		return goOn(address, "", "Ajax-Location");
	}

	/// Sends what the browser does, and goes where the answer leads.
	private String goOn(String address, String entered, String leads) {
		var request = client.post().uri(address).contentType(MediaType.APPLICATION_FORM_URLENCODED).body(entered);
		if (leads.startsWith("Ajax")) {
			request.header("Wicket-Ajax", "true")
				.header("Wicket-Ajax-BaseURL", address.substring(1, address.indexOf('?')));
		}
		var answer = request.retrieve().toBodilessEntity().getHeaders();
		var next = client.get()
			.uri(URI.create("http://localhost:" + port + address).resolve(answer.getFirst(leads)))
			.accept(MediaType.TEXT_HTML);
		if (answer.containsHeader(HttpHeaders.SET_COOKIE)) {
			next.header(HttpHeaders.COOKIE, answer.getFirst(HttpHeaders.SET_COOKIE).split(";")[0]);
		}
		return next.retrieve().body(String.class);
	}

	private ResponseEntity<String> open(String address) {
		return client.get().uri(address).accept(MediaType.TEXT_HTML, MediaType.ALL).retrieve().toEntity(String.class);
	}

	@TestConfiguration(proxyBeanMethods = false)
	static class Failures implements WicketMounts {

		@Override
		public void mount(WebApplication application) {
			application.mountPage("/fails/in/a/page", FailingPage.class);
		}

	}

	@RestController
	static class FailingEndpoint {

		@GetMapping("/fails/in/an/endpoint")
		String fail() {
			throw new IllegalStateException(SECRET);
		}

	}

	public static class FailingPage extends WebPage {

		public FailingPage() {
			throw new IllegalStateException(SECRET);
		}

	}

}
