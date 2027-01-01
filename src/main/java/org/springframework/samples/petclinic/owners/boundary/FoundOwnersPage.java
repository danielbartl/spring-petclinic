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

import java.util.stream.Collectors;

import org.apache.wicket.RestartResponseException;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.model.LoadableDetachableModel;
import org.apache.wicket.model.StringResourceModel;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.springframework.samples.petclinic.owners.entity.FoundOwners;
import org.springframework.samples.petclinic.owners.entity.Owner;
import org.springframework.samples.petclinic.owners.entity.Pet;
import org.springframework.samples.petclinic.shell.boundary.ClinicPage;
import org.springframework.samples.petclinic.shell.boundary.PageNumbers;

import dev.jbaby.shadwick.components.SwEmptyState;
import dev.jbaby.shadwick.components.SwPagingNavigator;
import dev.jbaby.shadwick.components.SwTable;

/// The owners a search found. A search that found one goes on to that owner.
public class FoundOwnersPage extends ClinicPage {

	static final String LAST_NAME = "lastName";

	@SpringBean
	private Owners owners;

	public FoundOwnersPage(PageParameters parameters) {
		super(parameters);
		var lastName = parameters.get(LAST_NAME).toString("");
		var number = PageNumbers.askedFor(parameters);
		var found = LoadableDetachableModel.of(() -> owners.find(lastName, number));
		found.getObject().only().ifPresent(owner -> {
			throw new RestartResponseException(OwnerPage.class, Addresses.of(owner.id()));
		});
		var table = new SwTable("table");
		table.add(new ListView<>("owners", found.map(FoundOwners::owners)) {
			@Override
			protected void populateItem(ListItem<Owner> item) {
				var owner = item.getModelObject();
				var details = owner.details();
				item.add(
						new BookmarkablePageLink<Void>("open", OwnerPage.class, Addresses.of(owner.id()))
							.add(new Label("name", owner.name())),
						new Label("address", details.address()), new Label("city", details.city()),
						new Label("telephone", details.telephone()),
						new Label("pets", owner.pets().stream().map(Pet::name).collect(Collectors.joining(", "))));
			}
		});
		var results = new WebMarkupContainer("results") {
			@Override
			protected void onConfigure() {
				super.onConfigure();
				setVisible(!found.getObject().owners().isEmpty());
			}
		};
		results.add(table, new SwPagingNavigator("pages",
				new PageNumbers(found.map(FoundOwners::number), found.map(FoundOwners::count))) {
			@Override
			protected void onConfigure() {
				super.onConfigure();
				setVisible(found.getObject().count() > 1);
			}
		}.setLabel(new StringResourceModel("pages", this))
			.setPageUrl(
					index -> urlFor(FoundOwnersPage.class, search(lastName).set(PageNumbers.PARAMETER, index + 1))));
		add(new SearchForm("searchForm", lastName), results, new SwEmptyState("none",
				new StringResourceModel("none", this), new StringResourceModel("again", this)) {
			@Override
			protected void onConfigure() {
				super.onConfigure();
				setVisible(found.getObject().owners().isEmpty());
			}
		}.setIcon("search-x").setHeadingLevel(2));
	}

	static PageParameters search(String lastName) {
		return new PageParameters().set(LAST_NAME, lastName == null ? "" : lastName);
	}

}
