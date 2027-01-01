> Recovered from the code, not confirmed: remove this line once someone who knows the business has read the brief.

## System
- name: `petclinic`
- mission: keep a veterinary clinic's records of its pet owners, their pets and visits, and show who its veterinarians are
- vision: none

## Actors
- primary: a user — registers owners and their pets, books visits, and looks up the clinic's veterinarians

## Capabilities
1. `vets` — new — a user finds out which veterinarians work at the clinic and what they specialise in; the system promises the complete, current list. _(first: it only shows data and nothing else depends on it, so it brings in the new pages at the lowest risk)_
2. `owners` — new — a user keeps the owners, their pets and the pets' visits up to date; the system promises to find an owner by last name and to show everything known about them in one place.

## Interactions
- none known yet

## Language
- Owner — a person who brings pets to the clinic; owned by `owners`
- Pet — an animal that belongs to exactly one owner; owned by `owners`
- Visit — an appointment of one pet, on a day, for a described reason; owned by `owners`
- Veterinarian — a person who treats pets at the clinic; owned by `vets`

## Invariants
- Every text a user reads, messages after saving included, is available in English and German, and the user can switch between them on every page.

## Success measures
- none

## Out of scope
- signing in and roles — this is a sample without real data; decide before real data goes in
- the menu entry that causes an error on purpose — it demonstrates the framework and does nothing for the clinic

## Decisions
- record: two capabilities, `vets` and `owners`, with visits inside `owners` _(rejected: a `visits` capability of its own, until visits get a veterinarian or a calendar)_
- record: anybody who reaches the system may use it, but the technical pages that show how it runs are closed _(rejected: leaving them open, as today)_
- record: English and German, with a visible switch _(rejected: the ten languages of today, which a user can only reach through the address)_

## Open issues
- Is the mission above right? No document states one: it is put together from what the pages do, and the application calls itself "a Spring Framework demonstration".
