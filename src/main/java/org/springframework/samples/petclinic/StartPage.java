package org.springframework.samples.petclinic;

import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.request.flow.RedirectToUrlException;

/// Sends people to the old home page until it has moved.
public class StartPage extends WebPage {

	public StartPage() {
		throw new RedirectToUrlException("home");
	}

}
