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

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/// An animal of exactly one owner.
///
/// @author Ken Krebs
/// @author Juergen Hoeller
/// @author Sam Brannen
/// @author Wick Dynex
@Entity
@Table(name = "pets")
public class Pet {

	public static final int NAME_LENGTH = 30;

	// visits without a date come from the old application, and go last
	private static final Comparator<Visit> BY_DATE = Comparator
		.comparing(Visit::date, Comparator.nullsLast(Comparator.naturalOrder()))
		.thenComparing(Visit::id);

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	private String name;

	private LocalDate birthDate;

	@ManyToOne
	@JoinColumn(name = "type_id")
	private PetType type;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@Fetch(FetchMode.SELECT)
	@BatchSize(size = 100)
	@JoinColumn(name = "pet_id")
	private List<Visit> visits = new ArrayList<>();

	protected Pet() {
	}

	static Pet of(PetDetails details, PetType type, LocalDate today) {
		var pet = new Pet();
		pet.change(details, type, today);
		return pet;
	}

	void change(PetDetails details, PetType type, LocalDate today) {
		var checked = Text.checked(details.name(), NAME_LENGTH, "the name");
		if (details.birthDate() == null || details.birthDate().isAfter(today)) {
			throw new IllegalArgumentException("a pet needs a birth date, today at the latest");
		}
		if (type == null) {
			throw new IllegalArgumentException("a pet needs a type the clinic knows");
		}
		this.name = checked;
		this.birthDate = details.birthDate();
		this.type = type;
	}

	void book(LocalDate date, String description, LocalDate today) {
		visits.add(Visit.book(date, description, today));
	}

	Visit visit(int visitId) {
		return visits.stream()
			.filter(visit -> visit.id() == visitId)
			.findFirst()
			.orElseThrow(() -> new NotFoundException(What.VISIT));
	}

	public Integer id() {
		return id;
	}

	public String name() {
		return name;
	}

	public LocalDate birthDate() {
		return birthDate;
	}

	public PetType type() {
		return type;
	}

	/// By date.
	public List<Visit> visits() {
		return visits.stream().sorted(BY_DATE).toList();
	}

}
