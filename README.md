# LabReserva

## Sobre o projeto

O LabReserva é um sistema web de reserva de laboratórios de informática do IFSP Araraquara, feito para a disciplina de Desenvolvimento Web 2.0. Há três perfis:

| Perfil | O que pode fazer |
|---|---|
| **Aluno** | Consultar agendas, solicitar reservas (nascem `PENDENTE` e precisam de aprovação, até 2 h por reserva, no máximo 2 reservas futuras ativas) e cancelar as suas |
| **Professor** | Tudo do aluno, mais reserva recorrente. A reserva nasce `CONFIRMADA` (até 4 h) |
| **Administrador** | Tudo, mais aprovar, recusar, cadastrar laboratórios e ver o dashboard. Pode cancelar qualquer reserva, a qualquer momento |

## Tecnologias

| Item | Versão |
|---|---|
| Banco de dados | MySQL 8 |
| Java | 17 |
| Servidor | Apache Tomcat 11 (Jakarta Servlet 6.1) |
| Driver JDBC | mysql-connector-j 9.1.0 |
| JSTL | Jakarta JSTL 3.0.2 (`jakarta.tags.core`), implementação GlassFish 3.0.1 |
| Gson | 2.11.0 |
| Hash de senha | jBCrypt 0.4 |
| Build | Maven (`war`) |

## Como executar

### 1. Banco de dados

```bash
mysql -u root -p < schema.sql
```

O `schema.sql` cria o banco `labreserva`, as tabelas `usuarios`, `laboratorios` e `reservas` e insere os dados de teste (as reservas futuras são calculadas a partir da próxima segunda-feira). Crie também o usuário da aplicação, se ainda não existir (a senha abaixo é um **exemplo de desenvolvimento**, não é real):

```sql
CREATE USER IF NOT EXISTS 'labreserva'@'localhost' IDENTIFIED BY 'labreserva123';
GRANT ALL PRIVILEGES ON labreserva.* TO 'labreserva'@'localhost';
```

### 2. `context.xml` e deploy no Tomcat

O pool de conexões é declarado em `src/main/webapp/META-INF/context.xml` (recurso JNDI `jdbc/LabReservaDB`). Ajuste `url` (porta do MySQL), `username` e `password` se o seu ambiente for diferente. Depois:

```bash
mvn clean package
cp target/labreserva.war $CATALINA_HOME/webapps/
$CATALINA_HOME/bin/startup.sh
```

Acesse `http://localhost:8080/labreserva/login`. Se o Tomcat acusar `Cannot load JDBC driver class`, copie o `mysql-connector-j-9.1.0.jar` para `$CATALINA_HOME/lib`.

### 3. Importador de linha de comando

O `cli.ImportadorReservas` roda fora do Tomcat e importa reservas de um CSV, uma por linha, usando a mesma operação de serviço da web (`ReservaService.reservar`). Ele informa o resultado de cada linha e continua depois de um erro.

Formato do CSV (separador `;`, linhas em branco ou iniciadas por `#` são ignoradas):

laboratorio;data;hora_inicio;hora_fim;participantes;finalidade
LAB01;2027-03-08;08:00;10:00;25;Aula de Banco de Dados


Execução (a senha do administrador é digitada sem eco; também pode vir da variável `LABRESERVA_SENHA`):

```bash
mvn -q compile dependency:build-classpath -Dmdep.outputFile=/tmp/cp.txt
java -cp target/classes:$(cat /tmp/cp.txt) br.edu.ifsp.labreserva.cli.ImportadorReservas reservas.csv admin@labreserva.com
```

### 4. Usuários de teste

Todos com a senha `senha123` (senha de exemplo):

| Perfil | E-mail |
|---|---|
| Administrador | `admin@labreserva.com` |
| Professor | `carlos.silva@labreserva.com`, `marina.souza@labreserva.com` |
| Aluno | `ana.lima@labreserva.com`, `bruno.costa@labreserva.com`, `carla.mendes@labreserva.com` |
