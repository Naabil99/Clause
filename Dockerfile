FROM eclipse-temurin:21-jre
WORKDIR /app
COPY deploy/server-all.jar app.jar
EXPOSE 8080
CMD ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]