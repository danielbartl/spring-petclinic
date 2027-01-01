# PetClinic on Fullstack4j

[![Maven](https://github.com/danielbartl/spring-petclinic/actions/workflows/maven-build.yml/badge.svg?branch=fullstack4j-petclinic)](https://github.com/danielbartl/spring-petclinic/actions/workflows/maven-build.yml) [![Gradle](https://github.com/danielbartl/spring-petclinic/actions/workflows/gradle-build.yml/badge.svg?branch=fullstack4j-petclinic)](https://github.com/danielbartl/spring-petclinic/actions/workflows/gradle-build.yml)

The [Spring PetClinic](https://github.com/spring-projects/spring-petclinic), moved from Spring MVC and Thymeleaf to
[Fullstack4j](https://fullstack4j.dev): pages in Java with [Apache Wicket](https://wicket.apache.org) and
[Shadwick](https://shadwick.dev), business components with
[Spring Modulith](https://spring.io/projects/spring-modulith). It is a sample of how an existing application makes
this move, one capability at a time.

| Before: Spring MVC and Thymeleaf | Now: Wicket and Shadwick |
|---|---|
| ![An owner in the original PetClinic](site/before/owner.png) | ![The same owner in this version](docs/owner.png) |

**[The website](https://danielbartl.github.io/spring-petclinic/)** shows what changed for a user and in the code, how
the move went step by step, and the system document with every requirement and its proof.

| Branch | What it holds |
|---|---|
| `fullstack4j-petclinic` | this version |
| `main` | the original, kept in step with the repository it was forked from |

## Run it

You need a JDK 25 or newer.

```bash
git clone -b fullstack4j-petclinic https://github.com/danielbartl/spring-petclinic.git
cd spring-petclinic
./mvnw spring-boot:run      # or: ./gradlew bootRun
```

Then open <http://localhost:8080>. The pages are in English and German, with a switch on every page.

What you enter is gone when the application stops, because it uses an H2 database in memory. To keep it, use MySQL or
PostgreSQL:

```bash
docker compose up -d postgres      # or: mysql
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres      # or: mysql
```

For a database elsewhere, set `POSTGRES_URL`, `POSTGRES_USER` and `POSTGRES_PASS`, or `MYSQL_URL`, `MYSQL_USER` and
`MYSQL_PASS`.

[Flyway](https://github.com/flyway/flyway) creates the tables and fills them with sample data, from
`src/main/resources/db/migration`. A MySQL or PostgreSQL database that the original PetClinic created keeps its data
and only gets what is new.

Besides the pages there are two addresses for programs: `/vets` lists the veterinarians as JSON or XML, and
`/actuator/health` tells whether the application is up.

## Find your way around

Each business component is a package under
[`org.springframework.samples.petclinic`](src/main/java/org/springframework/samples/petclinic). Its `package-info.java`
says what it does, for `owners` and `vets` in numbered requirements. What holds for the whole system is in the
[`package-info.java`](src/main/java/org/springframework/samples/petclinic/package-info.java) above them.

| Package | What it does |
|---|---|
| [`owners`](src/main/java/org/springframework/samples/petclinic/owners/package-info.java) | keeps the records of owners, their pets and the visits |
| [`vets`](src/main/java/org/springframework/samples/petclinic/vets/package-info.java) | shows the veterinarians and their specialties |
| [`shell`](src/main/java/org/springframework/samples/petclinic/shell/package-info.java) | the layout every page shares, and the page that says what went wrong |

Inside a component, `boundary` holds its pages and what they call, and `entity` its data and rules. A page's markup and
texts are in the same package under `src/main/resources`. No styles need compiling.

The [briefs](docs/briefs) say what the system and each component are for. They were recovered from the old code before
anything was moved.

## Change it

```bash
./mvnw verify      # or: ./gradlew build
```

This runs all tests, checks the boundaries between the components, and checks that every requirement has a test that
carries its number. The tests on MySQL and PostgreSQL need Docker and are skipped without it.

- **A new rule** starts in the component's `package-info.java`, then gets its test, then the code.
- **To see why a page fails,** start the application with
  `./mvnw spring-boot:run -Dspring-boot.run.arguments=--wicket.configuration=development`. Otherwise it shows no stack
  trace.
- **From an IDE,** run `PetClinicApplication`. Three classes among the tests have a `main` method too:
  `PetClinicIntegrationTests` starts it on H2 with the developer tools, and `MysqlTestApplication` and
  `PostgresIntegrationTests` start it with the database it needs, in Docker.

The system document is written by the build. [`site`](site/README.md) says how to create it and the website.

## Build a container image

```bash
./mvnw spring-boot:build-image
docker run -p 8080:8080 spring-petclinic:4.0.0-SNAPSHOT
```

## Credits and license

The PetClinic belongs to its [authors](https://github.com/spring-projects/spring-petclinic/graphs/contributors). This
version is not connected with the Spring team, so please don't report its problems to them. Like the original, it is
released under version 2.0 of the [Apache License](LICENSE.txt).
