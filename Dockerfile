# Estágio 1: Build (Compilação)
FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /app
# Copia o código e o wrapper do maven
COPY . .
# Compila o projeto e gera o .jar (pulando os testes para ser mais rápido aqui)
RUN ./mvnw clean package -DskipTests

# Estágio 2: Runtime (Execução)
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
# Copia apenas o arquivo .jar gerado no estágio anterior
COPY --from=build /app/target/*.jar app.jar
# Porta que o Spring Boot usa por padrão
EXPOSE 8080
# Comando para iniciar a aplicação
ENTRYPOINT ["java", "-jar", "app.jar"]