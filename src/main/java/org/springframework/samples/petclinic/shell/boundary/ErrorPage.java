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

import org.apache.wicket.Page;
import org.apache.wicket.model.StringResourceModel;
import org.apache.wicket.request.http.WebResponse;
import org.apache.wicket.request.mapper.parameter.PageParameters;

import dev.jbaby.shadwick.components.SwEmptyState;
import jakarta.servlet.http.HttpServletResponse;

/// Says what went wrong, and no more than a user can use: no message of an
/// exception, no stack trace.
public class ErrorPage extends ClinicPage {

	/// The HTTP status, in the address the page is mounted at.
	static final String STATUS = "status";

	private final int status;

	/// Without a status it is about a failure of the system.
	public ErrorPage(PageParameters parameters) {
		this(parameters, statusIn(parameters));
	}

	ErrorPage(PageParameters parameters, int status) {
		super(parameters.set(STATUS, status));
		this.status = status;
		add(new SwEmptyState("error", new StringResourceModel(words(), this),
				new StringResourceModel(words() + ".advice", this))
			.setIcon(status < HttpServletResponse.SC_INTERNAL_SERVER_ERROR ? "file-question-mark" : "server-crash")
			.setHeadingLevel(1));
	}

	private static int statusIn(PageParameters parameters) {
		var status = parameters.get(STATUS).toInt(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
		return status >= HttpServletResponse.SC_BAD_REQUEST && status < 600 ? status : HttpServletResponse.SC_NOT_FOUND;
	}

	private String words() {
		return switch (status) {
			case HttpServletResponse.SC_NOT_FOUND -> "notFound";
			case HttpServletResponse.SC_GONE -> "expired";
			default -> status < HttpServletResponse.SC_INTERNAL_SERVER_ERROR ? "refused" : "failed";
		};
	}

	/// Chooses the language at the address of this page, as the one that was asked for
	/// shows nothing.
	@Override
	protected Class<? extends Page> askedFor() {
		return ErrorPage.class;
	}

	@Override
	protected void setHeaders(WebResponse response) {
		super.setHeaders(response);
		response.setStatus(status);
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
