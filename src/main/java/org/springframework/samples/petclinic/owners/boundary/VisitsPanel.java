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

import java.util.List;

import org.apache.wicket.Component;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.StringResourceModel;
import org.springframework.samples.petclinic.owners.entity.Visit;

import dev.jbaby.shadwick.behaviors.BadgeBehavior.Variant;
import dev.jbaby.shadwick.components.SwBadge;
import dev.jbaby.shadwick.components.SwTable;

/// The visits of a pet.
class VisitsPanel extends Panel {

	VisitsPanel(String id, IModel<List<Visit>> visits) {
		super(id);
		var table = new SwTable("table") {
			@Override
			protected void onConfigure() {
				super.onConfigure();
				setVisible(!visits.getObject().isEmpty());
			}
		};
		table.add(new ListView<>("visits", visits) {
			@Override
			protected void populateItem(ListItem<Visit> item) {
				var visit = item.getModelObject();
				item.add(new DateLabel("date", visit.date()), new Label("description", visit.description()),
						new SwBadge("cancelled", new StringResourceModel("cancelled", VisitsPanel.this),
								Variant.SECONDARY)
							.setVisible(visit.cancelled()),
						newAction("action", visit));
			}
		});
		add(table, new WebMarkupContainer("none") {
			@Override
			protected void onConfigure() {
				super.onConfigure();
				setVisible(visits.getObject().isEmpty());
			}
		});
	}

	/// What a user can do with a visit, here nothing.
	protected Component newAction(String id, Visit visit) {
		return new WebMarkupContainer(id).setVisible(false);
	}

}
