package org.springframework.samples.petclinic.vets;

import static dev.jbaby.wicket.testkit.locator.Locator.locate;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;

import org.apache.wicket.ThreadContext;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import dev.jbaby.shadwick.components.SwPagingNavigator;
import dev.jbaby.wicket.springboot.test.WicketTest;
import dev.jbaby.wicket.testkit.WicketTestkit;

/// Opens the page by its address, as a browser does. The rules about the list are
/// proven in `VetsTests`; here are those about what a user reads.
@WicketTest
@Import(ClinicVets.class)
class VetsPageTests {

	@Autowired
	ClinicVets clinic;

	@BeforeEach
	void startEmpty() {
		clinic.removeAll();
	}

	@Test
	void givenSixVets_whenThePageOpens_thenItShowsFiveAndTheWayToTheSixth(WicketTester tester) {
		// given
		addSixVets();

		// when
		tester.executeUrl("vets.html");

		// then
		WicketTestkit.of(tester).assertRows(locate(ListView.class).withId("vets"), """
				| name  |
				| Vet A |
				| Vet B |
				| Vet C |
				| Vet D |
				| Vet E |
				""");
		assertThat(tester.getLastResponseAsString()).contains("vets.html?page=2");
	}

	@Test
	void givenSixVets_whenTheSecondPageOpens_thenItShowsTheSixth(WicketTester tester) {
		// given
		addSixVets();

		// when
		tester.executeUrl("vets.html?page=2");

		// then
		WicketTestkit.of(tester).assertRows(locate(ListView.class).withId("vets"), """
				| name  |
				| Vet F |
				""");
	}

	@Test
	void givenOnePageOfVets_whenItOpens_thenThereAreNoOtherPagesToGoTo(WicketTester tester) {
		// given
		clinic.add("Helen", "Leary");

		// when
		tester.executeUrl("vets.html");

		// then
		WicketTestkit.of(tester).assertCount(locate(SwPagingNavigator.class).withId("pages").visible(), 0);
	}

	@Test
	@DisplayName("R1.5 a veterinarian without a specialty has \"none\" there")
	void givenAVetWithoutASpecialty_whenThePageOpens_thenItSaysNone(WicketTester tester) {
		// given
		clinic.add("James", "Carter");

		// when
		tester.executeUrl("vets.html");

		// then
		assertThat(textOf(tester)).contains("James Carter none");
	}

	@Test
	@DisplayName("R1.5 a veterinarian with a specialty has no \"none\" there")
	void givenAVetWithTwoSpecialties_whenThePageOpens_thenItShowsThemAndNotNone(WicketTester tester) {
		// given
		clinic.add("Linda", "Douglas", "surgery", "dentistry");

		// when
		tester.executeUrl("vets.html");

		// then
		assertThat(textOf(tester)).contains("Linda Douglas dentistry surgery").doesNotContain("none");
	}

	@Test
	@DisplayName("R1.6 an address with a page that doesn't exist shows the first page")
	void givenOnePageOfVets_whenAPageFarBehindOpens_thenItShowsTheFirst(WicketTester tester) {
		// given
		clinic.add("Helen", "Leary");

		// when
		tester.executeUrl("vets.html?page=99999999999");

		// then
		assertThat(textOf(tester)).contains("Helen Leary");
	}

	@Test
	@DisplayName("R1.7 an address with a page that is not a number is refused")
	void givenVets_whenAPageOpensThatIsNotANumber_thenItIsRefused(WicketTester tester) {
		// given
		clinic.add("Helen", "Leary");

		// when
		tester.executeUrl("vets.html?page=two");

		// then
		assertThat(tester.getLastResponse().getStatus()).isEqualTo(400);
	}

	@Test
	@DisplayName("R3.1 the page is in English while no language is chosen")
	void givenAGermanBrowserAndNoChoice_whenThePageOpens_thenItIsInEnglish(WicketTester tester) {
		// given
		clinic.add("James", "Carter");
		ThreadContext.setSession(null); // the browser is new to the clinic
		tester.getRequest().setLocale(Locale.GERMAN);

		// when
		tester.executeUrl("vets.html");

		// then
		assertThat(textOf(tester)).contains("Veterinarians", "Specialties", "none").doesNotContain("Tierärzte");
	}

	@Test
	@DisplayName("R3.2 the page is in German once a user chooses it")
	void givenThePageInEnglish_whenTheUserChoosesGerman_thenItIsInGerman(WicketTester tester) {
		// given
		clinic.add("James", "Carter");
		tester.executeUrl("vets.html");

		// when
		choose("de", tester);

		// then
		assertThat(textOf(tester)).contains("Tierärzte", "Fachgebiete", "James Carter keine")
			.doesNotContain("Veterinarians", "Specialties");
	}

	@Test
	@DisplayName("R3.2 the page is in English again once a user chooses it")
	void givenThePageInGerman_whenTheUserChoosesEnglish_thenItIsInEnglish(WicketTester tester) {
		// given
		clinic.add("James", "Carter");
		tester.executeUrl("vets.html");
		choose("de", tester);

		// when
		choose("en", tester);

		// then
		assertThat(textOf(tester)).contains("Veterinarians", "Specialties", "James Carter none");
	}

	@Test
	@DisplayName("R3.2 the chosen language stays for the pages that follow")
	void givenAUserWhoChoseGerman_whenThePageOpensAgain_thenItIsStillInGerman(WicketTester tester) {
		// given
		clinic.add("James", "Carter");
		tester.executeUrl("vets.html");
		choose("de", tester);

		// when
		tester.executeUrl("vets.html");

		// then
		assertThat(textOf(tester)).contains("Tierärzte");
	}

	void addSixVets() {
		for (var lastName : List.of("A", "B", "C", "D", "E", "F")) {
			clinic.add("Vet", lastName);
		}
	}

	static void choose(String language, WicketTester tester) {
		WicketTestkit.of(tester)
			.click(locate(BookmarkablePageLink.class).withId("language")
				.matching(link -> language.equals(link.getPageParameters().get("lang").toString()), "for " + language));
	}

	/// What a user reads in the page's content, without the markup.
	static String textOf(WicketTester tester) {
		var page = tester.getLastResponseAsString();
		return page.substring(page.indexOf("<main")).replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ");
	}

}
