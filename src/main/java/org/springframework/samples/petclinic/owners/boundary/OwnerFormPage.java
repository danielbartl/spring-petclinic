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

import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.link.AbstractLink;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.springframework.samples.petclinic.owners.entity.Owner;
import org.springframework.samples.petclinic.owners.entity.OwnerDetails;
import org.springframework.samples.petclinic.shell.boundary.ClinicPage;

import dev.jbaby.shadwick.Sw;
import dev.jbaby.shadwick.behaviors.ButtonBehavior.Variant;

/// Asks for the details of an owner.
abstract class OwnerFormPage extends ClinicPage {

	private final IModel<String> firstName = new Model<>();

	private final IModel<String> lastName = new Model<>();

	private final IModel<String> address = new Model<>();

	private final IModel<String> city = new Model<>();

	private final IModel<String> telephone = new Model<>();

	OwnerFormPage(PageParameters parameters) {
		super(parameters);
	}

	/// Records the details and leads to the owner.
	protected abstract void record(AjaxRequestTarget target);

	/// Leads back without recording anything.
	protected abstract AbstractLink newBackLink(String id);

	@Override
	protected void onInitialize() {
		super.onInitialize();
		var form = new Form<Void>("form");
		form.add(Fields.text("firstName", firstName, Owner.NAME_LENGTH, this),
				Fields.text("lastName", lastName, Owner.NAME_LENGTH, this),
				Fields.text("address", address, Owner.ADDRESS_LENGTH, this),
				Fields.text("city", city, Owner.CITY_LENGTH, this),
				Fields.text("telephone", telephone, Integer.MAX_VALUE, this)
					.addValidator(Fields.only(entered -> entered.strip().matches(Owner.TELEPHONE), "telephoneWrong")),
				Fields.save(this, this::record), newBackLink("back").add(Sw.Behaviors.button(Variant.OUTLINE)));
		add(form);
	}

	void show(OwnerDetails details) {
		firstName.setObject(details.firstName());
		lastName.setObject(details.lastName());
		address.setObject(details.address());
		city.setObject(details.city());
		telephone.setObject(details.telephone());
	}

	OwnerDetails entered() {
		return new OwnerDetails(firstName.getObject(), lastName.getObject(), address.getObject(), city.getObject(),
				telephone.getObject());
	}

}
