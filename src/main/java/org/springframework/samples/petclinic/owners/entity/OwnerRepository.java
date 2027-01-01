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

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import jakarta.persistence.LockModeType;

/// @author Ken Krebs
/// @author Juergen Hoeller
/// @author Sam Brannen
/// @author Michael Isvy
/// @author Wick Dynex
public interface OwnerRepository extends Repository<Owner, Integer> {

	long countByLastNameStartingWithIgnoreCase(String lastName);

	List<Owner> findAllByLastNameStartingWithIgnoreCase(String lastName, Pageable page);

	Optional<Owner> findById(int id);

	/// Who changes an owner, a pet or a visit takes the owner first, one user after the
	/// other. So each sees what the one before recorded, and none of it is lost.
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select owner from Owner owner where owner.id = :id")
	Optional<Owner> findForChange(int id);

	boolean existsByFirstNameIgnoreCaseAndLastNameIgnoreCaseAndTelephone(String firstName, String lastName,
			String telephone);

	Owner save(Owner owner);

}
