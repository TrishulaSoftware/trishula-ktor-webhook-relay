FROM eclipse-temurin:21-jdk-alpine AS builder
RUN apk add --no-cache bash curl
RUN addgroup -S trishula && adduser -S trishula -G trishula
WORKDIR /home/trishula/workspace
RUN chown -R trishula:trishula /home/trishula
USER trishula
ENV GRADLE_VERSION=8.10.2
ENV GRADLE_HOME=/home/trishula/gradle-${GRADLE_VERSION}
ENV PATH=$PATH:$GRADLE_HOME/bin
ENV GRADLE_OPTS="-Dorg.gradle.daemon=false -Dorg.gradle.jvmargs=\"-Xmx384m -XX:+UseSerialGC\""
RUN curl -fsSL https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip -o gradle.zip && unzip -q gradle.zip -d /home/trishula && rm gradle.zip
COPY --chown=trishula:trishula build.gradle.kts settings.gradle.kts ./
COPY --chown=trishula:trishula src ./src
RUN gradle installDist --no-daemon

FROM eclipse-temurin:21-jre-alpine AS runner
RUN addgroup -S trishula && adduser -S trishula -G trishula
WORKDIR /home/trishula/app
COPY --from=builder --chown=trishula:trishula /home/trishula/workspace/build/install/app/ ./
USER trishula
EXPOSE 8080
ENTRYPOINT ["./bin/app"]
