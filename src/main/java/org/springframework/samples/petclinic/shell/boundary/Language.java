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

/// The languages a user can choose.
enum Language {

	ENGLISH(Locale.ENGLISH, "English"), GERMAN(Locale.GERMAN, "Deutsch");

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
