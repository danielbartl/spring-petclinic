package org.springframework.samples.petclinic.owners;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.springframework.samples.petclinic.owners.ClinicOwners.TODAY;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.FieldSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.samples.petclinic.owners.boundary.Owners;
import org.springframework.samples.petclinic.owners.entity.FoundOwners;
import org.springframework.samples.petclinic.owners.entity.Owner;
import org.springframework.samples.petclinic.owners.entity.OwnerDetails;
import org.springframework.samples.petclinic.owners.entity.Pet;
import org.springframework.samples.petclinic.owners.entity.PetDetails;
import org.springframework.samples.petclinic.owners.entity.PetType;
import org.springframework.samples.petclinic.owners.entity.Visit;

/// Each test starts with the id of the requirement it proves.
/// The requirements live in this component's `package-info.java`.
@ApplicationModuleTest(verifyAutomatically = false)
@Import(ClinicOwners.class)
class OwnersTests {

	static final String PHONE = "0123456789";

	static final OwnerDetails ADA = new OwnerDetails("Ada", "Lovelace", "1 Main St.", "London", PHONE);

	static final LocalDate BORN = TODAY.minusYears(2);

	static final List<OwnerDetails> INCOMPLETE = List.of(
			new OwnerDetails(" ", "Lovelace", "1 Main St.", "London", PHONE),
			new OwnerDetails("Ada", " ", "1 Main St.", "London", PHONE),
			new OwnerDetails("Ada", "Lovelace", " ", "London", PHONE),
			new OwnerDetails("Ada", "Lovelace", "1 Main St.", " ", PHONE),
			new OwnerDetails("Ada", "Lovelace", "1 Main St.", "London", " "));

	static final List<OwnerDetails> TOO_LONG_NAMES = List.of(named("A".repeat(31), "Lovelace"),
			named("Ada", "L".repeat(31)));

	static final List<String> WRONG_NAMES = List.of(" ", "R".repeat(31));

	static final List<OwnerDetails> WRONG_DETAILS = List.of(
			new OwnerDetails("Ada", "Lovelace", "1".repeat(256), "London", PHONE),
			new OwnerDetails("Ada", "Lovelace", "1 Main St.", "L".repeat(81), PHONE),
			new OwnerDetails("Ada", "Lovelace", "1 Main St.", "London", "012 345 6789"));

	static final List<String> WRONG_DESCRIPTIONS = List.of(" ", "d".repeat(256));

	static final List<LocalDate> TOMORROW = List.of(TODAY.plusDays(1));

	static final List<LocalDate> YESTERDAY = List.of(TODAY.minusDays(1));

	static final List<LocalDate> TODAY_AND_LATER = List.of(TODAY, TODAY.plusDays(1));

	@Autowired
	Owners owners;

	@Autowired
	ClinicOwners clinic;

	@BeforeEach
	void startEmpty() {
		clinic.startEmpty();
	}

	@Test
	@DisplayName("R1.1 owners are found by the beginning of their last name")
	void givenOwners_whenAUserSearchesForTheBeginningOfALastName_thenThoseAreFound() {
		// given
		register("Betty", "Davis");
		register("Peter", "McTavish");
		register("Dave", "Madavi");

		// when
		var found = owners.find("Dav", 1);

		// then
		assertThat(names(found)).containsExactly("Betty Davis");
	}

	@Test
	@DisplayName("R1.1 upper and lower case don't matter")
	void givenAnOwner_whenAUserSearchesInLowerCase_thenTheOwnerIsFound() {
		// given
		register("Betty", "Davis");

		// when
		var found = owners.find("dAVIS", 1);

		// then
		assertThat(names(found)).containsExactly("Betty Davis");
	}

	@Test
	@DisplayName("R1.1 no character of the search stands for another")
	void givenAnOwner_whenAUserSearchesForAPercentSign_thenNobodyIsFound() {
		// given
		register("Betty", "Davis");

		// when
		var found = owners.find("%", 1);

		// then
		assertThat(names(found)).isEmpty();
	}

	@Test
	@DisplayName("R1.2 a search for nothing finds all owners")
	void givenOwners_whenAUserSearchesForNothing_thenAllAreFound() {
		// given
		register("Betty", "Davis");
		register("Peter", "McTavish");

		// when
		var found = owners.find("", 1);

		// then
		assertThat(names(found)).containsExactly("Betty Davis", "Peter McTavish");
	}

	@Test
	@DisplayName("R1.3 spaces around the search don't matter")
	void givenAnOwner_whenAUserSearchesWithSpacesAround_thenTheOwnerIsFound() {
		// given
		register("Betty", "Davis");

		// when
		var found = owners.find("  Davis ", 1);

		// then
		assertThat(names(found)).containsExactly("Betty Davis");
	}

	@Test
	@DisplayName("R1.4 an owner found comes with the details and the names of the pets")
	void givenAnOwnerWithPets_whenTheOwnerIsFound_thenDetailsAndPetsAreThere() {
		// given
		var id = owners.register(ADA, false).id();
		addPet(id, "Rex");
		addPet(id, "Leo");

		// when
		var found = owners.find("Lovelace", 1);

		// then
		assertThat(found.owners()).singleElement().satisfies(owner -> {
			assertThat(owner.details()).isEqualTo(ADA);
			assertThat(owner.pets()).extracting(Pet::name).containsExactly("Leo", "Rex");
		});
	}

	@Test
	@DisplayName("R1.5 a page holds five owners")
	void givenSixOwners_whenTheFirstPageIsAskedFor_thenItHoldsFive() {
		// given
		registerSix();

		// when
		var found = owners.find("", 1);

		// then
		assertThat(names(found)).containsExactly("Owner A", "Owner B", "Owner C", "Owner D", "Owner E");
	}

	@Test
	@DisplayName("R1.5 the last page holds the rest")
	void givenSixOwners_whenTheSecondPageIsAskedFor_thenItHoldsTheSixth() {
		// given
		registerSix();

		// when
		var found = owners.find("", 2);

		// then
		assertThat(names(found)).containsExactly("Owner F");
	}

	@Test
	@DisplayName("R1.6 owners are sorted by last name, then by first name")
	void givenOwnersInNoOrder_whenTheyAreFound_thenTheyAreSortedByLastNameThenFirstName() {
		// given
		register("Zoe", "Davis");
		register("Carl", "black");
		register("Anna", "Davis");
		register("Bob", "Coleman");

		// when
		var found = owners.find("", 1);

		// then
		assertThat(names(found)).containsExactly("Carl black", "Bob Coleman", "Anna Davis", "Zoe Davis");
	}

	@Test
	@DisplayName("R1.7 another page belongs to the same search")
	void givenSixOwnersOfOneName_whenTheSecondPageOfTheSearchIsAskedFor_thenItHoldsTheSixthOfThem() {
		// given
		register("Peter", "McTavish");
		for (var firstName : List.of("A", "B", "C", "D", "E", "F")) {
			register(firstName, "Davis");
		}

		// when
		var found = owners.find("Davis", 2);

		// then
		assertThat(names(found)).containsExactly("F Davis");
	}

	@ParameterizedTest
	@ValueSource(ints = { -1, 0, 9 })
	@DisplayName("R1.8 a page that doesn't exist is answered with the first of the same search")
	void givenOnePageOfASearch_whenAnotherPageIsAskedFor_thenTheFirstIsThere(int page) {
		// given
		register("Betty", "Davis");
		register("Harold", "Davis");
		register("Peter", "McTavish");

		// when
		var found = owners.find("Davis", page);

		// then
		assertThat(names(found)).containsExactly("Betty Davis", "Harold Davis");
		assertThat(found.number()).isEqualTo(1);
	}

	@Test
	@DisplayName("R1.10 nobody is found when no owner matches")
	void givenAnOwner_whenAUserSearchesForAnotherName_thenNobodyIsFound() {
		// given
		register("Betty", "Davis");

		// when
		var found = owners.find("avis", 1);

		// then
		assertThat(found.owners()).isEmpty();
	}

	@Test
	@DisplayName("R1.11 the only owner found is known as such")
	void givenTwoOwners_whenOnlyOneMatches_thenThatOwnerIsTheOnlyOne() {
		// given
		register("Betty", "Davis");
		register("Peter", "McTavish");

		// when
		var found = owners.find("Davis", 1);

		// then
		assertThat(found.only()).map(Owner::name).contains("Betty Davis");
	}

	@Test
	@DisplayName("R1.11 of more owners than a page holds, the one on the last page is not the only one")
	void givenSixOwners_whenTheSecondPageIsAskedFor_thenItsOwnerIsNotTheOnlyOne() {
		// given
		registerSix();

		// when
		var found = owners.find("", 2);

		// then
		assertThat(found.only()).isEmpty();
	}

	@Test
	@DisplayName("R2.1 an owner comes with name, address, city and telephone")
	void givenAnOwner_whenAUserOpensTheOwner_thenTheDetailsAreThere() {
		// given
		var id = owners.register(ADA, false).id();

		// when
		var owner = owners.owner(id);

		// then
		assertThat(owner.details()).isEqualTo(ADA);
	}

	@Test
	@DisplayName("R2.2 an owner comes with the pets by name, each with birth date and type")
	void givenAnOwnerWithPets_whenAUserOpensTheOwner_thenThePetsAreThereByName() {
		// given
		var id = register("Ada", "Lovelace");
		owners.addPet(id, pet("rex", BORN, "dog"));
		owners.addPet(id, pet("Tom", BORN.plusDays(1), "cat"));
		owners.addPet(id, pet("Leo", TODAY, "cat"));

		// when
		var owner = owners.owner(id);

		// then
		assertThat(owner.pets()).extracting(OwnersTests::told)
			.containsExactly("Leo, cat, " + TODAY, "rex, dog, " + BORN, "Tom, cat, " + BORN.plusDays(1));
	}

	@Test
	@DisplayName("R2.3 a pet comes with its visits by date")
	void givenAPetWithVisits_whenAUserOpensTheOwner_thenTheVisitsAreThereByDate() {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");
		owners.bookVisit(id, petId, TODAY.plusDays(9), "stitches out");
		owners.bookVisit(id, petId, TODAY.plusDays(2), "operation");

		// when
		var owner = owners.owner(id);

		// then
		assertThat(visits(owner)).containsExactly(TODAY.plusDays(2) + " operation",
				TODAY.plusDays(9) + " stitches out");
	}

	@Test
	@DisplayName("R2.4 a cancelled visit is marked as cancelled")
	void givenABookedAndACancelledVisit_whenAUserOpensTheOwner_thenOnlyTheCancelledOneIsMarked() {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");
		owners.bookVisit(id, petId, TODAY.plusDays(1), "operation");
		owners.bookVisit(id, petId, TODAY.plusDays(2), "check-up");
		owners.cancelVisit(id, petId, visitId(id, "operation"));

		// when
		var owner = owners.owner(id);

		// then
		assertThat(visits(owner)).containsExactly(TODAY.plusDays(1) + " operation (cancelled)",
				TODAY.plusDays(2) + " check-up");
	}

	@Test
	@DisplayName("R2.5 a visit without a date comes last")
	void givenAVisitWithoutADate_whenAUserOpensTheOwner_thenItIsTheLast() {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");
		clinic.recordVisit(petId, null, "some day");
		owners.bookVisit(id, petId, TODAY.plusDays(1), "check-up");

		// when
		var owner = owners.owner(id);

		// then
		assertThat(visits(owner)).containsExactly(TODAY.plusDays(1) + " check-up", "null some day");
	}

	@Test
	@DisplayName("R3.1 a registered owner is recorded with all details")
	void givenNoOwners_whenAUserRegistersOne_thenTheOwnerIsRecorded() {
		// given no owners

		// when
		var registered = owners.register(ADA, false);

		// then
		assertThat(owners.owner(registered.id()).details()).isEqualTo(ADA);
	}

	@Test
	@DisplayName("R3.2 spaces around the details are not recorded")
	void givenDetailsWithSpacesAround_whenAUserRegistersTheOwner_thenTheyAreRecordedWithout() {
		// given
		var details = new OwnerDetails(" Ada", "Lovelace ", "  1 Main St.", "London  ", " " + PHONE + " ");

		// when
		var registered = owners.register(details, false);

		// then
		assertThat(owners.owner(registered.id()).details()).isEqualTo(ADA);
	}

	@ParameterizedTest
	@FieldSource("INCOMPLETE")
	@DisplayName("R3.3 an owner with a blank detail is refused")
	void givenABlankDetail_whenAUserRegistersTheOwner_thenItIsRefused(OwnerDetails details) {
		// given these details

		// when
		var outcome = catchThrowable(() -> owners.register(details, false));

		// then
		assertThat(outcome).isInstanceOf(IllegalArgumentException.class);
		assertThat(names(owners.find("", 1))).isEmpty();
	}

	@ParameterizedTest
	@FieldSource("TOO_LONG_NAMES")
	@DisplayName("R3.4 a name longer than 30 characters is refused")
	void givenALongName_whenAUserRegistersTheOwner_thenItIsRefused(OwnerDetails details) {
		// given these details

		// when
		var outcome = catchThrowable(() -> owners.register(details, false));

		// then
		assertThat(outcome).isInstanceOf(IllegalArgumentException.class);
		assertThat(names(owners.find("", 1))).isEmpty();
	}

	@Test
	@DisplayName("R3.5 an address longer than 255 characters is refused")
	void givenALongAddress_whenAUserRegistersTheOwner_thenItIsRefused() {
		// given
		var details = new OwnerDetails("Ada", "Lovelace", "1".repeat(256), "London", PHONE);

		// when
		var outcome = catchThrowable(() -> owners.register(details, false));

		// then
		assertThat(outcome).isInstanceOf(IllegalArgumentException.class);
		assertThat(names(owners.find("", 1))).isEmpty();
	}

	@Test
	@DisplayName("R3.6 a city longer than 80 characters is refused")
	void givenALongCity_whenAUserRegistersTheOwner_thenItIsRefused() {
		// given
		var details = new OwnerDetails("Ada", "Lovelace", "1 Main St.", "L".repeat(81), PHONE);

		// when
		var outcome = catchThrowable(() -> owners.register(details, false));

		// then
		assertThat(outcome).isInstanceOf(IllegalArgumentException.class);
		assertThat(names(owners.find("", 1))).isEmpty();
	}

	@Test
	@DisplayName("R3.1 details as long as they may be are recorded")
	void givenTheLongestDetails_whenAUserRegistersTheOwner_thenTheyAreRecorded() {
		// given
		var details = new OwnerDetails("A".repeat(30), "L".repeat(30), "1".repeat(255), "L".repeat(80), PHONE);

		// when
		var registered = owners.register(details, false);

		// then
		assertThat(owners.owner(registered.id()).details()).isEqualTo(details);
	}

	@ParameterizedTest
	@ValueSource(strings = { "012345678", "01234567890", "012 345 6789", "+431234567", "phone12345" })
	@DisplayName("R3.7 a telephone that is anything but ten digits is refused")
	void givenAWrongTelephone_whenAUserRegistersTheOwner_thenItIsRefused(String telephone) {
		// given these details

		// when
		var outcome = catchThrowable(
				() -> owners.register(new OwnerDetails("Ada", "Lovelace", "1 Main St.", "London", telephone), false));

		// then
		assertThat(outcome).isInstanceOf(IllegalArgumentException.class);
		assertThat(names(owners.find("", 1))).isEmpty();
	}

	@Test
	@DisplayName("R3.8 the user is warned before the same owner is recorded again")
	void givenAnOwner_whenAUserRegistersTheSame_thenThereIsAWarningAndNothingRecorded() {
		// given
		owners.register(ADA, false);

		// when
		var outcome = catchThrowable(
				() -> owners.register(new OwnerDetails("ADA", "lovelace", "2 Other St.", "Paris", PHONE), false));

		// then
		assertThat(outcome).isInstanceOf(IllegalStateException.class);
		assertThat(names(owners.find("", 1))).containsExactly("Ada Lovelace");
	}

	@Test
	@DisplayName("R3.8 there is no warning when the telephone differs")
	void givenAnOwner_whenAUserRegistersOneOfTheSameNameWithAnotherTelephone_thenBothAreRecorded() {
		// given
		owners.register(ADA, false);

		// when
		owners.register(new OwnerDetails("Ada", "Lovelace", "1 Main St.", "London", "9876543210"), false);

		// then
		assertThat(names(owners.find("", 1))).containsExactly("Ada Lovelace", "Ada Lovelace");
	}

	@Test
	@DisplayName("R3.9 the same owner is recorded in spite of the warning")
	void givenAnOwner_whenAUserRegistersTheSameInSpiteOfTheWarning_thenBothAreRecorded() {
		// given
		owners.register(ADA, false);

		// when
		owners.register(ADA, true);

		// then
		assertThat(names(owners.find("", 1))).containsExactly("Ada Lovelace", "Ada Lovelace");
	}

	@Test
	@DisplayName("R4.1 changed details of an owner are recorded")
	void givenAnOwner_whenAUserChangesTheDetails_thenTheyAreRecorded() {
		// given
		var id = register("Betty", "Davis");

		// when
		owners.change(id, ADA);

		// then
		assertThat(owners.owner(id).details()).isEqualTo(ADA);
	}

	@Test
	@DisplayName("R4.1 a changed owner keeps the pets")
	void givenAnOwnerWithAPet_whenAUserChangesTheDetails_thenThePetIsStillThere() {
		// given
		var id = register("Betty", "Davis");
		addPet(id, "Rex");

		// when
		owners.change(id, ADA);

		// then
		assertThat(petNames(id)).containsExactly("Rex");
	}

	@Test
	@DisplayName("R4.2 spaces around the changed details are not recorded")
	void givenAnOwner_whenAUserChangesTheDetailsWithSpacesAround_thenTheyAreRecordedWithout() {
		// given
		var id = register("Betty", "Davis");

		// when
		owners.change(id, new OwnerDetails(" Ada", "Lovelace ", " 1 Main St.", "London ", " " + PHONE));

		// then
		assertThat(owners.owner(id).details()).isEqualTo(ADA);
	}

	@ParameterizedTest
	@FieldSource("INCOMPLETE")
	@DisplayName("R4.3 a change to a blank detail is refused")
	void givenAnOwner_whenAUserChangesADetailToNothing_thenItIsRefused(OwnerDetails details) {
		// given
		var id = owners.register(ADA, false).id();

		// when
		var outcome = catchThrowable(() -> owners.change(id, details));

		// then
		assertThat(outcome).isInstanceOf(IllegalArgumentException.class);
		assertThat(owners.owner(id).details()).isEqualTo(ADA);
	}

	@ParameterizedTest
	@FieldSource("TOO_LONG_NAMES")
	@DisplayName("R4.3 a change to a name that is too long is refused")
	void givenAnOwner_whenAUserChangesANameToALongOne_thenItIsRefused(OwnerDetails details) {
		// given
		var id = owners.register(ADA, false).id();

		// when
		var outcome = catchThrowable(() -> owners.change(id, details));

		// then
		assertThat(outcome).isInstanceOf(IllegalArgumentException.class);
		assertThat(owners.owner(id).details()).isEqualTo(ADA);
	}

	@ParameterizedTest
	@FieldSource("WRONG_DETAILS")
	@DisplayName("R4.3 a change to a wrong address, city or telephone is refused")
	void givenAnOwner_whenAUserChangesAnotherDetailToAWrongOne_thenItIsRefused(OwnerDetails details) {
		// given
		var id = owners.register(ADA, false).id();

		// when
		var outcome = catchThrowable(() -> owners.change(id, details));

		// then
		assertThat(outcome).isInstanceOf(IllegalArgumentException.class);
		assertThat(owners.owner(id).details()).isEqualTo(ADA);
	}

	@Test
	@DisplayName("R5.1 an added pet is recorded with name, birth date and type")
	void givenAnOwner_whenAUserAddsAPet_thenItIsRecorded() {
		// given
		var id = register("Ada", "Lovelace");

		// when
		owners.addPet(id, pet("Rex", BORN, "dog"));

		// then
		assertThat(owners.owner(id).pets()).extracting(OwnersTests::told).containsExactly("Rex, dog, " + BORN);
	}

	@Test
	@DisplayName("R5.1 a pet born today is recorded")
	void givenAnOwner_whenAUserAddsAPetBornToday_thenItIsRecorded() {
		// given
		var id = register("Ada", "Lovelace");

		// when
		owners.addPet(id, pet("R".repeat(30), TODAY, "dog"));

		// then
		assertThat(petNames(id)).containsExactly("R".repeat(30));
	}

	@Test
	@DisplayName("R5.2 every type the clinic knows is offered, by name")
	void givenTheTypesTheClinicKnows_whenAUserChoosesOne_thenAllAreOfferedByName() {
		// given the types the clinic knows

		// when
		var types = owners.petTypes();

		// then
		assertThat(types).extracting(PetType::name).containsExactly("cat", "dog", "snake");
	}

	@Test
	@DisplayName("R5.4 spaces around the name of a pet are not recorded")
	void givenAnOwner_whenAUserAddsAPetWithSpacesAroundItsName_thenItIsRecordedWithout() {
		// given
		var id = register("Ada", "Lovelace");

		// when
		owners.addPet(id, pet("  Rex ", BORN, "dog"));

		// then
		assertThat(petNames(id)).containsExactly("Rex");
	}

	@ParameterizedTest
	@FieldSource("WRONG_NAMES")
	@DisplayName("R5.5 a pet with a blank name or one longer than 30 characters is refused")
	void givenAnOwner_whenAUserAddsAPetWithAWrongName_thenItIsRefused(String name) {
		// given
		var id = register("Ada", "Lovelace");

		// when
		var outcome = catchThrowable(() -> owners.addPet(id, pet(name, BORN, "dog")));

		// then
		assertThat(outcome).isInstanceOf(IllegalArgumentException.class);
		assertThat(petNames(id)).isEmpty();
	}

	@ParameterizedTest
	@NullSource
	@FieldSource("TOMORROW")
	@DisplayName("R5.6 a pet without a birth date or one after today is refused")
	void givenAnOwner_whenAUserAddsAPetWithAWrongBirthDate_thenItIsRefused(LocalDate birthDate) {
		// given
		var id = register("Ada", "Lovelace");

		// when
		var outcome = catchThrowable(() -> owners.addPet(id, pet("Rex", birthDate, "dog")));

		// then
		assertThat(outcome).isInstanceOf(IllegalArgumentException.class);
		assertThat(petNames(id)).isEmpty();
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(ints = -1)
	@DisplayName("R5.7 a pet without a type or with one the clinic doesn't know is refused")
	void givenAnOwner_whenAUserAddsAPetWithAWrongType_thenItIsRefused(Integer typeId) {
		// given
		var id = register("Ada", "Lovelace");

		// when
		var outcome = catchThrowable(() -> owners.addPet(id, new PetDetails("Rex", BORN, typeId)));

		// then
		assertThat(outcome).isInstanceOf(IllegalArgumentException.class);
		assertThat(petNames(id)).isEmpty();
	}

	@ParameterizedTest
	@ValueSource(strings = { "Rex", "REX" })
	@DisplayName("R5.8 a second pet of the same name is refused, whatever the case")
	void givenAnOwnerWithAPet_whenAUserAddsOneOfThatName_thenTheNameIsInUse(String name) {
		// given
		var id = register("Ada", "Lovelace");
		addPet(id, "Rex");

		// when
		var outcome = catchThrowable(() -> owners.addPet(id, pet(name, BORN, "cat")));

		// then
		assertThat(outcome).isInstanceOf(IllegalStateException.class);
		assertThat(petNames(id)).containsExactly("Rex");
	}

	@Test
	@DisplayName("R5.9 a pet of the same name of another owner is recorded")
	void givenAnotherOwnersPet_whenAUserAddsOneOfThatName_thenItIsRecorded() {
		// given
		addPet(register("Betty", "Davis"), "Rex");
		var id = register("Ada", "Lovelace");

		// when
		owners.addPet(id, pet("Rex", BORN, "dog"));

		// then
		assertThat(petNames(id)).containsExactly("Rex");
	}

	@Test
	@DisplayName("R6.1 a changed pet is recorded")
	void givenAPet_whenAUserChangesIt_thenTheChangeIsRecorded() {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");

		// when
		owners.changePet(id, petId, pet("Leo", TODAY, "cat"));

		// then
		assertThat(owners.owner(id).pets()).extracting(OwnersTests::told).containsExactly("Leo, cat, " + TODAY);
	}

	@Test
	@DisplayName("R6.1 a pet may keep its name, in another case too")
	void givenAPet_whenAUserChangesOnlyTheCaseOfItsName_thenTheChangeIsRecorded() {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");

		// when
		owners.changePet(id, petId, pet("REX", BORN, "dog"));

		// then
		assertThat(petNames(id)).containsExactly("REX");
	}

	@Test
	@DisplayName("R6.1 a changed pet keeps its visits")
	void givenAPetWithAVisit_whenAUserChangesThePet_thenTheVisitIsStillThere() {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");
		owners.bookVisit(id, petId, TODAY.plusDays(1), "check-up");

		// when
		owners.changePet(id, petId, pet("Leo", TODAY, "cat"));

		// then
		assertThat(visits(owners.owner(id))).containsExactly(TODAY.plusDays(1) + " check-up");
	}

	@Test
	@DisplayName("R6.2 spaces around the changed name are not recorded")
	void givenAPet_whenAUserChangesItsNameWithSpacesAround_thenItIsRecordedWithout() {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");

		// when
		owners.changePet(id, petId, pet(" Leo  ", BORN, "dog"));

		// then
		assertThat(petNames(id)).containsExactly("Leo");
	}

	@ParameterizedTest
	@FieldSource("WRONG_NAMES")
	@DisplayName("R6.3 a change to a wrong name is refused")
	void givenAPet_whenAUserChangesItsNameToAWrongOne_thenItIsRefused(String name) {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");

		// when
		var outcome = catchThrowable(() -> owners.changePet(id, petId, pet(name, BORN, "dog")));

		// then
		assertThat(outcome).isInstanceOf(IllegalArgumentException.class);
		assertThat(owners.owner(id).pets()).extracting(OwnersTests::told).containsExactly("Rex, dog, " + BORN);
	}

	@ParameterizedTest
	@NullSource
	@FieldSource("TOMORROW")
	@DisplayName("R6.3 a change to no birth date or one after today is refused")
	void givenAPet_whenAUserChangesItsBirthDateToAWrongOne_thenItIsRefused(LocalDate birthDate) {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");

		// when
		var outcome = catchThrowable(() -> owners.changePet(id, petId, pet("Rex", birthDate, "dog")));

		// then
		assertThat(outcome).isInstanceOf(IllegalArgumentException.class);
		assertThat(owners.owner(id).pets()).extracting(OwnersTests::told).containsExactly("Rex, dog, " + BORN);
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(ints = -1)
	@DisplayName("R6.3 a change to no type or an unknown one is refused")
	void givenAPet_whenAUserChangesItsTypeToAWrongOne_thenItIsRefused(Integer typeId) {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");

		// when
		var outcome = catchThrowable(() -> owners.changePet(id, petId, new PetDetails("Rex", BORN, typeId)));

		// then
		assertThat(outcome).isInstanceOf(IllegalArgumentException.class);
		assertThat(owners.owner(id).pets()).extracting(OwnersTests::told).containsExactly("Rex, dog, " + BORN);
	}

	@Test
	@DisplayName("R6.4 a change to the name of another pet of the owner is refused")
	void givenTwoPets_whenAUserGivesOneTheNameOfTheOther_thenTheNameIsInUse() {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");
		addPet(id, "Leo");

		// when
		var outcome = catchThrowable(() -> owners.changePet(id, petId, pet("LEO", BORN, "dog")));

		// then
		assertThat(outcome).isInstanceOf(IllegalStateException.class);
		assertThat(petNames(id)).containsExactly("Leo", "Rex");
	}

	@Test
	@DisplayName("R7.1 a booked visit is recorded with date and description")
	void givenAPet_whenAUserBooksAVisit_thenItIsRecorded() {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");

		// when
		owners.bookVisit(id, petId, TODAY.plusDays(1), "check-up");

		// then
		assertThat(visits(owners.owner(id))).containsExactly(TODAY.plusDays(1) + " check-up");
	}

	@Test
	@DisplayName("R7.4 spaces around the description are not recorded")
	void givenAPet_whenAUserBooksAVisitWithSpacesAroundTheDescription_thenItIsRecordedWithout() {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");

		// when
		owners.bookVisit(id, petId, TODAY.plusDays(1), "  check-up ");

		// then
		assertThat(visits(owners.owner(id))).containsExactly(TODAY.plusDays(1) + " check-up");
	}

	@ParameterizedTest
	@FieldSource("WRONG_DESCRIPTIONS")
	@DisplayName("R7.5 a visit with a blank description or one longer than 255 characters is refused")
	void givenAPet_whenAUserBooksAVisitWithAWrongDescription_thenItIsRefused(String description) {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");

		// when
		var outcome = catchThrowable(() -> owners.bookVisit(id, petId, TODAY.plusDays(1), description));

		// then
		assertThat(outcome).isInstanceOf(IllegalArgumentException.class);
		assertThat(visits(owners.owner(id))).isEmpty();
	}

	@ParameterizedTest
	@NullSource
	@FieldSource("YESTERDAY")
	@DisplayName("R7.6 a visit without a date or with one before today is refused")
	void givenAPet_whenAUserBooksAVisitWithAWrongDate_thenItIsRefused(LocalDate date) {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");

		// when
		var outcome = catchThrowable(() -> owners.bookVisit(id, petId, date, "check-up"));

		// then
		assertThat(outcome).isInstanceOf(IllegalArgumentException.class);
		assertThat(visits(owners.owner(id))).isEmpty();
	}

	@Test
	@DisplayName("R7.7 the same visit is recorded again")
	void givenAVisit_whenAUserBooksTheSame_thenBothAreRecorded() {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");
		owners.bookVisit(id, petId, TODAY.plusDays(1), "check-up");

		// when
		owners.bookVisit(id, petId, TODAY.plusDays(1), "check-up");

		// then
		assertThat(visits(owners.owner(id))).containsExactly(TODAY.plusDays(1) + " check-up",
				TODAY.plusDays(1) + " check-up");
	}

	@Test
	@DisplayName("R7.8 a visit for today is recorded")
	void givenAPet_whenAUserBooksAVisitForToday_thenItIsRecorded() {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");

		// when
		owners.bookVisit(id, petId, TODAY, "emergency");

		// then
		assertThat(visits(owners.owner(id))).containsExactly(TODAY + " emergency");
	}

	@ParameterizedTest
	@FieldSource("TODAY_AND_LATER")
	@DisplayName("R8.1 a visit is cancelled before or on its day")
	void givenAVisitThatIsNotPast_whenAUserCancelsIt_thenItIsCancelled(LocalDate date) {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");
		owners.bookVisit(id, petId, date, "check-up");

		// when
		owners.cancelVisit(id, petId, visitId(id, "check-up"));

		// then
		assertThat(visits(owners.owner(id))).containsExactly(date + " check-up (cancelled)");
	}

	@Test
	@DisplayName("R8.2 a cancelled visit stays among the visits")
	void givenTwoVisits_whenAUserCancelsOne_thenBothAreStillThere() {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");
		owners.bookVisit(id, petId, TODAY.plusDays(1), "operation");
		owners.bookVisit(id, petId, TODAY.plusDays(2), "check-up");

		// when
		owners.cancelVisit(id, petId, visitId(id, "operation"));

		// then
		assertThat(visits(owners.owner(id))).containsExactly(TODAY.plusDays(1) + " operation (cancelled)",
				TODAY.plusDays(2) + " check-up");
	}

	@Test
	@DisplayName("R8.3 a visit that is past can't be cancelled")
	void givenAVisitOfYesterday_whenAUserCancelsIt_thenItIsRefused() {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");
		clinic.recordVisit(petId, TODAY.minusDays(1), "check-up");

		// when
		var outcome = catchThrowable(() -> owners.cancelVisit(id, petId, visitId(id, "check-up")));

		// then
		assertThat(outcome).isInstanceOf(IllegalStateException.class).hasMessage("VISIT_PAST");
		assertThat(visits(owners.owner(id))).containsExactly(TODAY.minusDays(1) + " check-up");
	}

	@Test
	@DisplayName("R8.4 a visit can't be cancelled twice")
	void givenACancelledVisit_whenAUserCancelsItAgain_thenItIsRefused() {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");
		owners.bookVisit(id, petId, TODAY, "check-up");
		owners.cancelVisit(id, petId, visitId(id, "check-up"));

		// when
		var outcome = catchThrowable(() -> owners.cancelVisit(id, petId, visitId(id, "check-up")));

		// then
		assertThat(outcome).isInstanceOf(IllegalStateException.class).hasMessage("VISIT_CANCELLED");
	}

	@Test
	@DisplayName("R8.5 a visit without a date can be cancelled")
	void givenAVisitWithoutADate_whenAUserCancelsIt_thenItIsCancelled() {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");
		clinic.recordVisit(petId, null, "some day");

		// when
		owners.cancelVisit(id, petId, visitId(id, "some day"));

		// then
		assertThat(visits(owners.owner(id))).containsExactly("null some day (cancelled)");
	}

	@Test
	@DisplayName("R9.1 nothing can be done with an owner who doesn't exist")
	void givenNoOwners_whenAUserAsksForOne_thenItIsNotFound() {
		// given no owners

		// when
		var outcomes = Stream
			.<Runnable>of(() -> owners.owner(-1), () -> owners.change(-1, ADA),
					() -> owners.addPet(-1, pet("Rex", BORN, "dog")),
					() -> owners.changePet(-1, 1, pet("Rex", BORN, "dog")),
					() -> owners.bookVisit(-1, 1, TODAY, "check-up"), () -> owners.cancelVisit(-1, 1, 1))
			.map(request -> catchThrowable(request::run))
			.toList();

		// then
		assertThat(outcomes).hasOnlyElementsOfType(NoSuchElementException.class);
	}

	@Test
	@DisplayName("R9.2 nothing can be done with a pet of another owner")
	void givenAPetOfAnotherOwner_whenAUserAsksForIt_thenItIsNotFoundAndNothingIsRecorded() {
		// given
		var bettys = register("Betty", "Davis");
		var petId = addPet(bettys, "Rex");
		var id = register("Ada", "Lovelace");

		// when
		var outcomes = Stream
			.<Runnable>of(() -> owners.owner(id).pet(petId), () -> owners.changePet(id, petId, pet("Leo", BORN, "dog")),
					() -> owners.bookVisit(id, petId, TODAY, "check-up"), () -> owners.cancelVisit(id, petId, 1))
			.map(request -> catchThrowable(request::run))
			.toList();

		// then
		assertThat(outcomes).hasOnlyElementsOfType(NoSuchElementException.class);
		assertThat(petNames(bettys)).containsExactly("Rex");
		assertThat(visits(owners.owner(bettys))).isEmpty();
	}

	@Test
	@DisplayName("R9.3 a visit of another pet can't be cancelled")
	void givenAVisitOfAnotherPet_whenAUserCancelsIt_thenItIsNotFoundAndStaysBooked() {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");
		var leo = addPet(id, "Leo");
		owners.bookVisit(id, petId, TODAY, "check-up");

		// when
		var outcome = catchThrowable(() -> owners.cancelVisit(id, leo, visitId(id, "check-up")));

		// then
		assertThat(outcome).isInstanceOf(NoSuchElementException.class);
		assertThat(visits(owners.owner(id))).containsExactly(TODAY + " check-up");
	}

	@RepeatedTest(10)
	@DisplayName("R9.4 two pets added at the same moment are both kept")
	void givenAnOwner_whenTwoUsersAddAPetAtTheSameMoment_thenBothAreKept() throws Exception {
		// given
		var id = register("Ada", "Lovelace");

		// when
		var outcomes = atTheSameMoment(() -> owners.addPet(id, pet("Rex", BORN, "dog")),
				() -> owners.addPet(id, pet("Leo", BORN, "cat")));

		// then
		assertThat(outcomes).isEmpty();
		assertThat(petNames(id)).containsExactly("Leo", "Rex");
	}

	@RepeatedTest(10)
	@DisplayName("R9.4 two visits booked at the same moment are both kept")
	void givenAPet_whenTwoUsersBookAVisitAtTheSameMoment_thenBothAreKept() throws Exception {
		// given
		var id = register("Ada", "Lovelace");
		var petId = addPet(id, "Rex");

		// when
		var outcomes = atTheSameMoment(() -> owners.bookVisit(id, petId, TODAY, "operation"),
				() -> owners.bookVisit(id, petId, TODAY.plusDays(1), "check-up"));

		// then
		assertThat(outcomes).isEmpty();
		assertThat(visits(owners.owner(id))).containsExactly(TODAY + " operation", TODAY.plusDays(1) + " check-up");
	}

	@RepeatedTest(10)
	@DisplayName("R9.5 of two pets of the same name at the same moment, the second is refused")
	void givenAnOwner_whenTwoUsersAddAPetOfTheSameNameAtTheSameMoment_thenOneIsRefused() throws Exception {
		// given
		var id = register("Ada", "Lovelace");

		// when
		var outcomes = atTheSameMoment(() -> owners.addPet(id, pet("Rex", BORN, "dog")),
				() -> owners.addPet(id, pet("REX", BORN, "cat")));

		// then
		assertThat(outcomes).singleElement().isInstanceOf(IllegalStateException.class);
		assertThat(petNames(id)).hasSize(1);
	}

	@RepeatedTest(10)
	@DisplayName("R9.6 a change of the details and a pet added at the same moment are both kept")
	void givenAnOwner_whenOneUserChangesTheDetailsWhileAnotherAddsAPet_thenBothAreKept() throws Exception {
		// given
		var id = register("Betty", "Davis");

		// when
		var outcomes = atTheSameMoment(() -> owners.change(id, ADA), () -> owners.addPet(id, pet("Rex", BORN, "dog")));

		// then
		assertThat(outcomes).isEmpty();
		assertThat(owners.owner(id).details()).isEqualTo(ADA);
		assertThat(petNames(id)).containsExactly("Rex");
	}

	@RepeatedTest(10)
	@DisplayName("R9.6 a change of the details and a visit booked at the same moment are both kept")
	void givenAPet_whenOneUserChangesTheDetailsWhileAnotherBooksAVisit_thenBothAreKept() throws Exception {
		// given
		var id = register("Betty", "Davis");
		var petId = addPet(id, "Rex");

		// when
		var outcomes = atTheSameMoment(() -> owners.change(id, ADA),
				() -> owners.bookVisit(id, petId, TODAY, "check-up"));

		// then
		assertThat(outcomes).isEmpty();
		assertThat(owners.owner(id).details()).isEqualTo(ADA);
		assertThat(visits(owners.owner(id))).containsExactly(TODAY + " check-up");
	}

	static OwnerDetails named(String firstName, String lastName) {
		return new OwnerDetails(firstName, lastName, "1 Main St.", "London", PHONE);
	}

	PetDetails pet(String name, LocalDate birthDate, String type) {
		return new PetDetails(name, birthDate, clinic.idOfType(type));
	}

	int register(String firstName, String lastName) {
		return owners.register(named(firstName, lastName), false).id();
	}

	void registerSix() {
		for (var lastName : List.of("A", "B", "C", "D", "E", "F")) {
			register("Owner", lastName);
		}
	}

	int addPet(int ownerId, String name) {
		owners.addPet(ownerId, pet(name, BORN, "dog"));
		return owners.owner(ownerId)
			.pets()
			.stream()
			.filter(pet -> pet.name().equals(name))
			.findFirst()
			.orElseThrow()
			.id();
	}

	int visitId(int ownerId, String description) {
		return owners.owner(ownerId)
			.pets()
			.stream()
			.flatMap(pet -> pet.visits().stream())
			.filter(visit -> visit.description().equals(description))
			.findFirst()
			.orElseThrow()
			.id();
	}

	List<String> petNames(int ownerId) {
		return owners.owner(ownerId).pets().stream().map(Pet::name).toList();
	}

	static List<String> names(FoundOwners found) {
		return found.owners().stream().map(Owner::name).toList();
	}

	static String told(Pet pet) {
		return pet.name() + ", " + pet.type().name() + ", " + pet.birthDate();
	}

	static List<String> visits(Owner owner) {
		return owner.pets().stream().flatMap(pet -> pet.visits().stream()).map(OwnersTests::told).toList();
	}

	static String told(Visit visit) {
		return visit.date() + " " + visit.description() + (visit.cancelled() ? " (cancelled)" : "");
	}

	/// Starts both at once, and returns what was thrown.
	static List<Throwable> atTheSameMoment(Runnable one, Runnable other) throws Exception {
		var start = new CyclicBarrier(2);
		try (var users = Executors.newFixedThreadPool(2)) {
			var requests = Stream.of(one, other).map(request -> users.submit((Callable<Throwable>) () -> {
				start.await();
				return catchThrowable(request::run);
			})).toList();
			return Stream.of(requests.get(0).get(), requests.get(1).get()).filter(outcome -> outcome != null).toList();
		}
	}

}
