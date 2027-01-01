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
package org.springframework.samples.petclinic;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.function.Consumer;

import org.apache.wicket.protocol.http.WebApplication;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.ColorScheme;

import dev.jbaby.fullstack4j.springboot.test.sketch.ScreenTour;

/// The screenshots of the system document: every page mounted without parameters, and
/// the stops below. Runs only for `./mvnw verify -Dfullstack4j.docs`, and needs the
/// browser of Playwright.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnabledIfSystemProperty(named = "fullstack4j.docs", matches = ".*")
class ScreenTourTests {

	private static final String JEAN = "/owners/6";

	private static final String BOOK = JEAN + "/pets/8/visits/new";

	@LocalServerPort
	int port;

	@Autowired
	WebApplication application;

	@Test
	void givenTheSampleData_whenEveryPageIsVisited_thenEachHasItsScreenshot() {
		// given the sample data

		// when
		var screens = tour().take();

		// then in target/fullstack4j-docs/screens, for the document
		assertThat(screens).hasSizeGreaterThan(5).allSatisfy(screen -> assertThat(screen.file()).isNotNull());
	}

	private ScreenTour tour() {
		return ScreenTour.of(application, "http://localhost:" + port)
			.stop(ScreenTour.VISITOR, "/", "In the dark", page -> {
				page.emulateMedia(new Page.EmulateMediaOptions().setColorScheme(ColorScheme.DARK));
				page.reload();
			})
			.stop(ScreenTour.VISITOR, "/owners/new", "Details are missing", light(click("Add owner")))
			.stop(ScreenTour.VISITOR, "/owners/new", "The owner exists already", page -> {
				fill(page, "First name", "George");
				fill(page, "Last name", "Franklin");
				fill(page, "Address", "110 W. Liberty St.");
				fill(page, "City", "Madison");
				fill(page, "Telephone", "6085551023");
				click("Add owner").accept(page);
				dialog(page).waitFor();
			})
			.stop(ScreenTour.VISITOR, JEAN, "An owner with two pets")
			.stop(ScreenTour.VISITOR, JEAN + "/edit", "Change an owner")
			.stop(ScreenTour.VISITOR, JEAN + "/pets/new", "Add a pet")
			.stop(ScreenTour.VISITOR, BOOK, "The description is missing", click("Book visit"))
			.stop(ScreenTour.VISITOR, BOOK, "The visit is booked", page -> {
				fill(page, "Description", "check-up");
				click("Book visit").accept(page);
				page.getByText("The visit was booked.").waitFor();
			})
			.stop(ScreenTour.VISITOR, JEAN, "Cancel a visit", page -> {
				click("Cancel visit").accept(page);
				dialog(page).waitFor();
			})
			.stop(ScreenTour.VISITOR, JEAN, "The visit is cancelled", page -> {
				click("Cancel visit").accept(page);
				dialog(page).getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Cancel visit")).click();
				page.getByText("The visit was cancelled.").waitFor();
			})
			.stop(ScreenTour.VISITOR, BOOK, "The session has ended", page -> {
				page.context().clearCookies();
				click("Book visit").accept(page);
				page.getByText("open for too long").waitFor();
			})
			.stop(ScreenTour.VISITOR, "/", "An address that leads nowhere",
					page -> page.navigate("http://localhost:" + port + "/nowhere"))
			.stop(ScreenTour.VISITOR, JEAN + "?lang=de", "In German");
	}

	private static Consumer<Page> click(String button) {
		return page -> page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(button).setExact(true))
			.first()
			.click();
	}

	private static Consumer<Page> light(Consumer<Page> action) {
		return page -> {
			page.emulateMedia(new Page.EmulateMediaOptions().setColorScheme(ColorScheme.LIGHT));
			action.accept(page);
		};
	}

	private static void fill(Page page, String label, String text) {
		page.getByLabel(label).fill(text);
	}

	private static Locator dialog(Page page) {
		return page.locator("dialog[open]");
	}

}
