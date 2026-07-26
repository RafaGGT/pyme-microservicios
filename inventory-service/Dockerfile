 # --- Etapa 1: build ---
 # 1) Se utiliza la imagen oficial de Maven con JDK 17 para compilar la aplicación.
 FROM maven:3.9-eclipse-temurin-17 AS build
 # 2) Se establece el directorio de trabajo dentro del contenedor,
 WORKDIR /app
 # 3) Se copian los archivos necesarios para compilar la aplicación.
 COPY pom.xml .
 # 4) Se copian los archivos fuente de la aplicación.
 COPY src ./src
 # 5) Se ejecuta el comando Maven para compilar y empaquetar la aplicación, omitiendo las pruebas.
 RUN mvn -q clean package -DskipTests

 # --- Etapa 2: imagen final, liviana ---
 # 1) Se utiliza una imagen base de Eclipse Temurin con JRE 17 y Alpine Linux para la imagen final
 # esto para reducir el tamaño de la imagen y mejorar la seguridad.
 FROM eclipse-temurin:17-jre-alpine
 # 2) Se establece el directorio de trabajo dentro del contenedor.
 WORKDIR /app
 # 3) Se copian los archivos JAR generados en la etapa de compilación a la imagen final.
 COPY --from=build /app/target/*.jar app.jar
 # 4) Se expone el puerto 8080 para que la aplicación pueda recibir tráfico.
 EXPOSE 8081
 # 5) Se define el comando de entrada para ejecutar la aplicación Java empaquetada en el archivo JAR.
 ENTRYPOINT ["java", "-jar", "app.jar"]