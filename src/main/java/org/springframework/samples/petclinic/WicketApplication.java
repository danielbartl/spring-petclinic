package org.springframework.samples.petclinic;

import dev.jbaby.shadwick.Shadwick;
import dev.jbaby.shadwick.Skin;
import dev.jbaby.shadwick.Theme;
import java.util.Locale;

import org.apache.wicket.Page;
import org.apache.wicket.Session;
import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.request.Request;
import org.apache.wicket.request.Response;
import org.apache.wicket.request.resource.CssResourceReference;
import org.apache.wicket.settings.RequestCycleSettings.RenderStrategy;
import org.springframework.stereotype.Component;

@Component
public class WicketApplication extends WebApplication {

	/// The colours and fonts of the original PetClinic.
	private static final Theme SPRING = new Theme("spring", "Spring",
			new CssResourceReference(WicketApplication.class, "theme/spring.css"));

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
		Shadwick.install(this).setSkin(Skin.VEGA).setDefaultTheme(SPRING);
		mountPage("/home", StartPage.class);
	}

	/// English, whatever the browser prefers, until the user chooses a language.
	@Override
	public Session newSession(Request request, Response response) {
		var session = super.newSession(request, response);
		session.setLocale(Locale.ENGLISH);
		return session;
	}

}
