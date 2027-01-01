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

import java.io.Serializable;
import java.time.Clock;
import java.time.LocalDate;

import org.apache.wicket.AttributeModifier;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.ChoiceRenderer;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.LoadableDetachableModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.model.StringResourceModel;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.springframework.samples.petclinic.owners.entity.Pet;
import org.springframework.samples.petclinic.owners.entity.PetDetails;
import org.springframework.samples.petclinic.owners.entity.PetType;
import org.springframework.samples.petclinic.owners.entity.RefusedException;
import org.springframework.samples.petclinic.shell.boundary.ClinicPage;

import dev.jbaby.shadwick.Sw;
import dev.jbaby.shadwick.behaviors.ButtonBehavior.Variant;
import dev.jbaby.shadwick.components.form.SwDropdownChoice;
import dev.jbaby.shadwick.components.form.SwTextField;

/// Asks for the details of a pet of the owner in the address.
abstract class PetFormPage extends ClinicPage {

	@SpringBean
	private Owners owners;

	@SpringBean
	private Clock clock;

	private final int ownerId;

	private final IModel<String> name = new Model<>();

	private final IModel<LocalDate> birthDate = new Model<>();

	private final IModel<TypeChoice> type = new Model<>();

	private final SwTextField<String> nameField = Fields.text("name", name, Pet.NAME_LENGTH, this);

	PetFormPage(PageParameters parameters) {
		super(parameters);
		ownerId = Addresses.ownerIn(parameters);
		add(new Label("about", new StringResourceModel("about", this).setParameters(owners.owner(ownerId).name())));
	}

	/// Records the details.
	protected abstract void record(PetDetails details);

	@Override
	protected void onInitialize() {
		super.onInitialize();
		var types = LoadableDetachableModel.of(() -> owners.petTypes().stream().map(TypeChoice::of).toList());
		var form = new Form<Void>("form");
		form.add(nameField,
				Fields.date("birthDate", birthDate, this)
					.addValidator(Fields.only(date -> !date.isAfter(LocalDate.now(clock)), "birthDateAfterToday"))
					.addToInput(AttributeModifier.replace("max", LocalDate.now(clock).toString())),
				new SwDropdownChoice<>("type", new StringResourceModel("type", this), type, types,
						new ChoiceRenderer<>("name", "id"))
					.setPlaceholder(new StringResourceModel("chooseType", this))
					.setRequired(true),
				Fields.save(this, target -> save()),
				new BookmarkablePageLink<Void>("back", OwnerPage.class, Addresses.of(ownerId))
					.add(Sw.Behaviors.button(Variant.OUTLINE)));
		add(form);
	}

	private void save() {
		try {
			record(new PetDetails(name.getObject(), birthDate.getObject(), type.getObject().id()));
			setResponsePage(OwnerPage.class, Addresses.of(ownerId));
		}
		catch (RefusedException nameInUse) {
			nameField.getInput().error(getString("refused." + nameInUse.reason()));
		}
	}

	void show(Pet pet) {
		name.setObject(pet.name());
		birthDate.setObject(pet.birthDate());
		type.setObject(TypeChoice.of(pet.type()));
	}

	int ownerId() {
		return ownerId;
	}

	/// What the page remembers of a type while the user chooses.
	private record TypeChoice(int id, String name) implements Serializable {

		static TypeChoice of(PetType type) {
			return new TypeChoice(type.id(), type.name());
		}

	}

}
