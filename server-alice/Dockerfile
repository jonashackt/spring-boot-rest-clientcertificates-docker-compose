FROM eclipse-temurin:17-jre-alpine

MAINTAINER Jonas Hecht

VOLUME /tmp

# Add Spring Boot app.jar to Container
ADD "target/server-alice-0.0.1-SNAPSHOT.jar" app.jar

ENV JAVA_OPTS=""

# Fire up our Spring Boot app by default
ENTRYPOINT [ "sh", "-c", "java $JAVA_OPTS -Djava.security.egd=file:/dev/./urandom -jar /app.jar" ]