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

import java.time.LocalDate;

import org.apache.wicket.Component;
import org.apache.wicket.ajax.AjaxChannel;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.attributes.AjaxRequestAttributes;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.StringResourceModel;
import org.apache.wicket.validation.IValidator;
import org.apache.wicket.validation.ValidationError;
import org.danekja.java.util.function.serializable.SerializableConsumer;
import org.danekja.java.util.function.serializable.SerializablePredicate;

import dev.jbaby.shadwick.components.SwSubmitButton;
import dev.jbaby.shadwick.components.form.SwDateField;
import dev.jbaby.shadwick.components.form.SwTextField;

/// The fields of this component's forms. They check what the entities check, to tell the
/// user at the field what is wrong.
final class Fields {

	private Fields() {
	}

	/// A text that is needed, labelled with the text of its id.
	static SwTextField<String> text(String id, IModel<String> model, int longest, Component page) {
		return new SwTextField<>(id, new StringResourceModel(id, page), model).setRequired(true)
			.addValidator(entered -> {
				var text = entered.getValue().strip();
				if (text.isEmpty()) {
					entered.error(new ValidationError().addKey("Required"));
				}
				else if (text.length() > longest) {
					entered
						.error(new ValidationError().addKey("StringValidator.maximum").setVariable("maximum", longest));
				}
			});
	}

	/// A date that is needed, labelled with the text of its id.
	static SwDateField date(String id, IModel<LocalDate> model, Component page) {
		return new SwDateField(id, new StringResourceModel(id, page), model).setRequired(true);
	}

	/// The button that records what was entered, once: a second click while the first is
	/// on its way doesn't count.
	static SwSubmitButton save(Component page, SerializableConsumer<AjaxRequestTarget> save) {
		return new SwSubmitButton("save", new StringResourceModel("save", page)) {
			@Override
			protected void updateAjaxAttributes(AjaxRequestAttributes attributes) {
				super.updateAjaxAttributes(attributes);
				attributes.setChannel(new AjaxChannel("save", AjaxChannel.Type.ACTIVE));
			}

			@Override
			protected void onSubmit(AjaxRequestTarget target) {
				save.accept(target);
			}
		};
	}

	/// Refuses what is not allowed, and says so with a text of the page.
	static <T> IValidator<T> only(SerializablePredicate<T> allowed, String otherwise) {
		return entered -> {
			if (!allowed.test(entered.getValue())) {
				entered.error(new ValidationError().addKey(otherwise));
			}
		};
	}

}
