FROM eclipse-temurin:17-jre

WORKDIR /app

# 把 Spring Boot 可执行 jar 复制到容器里
COPY target/IngestService-1.0-SNAPSHOT.jar /app/app.jar

# Cloud Run 默认端口
ENV PORT=8080
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]







