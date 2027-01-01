package org.springframework.samples.petclinic.owners;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

/// The clinic the tests start with: the types of pets it knows, and nobody yet. What no
/// operation can record, such as a visit that is past, the tests put in the database.
@TestConfiguration(proxyBeanMethods = false)
class ClinicOwners {

	/// One moment for the whole run, so that no test sees midnight pass.
	private static final Clock CLOCK = Clock.fixed(Instant.now(), ZoneId.systemDefault());

	static final LocalDate TODAY = LocalDate.now(CLOCK);

	private final JdbcTemplate jdbc;

	ClinicOwners(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	@Bean
	@Primary
	static Clock fixedClock() {
		return CLOCK;
	}

	void startEmpty() {
		jdbc.update("delete from visits");
		jdbc.update("delete from pets");
		jdbc.update("delete from owners");
		jdbc.update("delete from types");
		for (var type : new String[] { "snake", "cat", "dog" }) {
			jdbc.update("insert into types (name) values (?)", type);
		}
	}

	int idOfType(String name) {
		return jdbc.queryForObject("select id from types where name = ?", Integer.class, name);
	}

	/// A visit from before today, or without a date, as the old application recorded.
	void recordVisit(int petId, LocalDate date, String description) {
		jdbc.update("insert into visits (pet_id, visit_date, description) values (?, ?, ?)", petId, date, description);
	}

	/// As if the days since had gone by.
	void moveVisitsTo(LocalDate date) {
		jdbc.update("update visits set visit_date = ?", date);
	}

	void removeVisits() {
		jdbc.update("delete from visits");
	}

}
