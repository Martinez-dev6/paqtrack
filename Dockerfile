# Imagen de PaqTrack para publicarla en linea (Render u otro servicio con Docker).
# Etapa 1: compila el proyecto con Maven.
FROM maven:3.9-eclipse-temurin-21 AS construccion
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q package -DskipTests

# Etapa 2: solo el JRE y el .jar, para que la imagen sea liviana.
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=construccion /app/target/*.jar app.jar
EXPOSE 8080
# El plan gratuito de Render tiene 512 MB: la JVM usa como maximo el 75 % de la memoria del contenedor.
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
