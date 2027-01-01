package org.springframework.samples.petclinic;

import static org.assertj.core.api.Assertions.assertThat;

import dev.jbaby.wicket.springboot.test.WicketTest;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

@WicketTest
class StartPageTests {

	@Test
	void givenTheOldHomePage_whenTheStartPageOpens_thenItSendsPeopleThere(WicketTester tester) {
		// given the old home page, which has not moved yet
		tester.setFollowRedirects(false);

		// when
		tester.executeUrl("./");

		// then
		assertThat(tester.getLastResponse().getRedirectLocation()).endsWith("home");
	}

}
