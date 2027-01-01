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

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Order;
import org.springframework.samples.petclinic.vets.entity.Vet;
import org.springframework.samples.petclinic.vets.entity.VetPage;
import org.springframework.samples.petclinic.vets.entity.VetRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional(readOnly = true)
public class Vets {

	private static final int PAGE_SIZE = 5;

	// the id last, so that two veterinarians of the same name keep their places
	// from page to page
	private static final Sort BY_NAME = Sort.by(Order.by("lastName").ignoreCase(), Order.by("firstName").ignoreCase(),
			Order.by("id"));

	private final VetRepository repository;

	Vets(VetRepository repository) {
		this.repository = repository;
	}

	public VetPage page(int number) {
		var count = Math.max(1, Math.ceilDiv((int) repository.count(), PAGE_SIZE));
		var shown = number < 1 || number > count ? 1 : number;
		return new VetPage(repository.findAllBy(PageRequest.of(shown - 1, PAGE_SIZE, BY_NAME)), shown, count);
	}

	public List<Vet> all() {
		return repository.findAllByOrderById();
	}

}
