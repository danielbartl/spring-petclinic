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

import org.apache.wicket.Page;
import org.apache.wicket.model.StringResourceModel;
import org.apache.wicket.request.component.IRequestablePage;
import org.apache.wicket.request.http.WebResponse;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.springframework.samples.petclinic.owners.entity.NotFoundException.What;
import org.springframework.samples.petclinic.shell.boundary.ClinicPage;

import dev.jbaby.shadwick.components.SwEmptyState;
import jakarta.servlet.http.HttpServletResponse;

/// Stands in for a page whose owner, pet or visit doesn't exist.
class NotFoundPage extends ClinicPage {

	private final Class<? extends IRequestablePage> askedFor;

	NotFoundPage(What what, Class<? extends IRequestablePage> askedFor, PageParameters parameters) {
		super(parameters);
		this.askedFor = askedFor;
		add(new SwEmptyState("notFound", new StringResourceModel("notFound." + what, this),
				new StringResourceModel("searchInstead", this))
			.setIcon("file-question-mark")
			.setHeadingLevel(1));
	}

	@Override
	protected Class<? extends Page> askedFor() {
		return askedFor.asSubclass(Page.class);
	}

	@Override
	protected void configureResponse(WebResponse response) {
		super.configureResponse(response);
		response.setStatus(HttpServletResponse.SC_NOT_FOUND);
	}

	@Override
	public boolean isErrorPage() {
		return true;
	}

	@Override
	public boolean isVersioned() {
		return false;
	}

}
