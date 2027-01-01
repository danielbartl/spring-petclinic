# Evidence

Where the statements of the recovered briefs come from. Delete it when the last capability has moved.

- Read at commit `3be767b`. Java files are below `src/main/java/org/springframework/samples/petclinic/`,
  templates below `src/main/resources/templates/`, schemas below `src/main/resources/db/`.
- **decided**: an answer to an open issue, by whoever it names. Where it changes today's behaviour, the brief
  says what the system shall do, and this file what the old application does.
- **run**: tried on 2026-12-31 on the application started locally with throwaway databases: H2,
  PostgreSQL 19.0 and MySQL 26.10. All three answered alike unless the row says otherwise.
- **test**: an existing test asserts it. **code**: only read.

## Entry points

| Entry points | Goal | Capability |
|---|---|---|
| `GET /vets.html` | look up the veterinarians | `vets` |
| `GET /vets` | give the veterinarians to another program, as JSON or, when it asks for it, as XML | `vets` |
| `GET /owners/find`, `GET /owners`, `GET /owners/{id}` | find an owner and see everything about them | `owners` |
| `GET` and `POST /owners/new`, `/owners/{id}/edit` | keep the owners up to date | `owners` |
| `GET` and `POST /owners/{id}/pets/new`, `/owners/{id}/pets/{id}/edit` | keep their pets up to date | `owners` |
| `GET` and `POST /owners/{id}/pets/{id}/visits/new` | book a visit | `owners` |
| `GET /`, `GET /oups`, error page, static files, `/actuator/*` | none: technical | — |

## system

| Statement | Seen in | How |
|---|---|---|
| Mission | no document states it; page title `messages.properties`: "PetClinic :: a Spring Framework demonstration" | code; **decided: Daniel Bartl, 2027-01-01** |
| Two capabilities | a visit is reached only through its pet (`owner/Pet.java:59`), a pet only through its owner (`owner/Owner.java:70`); nothing links a visit to a veterinarian (`h2/schema.sql:58`) | code; **decided: Daniel Bartl, 2027-01-01** |
| Who may use it? | no security dependency or configuration; `application.properties` opens all technical pages: `/actuator/env` and `/actuator/beans` → 200 without signing in | code, run; **decided: Daniel Bartl, 2027-01-01; changes today's behaviour** |
| Which languages? | ten message files; switched with `?lang=` only (`system/WebConfiguration.java:61`); messages after saving in English in the code (`owner/OwnerController.java:85`) | code; German page: run; **decided: Daniel Bartl, 2027-01-01; changes today's behaviour** |
| The error on purpose | `system/CrashController.java:31`, menu entry `fragments/layout.html:57` | code, test; **decided: Daniel Bartl, 2027-01-01; changes today's behaviour** |

## vets

| Statement | Seen in | How |
|---|---|---|
| First name, last name, specialties in alphabetical order | `vets/vetList.html:18`, `vet/Vet.java` `getSpecialties` | code, run |
| Five to a page | `vet/VetController.java` `findPaginated` | code, run |
| All at once for another program | `vet/VetController.java:72` | code, test, run |
| An empty list when there are none | `vet/VetController.java:72` | code |
| The page is a number | `vet/VetController.java:45` | code, run: `?page=abc` → refused with an error |
| The page doesn't exist → first page | `vet/VetController.java` `showVetList` | code, test, run: `?page=9` |
| No specialty → "none" | `vets/vetList.html:21` | code, run: James Carter |
| How soon must a change appear? | `vet/VetRepository.java:45`, `:55`: cached, and nothing ever clears it | code, run (PostgreSQL): added a row to the database; the page not opened before showed it, the list for other programs, opened before, didn't; **decided: Daniel Bartl, 2027-01-01; changes today's behaviour** |
| Who maintains them? | no way in changes a veterinarian; `h2/data.sql` | code; **decided: Daniel Bartl, 2027-01-01** |
| Which order? | no `order by` in `vet/VetRepository.java`, no sort in `findPaginated` | code; **decided: Daniel Bartl, 2027-01-01; changes today's behaviour** |
| Does any program read the list? | no template links to `/vets` | code; **decided: Daniel Bartl, 2027-01-01** |

Requirements of `vets` that change today's behaviour, so that their tests have to be red against the old
code: R1.3 (order), R1.8 and R2.3 (at once), R3.2 (a switch on the page). All others have to be green.

## owners

| Statement | Seen in | How |
|---|---|---|
| Found by the beginning of the last name | `owner/OwnerRepository.java` `findByLastNameStartingWith` | code, test, run: "Davis" → 2, "avis" → none |
| Spaces around the search are ignored | `owner/OwnerController.java:103` | code, test, run |
| Five to a page; links keep the search | `owner/OwnerController.java:143`, `owners/ownersList.html:35` | code, test |
| The page is a number | `owner/OwnerController.java:95` | code, run: `?page=abc` → refused with an error |
| Pets by name, visits by date | `owner/Owner.java:69`, `owner/Pet.java:58` | code, run |
| Owner: all required, names ≤ 30, address ≤ 255, city ≤ 80, ten digits | `owner/Owner.java:53`–`:64`, `model/Person.java:32`, `:37`; schema agrees on H2 and MySQL, PostgreSQL has no lengths | code, test (address, city, telephone), run (all blank, 31 characters, "012 345 6789", "+431234567") |
| Pet: name required, ≤ 30 | `owner/PetValidator.java:43`, `:46` | code, test, run |
| Pet: birth date required, not after today | `owner/PetValidator.java:56`, `owner/PetController.java:116`, `:159` | code, test, run: today → recorded, tomorrow → refused |
| Pet: type required when adding, and known | `owner/PetValidator.java:51`, `owner/PetTypeFormatter.java:59` | code, test, run |
| Visit: description required, ≤ 255 | `owner/Visit.java:43`, `:44` | code, test, run |
| Visit: date after today | `owner/VisitController.java:100` | code, test, run |
| The form suggests tomorrow | `owner/Visit.java:51` | code |
| Nothing to search for → all | `owner/OwnerController.java:100` | code, test, run |
| No match → say so | `owner/OwnerController.java:118` | code, test, run |
| One match → show the owner | `owner/OwnerController.java:122` | code, test, run: "Franklin" |
| The page doesn't exist → first page | `owner/OwnerController.java:108` | code, test, run |
| Same pet name for one owner → refused, whatever the case | `owner/PetController.java:111`, `:153`, `owner/Owner.java:150`, `h2/schema.sql:55`, `postgres/schema.sql:45` | code, test, run: "Rex", then "REX" |
| Same pet name for another owner → recorded | unique per owner in the schema | code, test, run |
| Two people at the same moment | the whole owner is written back with the pets it had when it was read: `owner/PetController.java:126`, `owner/VisitController.java:109` | run: 10 times two different pets at once for one owner, 20 confirmed; shown 19 (H2), 19 (PostgreSQL), 20 (MySQL). The same with visits: 18, 20, 18. The lost rows are in the database without an owner or pet. With the same pet name, two of six were often confirmed, and MySQL showed the error page instead of "in use" (its schema doesn't name the constraint that `owner/PetController.java:204` looks for); **decided: Daniel Bartl, 2027-01-01; changes today's behaviour** |
| May a visit have no date? | `owner/VisitController.java:100` checks the date only if there is one | code, run: recorded, listed first on H2 and MySQL, last on PostgreSQL; **decided: Daniel Bartl, 2027-01-01; changes today's behaviour** |
| A pet changed without a type | `owner/PetValidator.java:51` checks new pets only; the schema refuses it (`h2/schema.sql:50`) | code, run: error page; **decided: Daniel Bartl, 2027-01-01; changes today's behaviour** |
| Must the user choose the type? | `fragments/selectField.html:14` has no empty entry | code, run: first entry is "bird"; **decided: Daniel Bartl, 2027-01-01; changes today's behaviour** |
| Can a mistake be corrected? | no way in removes anything or changes a visit | code; **decided: Daniel Bartl, 2027-01-01; changes today's behaviour** |
| Today or afterwards? | `owner/VisitController.java:100`, message "Visit date must be in the future" | code, test, run; **decided: Daniel Bartl, 2027-01-01; changes today's behaviour** |
| Does case matter when searching? | `h2/schema.sql:39` ignores case, `postgres/schema.sql:29` doesn't | run: "davis" → 2 on H2 and MySQL, none on PostgreSQL; **decided: Daniel Bartl, 2027-01-01; changes today's behaviour** |
| The same thing twice? | no check | run: the same owner and the same visit recorded twice; **decided: Daniel Bartl, 2027-01-01; changes today's behaviour** |
| Do spaces around a name count? | nothing removes them | run: "Rex" and "Rex " for one owner; owner "  Lead "; **decided: Daniel Bartl, 2027-01-01; changes today's behaviour** |
| Which order? | no sort in `owner/OwnerController.java:145` | code, run: George Franklin was first, and gone from the first page after a change on PostgreSQL; **decided: Daniel Bartl, 2027-01-01; changes today's behaviour** |
| Doesn't exist, or belongs to another owner | `owner/OwnerController.java:68`, `:183`, `owner/VisitController.java:72` | code, run: error page; **decided: Daniel Bartl, 2027-01-01; changes today's behaviour** |
| What does cancelling do, and until when? | follows from the decision that visits can be cancelled; the old application has nothing like it | **decided: Daniel Bartl, 2027-01-01; new** |

Requirements of `owners` that change today's behaviour or are new, so that their tests have to be red against
the old code. All others have to be green.

| Requirement | Today |
|---|---|
| R1.1 (upper or lower case) | red on PostgreSQL only; H2 and MySQL ignore case already |
| R1.6 (order) | whatever order the database returns |
| R2.4, R8.1 to R8.5 (cancelling) | doesn't exist |
| R2.5 (no date: last) | first on H2 and MySQL, last on PostgreSQL |
| R3.2, R4.2, R5.4, R6.2, R7.4 (spaces) | recorded as entered |
| R3.8, R3.9 (warning) | recorded without one |
| R5.3 (no type beforehand) | "bird" is chosen |
| R6.3 (no type when changing) | error page; the rest of R6.3 is green |
| R7.6 (no date), R7.8 (today) | no date is recorded, today is refused; the rest of R7.6 is green |
| R9.1 to R9.3 (not found) | error page; nothing is recorded |
| R9.4, R9.6 (both are kept) | tried 10 times each: one of two visits is lost every time, one of two pets sometimes, a pet or visit added during a change of the details nearly every time |
| R9.5 (same name at once) | both are sometimes confirmed, or the error page on MySQL |
| R10.2, R10.3 (language) | only through the address, and messages after saving always in English |

Not in the brief, added with the spec: R2.5, R8.5, R9.6, D6, a visit of another pet in R9.3, and that upper and
lower case don't matter in R3.8.
