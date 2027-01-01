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
package org.springframework.samples.petclinic.owners.entity;

/// What a user asked for conflicts with what is recorded already.
public class RefusedException extends IllegalStateException {

	public enum Reason {

		/// An owner with the same name and telephone exists. The user may insist.
		OWNER_KNOWN,

		/// The owner has a pet of that name.
		NAME_IN_USE,

		VISIT_PAST, VISIT_CANCELLED

	}

	private final Reason reason;

	public RefusedException(Reason reason) {
		super(reason.name());
		this.reason = reason;
	}

	public Reason reason() {
		return reason;
	}

}
