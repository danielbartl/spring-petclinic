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

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

import org.springframework.web.servlet.i18n.SessionLocaleResolver;
import org.springframework.web.util.WebUtils;

import jakarta.servlet.http.HttpServletRequest;

/// The languages a user can choose. The choice is kept where the old pages keep
/// theirs, so a user who goes from an old page to a new one and back stays in the
/// same language.
enum Language {

	ENGLISH(Locale.ENGLISH, "English"), GERMAN(Locale.GERMAN, "Deutsch");

	private static final String CHOICE = SessionLocaleResolver.LOCALE_SESSION_ATTRIBUTE_NAME;

	private final Locale locale;

	private final String label;

	Language(Locale locale, String label) {
		this.locale = locale;
		this.label = label;
	}

	/// The language with this code, such as `de`. None for a language the clinic
	/// doesn't speak.
	static Optional<Language> of(String code) {
		return Arrays.stream(values()).filter(language -> language.code().equals(code)).findFirst();
	}

	/// The user's choice, and English while there is none.
	static Language chosenIn(HttpServletRequest request) {
		return WebUtils.getSessionAttribute(request, CHOICE) instanceof Locale choice
				? of(choice.getLanguage()).orElse(ENGLISH) : ENGLISH;
	}

	void chooseIn(HttpServletRequest request) {
		WebUtils.setSessionAttribute(request, CHOICE, locale);
	}

	String code() {
		return locale.getLanguage();
	}

	Locale locale() {
		return locale;
	}

	/// Its name in the language itself.
	String label() {
		return label;
	}

}
