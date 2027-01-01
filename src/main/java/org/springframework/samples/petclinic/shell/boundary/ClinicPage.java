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
package org.springframework.samples.petclinic.shell.boundary;

import java.util.List;

import org.apache.wicket.AttributeModifier;
import org.apache.wicket.Component;
import org.apache.wicket.Page;
import org.apache.wicket.markup.head.CssHeaderItem;
import org.apache.wicket.markup.head.IHeaderResponse;
import org.apache.wicket.markup.head.MetaDataHeaderItem;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.html.panel.Fragment;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.model.ResourceModel;
import org.apache.wicket.model.StringResourceModel;
import org.apache.wicket.request.http.flow.AbortWithHttpErrorCodeException;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.request.resource.CssResourceReference;
import org.apache.wicket.request.resource.PackageResourceReference;

import dev.jbaby.shadwick.behaviors.ButtonBehavior;
import dev.jbaby.shadwick.behaviors.ButtonBehavior.Size;
import dev.jbaby.shadwick.behaviors.ButtonBehavior.Variant;
import dev.jbaby.shadwick.behaviors.SidebarBehavior;
import dev.jbaby.shadwick.components.MenuItem;
import dev.jbaby.shadwick.components.SwAppLayout;
import dev.jbaby.shadwick.components.SwFeedbackPanel;
import dev.jbaby.shadwick.components.SwModeToggle;
import jakarta.servlet.http.HttpServletResponse;

/// The page every other page extends. A page names itself with the text `title` in
/// its properties.
public abstract class ClinicPage extends SwAppLayout {

	/// Chooses the language, on any page, as it did in the old application.
	private static final String LANGUAGE = "lang";

	private static final CssResourceReference STYLES = new CssResourceReference(ClinicPage.class, "ClinicPage.css");

	private static final PackageResourceReference ICON = new PackageResourceReference(ClinicPage.class, "favicon.png");

	protected ClinicPage(PageParameters parameters) {
		super(parameters);
		if (parameters.getIndexedCount() > 0) {
			throw new AbortWithHttpErrorCodeException(HttpServletResponse.SC_NOT_FOUND, "the address goes on");
		}
		Language.of(parameters.get(LANGUAGE).toString("")).ifPresent(language -> {
			getSession().bind(); // or the choice is forgotten with the request
			getSession().setLocale(language.locale());
		});
	}

	@Override
	protected void onInitialize() {
		super.onInitialize();
		add(new SwFeedbackPanel("feedback"));
	}

	/// Says that the user's last click was lost, as the system had forgotten the page.
	void openedAgain() {
		getSession().warn(getString("openedAgain"));
	}

	@Override
	public void renderHead(IHeaderResponse response) {
		super.renderHead(response);
		response.render(CssHeaderItem.forReference(STYLES));
		response.render(MetaDataHeaderItem.forLinkTag("icon", urlFor(ICON, null).toString()));
	}

	@Override
	protected IModel<String> appTitleModel() {
		return () -> getString("title") + " - " + getString("clinic");
	}

	@Override
	protected IModel<String> appNameModel() {
		return new ResourceModel("clinic");
	}

	@Override
	protected IModel<List<MenuItem>> sidebarMenuItemsModel() {
		return Model.ofList(List.of(
				MenuItem.of(new StringResourceModel("home", this), getApplication().getHomePage()).withIcon("house"),
				MenuItem.of(new StringResourceModel("findOwners", this), "/owners/find").withIcon("search"),
				MenuItem.of(new StringResourceModel("vets", this), "/vets.html").withIcon("stethoscope")));
	}

	/// The pages stand in the header, as they did in the old application.
	@Override
	protected SidebarBehavior.Placement sidebarPlacement() {
		return SidebarBehavior.Placement.HEADER;
	}

	@Override
	protected SidebarBehavior.Variant sidebarVariant() {
		return SidebarBehavior.Variant.SIDEBAR;
	}

	/// The logo, which leads to the start page.
	@Override
	protected Component newTopNavStart(String id) {
		var brand = new Fragment(id, "brand", this);
		return brand.add(new BookmarkablePageLink<Void>("start", getApplication().getHomePage()));
	}

	@Override
	protected Component newTopNavExtra(String id) {
		var choices = new Fragment(id, "choices", this);
		choices.add(new ListView<>("languages", List.of(Language.values())) {
			@Override
			protected void populateItem(ListItem<Language> item) {
				item.add(languageLink("language", item.getModelObject()));
			}
		}, new SwModeToggle("mode"));
		return choices.add(AttributeModifier.append("class", "clinic-choices"));
	}

	/// The page the user asked for, which is this one unless it stands in for another.
	protected Class<? extends Page> askedFor() {
		return getClass();
	}

	/// Opens this page again, in the language.
	private Component languageLink(String id, Language language) {
		var chosen = language.locale().equals(getLocale());
		var parameters = new PageParameters(getPageParameters()).set(LANGUAGE, language.code());
		return new BookmarkablePageLink<Void>(id, askedFor(), parameters).add(new Label("label", language.label()))
			.add(AttributeModifier.replace("lang", language.code()),
					AttributeModifier.replace("aria-current", chosen ? "true" : null),
					new ButtonBehavior(chosen ? Variant.SECONDARY : Variant.GHOST).setSize(Size.SMALL));
	}

}
