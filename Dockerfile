# Imagem com o JDK 17 (Eclipse Temurin) para compilar e rodar o projeto Java.
FROM eclipse-temurin:17-jdk

# Pasta de trabalho dentro do container.
WORKDIR /app

# Copia o driver JDBC e o codigo-fonte para dentro da imagem.
COPY lib ./lib
COPY src ./src

# Compila as classes para a pasta bin/ (mesmo comando do script local).
RUN javac -cp "lib/postgresql-42.7.4.jar" -d bin src/*.java

# Comando padrao: executa a aplicacao (menu do console).
CMD ["java", "-cp", "bin:lib/postgresql-42.7.4.jar", "AgendaTeste"]
