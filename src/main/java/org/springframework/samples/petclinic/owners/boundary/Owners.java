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
package org.springframework.samples.petclinic.owners.boundary;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Order;
import org.springframework.samples.petclinic.owners.entity.FoundOwners;
import org.springframework.samples.petclinic.owners.entity.NotFoundException;
import org.springframework.samples.petclinic.owners.entity.NotFoundException.What;
import org.springframework.samples.petclinic.owners.entity.Owner;
import org.springframework.samples.petclinic.owners.entity.OwnerDetails;
import org.springframework.samples.petclinic.owners.entity.OwnerRepository;
import org.springframework.samples.petclinic.owners.entity.PetDetails;
import org.springframework.samples.petclinic.owners.entity.PetType;
import org.springframework.samples.petclinic.owners.entity.PetTypeRepository;
import org.springframework.samples.petclinic.owners.entity.RefusedException;
import org.springframework.samples.petclinic.owners.entity.RefusedException.Reason;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
public class Owners {

	private static final int PAGE_SIZE = 5;

	// the id last, so that two owners of the same name keep their places from page to
	// page
	private static final Sort BY_NAME = Sort.by(Order.by("lastName").ignoreCase(), Order.by("firstName").ignoreCase(),
			Order.by("id"));

	private final OwnerRepository repository;

	private final PetTypeRepository types;

	private final Clock clock;

	Owners(OwnerRepository repository, PetTypeRepository types, Clock clock) {
		this.repository = repository;
		this.types = types;
		this.clock = clock;
	}

	@Transactional(readOnly = true)
	public FoundOwners find(String lastName, int number) {
		var beginning = lastName.strip();
		var found = (int) repository.countByLastNameStartingWithIgnoreCase(beginning);
		var count = Math.max(1, Math.ceilDiv(found, PAGE_SIZE));
		var shown = number < 1 || number > count ? 1 : number;
		var page = PageRequest.of(shown - 1, PAGE_SIZE, BY_NAME);
		return new FoundOwners(repository.findAllByLastNameStartingWithIgnoreCase(beginning, page), shown, count);
	}

	@Transactional(readOnly = true)
	public Owner owner(int ownerId) {
		return repository.findById(ownerId).orElseThrow(() -> new NotFoundException(What.OWNER));
	}

	/// Warns with [Reason#OWNER_KNOWN] when there is such an owner already, unless the
	/// user was warned and registers the new one in spite of it.
	public Owner register(OwnerDetails details, boolean inSpiteOfWarning) {
		var owner = Owner.of(details);
		if (!inSpiteOfWarning && repository.existsByFirstNameIgnoreCaseAndLastNameIgnoreCaseAndTelephone(
				details.firstName(), details.lastName(), details.telephone())) {
			throw new RefusedException(Reason.OWNER_KNOWN);
		}
		return repository.save(owner);
	}

	public void change(int ownerId, OwnerDetails details) {
		forChange(ownerId).change(details);
	}

	@Transactional(readOnly = true)
	public List<PetType> petTypes() {
		return types.findAllByOrderByName();
	}

	public void addPet(int ownerId, PetDetails details) {
		forChange(ownerId).addPet(details, typeOf(details), today());
	}

	public void changePet(int ownerId, int petId, PetDetails details) {
		forChange(ownerId).changePet(petId, details, typeOf(details), today());
	}

	public void bookVisit(int ownerId, int petId, LocalDate date, String description) {
		forChange(ownerId).bookVisit(petId, date, description, today());
	}

	public void cancelVisit(int ownerId, int petId, int visitId) {
		forChange(ownerId).cancelVisit(petId, visitId, today());
	}

	private Owner forChange(int ownerId) {
		return repository.findForChange(ownerId).orElseThrow(() -> new NotFoundException(What.OWNER));
	}

	private PetType typeOf(PetDetails details) {
		return details.typeId() == null ? null : types.findById(details.typeId()).orElse(null);
	}

	private LocalDate today() {
		return LocalDate.now(clock);
	}

}
