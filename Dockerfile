# Estágio 1: Compila e gera o JAR
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app

COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw
RUN ./mvnw -B dependency:go-offline || true

COPY src src
RUN ./mvnw -B -DskipTests package && \
    cp target/*.jar /app/app.jar

# Estágio 2: Imagem final enxuta para rodar a API
FROM eclipse-temurin:25-jre
WORKDIR /app

RUN groupadd --system spring && useradd --system --gid spring spring
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

COPY --from=build --chown=spring:spring /app/app.jar app.jar
USER spring:spring

EXPOSE 8081
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]