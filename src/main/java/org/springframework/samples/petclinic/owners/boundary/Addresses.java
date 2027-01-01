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

import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.springframework.samples.petclinic.owners.entity.NotFoundException;
import org.springframework.samples.petclinic.owners.entity.NotFoundException.What;

/// Which owner and pet an address names.
final class Addresses {

	private static final String OWNER = "ownerId";

	private static final String PET = "petId";

	private Addresses() {
	}

	static PageParameters of(int ownerId) {
		return new PageParameters().set(OWNER, ownerId);
	}

	static PageParameters of(int ownerId, int petId) {
		return of(ownerId).set(PET, petId);
	}

	static int ownerIn(PageParameters parameters) {
		return id(parameters, OWNER, What.OWNER);
	}

	static int petIn(PageParameters parameters) {
		return id(parameters, PET, What.PET);
	}

	/// Nobody has an id that is not a number.
	private static int id(PageParameters parameters, String name, What what) {
		try {
			return Integer.parseInt(parameters.get(name).toString(""));
		}
		catch (NumberFormatException notAnId) {
			throw new NotFoundException(what);
		}
	}

}
