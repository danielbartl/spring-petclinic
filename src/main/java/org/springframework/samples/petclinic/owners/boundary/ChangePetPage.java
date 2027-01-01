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
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.springframework.samples.petclinic.owners.entity.PetDetails;

public class ChangePetPage extends PetFormPage {

	@SpringBean
	private Owners owners;

	private final int petId;

	public ChangePetPage(PageParameters parameters) {
		super(parameters);
		petId = Addresses.petIn(parameters);
		show(owners.owner(ownerId()).pet(petId));
	}

	@Override
	protected void record(PetDetails details) {
		owners.changePet(ownerId(), petId, details);
		getSession().success(getString("changed"));
	}

}
