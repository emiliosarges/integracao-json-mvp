# Exportador JSON MariaDB - Versão 2

Aplicação Java 17 + Spring Boot para consultar `pessoa` no MariaDB, gerar `pessoas.json`, executar manualmente e configurar uma rotina automática por uma tela web.

## Requisitos

- Java 17+
- Maven 3.9+
- MariaDB acessível em `127.0.0.1:3306`
- Usuário padrão: `root`
- Senha padrão: `1234`

## 1. Preparar o banco

Execute o arquivo `banco_v2.sql` no MariaDB.

Ele cria:

- banco `teste_json`
- tabela `pessoa`
- tabela `configuracao_exportacao`
- tabela `historico_exportacao`
- cinco pessoas de exemplo

## 2. Executar a aplicação

Na raiz do projeto:

```bash
mvn spring-boot:run
```

Ou gere o JAR:

```bash
mvn clean package
java -jar target/exportador-json-mariadb-v2-0.0.2-SNAPSHOT.jar
```

## 3. Abrir o front

Acesse:

```text
http://localhost:8080
```

Na tela é possível:

- clicar em **Rodar agora**;
- ativar/desativar execução automática;
- executar a cada X horas;
- executar a cada X dias em determinado horário;
- executar uma vez por mês em determinado dia/horário;
- ver última e próxima execução;
- consultar histórico de sucesso/erro.

## Arquivo gerado

Por padrão:

```text
./saida/pessoas.json
```

O arquivo é escrito primeiro como `pessoas.json.tmp` e depois substitui o arquivo definitivo, reduzindo o risco de outro processo ler um JSON incompleto.

## Variáveis de ambiente

```text
DB_URL=jdbc:mariadb://127.0.0.1:3306/teste_json
DB_USERNAME=root
DB_PASSWORD=1234
DIRETORIO_EXPORTACAO=./saida
ARQUIVO_EXPORTACAO=pessoas.json
EXPORTACAO_TIMEZONE=America/Sao_Paulo
SERVER_PORT=8080
```

Exemplo de pasta montada em servidor Linux:

```text
DIRETORIO_EXPORTACAO=/mnt/integracao
```

## Endpoints

```text
POST /api/exportacao/executar
GET  /api/exportacao/status
GET  /api/exportacao/historico?limit=20
GET  /api/agendamento
PUT  /api/agendamento
```

### Exemplo de agendamento: a cada 5 dias às 08:00

```json
{
  "ativo": true,
  "tipoFrequencia": "DIAS",
  "intervalo": 5,
  "horario": "08:00",
  "diaMes": 1
}
```

### Exemplo: todo mês no dia 10 às 03:00

```json
{
  "ativo": true,
  "tipoFrequencia": "MENSAL",
  "intervalo": 1,
  "horario": "03:00",
  "diaMes": 10
}
```

## Observação sobre o scheduler

O scheduler é dinâmico e lê sua configuração do banco. Quando a configuração muda, a tarefa anterior é cancelada e uma nova execução é programada. Após cada execução automática, a próxima é calculada e gravada em `configuracao_exportacao`.

Para uma aplicação distribuída em várias instâncias, seria necessário adicionar coordenação/lock distribuído ou usar uma solução como Quartz persistente. Esta versão foi desenhada para uma única instância da aplicação.
