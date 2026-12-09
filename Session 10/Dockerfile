FROM tomcat:11.0-jdk17-temurin AS build
WORKDIR /build
COPY murach/ ./murach/
RUN mkdir classes && find murach -name '*.java' > sources.txt \
    && javac --release 17 -encoding UTF-8 -cp /usr/local/tomcat/lib/servlet-api.jar -d classes @sources.txt

FROM tomcat:11.0-jdk17-temurin
ENV CATALINA_OPTS="-Dorg.apache.tomcat.util.digester.PROPERTY_SOURCE=org.apache.tomcat.util.digester.EnvironmentPropertySource"
COPY WEB-INF/lib/postgresql-42.7.14.jar /usr/local/tomcat/lib/
COPY --from=build /build/classes/ /usr/local/tomcat/webapps/ROOT/WEB-INF/classes/
COPY WEB-INF/web.xml /usr/local/tomcat/webapps/ROOT/WEB-INF/
COPY WEB-INF/lib/jakarta.servlet.jsp.jstl*.jar /usr/local/tomcat/webapps/ROOT/WEB-INF/lib/
COPY META-INF/context.xml /usr/local/tomcat/conf/Catalina/localhost/ROOT.xml
COPY *.jsp /usr/local/tomcat/webapps/ROOT/
COPY styles/ /usr/local/tomcat/webapps/ROOT/styles/
EXPOSE 8080
CMD ["sh", "-c", "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT:-8080}\\\"/\" /usr/local/tomcat/conf/server.xml && exec catalina.sh run"]
