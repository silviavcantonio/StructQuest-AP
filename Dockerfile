# Fase 1: compilar (o driver JDBC do PostgreSQL é descarregado do Maven Central)
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
ADD https://repo1.maven.org/maven2/org/postgresql/postgresql/42.7.9/postgresql-42.7.9.jar lib/postgresql.jar
COPY src ./src
RUN mkdir out && javac -encoding UTF-8 -cp "lib/*" -d out $(find src -name "*.java")

# Fase 2: executar (só com o JRE)
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 10001 app
COPY --from=build /app/out ./out
COPY --from=build /app/lib ./lib
USER app
# O Render define PORT; este valor só serve para correr a imagem localmente
ENV PORT=10000
EXPOSE 10000
CMD ["java", "-XX:MaxRAMPercentage=75", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-cp", "out:lib/*", "structquest.ap.Main"]
