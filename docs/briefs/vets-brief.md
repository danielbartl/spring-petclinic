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
2. The system returns the veterinarians, each with first name, last name and their specialties in alphabetical order; five to a page, with links to the other pages; no order among the veterinarians is promised.
3. `export-vets` — another program asks for the veterinarians.
4. The system returns all of them at once, with the same details; when there are none, an empty list.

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
- none

## Decisions
- none

## Open issues
- How soon must a new or changed veterinarian appear? Today a list that was opened once stays as it was until the application restarts, and the page and the list for other programs can then disagree. Suggested: at once.
- Who maintains the veterinarians and their specialties? Today nobody can in the application; they come with the database. Suggested: leave it out of scope for now.
- In which order should they be listed? Today it is whatever the database returns. Suggested: by last name, then first name.
- Does any program still read the list for other programs? Nothing in the application does. Suggested: keep it unchanged until someone knows.
