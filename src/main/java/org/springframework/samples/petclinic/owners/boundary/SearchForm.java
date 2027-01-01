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

import org.apache.wicket.markup.html.form.Button;
import org.apache.wicket.markup.html.form.StatelessForm;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.model.StringResourceModel;
import org.apache.wicket.request.mapper.parameter.PageParameters;

import dev.jbaby.shadwick.Sw;
import dev.jbaby.shadwick.behaviors.ButtonBehavior.Variant;
import dev.jbaby.shadwick.components.form.SwTextField;

/// Asks for a last name, and leads to registering an owner instead.
class SearchForm extends Panel {

	SearchForm(String id, String lastName) {
		super(id);
		IModel<String> entered = Model.of(lastName);
		var form = new StatelessForm<Void>("search") {
			@Override
			protected void onSubmit() {
				setResponsePage(FoundOwnersPage.class, FoundOwnersPage.search(entered.getObject()));
			}
		};
		form.add(new SwTextField<>(FoundOwnersPage.LAST_NAME, new StringResourceModel("lastName", this), entered),
				new Button("find").add(Sw.Behaviors.button()),
				new BookmarkablePageLink<Void>("register", RegisterOwnerPage.class, new PageParameters())
					.add(Sw.Behaviors.button(Variant.OUTLINE)));
		add(form);
	}

}
