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

import org.apache.wicket.core.request.handler.ComponentNotFoundException;
import org.apache.wicket.core.request.handler.ListenerRequestHandler;
import org.apache.wicket.core.request.handler.RenderPageRequestHandler;
import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.request.IRequestHandler;
import org.apache.wicket.request.cycle.IRequestCycleListener;
import org.apache.wicket.request.cycle.RequestCycle;
import org.springframework.stereotype.Component;

import dev.jbaby.fullstack4j.springboot.WicketMounts;

/// Tells the user when a click came too late: the session has ended, and Wicket opens
/// the page again instead of doing what the click was for.
@Component
class ForgottenPages implements WicketMounts, IRequestCycleListener {

	@Override
	public void mount(WebApplication application) {
		application.getRequestCycleListeners().add(this);
	}

	@Override
	public void onRequestHandlerScheduled(RequestCycle cycle, IRequestHandler next) {
		if (cycle.getActiveRequestHandler() instanceof ListenerRequestHandler click
				&& next instanceof RenderPageRequestHandler opened && opened.isPageInstanceCreated()
				&& opened.getPage() == click.getPage() && opened.getPage() instanceof ClinicPage page
				&& page.getRenderCount() == 0 && !isAnswered(click)) {
			page.openedAgain();
		}
	}

	/// Whether Wicket does what the click was for, although the page is new. It does for
	/// what needs no session, such as a search.
	private static boolean isAnswered(ListenerRequestHandler click) {
		try {
			return click.getComponent().canCallListenerAfterExpiry();
		}
		catch (ComponentNotFoundException onlyInTheForgottenPage) {
			return false;
		}
	}

}
