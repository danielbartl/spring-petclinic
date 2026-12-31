> Recovered from the code, not confirmed: remove this line once someone who knows the business has read the brief.

## Capability
- name: `owners`
- kind: new
- goal: a user keeps the clinic's owners, their pets and the pets' visits up to date
- responsibility: find an owner by last name, show everything known about them in one place, and record new and changed owners and pets, and new visits

## Actors
- primary: a user

## Main scenario
1. `find-owners` — the user asks for owners by the beginning of their last name, or for all of them.
2. The system returns the matching owners, each with name, address, city, telephone and the names of their pets; five to a page, with links to the other pages that keep the search; no order is promised.
3. `show-owner` — the user opens an owner.
4. The system returns the owner's name, address, city and telephone, and their pets by name, each with birth date, type and its visits by date.
5. `register-owner` — the user registers a new owner with their details.
6. The system records the owner and shows them.
7. `change-owner` — the user changes an owner's details.
8. The system records the change and shows the owner.
9. `add-pet` — the user adds a pet to an owner.
10. The system records the pet and shows its owner.
11. `change-pet` — the user changes a pet's name, birth date or type.
12. The system records the change and shows the pet's owner.
13. `book-visit` — the user books a visit for a pet; the form shows the pet and its visits so far, and suggests tomorrow.
14. The system records the visit and shows the pet's owner.

## Inputs
- last name to search for: free text; optional; spaces around it are ignored; never invalid
- page: a number; optional, the first page if absent; invalid when: it is not a number
- owner: first name, last name, address, city, telephone; required: all; invalid when: a part is blank, a name is longer than 30 characters, the address is longer than 255, the city is longer than 80, or the telephone is anything but ten digits
- pet: name, birth date, type; required: all when adding; invalid when: the name is blank or longer than 30 characters, the birth date is missing, not a date or after today, or the type is not one the clinic knows
- visit: date, description; required: description; invalid when: the description is blank or longer than 255 characters, or the date is not a date or not after today

## Extensions
- 1a. nothing to search for is given -> return all owners
- 1b. no owner matches -> say that none was found and let the user search again
- 1c. exactly one owner matches -> show that owner at once
- 1d. the page doesn't exist -> show the first page of the same search
- 9a. the owner already has a pet of that name, in upper or lower case -> refuse it and say the name is in use
- 9b. another owner has a pet of that name -> record it
- 11a. the owner already has another pet of that name, in upper or lower case -> refuse the change and say the name is in use

## Lifecycle
- none

## Entities
- Owner, Pet, Visit, PetType

## Out of scope
- none

## Decisions
- none

## Open issues
- What if two people add something to the same owner at the same moment? Today both are told it was recorded, but sometimes one of the pets or visits is gone: it is still stored, but no longer belongs to anybody. Suggested: both are kept.
- May a visit have no date? Today it is accepted if the user clears the suggested date, and the list shows an empty date. Suggested: no, the date is required.
- What if a pet is changed and no type is given? Today the application fails; when adding a pet it says that the type is required. Suggested: the same as when adding.
- Must the user choose the pet's type? Today the form for a new pet has the first type, "bird", chosen beforehand, so a pet whose type nobody chose becomes a bird. Suggested: yes, start with no type chosen.
- Can a mistake be corrected? Today owners and pets can be changed but not removed, and a visit can neither be changed nor cancelled. Suggested: cancelling a visit; the rest later.
- Can a visit be recorded for today or afterwards, for example an emergency? Today only from tomorrow on. Suggested: today too.
- Do upper and lower case matter when searching? Today it depends on the database: on PostgreSQL "davis" doesn't find "Davis", on the other two it does. Suggested: no.
- May the same thing be recorded twice? Today the same owner can be registered again, and the same visit booked again for the same day. Suggested: accept both, but warn when an owner with the same name and telephone exists.
- Do spaces around a name or an address count? Today they are kept, so an owner can have two pets "Rex", one of them with a space at the end. Suggested: no, remove them.
- In which order should the owners be listed? Today it is whatever the database returns, and on PostgreSQL an owner moves to the end after a change. Suggested: by last name, then first name.
- What does the user see when an owner or a pet doesn't exist, or the pet belongs to another owner? Today the general error page. Suggested: say that it was not found.
