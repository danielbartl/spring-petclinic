package org.springframework.samples.petclinic.vets;

import org.springframework.boot.test.context.TestComponent;
import org.springframework.jdbc.core.JdbcTemplate;

/// The veterinarians in the database. No operation adds or changes them: they
/// come with the database, so the tests put them there too.
@TestComponent
class ClinicVets {

	private final JdbcTemplate jdbc;

	ClinicVets(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	void removeAll() {
		jdbc.update("delete from vet_specialties");
		jdbc.update("delete from specialties");
		jdbc.update("delete from vets");
	}

	void add(String firstName, String lastName, String... specialties) {
		jdbc.update("insert into vets (first_name, last_name) values (?, ?)", firstName, lastName);
		for (var specialty : specialties) {
			jdbc.update(
					"insert into specialties (name) select ? where not exists (select 1 from specialties where name = ?)",
					specialty, specialty);
			jdbc.update("""
					insert into vet_specialties (vet_id, specialty_id)
					select v.id, s.id from vets v, specialties s
					where v.first_name = ? and v.last_name = ? and s.name = ?""", firstName, lastName, specialty);
		}
	}

	int idOfVet(String lastName) {
		return jdbc.queryForObject("select id from vets where last_name = ?", Integer.class, lastName);
	}

	int idOfSpecialty(String name) {
		return jdbc.queryForObject("select id from specialties where name = ?", Integer.class, name);
	}

	void rename(String lastName, String newLastName) {
		jdbc.update("update vets set last_name = ? where last_name = ?", newLastName, lastName);
	}

}
