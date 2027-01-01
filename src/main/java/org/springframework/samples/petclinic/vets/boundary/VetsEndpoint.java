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
package org.springframework.samples.petclinic.vets.boundary;

import java.util.List;

import org.springframework.samples.petclinic.vets.entity.Specialty;
import org.springframework.samples.petclinic.vets.entity.Vet;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;

/// The export, at the address and in the formats the old application gave it: JSON,
/// or XML for a program that asks for it. Only the JSON has `new` and
/// `nrOfSpecialties`.
@RestController
class VetsEndpoint {

	private final Vets vets;

	VetsEndpoint(Vets vets) {
		this.vets = vets;
	}

	@GetMapping("/vets")
	VetList all() {
		var list = new VetList();
		list.vetList = vets.all().stream().map(VetEntry::of).toList();
		return list;
	}

	// classes, as JAXB writes no records

	@XmlRootElement(name = "vets")
	static class VetList {

		public List<VetEntry> vetList;

	}

	static class VetEntry {

		public Integer id;

		public String firstName;

		public String lastName;

		public List<SpecialtyEntry> specialties;

		@XmlTransient
		public int nrOfSpecialties;

		@XmlTransient
		@JsonProperty("new")
		public boolean isNew;

		static VetEntry of(Vet vet) {
			var entry = new VetEntry();
			entry.id = vet.id();
			entry.firstName = vet.firstName();
			entry.lastName = vet.lastName();
			entry.specialties = vet.specialties().stream().map(SpecialtyEntry::of).toList();
			entry.nrOfSpecialties = entry.specialties.size();
			return entry;
		}

	}

	static class SpecialtyEntry {

		public Integer id;

		public String name;

		@XmlTransient
		@JsonProperty("new")
		public boolean isNew;

		static SpecialtyEntry of(Specialty specialty) {
			var entry = new SpecialtyEntry();
			entry.id = specialty.id();
			entry.name = specialty.name();
			return entry;
		}

	}

}
