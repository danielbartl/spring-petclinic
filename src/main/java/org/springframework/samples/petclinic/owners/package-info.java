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
/// # Owners
/// > Keep the clinic's owners, their pets and the pets' visits up to date.
///
/// ## Operations
/// - `find-owners`: find owners by the beginning of their last name, page by
///   page (`Owners.find`)
/// - `show-owner`: show everything known about one owner, with pets and visits
///   (`Owners.owner`)
/// - `register-owner`: record a new owner (`Owners.register`)
/// - `change-owner`: change an owner's details (`Owners.change`)
/// - `list-pet-types`: offer the types a pet can have (`Owners.petTypes`)
/// - `add-pet`: record a new pet of an owner (`Owners.addPet`)
/// - `change-pet`: change a pet's name, birth date or type
///   (`Owners.changePet`)
/// - `book-visit`: book a visit for a pet (`Owners.bookVisit`)
/// - `cancel-visit`: cancel a booked visit (`Owners.cancelVisit`)
///
/// ## Requirements
/// ### R1: Find owners
/// - R1.1 — When a user searches for a last name, the component shall return
///   the owners whose last name begins with it, in upper or lower case.
/// - R1.2 — If a user searches for nothing, then the component shall return
///   all owners.
/// - R1.3 — When a user searches, the component shall ignore spaces around the
///   last name.
/// - R1.4 — The component shall return each owner found with name, address,
///   city, telephone and the names of their pets.
/// - R1.5 — When a user asks for a page of the owners found, the component
///   shall return at most five.
/// - R1.6 — The component shall list the owners found by last name, then by
///   first name.
/// - R1.7 — When a user opens another page, the component shall keep the
///   search.
/// - R1.8 — If the page a user asks for doesn't exist, then the component
///   shall return the first page of the same search.
/// - R1.9 — If the page a user asks for is not a number, then the component
///   shall refuse the request.
/// - R1.10 — If no owner matches, then the component shall say that none was
///   found and let the user search again.
/// - R1.11 — If exactly one owner matches, then the component shall show that
///   owner at once.
///
/// ### R2: Show an owner
/// - R2.1 — When a user opens an owner, the component shall return the owner's
///   name, address, city and telephone.
/// - R2.2 — When a user opens an owner, the component shall return their pets
///   by name, each with birth date and type.
/// - R2.3 — When a user opens an owner, the component shall return each pet's
///   visits by date, each with date and description.
/// - R2.4 — The component shall mark a cancelled visit as cancelled.
/// - R2.5 — If a visit has no date, then the component shall list it after the
///   others.
///   _(why: the old application recorded visits without one)_
///
/// ### R3: Register an owner
/// - R3.1 — When a user registers an owner with first name, last name,
///   address, city and telephone, the component shall record the owner.
/// - R3.2 — The component shall remove spaces around each detail before it
///   checks and records it.
/// - R3.3 — If a detail is blank, then the component shall refuse the owner.
/// - R3.4 — If the first or last name is longer than 30 characters, then the
///   component shall refuse the owner.
/// - R3.5 — If the address is longer than 255 characters, then the component
///   shall refuse the owner.
/// - R3.6 — If the city is longer than 80 characters, then the component shall
///   refuse the owner.
/// - R3.7 — If the telephone is anything but ten digits, then the component
///   shall refuse the owner.
/// - R3.8 — If an owner with the same first name, last name and telephone
///   exists, in upper or lower case, then the component shall warn the user
///   before it records the new one.
/// - R3.9 — When a user registers the owner in spite of the warning, the
///   component shall record the owner.
///
/// ### R4: Change an owner
/// - R4.1 — When a user changes an owner's details, the component shall record
///   the change.
/// - R4.2 — The component shall remove spaces around each changed detail
///   before it checks and records it.
/// - R4.3 — If a changed detail breaks one of R3.3 to R3.7, then the component
///   shall refuse the change.
///
/// ### R5: Add a pet
/// - R5.1 — When a user adds a pet with name, birth date and type to an owner,
///   the component shall record the pet.
/// - R5.2 — When a user adds or changes a pet, the component shall offer every
///   type the clinic knows, by name.
/// - R5.3 — When a user starts to add a pet, the component shall leave the
///   type for the user to choose.
/// - R5.4 — The component shall remove spaces around the name before it checks
///   and records it.
/// - R5.5 — If the name is blank or longer than 30 characters, then the
///   component shall refuse the pet.
/// - R5.6 — If the birth date is missing, not a date or after today, then the
///   component shall refuse the pet.
/// - R5.7 — If the type is missing or not one the clinic knows, then the
///   component shall refuse the pet.
/// - R5.8 — If the owner already has a pet of that name, in upper or lower
///   case, then the component shall refuse the pet and say that the name is in
///   use.
/// - R5.9 — When only another owner has a pet of that name, the component
///   shall record the pet.
///
/// ### R6: Change a pet
/// - R6.1 — When a user changes a pet's name, birth date or type, the
///   component shall record the change.
/// - R6.2 — The component shall remove spaces around the changed name before
///   it checks and records it.
/// - R6.3 — If a change breaks one of R5.5 to R5.7, then the component shall
///   refuse it.
/// - R6.4 — If the owner has another pet of the changed name, in upper or
///   lower case, then the component shall refuse the change and say that the
///   name is in use.
///
/// ### R7: Book a visit
/// - R7.1 — When a user books a visit with date and description for a pet, the
///   component shall record the visit.
/// - R7.2 — When a user starts to book a visit, the component shall show the
///   pet and its visits so far.
/// - R7.3 — When a user starts to book a visit, the component shall suggest
///   tomorrow as its date.
/// - R7.4 — The component shall remove spaces around the description before it
///   checks and records it.
/// - R7.5 — If the description is blank or longer than 255 characters, then
///   the component shall refuse the visit.
/// - R7.6 — If the date is missing, not a date or before today, then the
///   component shall refuse the visit.
/// - R7.7 — When the pet already has the same visit on that day, the component
///   shall record the visit again.
/// - R7.8 — When a user books a visit for today, the component shall record the
///   visit.
///
/// ### R8: Cancel a visit
/// - R8.1 — When a user cancels a visit before or on its day, the component
///   shall record it as cancelled.
/// - R8.2 — The component shall keep a cancelled visit among the pet's visits.
/// - R8.3 — If the day of the visit is past, then the component shall refuse
///   to cancel it and say why.
/// - R8.4 — If the visit is already cancelled, then the component shall refuse
///   to cancel it and say why.
/// - R8.5 — When a user cancels a visit without a date, the component shall
///   record it as cancelled.
///   _(why: it is a mistake of the old application, and cancelling is the only
///   way to correct a visit)_
///
/// ### R9: Keep the records together
/// - R9.1 — If the owner doesn't exist, then the component shall say that it
///   was not found and record nothing.
/// - R9.2 — If the pet doesn't exist or belongs to another owner, then the
///   component shall say that it was not found and record nothing.
/// - R9.3 — If the visit doesn't exist or belongs to another pet, then the
///   component shall say that it was not found and record nothing.
/// - R9.4 — When two users add pets or visits to the same owner at the same
///   moment, the component shall keep both.
/// - R9.5 — If two users give two pets of the same owner the same name at the
///   same moment, then the component shall refuse the second as in R5.8.
/// - R9.6 — When a user changes an owner's details while another user adds a
///   pet or a visit, the component shall keep both.
/// - R9.7 — When something was recorded, the component shall show the owner it
///   belongs to and say what was recorded.
///
/// ### R10: Speak the user's language
/// - R10.1 — While a user has not chosen a language, the component shall show
///   its texts in English.
/// - R10.2 — When a user chooses English or German, the component shall show
///   its texts in that language.
/// - R10.3 — When the component refuses, warns or says what was recorded, it
///   shall do so in the user's language.
///
/// ## Events
/// - publishes nothing
/// - listens to nothing
///
/// ## Entities
/// - `Owner`: a person who brings pets to the clinic, with name, address, city
///   and telephone
/// - `Pet`: an animal of exactly one owner, with name, birth date and type
/// - `Visit`: an appointment of one pet, with date and description, booked or
///   cancelled
/// - `PetType`: what kind of animal a pet can be, by its name
///
/// ## Out of scope
/// - removing owners and pets, and changing a booked visit: later
/// - which veterinarian sees the pet: a visit has none yet
/// - adding, changing and translating the types of pets: they come with the
///   database
///
/// ## Decisions
/// - D1 — a visit has a date from today on (not none, and not only from
///   tomorrow on, because a pet may have to come today)
/// - D2 — the user chooses the type of a pet (not "bird" beforehand, because a
///   wrong type is then recorded unnoticed)
/// - D3 — upper and lower case don't matter in a search (not left to the
///   database, because the same search then finds different owners)
/// - D4 — the same owner and the same visit may be recorded twice, with a
///   warning for the owner (not refused, because two people can share a name
///   and a telephone)
/// - D5 — a cancelled visit stays in the list (not removed, so that everybody
///   sees what was planned)
/// - D6 — when two users change the same details at the same moment, the last
///   change counts (not a refusal, because it is rare and plain to see)
@ApplicationModule(displayName = "Owners", allowedDependencies = "shell :: layout")
package org.springframework.samples.petclinic.owners;

import org.springframework.modulith.ApplicationModule;
