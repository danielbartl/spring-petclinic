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
/// # Vets
/// > Show every veterinarian of the clinic with their specialties.
///
/// ## Operations
/// - `list-vets`: show the veterinarians, page by page (`Vets.page`)
/// - `export-vets`: give all veterinarians to another program (`Vets.all`)
///
/// ## Requirements
/// ### R1: List the veterinarians
/// - R1.1 — When a user asks for the veterinarians, the component shall
///   return each with first name, last name and specialties.
/// - R1.2 — When a user asks for a page of the veterinarians, the component
///   shall return at most five.
/// - R1.3 — The component shall list the veterinarians by last name, then by
///   first name.
/// - R1.4 — The component shall list a veterinarian's specialties in
///   alphabetical order.
/// - R1.5 — If a veterinarian has no specialty, then the component shall show
///   "none" in place of the specialties.
/// - R1.6 — If the page a user asks for doesn't exist, then the component
///   shall return the first page.
/// - R1.7 — If the page a user asks for is not a number, then the component
///   shall refuse the request.
/// - R1.8 — When a veterinarian was added or changed, the component shall
///   show it the next time the veterinarians are listed.
///
/// ### R2: Export the veterinarians
/// - R2.1 — When another program asks for the veterinarians, the component
///   shall return all of them at once, each with first name, last name and
///   specialties.
/// - R2.2 — If there are no veterinarians, then the component shall return an
///   empty list.
/// - R2.3 — When a veterinarian was added or changed, the component shall
///   include it in the next export.
///
/// ### R3: Show the list in the user's language
/// - R3.1 — While a user has not chosen a language, the component shall show
///   its texts in English.
/// - R3.2 — When a user chooses English or German, the component shall show
///   its texts in that language.
///
/// ## Events
/// - publishes nothing
/// - listens to nothing
///
/// ## Entities
/// - `Vet`: a veterinarian with first name, last name and specialties
/// - `Specialty`: what a veterinarian can specialise in, by its name
///
/// ## Out of scope
/// - adding and changing veterinarians and their specialties: they come with
///   the database
/// - translating the names of the specialties
///
/// ## Decisions
/// - D1 — a new or changed veterinarian appears at once (not only after a
///   restart, because the list and the export could then disagree)
/// - D2 — the export keeps its address and its format (not dropped, because
///   nobody knows whether another program reads it)
@ApplicationModule(displayName = "Vets", allowedDependencies = "shell :: layout")
package org.springframework.samples.petclinic.vets;

import org.springframework.modulith.ApplicationModule;
