> Recovered from the code, not confirmed: remove this line once someone who knows the business has read the brief.

## Capability
- name: `owners`
- kind: new
- goal: a user keeps the clinic's owners, their pets and the pets' visits up to date
- responsibility: find an owner by last name, show everything known about them in one place, record new and changed owners and pets, and book and cancel visits

## Actors
- primary: a user

## Main scenario
1. `find-owners` — the user asks for owners by the beginning of their last name, in upper or lower case, or for all of them.
2. The system returns the matching owners, each with name, address, city, telephone and the names of their pets; five to a page, with links to the other pages that keep the search; by last name, then first name.
3. `show-owner` — the user opens an owner.
4. The system returns the owner's name, address, city and telephone, and their pets by name, each with birth date, type and its visits by date, with cancelled ones marked as cancelled.
5. `register-owner` — the user registers a new owner with their details.
6. The system records the owner and shows them.
7. `change-owner` — the user changes an owner's details.
8. The system records the change and shows the owner.
9. `add-pet` — the user adds a pet to an owner; no type is chosen beforehand.
10. The system records the pet and shows its owner.
11. `change-pet` — the user changes a pet's name, birth date or type.
12. The system records the change and shows the pet's owner.
13. `book-visit` — the user books a visit for a pet; the form shows the pet and its visits so far, and suggests tomorrow.
14. The system records the visit and shows the pet's owner.
15. `cancel-visit` — the user cancels a visit of a pet.
16. The system keeps the visit, marked as cancelled, and shows the pet's owner.

## Inputs
- last name to search for: free text; optional; spaces around it are ignored; never invalid
- page: a number; optional, the first page if absent; invalid when: it is not a number
- spaces around a name, an address, a city, a telephone or a description are removed before anything is checked or recorded
- owner: first name, last name, address, city, telephone; required: all; invalid when: a part is blank, a name is longer than 30 characters, the address is longer than 255, the city is longer than 80, or the telephone is anything but ten digits
- pet: name, birth date, type; required: all; invalid when: the name is blank or longer than 30 characters, the birth date is missing, not a date or after today, or the type is missing or not one the clinic knows
- visit: date, description; required: both; invalid when: the description is blank or longer than 255 characters, or the date is missing, not a date or before today

## Extensions
- 1a. nothing to search for is given -> return all owners
- 1b. no owner matches -> say that none was found and let the user search again
- 1c. exactly one owner matches -> show that owner at once
- 1d. the page doesn't exist -> show the first page of the same search
- 5a. an owner with the same first name, last name and telephone exists -> warn the user, who can still register the new one
- 9a. the owner already has a pet of that name, in upper or lower case -> refuse it and say the name is in use
- 9b. another owner has a pet of that name -> record it
- 11a. the owner already has another pet of that name, in upper or lower case -> refuse the change and say the name is in use
- 13a. the pet already has the same visit on that day -> record it again
- 15a. the day of the visit is past, or the visit is already cancelled -> refuse it and say why
- *a. the owner or the pet doesn't exist, or the pet belongs to another owner -> say that it was not found; nothing is recorded
- *b. two users add something to the same owner at the same moment -> keep both; of two pets with the same name, refuse the second as in 9a

## Lifecycle
- a visit is booked, and may be cancelled up to and including its day; a cancelled visit stays cancelled and stays in the list

## Entities
- Owner, Pet, Visit, PetType

## Out of scope
- removing owners and pets, and changing a booked visit — later

## Decisions
- record: a visit always has a date, from today on _(rejected: no date, and only from tomorrow on, as today; recording visits of the past)_
- record: the user must choose the pet's type, when changing a pet too _(rejected: "bird" chosen beforehand, as today)_
- record: upper and lower case don't matter when searching _(rejected: leaving it to the database, as today)_
- record: the same owner and the same visit may be recorded twice, with a warning for the owner _(rejected: refusing them; no warning, as today)_
- record: spaces around what the user enters don't count _(rejected: keeping them, as today)_
- record: owners by last name, then first name _(rejected: whatever order the database returns, as today)_
- record: visits can be cancelled, up to and including their day, and stay in the list, marked as cancelled _(rejected: no way to correct a visit, as today; removing a cancelled visit)_

## Open issues
- none
