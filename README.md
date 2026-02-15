Build:
mvn clean package

Run locally:
java -jar target/routing-0.0.1-SNAPSHOT.jar

Run with Docker:
docker build -t routing-app .
docker run -p 8080:8080 routing-app

http://localhost:8080/routing/CZE/ITA