package org.springframework.samples.petclinic;

import dev.jbaby.shadwick.Shadwick;
import dev.jbaby.shadwick.Skin;
import org.apache.wicket.Page;
import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.settings.RequestCycleSettings.RenderStrategy;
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
		// Answers the address itself, as the old application did, without a redirect that
		// only clients with cookies can follow
		getRequestCycleSettings().setRenderStrategy(RenderStrategy.ONE_PASS_RENDER);
		Shadwick.install(this).setSkin(Skin.VEGA);
	}

}
