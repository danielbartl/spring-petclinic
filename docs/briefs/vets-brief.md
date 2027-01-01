> Recovered from the code, not confirmed: remove this line once someone who knows the business has read the brief.

## Capability
- name: `vets`
- kind: new
- goal: a user finds out which veterinarians work at the clinic and what they specialise in
- responsibility: show every veterinarian of the clinic with their specialties

## Actors
- primary: a user
- primary: another program that reads the list; which one is not known

## Main scenario
1. `list-vets` — the user asks for the veterinarians, optionally for a certain page.
2. The system returns the veterinarians, each with first name, last name and their specialties in alphabetical order; five to a page, with links to the other pages; by last name, then first name. A new or changed veterinarian appears at once.
3. `export-vets` — another program asks for the veterinarians.
4. The system returns all of them at once, with the same details and as up to date as the page; when there are none, an empty list.

## Inputs
- page: a number; optional, the first page if absent; invalid when: it is not a number

## Extensions
- 1a. the page doesn't exist -> show the first page
- 2a. a veterinarian has no specialty -> show "none" in place of the specialties

## Lifecycle
- none

## Entities
- Veterinarian, Specialty

## Out of scope
- adding and changing veterinarians and their specialties — nobody can today either; they come with the database

## Decisions
- record: a new or changed veterinarian appears at once _(rejected: a list that stays as it was until a restart, as today)_
- record: by last name, then first name _(rejected: whatever order the database returns, as today)_
- record: the list for other programs stays as it is until someone knows whether it is read _(rejected: dropping it now)_

## Open issues
- none
