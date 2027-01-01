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

import java.math.BigInteger;

import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.html.navigation.paging.IPageable;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.LoadableDetachableModel;
import org.apache.wicket.model.StringResourceModel;
import org.apache.wicket.request.http.flow.AbortWithHttpErrorCodeException;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.springframework.samples.petclinic.shell.boundary.ClinicPage;
import org.springframework.samples.petclinic.vets.entity.Specialty;
import org.springframework.samples.petclinic.vets.entity.Vet;
import org.springframework.samples.petclinic.vets.entity.VetPage;

import dev.jbaby.shadwick.behaviors.BadgeBehavior;
import dev.jbaby.shadwick.components.SwBadge;
import dev.jbaby.shadwick.components.SwPagingNavigator;
import dev.jbaby.shadwick.components.SwTable;
import jakarta.servlet.http.HttpServletResponse;

public class VetsPage extends ClinicPage {

	private static final String PAGE = "page";

	@SpringBean
	private Vets vets;

	public VetsPage(PageParameters parameters) {
		super(parameters);
		var number = pageNumber(parameters);
		var page = LoadableDetachableModel.of(() -> vets.page(number));
		var table = new SwTable("table");
		table.add(new ListView<>("vets", page.map(VetPage::vets)) {
			@Override
			protected void populateItem(ListItem<Vet> item) {
				var vet = item.getModelObject();
				var specialties = vet.specialties().stream().map(Specialty::name).toList();
				item.add(new Label("name", vet.firstName() + " " + vet.lastName()));
				item.add(new ListView<>("specialties", specialties) {
					@Override
					protected void populateItem(ListItem<String> badge) {
						badge.add(new SwBadge("specialty", badge.getModel(), BadgeBehavior.Variant.SECONDARY));
					}
				});
				item.add(new WebMarkupContainer("none").setVisible(specialties.isEmpty()));
			}
		});
		add(table, new SwPagingNavigator("pages", new Pages(page)) {
			@Override
			protected void onConfigure() {
				super.onConfigure();
				setVisible(page.getObject().count() > 1);
			}
		}.setLabel(new StringResourceModel("pages", this))
			.setPageUrl(index -> urlFor(VetsPage.class, new PageParameters().set(PAGE, index + 1))));
	}

	/// The page the address asks for, the first when it names none. Any number will
	/// do, as the facade answers one without a page; anything else is refused.
	private static int pageNumber(PageParameters parameters) {
		var page = parameters.get(PAGE).toString("");
		if (page.isBlank()) {
			return 1;
		}
		try {
			return new BigInteger(page.strip()).max(BigInteger.ZERO)
				.min(BigInteger.valueOf(Integer.MAX_VALUE))
				.intValue();
		}
		catch (NumberFormatException notANumber) {
			throw new AbortWithHttpErrorCodeException(HttpServletResponse.SC_BAD_REQUEST, "page is not a number");
		}
	}

	/// What the page navigation needs to know, which counts pages from 0.
	private record Pages(IModel<VetPage> page) implements IPageable {

		@Override
		public long getCurrentPage() {
			return page.getObject().number() - 1;
		}

		@Override
		public void setCurrentPage(long index) {
			throw new UnsupportedOperationException("the navigation links to the pages by their addresses");
		}

		@Override
		public long getPageCount() {
			return page.getObject().count();
		}

	}

}
