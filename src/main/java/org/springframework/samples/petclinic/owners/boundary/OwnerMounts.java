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

import org.apache.wicket.Application;
import org.apache.wicket.core.request.handler.IPageClassRequestHandler;
import org.apache.wicket.core.request.handler.PageProvider;
import org.apache.wicket.core.request.handler.RenderPageRequestHandler;
import org.apache.wicket.core.request.handler.RenderPageRequestHandler.RedirectPolicy;
import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.request.IRequestHandler;
import org.apache.wicket.request.cycle.IRequestCycleListener;
import org.apache.wicket.request.cycle.RequestCycle;
import org.apache.wicket.request.http.WebRequest;
import org.apache.wicket.util.lang.Exceptions;
import org.springframework.samples.petclinic.owners.entity.NotFoundException;
import org.springframework.stereotype.Component;

import dev.jbaby.fullstack4j.springboot.WicketMounts;

/// The addresses are those of the old application.
@Component
class OwnerMounts implements WicketMounts {

	@Override
	public void mount(WebApplication application) {
		application.mountPage("/owners", FoundOwnersPage.class);
		application.mountPage("/owners/find", FindOwnersPage.class);
		application.mountPage("/owners/new", RegisterOwnerPage.class);
		application.mountPage("/owners/${ownerId}", OwnerPage.class);
		application.mountPage("/owners/${ownerId}/edit", ChangeOwnerPage.class);
		application.mountPage("/owners/${ownerId}/pets/new", AddPetPage.class);
		application.mountPage("/owners/${ownerId}/pets/${petId}/edit", ChangePetPage.class);
		application.mountPage("/owners/${ownerId}/pets/${petId}/visits/new", BookVisitPage.class);
		application.getRequestCycleListeners().add(new WhenNotFound());
	}

	/// Shows [NotFoundPage] at the address that was asked for.
	private static final class WhenNotFound implements IRequestCycleListener {

		@Override
		public IRequestHandler onException(RequestCycle cycle, Exception exception) {
			var notFound = Exceptions.findCause(exception, NotFoundException.class);
			var asked = Application.get().getRootRequestMapper().mapRequest(cycle.getRequest());
			if (notFound == null || !(asked instanceof IPageClassRequestHandler address)) {
				return null;
			}
			var page = new NotFoundPage(notFound.what(), address.getPageClass(), address.getPageParameters());
			// an Ajax request can only send the browser to another page
			var ajax = cycle.getRequest() instanceof WebRequest request && request.isAjax();
			return new RenderPageRequestHandler(new PageProvider(page),
					ajax ? RedirectPolicy.ALWAYS_REDIRECT : RedirectPolicy.NEVER_REDIRECT);
		}

	}

}
