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
- none

## Success measures
- none

## Out of scope
- none

## Decisions
- none

## Open issues
- Is the carving right? The alternative is a `visits` capability of its own. Today a visit only exists inside its pet, is shown only on the owner's page, and doesn't say which veterinarian it is with. Suggested: two capabilities, until visits get a veterinarian or a calendar.
- Who may use the system? Today there is no sign-in: anybody who reaches it can read and change every owner, and can also open the technical pages that show how it runs. Suggested: decide before real data goes in; for a sample, leave it open but close the technical pages.
- Is the mission above right? No document states one: it is put together from what the pages do, and the application calls itself "a Spring Framework demonstration".
- Which languages does it need? Today the labels come in ten languages, but a user can only switch by adding to the address, and the messages after saving are always English. Suggested: English and German, with a visible switch.
- Should the menu entry that causes an error on purpose stay? Suggested: no, it demonstrates the framework and does nothing for the clinic.
