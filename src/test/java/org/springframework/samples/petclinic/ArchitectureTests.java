package org.springframework.samples.petclinic;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;

import dev.jbaby.fullstack4j.springboot.test.Fullstack4jRules;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

class ArchitectureTests {

	/// The old application, until its code has moved into business components.
	/// This list only gets shorter: no new package goes in, and one that is
	/// empty goes out.
	static final String[] NOT_MOVED_YET = { "org.springframework.samples.petclinic.model..",
			"org.springframework.samples.petclinic.owner..", "org.springframework.samples.petclinic.system..",
			"org.springframework.samples.petclinic.vet.." };

	ApplicationModules modules = ApplicationModules.of(PetClinicApplication.class, resideInAnyPackage(NOT_MOVED_YET));

	@Test
	void componentsUseOnlyWhatOthersExpose() {
		// fails on cycles and on any use of a type another component
		// doesn't expose as a named interface, from the root too
		modules.verify();
	}

	@Test
	void followsTheFullstack4jRules() {
		// the BCE shape verify() leaves alone: component names, boundary,
		// control and entity, where transactions and entities live, what
		// pages keep, how events travel, and no @Disabled tests
		Fullstack4jRules.builder(PetClinicApplication.class).excludeClasses(NOT_MOVED_YET).build().checkAll();
	}

	@Test
	void documentsTheArchitecture() {
		new Documenter(modules).writeDocumentation();
	}

}
