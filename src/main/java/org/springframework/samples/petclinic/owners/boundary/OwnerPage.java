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

import org.apache.wicket.Component;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.LoadableDetachableModel;
import org.apache.wicket.model.StringResourceModel;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.springframework.samples.petclinic.owners.entity.Owner;
import org.springframework.samples.petclinic.owners.entity.Pet;
import org.springframework.samples.petclinic.owners.entity.RefusedException;
import org.springframework.samples.petclinic.owners.entity.Visit;
import org.springframework.samples.petclinic.shell.boundary.ClinicPage;

import dev.jbaby.shadwick.Sw;
import dev.jbaby.shadwick.behaviors.ButtonBehavior.Size;
import dev.jbaby.shadwick.behaviors.ButtonBehavior.Variant;
import dev.jbaby.shadwick.components.SwButton;
import dev.jbaby.shadwick.components.SwCard;
import dev.jbaby.shadwick.components.SwConfirmDialog;
import dev.jbaby.shadwick.components.SwDescriptionList;
import dev.jbaby.shadwick.components.SwFeedbackPanel;

/// Everything known about one owner.
public class OwnerPage extends ClinicPage {

	@SpringBean
	private Owners owners;

	@SpringBean
	private Clock clock;

	private final int ownerId;

	private final IModel<Owner> owner;

	private final WebMarkupContainer pets = new WebMarkupContainer("pets");

	private final SwConfirmDialog confirm = new SwConfirmDialog("confirm");

	public OwnerPage(PageParameters parameters) {
		super(parameters);
		ownerId = Addresses.ownerIn(parameters);
		owner = LoadableDetachableModel.of(() -> owners.owner(ownerId));
		owner.getObject();
		pets.add(new ListView<>("pet", owner.map(Owner::pets)) {
			@Override
			protected void populateItem(ListItem<Pet> item) {
				item.add(petCard(item.getModelObject()));
			}
		}, new WebMarkupContainer("noPets") {
			@Override
			protected void onConfigure() {
				super.onConfigure();
				setVisible(owner.getObject().pets().isEmpty());
			}
		});
		add(new Label("name", owner.map(Owner::name)), new SwFeedbackPanel("feedback"),
				new SwDescriptionList("details").addItem(text("address"), owner.map(shown -> shown.details().address()))
					.addItem(text("city"), owner.map(shown -> shown.details().city()))
					.addItem(text("telephone"), owner.map(shown -> shown.details().telephone())),
				new BookmarkablePageLink<Void>("change", ChangeOwnerPage.class, Addresses.of(ownerId))
					.add(Sw.Behaviors.button(Variant.OUTLINE)),
				new BookmarkablePageLink<Void>("addPet", AddPetPage.class, Addresses.of(ownerId))
					.add(Sw.Behaviors.button()),
				pets.setOutputMarkupId(true),
				confirm.setCancelLabel(text("keepVisit")).setConfirmLabel(text("cancelVisit")));
	}

	private Component petCard(Pet pet) {
		var petId = pet.id();
		var address = Addresses.of(ownerId, petId);
		var visits = owner.map(shown -> shown.pet(petId).visits());
		return new SwCard("card").add(new Label("petName", pet.name()),
				new Label("about",
						text("about").setParameters(pet.type().name(), DateLabel.text(pet.birthDate(), getLocale()))),
				new VisitsPanel("visits", visits) {
					@Override
					protected Component newAction(String id, Visit visit) {
						return cancelButton(id, petId, visit);
					}
				},
				new BookmarkablePageLink<Void>("changePet", ChangePetPage.class, address)
					.add(Sw.Behaviors.button(Variant.OUTLINE).setSize(Size.SMALL)),
				new BookmarkablePageLink<Void>("bookVisit", BookVisitPage.class, address)
					.add(Sw.Behaviors.button(Variant.OUTLINE).setSize(Size.SMALL)));
	}

	private Component cancelButton(String id, int petId, Visit visit) {
		var visitId = visit.id();
		var question = text("cancelQuestion").setParameters(visit.description());
		return SwButton
			.onClick(id, text("cancelVisit"),
					target -> confirm.ask(target, question, text("cancelForGood"),
							confirmed -> cancel(petId, visitId, confirmed)))
			.setVariant(Variant.GHOST)
			.setSize(Size.SMALL)
			.setVisible(visit.canBeCancelled(LocalDate.now(clock)));
	}

	private void cancel(int petId, int visitId, AjaxRequestTarget target) {
		try {
			owners.cancelVisit(ownerId, petId, visitId);
			success(getString("visitCancelled"));
		}
		catch (RefusedException refused) {
			error(getString("refused." + refused.reason()));
		}
		owner.detach();
		target.add(pets);
	}

	private StringResourceModel text(String key) {
		return new StringResourceModel(key, this);
	}

}
