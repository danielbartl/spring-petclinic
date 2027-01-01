package org.springframework.samples.petclinic;

import dev.jbaby.shadwick.Shadwick;
import dev.jbaby.shadwick.Skin;
import org.apache.wicket.Page;
import org.apache.wicket.protocol.http.WebApplication;
import org.springframework.stereotype.Component;

@Component
public class WicketApplication extends WebApplication {

	@Override
	public Class<? extends Page> getHomePage() {
		return StartPage.class;
	}

	@Override
	protected void init() {
		super.init();
		getMarkupSettings().setStripWicketTags(true);
		Shadwick.install(this).setSkin(Skin.VEGA);
	}

}
