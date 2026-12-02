FROM tomcat:11.0-jdk17-temurin AS build
WORKDIR /build
COPY murach/ ./murach/
RUN mkdir -p classes && find murach -name '*.java' > sources.txt \
    && javac --release 17 -encoding UTF-8 \
    -cp /usr/local/tomcat/lib/servlet-api.jar -d classes @sources.txt

FROM tomcat:11.0-jdk17-temurin
COPY --from=build /build/classes/ /usr/local/tomcat/webapps/ROOT/WEB-INF/classes/
COPY WEB-INF/web.xml WEB-INF/products.txt WEB-INF/EmailList.txt /usr/local/tomcat/webapps/ROOT/WEB-INF/
COPY WEB-INF/lib/ /usr/local/tomcat/webapps/ROOT/WEB-INF/lib/
COPY *.jsp /usr/local/tomcat/webapps/ROOT/
COPY includes/ /usr/local/tomcat/webapps/ROOT/includes/
COPY styles/ /usr/local/tomcat/webapps/ROOT/styles/
COPY sound/ /usr/local/tomcat/webapps/ROOT/sound/
EXPOSE 8080
CMD ["sh", "-c", "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT:-8080}\\\"/\" /usr/local/tomcat/conf/server.xml && exec catalina.sh run"]
