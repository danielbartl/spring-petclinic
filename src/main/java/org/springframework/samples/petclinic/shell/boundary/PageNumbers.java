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

import java.math.BigInteger;

import org.apache.wicket.markup.html.navigation.paging.IPageable;
import org.apache.wicket.model.IModel;
import org.apache.wicket.request.http.flow.AbortWithHttpErrorCodeException;
import org.apache.wicket.request.mapper.parameter.PageParameters;

import jakarta.servlet.http.HttpServletResponse;

/// Which page of a list is shown, counted from 1 as in the address, and how many there
/// are. This is what the page navigation needs to know, which counts from 0.
public record PageNumbers(IModel<Integer> shown, IModel<Integer> count) implements IPageable {

	public static final String PARAMETER = "page";

	/// The page the address asks for, the first when it names none. Any number will
	/// do, as the facades answer one without a page; anything else is refused.
	public static int askedFor(PageParameters parameters) {
		var page = parameters.get(PARAMETER).toString("");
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

	@Override
	public long getCurrentPage() {
		return shown.getObject() - 1;
	}

	@Override
	public void setCurrentPage(long index) {
		throw new UnsupportedOperationException("the navigation links to the pages by their addresses");
	}

	@Override
	public long getPageCount() {
		return count.getObject();
	}

}
