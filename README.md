Compilar com a JDK 21 (se possível OpenJDK 21) e utilizar uma versão mais recente que a 3.2.5 do Maven. Segue o comando:

`mvn clean package`

IMPORTANTE: Já incluí instruções do Maven para Windows, Linux e Mac. Não precisa nem mesmo ter o Redis ou Broker AMQP rodando junto da aplicação pois estão embutidos no pacote e dispensam configuração.

Irá gerar um arquivo 'hello-ai-java-${sistema-operacional}-mk-i.jar', para rodar basta incluir o seguinte argumento da JVM:

`--add-modules jdk.incubator.vector`

Exemplo no Windows para compilar e rodar direto do terminal:

`mvn clean package && java --add-modules jdk.incubator.vector -jar RELEASE/hello-ai-java-windows-mk-i.jar`

Em seguida abrir o Swagger em 'http://localhost:8080/swagger-ui.html'

Exemplo de requisição de prompt:

`curl -X 'POST' \
  'http://localhost:8080/v1/local-model' \
  -H 'accept: application/json' \
  -H 'Content-Type: application/json' \
  -d '{
  "message": "Me conte uma piada sobre IA",
  "tokens": 256,
  "temperature": 0.0
}'`

Assumindo que ele tenha gerado uma sessão de identificador 'db22c418-1139-4c42-9529-8b2c3ffe8f01' segue a request de resposta (caso já tenha processado da fila AMQP):

`curl -X 'GET' \
  'http://localhost:8080/v1/local-model/db22c418-1139-4c42-9529-8b2c3ffe8f01' \
  -H 'accept: application/json'`
