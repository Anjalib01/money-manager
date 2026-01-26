FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/money-manager-0.0.1-SNAPSHOT.jar budget-nest-v1.jar
EXPOSE 9090
ENTRYPOINT ["java", "-jar", "budget-nest-v1.jar"]