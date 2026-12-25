# syntax=docker/dockerfile:1

# Bước 1: build file jar bằng Maven Wrapper, cùng phiên bản Maven với máy dev.
FROM eclipse-temurin:25-jdk AS build
WORKDIR /build
COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY src src
# Unit test chạy ở bước test riêng (.\mvnw test), không chạy lại khi build image.
RUN --mount=type=cache,target=/root/.m2 sh mvnw -B -ntp -DskipTests package
# Tách thư viện và mã ứng dụng thành các lớp, để lần build sau chỉ đổi lớp mã ứng dụng.
RUN cp target/collection-service-*.jar app.jar \
    && java -Djarmode=tools -jar app.jar extract --layers --destination extracted

# Bước 2: image chạy, chỉ có JRE, không có mã nguồn và Maven.
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
RUN addgroup -S app && adduser -S -G app app
COPY --from=build /build/extracted/dependencies/ ./
COPY --from=build /build/extracted/spring-boot-loader/ ./
COPY --from=build /build/extracted/snapshot-dependencies/ ./
COPY --from=build /build/extracted/application/ ./
USER app
EXPOSE 8080
HEALTHCHECK --interval=5s --timeout=3s --start-period=60s --retries=5 \
    CMD wget -qO /dev/null http://127.0.0.1:8080/actuator/health || exit 1
# Địa chỉ và mật khẩu database truyền vào lúc chạy qua biến môi trường, không nằm trong image.
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
