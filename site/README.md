# The website

`index.html` tells how the PetClinic moved to Fullstack4j. The system document next to it is
written by the build, with fresh screenshots. To see both:

```bash
# once: the browser that takes the screenshots
./mvnw exec:java -Dexec.classpathScope=test -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"

./mvnw verify -Dfullstack4j.docs
python3 site/build.py
```

Then open `target/site/index.html`. On `fullstack4j-petclinic`, `.github/workflows/pages.yml` publishes it.

The pictures in `before/` show the original application at commit `3be767b`. The numbers on the
page were counted at the end of the migration; they are not updated by the build.
