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
package org.springframework.samples.petclinic;

import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.image.Image;
import org.apache.wicket.model.StringResourceModel;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.request.resource.PackageResourceReference;
import org.springframework.samples.petclinic.shell.boundary.ClinicPage;

import dev.jbaby.shadwick.behaviors.ItemBehavior.Variant;
import dev.jbaby.shadwick.components.SwItem;

/// Welcomes the user and leads to the pages of the components.
public class StartPage extends ClinicPage {

	public StartPage(PageParameters parameters) {
		super(parameters);
		var ways = new WebMarkupContainer("ways");
		ways.add(way("findOwners", "search", "/owners/find"), way("registerOwner", "user-plus", "/owners/new"),
				way("vets", "stethoscope", "/vets.html"));
		add(new Image("pets", new PackageResourceReference(StartPage.class, "pets.png")), ways);
	}

	private SwItem way(String id, String icon, String address) {
		return new SwItem(id, new StringResourceModel(id, this))
			.setDescription(new StringResourceModel(id + ".description", this))
			.setIcon(icon)
			.setLink(address)
			.setHeadingLevel(2)
			.setVariant(Variant.OUTLINE);
	}

}
