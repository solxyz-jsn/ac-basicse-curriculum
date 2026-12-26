# #region build
# 1 段目: 作る。JDK(コンパイラー入り)を使う
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /src
COPY lib/ lib/
COPY App.java .
RUN javac -encoding UTF-8 -d classes App.java
# #endregion build

# #region run
# 2 段目: 動かす。JRE だけの、新しい箱から始める
FROM eclipse-temurin:21-jre-alpine
RUN adduser -D -u 10001 app
WORKDIR /app
COPY --from=build /src/lib/ lib/
COPY --from=build /src/classes/ classes/
USER app
EXPOSE 8080
CMD ["java", "-cp", "classes:lib/*", "App"]
# #endregion run
