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
import org.apache.wicket.markup.html.link.AbstractLink;
import org.apache.wicket.markup.html.link.BookmarkablePageLink;
import org.apache.wicket.model.StringResourceModel;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.spring.injection.annot.SpringBean;
import org.springframework.samples.petclinic.owners.entity.RefusedException;

import dev.jbaby.shadwick.behaviors.ButtonBehavior.Variant;
import dev.jbaby.shadwick.components.SwConfirmDialog;

public class RegisterOwnerPage extends OwnerFormPage {

	@SpringBean
	private Owners owners;

	private final SwConfirmDialog warning = new SwConfirmDialog("warning");

	public RegisterOwnerPage(PageParameters parameters) {
		super(parameters);
		add(warning.setConfirmVariant(Variant.DEFAULT)
			.setConfirmLabel(new StringResourceModel("registerAnyway", this)));
	}

	@Override
	protected void record(AjaxRequestTarget target) {
		try {
			register(false);
		}
		catch (RefusedException alreadyKnown) {
			warning.ask(target, new StringResourceModel("refused." + alreadyKnown.reason(), this),
					new StringResourceModel("alreadyKnown", this).setParameters(entered().firstName(),
							entered().lastName(), entered().telephone()),
					confirmed -> register(true));
		}
	}

	private void register(boolean inSpiteOfWarning) {
		var owner = owners.register(entered(), inSpiteOfWarning);
		getSession().success(getString("registered"));
		setResponsePage(OwnerPage.class, Addresses.of(owner.id()));
	}

	@Override
	protected AbstractLink newBackLink(String id) {
		return new BookmarkablePageLink<Void>(id, FindOwnersPage.class);
	}

}
