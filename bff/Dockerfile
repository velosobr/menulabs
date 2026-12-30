FROM node:24.24.0-alpine3.25 AS storefront
WORKDIR /src/storefront
COPY storefront/package.json storefront/package-lock.json storefront/.npmrc ./
RUN npm ci --no-audit --no-fund
COPY design /src/design
COPY rules-ts /src/rules-ts
COPY storefront ./
RUN npm run build

FROM eclipse-temurin:25.0.5.1_2-jdk-alpine AS build
WORKDIR /src
COPY . .
COPY --from=storefront /src/storefront/dist storefront/dist
RUN --mount=type=cache,sharing=locked,target=/root/.gradle \
    ./gradlew --no-daemon -Pmenulabs.storefront.prebuilt=true :bff:bootJar \
    && java -Djarmode=tools -jar bff/build/libs/bff.jar extract --layers --destination /extracted

FROM eclipse-temurin:25.0.5.1_2-jre-alpine
RUN adduser -S -H menulabs
WORKDIR /application
COPY --from=build /extracted/dependencies/ ./
COPY --from=build /extracted/spring-boot-loader/ ./
COPY --from=build /extracted/snapshot-dependencies/ ./
COPY --from=build /extracted/application/ ./
USER menulabs
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "bff.jar"]
