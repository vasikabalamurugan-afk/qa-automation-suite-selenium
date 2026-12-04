FROM maven:3.9-eclipse-temurin-17
WORKDIR /app

# Cache dependencies in their own layer
COPY pom.xml .
RUN mvn -B -q dependency:go-offline || true

COPY src ./src
COPY docker ./docker
RUN chmod +x docker/*.sh

ENV BROWSER=chrome MVN_ARGS=""
CMD ["sh", "-c", "./docker/wait-for-grid.sh http://selenium-hub:4444 && mvn -B test -Dgrid.url=http://selenium-hub:4444 -Dbrowser=$BROWSER $MVN_ARGS"]
