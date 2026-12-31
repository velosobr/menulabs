FROM eclipse-temurin:25.0.5.1_2-jdk-alpine AS build
WORKDIR /src
COPY . .
RUN --mount=type=cache,sharing=locked,target=/root/.gradle \
    ./gradlew --no-daemon :backend:app:bootJar \
    && java -Djarmode=tools -jar backend/app/build/libs/app.jar extract --layers --destination /extracted

FROM eclipse-temurin:25.0.5.1_2-jre-alpine
RUN adduser -S -H menulabs && install -d -o menulabs /var/lib/menulabs/images
WORKDIR /application
COPY --from=build /extracted/dependencies/ ./
COPY --from=build /extracted/spring-boot-loader/ ./
COPY --from=build /extracted/snapshot-dependencies/ ./
COPY --from=build /extracted/application/ ./
USER menulabs
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
