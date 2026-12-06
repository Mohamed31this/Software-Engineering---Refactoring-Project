# Reproducible build and test environment for the Zwei Bank application.
# The application itself is a JavaFX desktop program: it needs a screen, so it is not run inside
# the container. The container compiles the project and runs the whole test suite with coverage,
# exactly as the CI pipeline does, on any machine that has Docker.
#
#   docker build -t bank-application .     # compiles + runs the tests (fails if a test fails)
#   docker run --rm bank-application       # runs the tests again

FROM maven:3.9.9-eclipse-temurin-17

WORKDIR /app

# 1. Dependencies first: this layer is cached as long as pom.xml does not change.
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# 2. Source code, then build + tests + coverage check.
COPY src ./src
RUN mvn -B verify

CMD ["mvn", "-B", "-o", "verify"]
