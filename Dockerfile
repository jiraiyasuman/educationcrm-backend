FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline
COPY src ./src
# Run mvn verify with configured integration services in CI before image release.
RUN mvn -B -ntp -DskipTests package && cp target/educationcrm_global-0.0.1-SNAPSHOT.jar /tmp/educationcrm_global-0.0.1-SNAPSHOT.jar

FROM eclipse-temurin:17-jre-jammy
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/* \
    && groupadd -g 10001 crm && useradd -u 10001 -g crm --no-create-home crm \
    && mkdir -p /app /data/uploads && chown -R crm:crm /app /data/uploads
WORKDIR /app
COPY --from=build --chown=crm:crm /tmp/educationcrm_global-0.0.1-SNAPSHOT.jar educationcrm_global-0.0.1-SNAPSHOT.jar
USER 10001:10001
EXPOSE 8081 9091
ENTRYPOINT ["java","-XX:MaxRAMPercentage=70.0","-XX:+ExitOnOutOfMemoryError","-jar","/app/educationcrm_global-0.0.1-SNAPSHOT.jar"]
