# compila o projeto
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# os testes precisam de um banco, por isso não rodam aqui
RUN mvn -B -q package -Dmaven.test.skip=true

# imagem final, só com o Java e o JAR
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar", "--spring.jpa.show-sql=false"]
