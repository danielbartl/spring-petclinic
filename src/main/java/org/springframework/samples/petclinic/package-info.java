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
/// # PetClinic
/// > Keep a veterinary clinic's records of its pet owners, their pets and
/// > visits, and show who its veterinarians are.
///
/// ## Components
/// - `owners`: keep the records of owners, their pets and the visits, and find
///   them again; uses the layout of `shell`
/// - `vets`: show every veterinarian with their specialties; uses the layout of
///   `shell`
/// - `shell`: the layout every page shares, with the choice of language, and the
///   page that says what went wrong
/// - `StartPage`, in no component: welcomes the user and leads to the others
///
/// ## System invariants
/// - I1 — The system shall show every text a user reads in English or German,
///   as the user chooses: `vets` R3, `owners` R10
/// - I2 — If an address leads nowhere or something fails, then the system shall
///   say so on a page like every other, without showing how it runs
/// - I3 — If a user goes on with a page that was open for so long that the
///   system has forgotten it, then the system shall open the page again and say
///   that it didn't record what the user did last
///
/// ## Decisions
/// - D1 — two components, `vets` and `owners`, with visits inside `owners`
///   (not a component of their own, because a visit has no veterinarian and
///   no calendar yet)
/// - D2 — anybody who reaches the system may use it (not signing in, because
///   this is a sample without real data), but the technical pages that show
///   how it runs are closed, all but `/actuator/health`, which only says
///   whether it runs
/// - D3 — English and German, with a switch on every page (not the ten
///   languages of the old application, which only its address could switch)
///
/// ## Stack
/// - fullstack4j · JPA · Shadwick · base package
///   `org.springframework.samples.petclinic`
package org.springframework.samples.petclinic;
