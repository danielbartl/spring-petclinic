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
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.spring.injection.annot.SpringBean;

public class ChangeOwnerPage extends OwnerFormPage {

	@SpringBean
	private Owners owners;

	private final int ownerId;

	public ChangeOwnerPage(PageParameters parameters) {
		super(parameters);
		ownerId = Addresses.ownerIn(parameters);
		show(owners.owner(ownerId).details());
	}

	@Override
	protected void record(AjaxRequestTarget target) {
		owners.change(ownerId, entered());
		getSession().success(getString("changed"));
		setResponsePage(OwnerPage.class, Addresses.of(ownerId));
	}

	@Override
	protected AbstractLink newBackLink(String id) {
		return new BookmarkablePageLink<Void>(id, OwnerPage.class, Addresses.of(ownerId));
	}

}
