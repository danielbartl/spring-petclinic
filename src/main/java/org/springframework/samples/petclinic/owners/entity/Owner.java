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
package org.springframework.samples.petclinic.owners.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.springframework.samples.petclinic.owners.entity.NotFoundException.What;
import org.springframework.samples.petclinic.owners.entity.RefusedException.Reason;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/// A person who brings pets to the clinic, with these pets and their visits.
///
/// @author Ken Krebs
/// @author Juergen Hoeller
/// @author Sam Brannen
/// @author Michael Isvy
/// @author Oliver Drotbohm
/// @author Wick Dynex
@Entity
@Table(name = "owners")
public class Owner {

	public static final int NAME_LENGTH = 30;

	public static final int ADDRESS_LENGTH = 255;

	public static final int CITY_LENGTH = 80;

	public static final String TELEPHONE = "[0-9]{10}";

	private static final Comparator<Pet> BY_NAME = Comparator.comparing(Pet::name, String.CASE_INSENSITIVE_ORDER);

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	private String firstName;

	private String lastName;

	private String address;

	private String city;

	private String telephone;

	// the pets of many owners in one query, not one query for each
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@Fetch(FetchMode.SELECT)
	@BatchSize(size = 100)
	@JoinColumn(name = "owner_id")
	private List<Pet> pets = new ArrayList<>();

	protected Owner() {
	}

	public static Owner of(OwnerDetails details) {
		var owner = new Owner();
		owner.change(details);
		return owner;
	}

	public void change(OwnerDetails details) {
		if (!details.telephone().matches(TELEPHONE)) {
			throw new IllegalArgumentException("the telephone needs ten digits");
		}
		var checkedFirstName = Text.checked(details.firstName(), NAME_LENGTH, "the first name");
		var checkedLastName = Text.checked(details.lastName(), NAME_LENGTH, "the last name");
		var checkedAddress = Text.checked(details.address(), ADDRESS_LENGTH, "the address");
		var checkedCity = Text.checked(details.city(), CITY_LENGTH, "the city");
		this.firstName = checkedFirstName;
		this.lastName = checkedLastName;
		this.address = checkedAddress;
		this.city = checkedCity;
		this.telephone = details.telephone();
	}

	public void addPet(PetDetails details, PetType type, LocalDate today) {
		var pet = Pet.of(details, type, today);
		refuseNameInUse(pet.name(), null);
		pets.add(pet);
	}

	public void changePet(int petId, PetDetails details, PetType type, LocalDate today) {
		var pet = pet(petId);
		refuseNameInUse(details.name(), pet);
		pet.change(details, type, today);
	}

	private void refuseNameInUse(String name, Pet itself) {
		if (pets.stream().anyMatch(pet -> pet != itself && pet.name().equalsIgnoreCase(name))) {
			throw new RefusedException(Reason.NAME_IN_USE);
		}
	}

	public void bookVisit(int petId, LocalDate date, String description, LocalDate today) {
		pet(petId).book(date, description, today);
	}

	public void cancelVisit(int petId, int visitId, LocalDate today) {
		pet(petId).visit(visitId).cancel(today);
	}

	public Pet pet(int petId) {
		return pets.stream()
			.filter(pet -> pet.id() == petId)
			.findFirst()
			.orElseThrow(() -> new NotFoundException(What.PET));
	}

	public Integer id() {
		return id;
	}

	public String name() {
		return firstName + " " + lastName;
	}

	public OwnerDetails details() {
		return new OwnerDetails(firstName, lastName, address, city, telephone);
	}

	/// By name.
	public List<Pet> pets() {
		return pets.stream().sorted(BY_NAME).toList();
	}

}
