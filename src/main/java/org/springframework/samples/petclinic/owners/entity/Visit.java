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

import java.time.LocalDate;

import org.springframework.samples.petclinic.owners.entity.RefusedException.Reason;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/// An appointment of one pet, booked or cancelled.
///
/// @author Ken Krebs
/// @author Dave Syer
@Entity
@Table(name = "visits")
public class Visit {

	public static final int DESCRIPTION_LENGTH = 255;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "visit_date")
	private LocalDate date;

	private String description;

	private boolean cancelled;

	protected Visit() {
	}

	static Visit book(LocalDate date, String description, LocalDate today) {
		if (date == null || date.isBefore(today)) {
			throw new IllegalArgumentException("a visit needs a date from today on");
		}
		var visit = new Visit();
		visit.date = date;
		visit.description = Text.checked(Text.strip(description), DESCRIPTION_LENGTH, "the description");
		return visit;
	}

	void cancel(LocalDate today) {
		if (cancelled) {
			throw new RefusedException(Reason.VISIT_CANCELLED);
		}
		if (isPast(today)) {
			throw new RefusedException(Reason.VISIT_PAST);
		}
		cancelled = true;
	}

	public boolean canBeCancelled(LocalDate today) {
		return !cancelled && !isPast(today);
	}

	private boolean isPast(LocalDate today) {
		return date != null && date.isBefore(today);
	}

	public Integer id() {
		return id;
	}

	/// None for some visits the old application recorded.
	public LocalDate date() {
		return date;
	}

	public String description() {
		return description;
	}

	public boolean cancelled() {
		return cancelled;
	}

}
