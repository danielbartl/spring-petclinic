package org.springframework.samples.petclinic.owners;

import static dev.jbaby.wicket.testkit.locator.Locator.locate;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.samples.petclinic.owners.ClinicOwners.TODAY;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import org.apache.wicket.ThreadContext;
import org.apache.wicket.Page;
import org.apache.wicket.ajax.markup.html.form.AjaxButton;
import org.apache.wicket.feedback.FeedbackMessage;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.FormComponent;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.samples.petclinic.owners.boundary.Owners;
import org.springframework.samples.petclinic.owners.entity.OwnerDetails;
import org.springframework.samples.petclinic.owners.entity.Pet;
import org.springframework.samples.petclinic.owners.entity.PetDetails;
import org.springframework.web.util.HtmlUtils;

import dev.jbaby.shadwick.behaviors.IgnoreRepeatedClicksBehavior;
import dev.jbaby.shadwick.components.SwButton;
import dev.jbaby.shadwick.components.SwSubmitButton;
import dev.jbaby.wicket.springboot.test.WicketTest;
import dev.jbaby.wicket.testkit.WicketTestkit;

/// Opens the pages by their addresses, as a browser does. The rules about the records are
/// proven in `OwnersTests`; here are those about what a user sees and does.
@WicketTest
@Import(ClinicOwners.class)
class OwnersPagesTests {

	static final String PHONE = "0123456789";

	@Autowired
	Owners owners;

	@Autowired
	ClinicOwners clinic;

	@BeforeEach
	void startEmpty() {
		clinic.startEmpty();
	}

	@Test
	@DisplayName("R1.1 a user finds owners by the beginning of their last name")
	void givenOwners_whenAUserSearches_thenThePageShowsThoseFound(WicketTester tester) {
		// given
		register("Betty", "Davis");
		register("Harold", "Davis");
		register("Peter", "McTavish");
		tester.executeUrl("owners/find");

		// when
		search("dav", tester);

		// then
		assertThat(textOf(tester)).contains("Betty Davis", "Harold Davis").doesNotContain("McTavish");
	}

	@Test
	@DisplayName("R1.4 an owner found is shown with the details and the names of the pets")
	void givenOwners_whenTheyAreFound_thenThePageShowsDetailsAndPets(WicketTester tester) {
		// given
		var id = register("Ada", "Lovelace");
		addPet(id, "Rex");
		addPet(id, "Leo");
		register("Betty", "Davis");

		// when
		tester.executeUrl("owners?lastName=");

		// then
		assertThat(textOf(tester)).contains("Ada Lovelace 1 Main St. London 0123456789 Leo, Rex");
	}

	@Test
	@DisplayName("R1.7 the way to another page keeps the search")
	void givenSixOwnersOfOneName_whenTheyAreFound_thenTheWayToTheSecondPageKeepsTheSearch(WicketTester tester) {
		// given
		registerSix("Davis");

		// when
		tester.executeUrl("owners?lastName=Dav");

		// then
		assertThat(tester.getLastResponseAsString()).contains("lastName=Dav&amp;page=2");
	}

	@Test
	@DisplayName("R1.9 an address with a page that is not a number is refused")
	void givenOwners_whenAPageOpensThatIsNotANumber_thenItIsRefused(WicketTester tester) {
		// given
		registerSix("Davis");

		// when
		tester.executeUrl("owners?page=two");

		// then
		assertThat(tester.getLastResponse().getStatus()).isEqualTo(400);
	}

	@Test
	@DisplayName("R1.10 a user who finds nobody is told so, and searches again")
	void givenNobodyFound_whenTheUserSearchesAgain_thenThePageShowsThoseFound(WicketTester tester) {
		// given
		register("Betty", "Davis");
		register("Harold", "Davis");
		tester.executeUrl("owners?lastName=Smith");
		var before = textOf(tester);

		// when
		search("Davis", tester);

		// then
		assertThat(before).contains("No owner found");
		assertThat(textOf(tester)).contains("Betty Davis", "Harold Davis").doesNotContain("No owner found");
	}

	@Test
	@DisplayName("R1.11 a user who finds one owner sees everything about that owner")
	void givenOneMatchingOwner_whenAUserSearches_thenTheOwnerIsShown(WicketTester tester) {
		// given
		var id = register("Betty", "Davis");
		addPet(id, "Basil");
		register("Peter", "McTavish");
		tester.executeUrl("owners/find");

		// when
		search("Davis", tester);

		// then
		assertThat(addressOf(tester)).isEqualTo("owners/" + id);
		assertThat(textOf(tester)).contains("Betty Davis", "Pets and visits", "Basil");
	}

	@Test
	@DisplayName("R2.1 the page of an owner shows the details, the pets and their visits")
	void givenAnOwnerWithAPetAndAVisit_whenAUserOpensTheOwner_thenThePageShowsThem(WicketTester tester) {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");
		clinic.recordVisit(petId, LocalDate.of(2020, 2, 29), "rabies shot");

		// when
		tester.executeUrl("owners/" + id);

		// then
		assertThat(textOf(tester)).contains("Ada Lovelace", "1 Main St.", "London", PHONE, "Rex dog, born May 4, 2019",
				"Feb 29, 2020 rabies shot");
	}

	@Test
	@DisplayName("R9.7 a registered owner is shown, and the user told")
	void givenTheDetailsOfAnOwner_whenAUserRegistersThem_thenTheNewOwnerIsShown(WicketTester tester) {
		// given
		tester.executeUrl("owners/new");

		// when
		enterOwner("Ada", "Lovelace", PHONE, tester);

		// then
		assertThat(textOf(tester)).contains("Ada Lovelace", "The owner was added.");
		assertThat(owners.find("Lovelace", 1).only()).isPresent();
	}

	@Test
	@DisplayName("R3.3 a user is told at each field what is wrong")
	void givenWrongDetails_whenAUserRegistersTheOwner_thenThePageSaysWhatIsWrong(WicketTester tester) {
		// given
		tester.executeUrl("owners/new");

		// when
		enterOwner(" ", "L".repeat(31), "123", tester);

		// then
		assertThat(errorsIn(tester)).containsExactlyInAnyOrder("'First name' is required.",
				"The value of 'Last name' is longer than the maximum of 30 characters.",
				"The telephone needs ten digits and nothing else.");
		assertThat(owners.find("", 1).owners()).isEmpty();
	}

	@Test
	@DisplayName("R3.8 a user is warned before the same owner is recorded again")
	void givenAnOwner_whenAUserRegistersTheSame_thenThePageWarns(WicketTester tester) {
		// given
		register("Ada", "Lovelace");
		tester.executeUrl("owners/new");

		// when
		enterOwner("ada", "lovelace", PHONE, tester);

		// then
		assertThat(tester.getLastResponseAsString()).contains("This owner is recorded already",
				"There is an owner ada lovelace with the telephone 0123456789.");
		assertThat(owners.find("", 1).owners()).hasSize(1);
	}

	@Test
	@DisplayName("R9.7 a user who insists gets the owner recorded")
	void givenTheWarning_whenTheUserInsists_thenTheOwnerIsRecordedAndShown(WicketTester tester) {
		// given
		register("Ada", "Lovelace");
		tester.executeUrl("owners/new");
		enterOwner("Ada", "Lovelace", PHONE, tester);

		// when
		confirm(tester);

		// then
		assertThat(textOf(tester)).contains("Ada Lovelace", "The owner was added.");
		assertThat(owners.find("", 1).owners()).hasSize(2);
	}

	@Test
	@DisplayName("R9.7 a changed owner is shown, and the user told")
	void givenAnOwner_whenAUserChangesTheDetails_thenTheOwnerIsShownWithThem(WicketTester tester) {
		// given
		var id = register("Betty", "Davis");
		tester.executeUrl("owners/" + id + "/edit");

		// when
		enterOwner("Ada", "Lovelace", PHONE, tester);

		// then
		assertThat(textOf(tester)).contains("Ada Lovelace", "The owner's details were changed.");
	}

	@Test
	@DisplayName("R9.7 an added pet is shown with its owner, and the user told")
	void givenAnOwner_whenAUserAddsAPet_thenTheOwnerIsShownWithIt(WicketTester tester) {
		// given
		var id = register("Ada", "Lovelace");
		tester.executeUrl("owners/" + id + "/pets/new");

		// when
		enterPet("Rex", "2019-05-04", "dog", tester);

		// then
		assertThat(textOf(tester)).contains("Ada Lovelace", "The pet was added.", "Rex dog, born May 4, 2019");
	}

	@Test
	@DisplayName("R5.3 no type is chosen beforehand")
	void givenAnOwner_whenAUserStartsToAddAPet_thenTheTypeIsLeftToChoose(WicketTester tester) {
		// given
		var id = register("Ada", "Lovelace");

		// when
		tester.executeUrl("owners/" + id + "/pets/new");

		// then
		assertThat(textOf(tester)).contains("Choose a type cat dog snake");
		assertThat(tester.getLastResponseAsString())
			.containsPattern("<option selected=\"selected\" value=\"\">Choose a type</option>");
	}

	@Test
	@DisplayName("R5.5 a user is told at each field what is wrong")
	void givenWrongDetails_whenAUserAddsThePet_thenThePageSaysWhatIsWrong(WicketTester tester) {
		// given
		var id = register("Ada", "Lovelace");
		tester.executeUrl("owners/" + id + "/pets/new");

		// when
		enterPet("", TODAY.plusDays(1).toString(), null, tester);

		// then
		assertThat(errorsIn(tester)).containsExactlyInAnyOrder("'Name' is required.",
				"The birth date can't be after today.", "'Type' is required.");
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "yesterday", "2019-02-30" })
	@DisplayName("R5.6 a birth date that is missing or not a date is refused")
	void givenNoDate_whenAUserAddsThePet_thenItIsRefused(String birthDate, WicketTester tester) {
		// given
		var id = register("Ada", "Lovelace");
		tester.executeUrl("owners/" + id + "/pets/new");

		// when
		enterPet("Rex", birthDate, "dog", tester);

		// then
		assertThat(errorsIn(tester)).singleElement().asString().contains("Birth date");
		assertThat(owners.owner(id).pets()).isEmpty();
	}

	@Test
	@DisplayName("R5.8 a user is told that the name is in use")
	void givenAnOwnerWithAPet_whenAUserAddsOneOfThatName_thenThePageSaysItIsInUse(WicketTester tester) {
		// given
		var id = register("Ada", "Lovelace");
		addPet(id, "Rex");
		tester.executeUrl("owners/" + id + "/pets/new");

		// when
		enterPet("rex", "2019-05-04", "dog", tester);

		// then
		assertThat(errorsIn(tester)).containsExactly("This owner already has a pet of that name.");
	}

	@Test
	@DisplayName("R9.7 a changed pet is shown with its owner, and the user told")
	void givenAPet_whenAUserChangesIt_thenTheOwnerIsShownWithTheChange(WicketTester tester) {
		// given
		var id = register("Ada", "Lovelace");
		tester.executeUrl("owners/" + id + "/pets/" + addPet(id, "Rex") + "/edit");
		var before = tester.getLastResponseAsString();

		// when
		enterPet("Leo", "2020-01-31", "cat", tester);

		// then
		assertThat(before).contains("value=\"Rex\"", "value=\"2019-05-04\"");
		assertThat(textOf(tester)).contains("The pet's details were changed.", "Leo cat, born Jan 31, 2020")
			.doesNotContain("Rex");
	}

	@Test
	@DisplayName("R6.4 a user is told that another pet has the changed name")
	void givenTwoPets_whenAUserGivesOneTheNameOfTheOther_thenThePageSaysItIsInUse(WicketTester tester) {
		// given
		var id = register("Ada", "Lovelace");
		addPet(id, "Leo");
		tester.executeUrl("owners/" + id + "/pets/" + addPet(id, "Rex") + "/edit");

		// when
		enterPet("LEO", "2019-05-04", "dog", tester);

		// then
		assertThat(errorsIn(tester)).containsExactly("This owner already has a pet of that name.");
	}

	@Test
	@DisplayName("R9.7 a booked visit is shown with its owner, and the user told")
	void givenAPet_whenAUserBooksAVisit_thenTheOwnerIsShownWithIt(WicketTester tester) {
		// given
		var id = register("Ada", "Lovelace");
		tester.executeUrl("owners/" + id + "/pets/" + addPet(id, "Rex") + "/visits/new");

		// when
		enterVisit("2099-12-24", "check-up", tester);

		// then
		assertThat(textOf(tester)).contains("Ada Lovelace", "The visit was booked.", "Dec 24, 2099 check-up");
	}

	@Test
	@DisplayName("R7.2 a user who starts to book sees the pet and its visits so far")
	void givenAPetWithAVisit_whenAUserStartsToBook_thenThePageShowsThem(WicketTester tester) {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");
		clinic.recordVisit(petId, LocalDate.of(2020, 2, 29), "rabies shot");

		// when
		tester.executeUrl("owners/" + id + "/pets/" + petId + "/visits/new");

		// then
		assertThat(textOf(tester)).contains("Rex, dog, born May 4, 2019, of Ada Lovelace", "Feb 29, 2020 rabies shot");
	}

	@Test
	@DisplayName("R7.3 tomorrow is suggested as the date")
	void givenAPet_whenAUserStartsToBook_thenTomorrowIsSuggested(WicketTester tester) {
		// given
		var id = register("Ada", "Lovelace");

		// when
		tester.executeUrl("owners/" + id + "/pets/" + addPet(id, "Rex") + "/visits/new");

		// then
		assertThat(field("date", tester).getModelObject()).isEqualTo(TODAY.plusDays(1));
	}

	@Test
	@DisplayName("R7.5 a user is told at each field what is wrong")
	void givenAWrongVisit_whenAUserBooksIt_thenThePageSaysWhatIsWrong(WicketTester tester) {
		// given
		var id = register("Ada", "Lovelace");
		tester.executeUrl("owners/" + id + "/pets/" + addPet(id, "Rex") + "/visits/new");

		// when
		enterVisit(TODAY.minusDays(1).toString(), "", tester);

		// then
		assertThat(errorsIn(tester)).containsExactlyInAnyOrder("The date can't be before today.",
				"'Description' is required.");
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "tomorrow" })
	@DisplayName("R7.6 a date that is missing or not a date is refused")
	void givenNoDate_whenAUserBooksTheVisit_thenItIsRefused(String date, WicketTester tester) {
		// given
		var id = register("Ada", "Lovelace");
		tester.executeUrl("owners/" + id + "/pets/" + addPet(id, "Rex") + "/visits/new");

		// when
		enterVisit(date, "check-up", tester);

		// then
		assertThat(errorsIn(tester)).singleElement().asString().contains("Date");
	}

	@Test
	@DisplayName("R7.8 a user books a visit for today")
	void givenAPet_whenAUserBooksAVisitForToday_thenItIsBooked(WicketTester tester) {
		// given
		var id = register("Ada", "Lovelace");
		tester.executeUrl("owners/" + id + "/pets/" + addPet(id, "Rex") + "/visits/new");

		// when
		enterVisit(TODAY.toString(), "emergency", tester);

		// then
		assertThat(textOf(tester)).contains("The visit was booked.", "emergency");
	}

	@Test
	@DisplayName("R7.1 a double click books one visit")
	void givenAVisitToBook_whenThePageOpens_thenItsButtonIgnoresASecondClick(WicketTester tester) {
		// given
		var id = register("Ada", "Lovelace");

		// when
		tester.executeUrl("owners/" + id + "/pets/" + addPet(id, "Rex") + "/visits/new");

		// then
		var button = WicketTestkit.of(tester).one(locate(SwSubmitButton.class).withId("save"));
		assertThat(button.getBehaviors(IgnoreRepeatedClicksBehavior.class)).isNotEmpty();
	}

	@Test
	@DisplayName("R8.1 a visit the user cancels stays there, marked as cancelled")
	void givenAVisit_whenAUserCancelsItAndConfirms_thenItIsShownAsCancelled(WicketTester tester) {
		// given
		var id = register("Ada", "Lovelace");
		owners.bookVisit(id, addPet(id, "Rex"), TODAY.plusDays(1), "check-up");
		tester.executeUrl("owners/" + id);
		cancelVisit(tester);

		// when
		confirm(tester);
		var answer = tester.getLastResponseAsString();

		// then
		tester.executeUrl("owners/" + id);
		assertThat(answer).contains("The visit was cancelled.");
		assertThat(textOf(tester)).contains("check-up cancelled").doesNotContain("Cancel visit");
	}

	@Test
	@DisplayName("R8.1 nothing is cancelled before the user confirms")
	void givenAVisit_whenAUserStartsToCancelIt_thenItIsStillBooked(WicketTester tester) {
		// given
		var id = register("Ada", "Lovelace");
		owners.bookVisit(id, addPet(id, "Rex"), TODAY.plusDays(1), "check-up");
		tester.executeUrl("owners/" + id);

		// when
		cancelVisit(tester);

		// then
		assertThat(tester.getLastResponseAsString()).contains("Cancel the visit &quot;check-up&quot;?");
		assertThat(owners.owner(id).pets().getFirst().visits()).noneMatch(visit -> visit.cancelled());
	}

	@Test
	@DisplayName("R8.3 a visit that is past has no way to cancel it")
	void givenAPastVisit_whenAUserOpensTheOwner_thenThereIsNoWayToCancelIt(WicketTester tester) {
		// given
		var id = register("Ada", "Lovelace");
		clinic.recordVisit(addPet(id, "Rex"), TODAY.minusDays(1), "check-up");

		// when
		tester.executeUrl("owners/" + id);

		// then
		assertThat(textOf(tester)).contains("check-up").doesNotContain("Cancel visit");
	}

	@Test
	@DisplayName("R8.3 a user who cancels a visit whose day has passed is told why not")
	void givenAVisitWhoseDayHasPassedMeanwhile_whenAUserCancelsIt_thenThePageSaysWhyNot(WicketTester tester) {
		// given
		var id = register("Ada", "Lovelace");
		owners.bookVisit(id, addPet(id, "Rex"), TODAY, "check-up");
		tester.executeUrl("owners/" + id);
		clinic.moveVisitsTo(TODAY.minusDays(1));
		cancelVisit(tester);

		// when
		confirm(tester);

		// then
		assertThat(tester.getLastResponseAsString())
			.contains("The day of this visit is past, so it can&#039;t be cancelled.");
	}

	@Test
	@DisplayName("R8.4 a user who cancels a visit another user has cancelled is told why not")
	void givenAVisitAnotherUserHasCancelled_whenAUserCancelsIt_thenThePageSaysWhyNot(WicketTester tester) {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");
		owners.bookVisit(id, petId, TODAY, "check-up");
		tester.executeUrl("owners/" + id);
		cancelVisit(tester);
		owners.cancelVisit(id, petId, owners.owner(id).pet(petId).visits().getFirst().id());

		// when
		confirm(tester);

		// then
		assertThat(tester.getLastResponseAsString()).contains("This visit is cancelled already.");
	}

	@ParameterizedTest
	@ValueSource(strings = { "owners/0", "owners/nobody", "owners/99999999999", "owners/0/edit", "owners/0/pets/new",
			"owners/0/pets/1/edit", "owners/0/pets/1/visits/new" })
	@DisplayName("R9.1 a user is told that there is no such owner")
	void givenNoOwner_whenAUserOpensAnAddress_thenThePageSaysItIsNotFound(String address, WicketTester tester) {
		// given no owners
		tester.setExposeExceptions(false);

		// when
		tester.executeUrl(address);

		// then
		assertThat(tester.getLastResponse().getStatus()).isEqualTo(404);
		assertThat(textOf(tester)).contains("There is no such owner");
	}

	@ParameterizedTest
	@ValueSource(strings = { "edit", "visits/new" })
	@DisplayName("R9.2 a user is told that the owner has no such pet")
	void givenAPetOfAnotherOwner_whenAUserOpensItsAddress_thenThePageSaysItIsNotFound(String page,
			WicketTester tester) {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(register("Betty", "Davis"), "Rex");
		tester.setExposeExceptions(false);

		// when
		tester.executeUrl("owners/" + id + "/pets/" + petId + "/" + page);

		// then
		assertThat(tester.getLastResponse().getStatus()).isEqualTo(404);
		assertThat(textOf(tester)).contains("This owner has no such pet").doesNotContain("Rex");
	}

	@Test
	@DisplayName("R9.3 a user who cancels a visit that is gone is told that it was not found")
	void givenAVisitThatIsGoneMeanwhile_whenAUserCancelsIt_thenThePageSaysItIsNotFound(WicketTester tester) {
		// given
		var id = register("Ada", "Lovelace");
		owners.bookVisit(id, addPet(id, "Rex"), TODAY, "check-up");
		tester.executeUrl("owners/" + id);
		cancelVisit(tester);
		clinic.removeVisits();
		tester.setExposeExceptions(false);

		// when
		confirm(tester);

		// then
		assertThat(tester.getLastResponse().getStatus()).isEqualTo(404);
		assertThat(textOf(tester)).contains("This pet has no such visit");
	}

	@Test
	@DisplayName("R10.1 the pages are in English while no language is chosen")
	void givenAGermanBrowserAndNoChoice_whenTheSearchOpens_thenItIsInEnglish(WicketTester tester) {
		// given
		ThreadContext.setSession(null); // the browser is new to the clinic
		tester.getRequest().setLocale(Locale.GERMAN);

		// when
		tester.executeUrl("owners/find");

		// then
		assertThat(textOf(tester)).contains("Find owners", "Last name").doesNotContain("Besitzer");
	}

	@ParameterizedTest
	@ValueSource(strings = { "owners/find | Besitzer suchen", "owners?lastName=none | Kein Besitzer gefunden",
			"owners?lastName=Davis | Haustiere", "owners/new | Besitzer aufnehmen",
			"owners/OWNER | Haustiere und Termine", "owners/OWNER/edit | Besitzer bearbeiten",
			"owners/OWNER/pets/new | Tierart wählen", "owners/OWNER/pets/PET/edit | Haustier bearbeiten",
			"owners/OWNER/pets/PET/visits/new | Bisherige Termine", "owners/0 | Diesen Besitzer gibt es nicht" })
	@DisplayName("R10.2 every page is in German once a user chooses it")
	void givenAPageInEnglish_whenTheUserChoosesGerman_thenItIsInGerman(String addressAndText, WicketTester tester) {
		// given
		registerSix("Davis");
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");
		owners.bookVisit(id, petId, TODAY, "check-up");
		var expected = addressAndText.replace("OWNER", "" + id).replace("PET", "" + petId).split(" \\| ");
		tester.setExposeExceptions(false);
		tester.executeUrl(expected[0]);

		// when
		choose("de", tester);

		// then
		assertThat(textOf(tester)).contains(expected[1])
			.doesNotContainIgnoringCase("owner", "pet ", "visit", "name'", "cancel");
		assertThat(addressOf(tester)).startsWith(expected[0].split("\\?")[0]);
	}

	@Test
	@DisplayName("R10.3 a user who chose German reads in German what is wrong")
	void givenAUserWhoChoseGerman_whenTheDetailsAreWrong_thenThePageSaysSoInGerman(WicketTester tester) {
		// given
		tester.executeUrl("owners/new?lang=de");

		// when
		enterOwner("", "L".repeat(31), "123", tester);

		// then
		assertThat(errorsIn(tester)).hasSize(3)
			.anyMatch(error -> error.contains("Vorname"))
			.anyMatch(error -> error.contains("Nachname"))
			.contains("Die Telefonnummer braucht zehn Ziffern und sonst nichts.")
			.noneMatch(error -> error.contains("required") || error.contains("longer"));
	}

	@Test
	@DisplayName("R10.3 a user who chose German is warned and told in German")
	void givenAUserWhoChoseGerman_whenTheSameOwnerIsRegistered_thenThePageWarnsAndTellsInGerman(WicketTester tester) {
		// given
		register("Ada", "Lovelace");
		tester.executeUrl("owners/new?lang=de");

		// when
		enterOwner("Ada", "Lovelace", PHONE, tester);
		var warning = tester.getLastResponseAsString();
		confirm(tester);

		// then
		assertThat(warning).contains("Diesen Besitzer gibt es schon", "Trotzdem aufnehmen");
		assertThat(textOf(tester)).contains("Der Besitzer wurde aufgenommen.");
	}

	int register(String firstName, String lastName) {
		return owners.register(new OwnerDetails(firstName, lastName, "1 Main St.", "London", PHONE), false).id();
	}

	void registerSix(String lastName) {
		for (var firstName : List.of("A", "B", "C", "D", "E", "F")) {
			register(firstName, lastName);
		}
	}

	int addPet(int ownerId, String name) {
		owners.addPet(ownerId, new PetDetails(name, LocalDate.of(2019, 5, 4), clinic.idOfType("dog")));
		return owners.owner(ownerId)
			.pets()
			.stream()
			.filter(pet -> pet.name().equals(name))
			.map(Pet::id)
			.findFirst()
			.orElseThrow();
	}

	static void search(String lastName, WicketTester tester) {
		var form = tester.newFormTester(WicketTestkit.of(tester).pathOf(locate(Form.class).withId("search")));
		form.setValue(field("lastName", tester), lastName);
		form.submit("find");
	}

	static void enterOwner(String firstName, String lastName, String telephone, WicketTester tester) {
		save(tester, "firstName", firstName, "lastName", lastName, "address", "1 Main St.", "city", "London",
				"telephone", telephone);
	}

	void enterPet(String name, String birthDate, String type, WicketTester tester) {
		save(tester, "name", name, "birthDate", birthDate, "type",
				type == null ? "" : Integer.toString(clinic.idOfType(type)));
	}

	static void enterVisit(String date, String description, WicketTester tester) {
		save(tester, "date", date, "description", description);
	}

	/// Enters a text in each field, and presses the button.
	static void save(WicketTester tester, String... entries) {
		var form = tester.newFormTester(WicketTestkit.of(tester)
			.pathOf(locate(Form.class).withId("form")
				.matching(candidate -> candidate.getParent() instanceof Page, "of the page")), false);
		for (var i = 0; i < entries.length; i += 2) {
			form.setValue(field(entries[i], tester), entries[i + 1]);
		}
		WicketTestkit.of(tester).ajax(locate(SwSubmitButton.class).withId("save"), "click");
	}

	static FormComponent<?> field(String id, WicketTester tester) {
		return WicketTestkit.of(tester)
			.one(locate(FormComponent.class).matching(field -> field.getParent().getId().equals(id), "of " + id));
	}

	static List<String> errorsIn(WicketTester tester) {
		return tester.getMessages(FeedbackMessage.ERROR).stream().map(Object::toString).toList();
	}

	static void cancelVisit(WicketTester tester) {
		WicketTestkit.of(tester).ajax(locate(SwButton.class).withId("action"), "click");
	}

	/// Says yes in the dialog that is open.
	static void confirm(WicketTester tester) {
		WicketTestkit.of(tester).ajax(locate(AjaxButton.class).withId("confirm"), "click");
	}

	static void choose(String language, WicketTester tester) {
		WicketTestkit.of(tester)
			.click(locate(BookmarkablePageLink.class).withId("language")
				.matching(link -> language.equals(link.getPageParameters().get("lang").toString()), "for " + language));
	}

	/// What a user reads in the page's content, without the markup and what a closed
	/// dialog would say.
	static String textOf(WicketTester tester) {
		var page = tester.getLastResponseAsString();
		var text = page.substring(page.indexOf("<main"))
			.replaceAll("(?s)<dialog.*?</dialog>", "")
			.replaceAll("<[^>]*>", " ")
			.replaceAll("\\s+", " ")
			.replace(" ,", ",");
		return HtmlUtils.htmlUnescape(text);
	}

	/// The address of the page shown, without the server's part.
	static String addressOf(WicketTester tester) {
		return tester.getLastRequest().getUrl().toString().replaceFirst("^.*?/servlet/", "");
	}

}
