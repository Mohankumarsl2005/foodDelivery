# ---------- build stage ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /build

# cache dependencies first
COPY pom.xml mvnw ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw -B -ntp dependency:go-offline || true

# compile and package (tests run in CI)
COPY src src
RUN ./mvnw -B -ntp package -DskipTests && \
    mv target/fooddelivery-backend-*.jar app.jar

# ---------- runtime stage ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --home /app appuser && chown appuser /app
USER appuser
COPY --from=build /build/app.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
