package org.springframework.samples.petclinic.vets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.samples.petclinic.vets.boundary.Vets;
import org.springframework.samples.petclinic.vets.entity.Specialty;
import org.springframework.samples.petclinic.vets.entity.Vet;

/// Each test starts with the id of the requirement it proves.
/// The requirements live in this component's `package-info.java`.
@ApplicationModuleTest(verifyAutomatically = false)
@Import(ClinicVets.class)
class VetsTests {

	@Autowired
	Vets vets;

	@Autowired
	ClinicVets clinic;

	@BeforeEach
	void startEmpty() {
		clinic.removeAll();
	}

	@Test
	@DisplayName("R1.1 a veterinarian is listed with first name, last name and specialties")
	void givenAVetWithASpecialty_whenTheVetsAreListed_thenNamesAndSpecialtyAreThere() {
		// given
		clinic.add("Helen", "Leary", "radiology");

		// when
		var page = vets.page(1);

		// then
		assertThat(page.vets()).extracting(Vet::firstName, Vet::lastName, VetsTests::specialties)
			.containsExactly(tuple("Helen", "Leary", List.of("radiology")));
	}

	@Test
	@DisplayName("R1.2 a page holds five veterinarians")
	void givenSixVets_whenTheFirstPageIsListed_thenItHoldsFive() {
		// given
		addSixVets();

		// when
		var page = vets.page(1);

		// then
		assertThat(page.vets()).extracting(Vet::lastName).containsExactly("A", "B", "C", "D", "E");
		assertThat(page.count()).isEqualTo(2);
	}

	@Test
	@DisplayName("R1.2 the last page holds the rest")
	void givenSixVets_whenTheSecondPageIsListed_thenItHoldsTheSixth() {
		// given
		addSixVets();

		// when
		var page = vets.page(2);

		// then
		assertThat(page.vets()).extracting(Vet::lastName).containsExactly("F");
	}

	@Test
	@DisplayName("R1.3 the list is sorted by last name, then by first name")
	void givenVetsInNoOrder_whenTheyAreListed_thenTheyAreSortedByLastNameThenFirstName() {
		// given
		clinic.add("Helen", "Leary");
		clinic.add("James", "Carter");
		clinic.add("Ann", "Carter");

		// when
		var page = vets.page(1);

		// then
		assertThat(page.vets()).extracting(Vet::lastName, Vet::firstName)
			.containsExactly(tuple("Carter", "Ann"), tuple("Carter", "James"), tuple("Leary", "Helen"));
	}

	@Test
	@DisplayName("R1.4 a veterinarian's specialties are in alphabetical order")
	void givenAVetWithThreeSpecialties_whenTheVetsAreListed_thenTheSpecialtiesAreSorted() {
		// given
		clinic.add("Linda", "Douglas", "surgery", "dentistry", "radiology");

		// when
		var page = vets.page(1);

		// then
		assertThat(page.vets()).extracting(VetsTests::specialties)
			.containsExactly(List.of("dentistry", "radiology", "surgery"));
	}

	@Test
	@DisplayName("R1.6 a page after the last one is answered with the first")
	void givenOnePage_whenTheNinthIsAskedFor_thenTheFirstIsListed() {
		// given
		clinic.add("Helen", "Leary");

		// when
		var page = vets.page(9);

		// then
		assertThat(page.number()).isEqualTo(1);
		assertThat(page.vets()).extracting(Vet::lastName).containsExactly("Leary");
	}

	@Test
	@DisplayName("R1.6 a page before the first one is answered with the first")
	void givenOnePage_whenPageZeroIsAskedFor_thenTheFirstIsListed() {
		// given
		clinic.add("Helen", "Leary");

		// when
		var page = vets.page(0);

		// then
		assertThat(page.number()).isEqualTo(1);
		assertThat(page.vets()).extracting(Vet::lastName).containsExactly("Leary");
	}

	@Test
	@DisplayName("R1.8 a new veterinarian is in the next list")
	void givenAListSeenBeforeAVetCame_whenTheVetsAreListedAgain_thenTheNewVetIsThere() {
		// given
		clinic.add("Helen", "Leary");
		vets.page(1);
		clinic.add("Sharon", "Jenkins");

		// when
		var page = vets.page(1);

		// then
		assertThat(page.vets()).extracting(Vet::lastName).containsExactlyInAnyOrder("Leary", "Jenkins");
	}

	@Test
	@DisplayName("R1.8 a changed veterinarian is changed in the next list")
	void givenAListSeenBeforeAVetChanged_whenTheVetsAreListedAgain_thenTheChangeIsThere() {
		// given
		clinic.add("Helen", "Leary");
		vets.page(1);
		clinic.rename("Leary", "Carter");

		// when
		var page = vets.page(1);

		// then
		assertThat(page.vets()).extracting(Vet::lastName).containsExactly("Carter");
	}

	@Test
	@DisplayName("R2.1 another program gets all veterinarians at once, with their details")
	void givenMoreVetsThanAPageHolds_whenAnotherProgramAsks_thenItGetsAllOfThem() {
		// given
		addSixVets();
		clinic.add("Linda", "Douglas", "surgery", "dentistry");

		// when
		var all = vets.all();

		// then
		assertThat(all).extracting(Vet::lastName).containsExactlyInAnyOrder("A", "B", "C", "D", "E", "F", "Douglas");
		assertThat(all).extracting(Vet::firstName, Vet::lastName, VetsTests::specialties)
			.contains(tuple("Linda", "Douglas", List.of("dentistry", "surgery")));
	}

	@Test
	@DisplayName("R2.2 another program gets an empty list when there are no veterinarians")
	void givenNoVets_whenAnotherProgramAsks_thenItGetsAnEmptyList() {
		// given no veterinarians

		// when
		var all = vets.all();

		// then
		assertThat(all).isEmpty();
	}

	@Test
	@DisplayName("R2.3 a new veterinarian is in the next export")
	void givenAnExportBeforeAVetCame_whenAnotherProgramAsksAgain_thenTheNewVetIsThere() {
		// given
		clinic.add("Helen", "Leary");
		vets.all();
		clinic.add("Sharon", "Jenkins");

		// when
		var all = vets.all();

		// then
		assertThat(all).extracting(Vet::lastName).containsExactlyInAnyOrder("Leary", "Jenkins");
	}

	void addSixVets() {
		for (var lastName : List.of("A", "B", "C", "D", "E", "F")) {
			clinic.add("Vet", lastName);
		}
	}

	static List<String> specialties(Vet vet) {
		return vet.specialties().stream().map(Specialty::name).toList();
	}

}
