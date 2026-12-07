
# Build Java backend
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

COPY Backend/src ./src
COPY Backend/lib/sqlite-jdbc-3.54.1.0.jar ./lib/sqlite-jdbc.jar

RUN mkdir -p out \
    && find src -name "*.java" -print0 \
       | xargs -0 javac -encoding UTF-8 -cp lib/sqlite-jdbc.jar -d out

# Runtime
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/out ./out
COPY Backend/lib/sqlite-jdbc-3.54.1.0.jar ./lib/sqlite-jdbc.jar
COPY database/agriflow-deploy.db ./database/agriflow.db

# Siapkan izin akses
RUN chmod 1777 /tmp \
    && chmod 755 /app/database \
    && chmod 644 /app/database/agriflow.db

ENV HOST=0.0.0.0
ENV AGRIFLOW_DB_PATH=/tmp/agriflow.db
ENV AGRIFLOW_UPLOAD_DIR=/tmp/agriflow-uploads
ENV GEMINI_MODEL=gemini-3.8-flash

EXPOSE 10000

CMD ["sh", "-c", "mkdir -p /tmp/agriflow-uploads && cp /app/database/agriflow.db /tmp/agriflow.db && chmod 666 /tmp/agriflow.db && exec java -Xms32m -Xmx128m -XX:MaxMetaspaceSize=64m -XX:ReservedCodeCacheSize=24m -XX:+UseSerialGC -Xss256k -cp out:lib/sqlite-jdbc.jar agriflow.api.ApiServer"]
