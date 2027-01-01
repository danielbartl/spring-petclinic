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

import java.util.Locale;

import org.apache.wicket.ThreadContext;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import dev.jbaby.wicket.springboot.test.WicketTest;

@WicketTest
class StartPageTests {

	@ParameterizedTest
	@ValueSource(strings = { "./", "home" })
	void givenTheAddressesOfTheOldApplication_whenOneOpens_thenTheStartPageWelcomesTheUser(String address,
			WicketTester tester) {
		// given the addresses above

		// when
		tester.executeUrl(address);

		// then
		tester.assertRenderedPage(StartPage.class);
		assertThat(tester.getLastResponseAsString()).contains("<h1>Welcome</h1>");
	}

	@Test
	void givenTheMountedComponents_whenTheStartPageOpens_thenItLeadsToThem(WicketTester tester) {
		// given the components' pages, mounted at their addresses

		// when
		tester.startPage(StartPage.class);

		// then
		var ways = tester.getLastResponseAsString().split("clinic-ways")[1];
		assertThat(ways).contains("/owners/find\"", "/owners/new\"", "/vets.html\"");
	}

	@Test
	void givenTheStartPage_whenItOpens_thenTheMenuMarksItAsTheCurrentOne(WicketTester tester) {
		// given the start page

		// when
		tester.startPage(StartPage.class);

		// then
		assertThat(tester.getLastResponseAsString()).containsOnlyOnce("aria-current=\"page\"");
	}

	@Test
	void givenAnyPage_whenItOpens_thenTheLogoLeadsToTheStartPage(WicketTester tester) {
		// given the address of the owner search

		// when
		tester.executeUrl("owners/find");

		// then
		var logo = TagTester.createTagByAttribute(tester.getLastResponseAsString(), "class", "clinic-logo");
		assertThat(logo.getAttribute("aria-label")).isEqualTo("PetClinic");
		tester.executeUrl(logo.getAttribute("href"));
		tester.assertRenderedPage(StartPage.class);
	}

	@Test
	void givenABrowserThatPrefersGerman_whenNoLanguageIsChosen_thenThePageIsInEnglish(WicketTester tester) {
		// given
		ThreadContext.setSession(null); // the browser is new to the clinic
		tester.getRequest().setLocale(Locale.GERMAN);

		// when
		tester.executeUrl("home");

		// then
		assertThat(tester.getLastResponseAsString()).contains("Welcome", "Find owners").doesNotContain("Willkommen");
	}

	@Test
	void givenGermanWasChosen_whenTheStartPageOpens_thenItIsInGerman(WicketTester tester) {
		// given
		tester.executeUrl("home?lang=de");

		// when
		tester.executeUrl("home");

		// then
		assertThat(tester.getLastResponseAsString())
			.contains("Willkommen", "Besitzer suchen", "Besitzer aufnehmen", "Tierärzte")
			.doesNotContain("Welcome");
	}

}
