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

import org.apache.wicket.AttributeModifier;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.LoadableDetachableModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.model.StringResourceModel;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.springframework.samples.petclinic.owners.entity.Visit;
import org.springframework.samples.petclinic.shell.boundary.ClinicPage;

import dev.jbaby.shadwick.Sw;
import dev.jbaby.shadwick.behaviors.ButtonBehavior.Variant;

/// Books a visit for the pet in the address.
public class BookVisitPage extends ClinicPage {

	@SpringBean
	private Owners owners;

	@SpringBean
	private Clock clock;

	private final int ownerId;

	private final int petId;

	private final IModel<LocalDate> date = new Model<>();

	private final IModel<String> description = new Model<>();

	public BookVisitPage(PageParameters parameters) {
		super(parameters);
		ownerId = Addresses.ownerIn(parameters);
		petId = Addresses.petIn(parameters);
		var owner = LoadableDetachableModel.of(() -> owners.owner(ownerId));
		var pet = owner.getObject().pet(petId);
		var today = LocalDate.now(clock);
		date.setObject(today.plusDays(1));
		var form = new Form<Void>("form");
		form.add(
				Fields.date("date", date, this)
					.addValidator(Fields.only(entered -> !entered.isBefore(LocalDate.now(clock)), "dateBeforeToday"))
					.addToInput(AttributeModifier.replace("min", today.toString())),
				Fields.text("description", description, Visit.DESCRIPTION_LENGTH, this),
				Fields.save(this, target -> book()),
				new BookmarkablePageLink<Void>("back", OwnerPage.class, Addresses.of(ownerId))
					.add(Sw.Behaviors.button(Variant.OUTLINE)));
		add(new Label("about",
				new StringResourceModel("about", this).setParameters(pet.name(), pet.type().name(),
						DateLabel.text(pet.birthDate(), getLocale()), owner.getObject().name())),
				form, new VisitsPanel("visits", owner.map(shown -> shown.pet(petId).visits())));
	}

	private void book() {
		owners.bookVisit(ownerId, petId, date.getObject(), description.getObject());
		getSession().success(getString("booked"));
		setResponsePage(OwnerPage.class, Addresses.of(ownerId));
	}

}
