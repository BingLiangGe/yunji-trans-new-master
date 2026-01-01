FROM openjdk:8-jre
ENV TZ Asia/Shanghai
ARG JAR_NAME
ENV JAR_NAME=$JAR_NAME

ENV JVM_OPTS=""
ENV ENV_ACTIVE=""
RUN echo "${JAR_NAME}"

ADD ci/jars/${JAR_NAME}.jar /home/${JAR_NAME}.jar
CMD java ${JVM_OPTS} -Djava.security.egd=file:/dev/./urandom -jar /home/${JAR_NAME}.jar ${ENV_ACTIVE}
