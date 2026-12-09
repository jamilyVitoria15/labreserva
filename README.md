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

## Arquitetura

### Camadas

navegador / Postman
        |
   filtros (Encoding, Auditoria, Autenticação, Autorização)
        |
   web: Page Controllers (/login, /agenda, ...) | Front Controller /api/* + Commands
        | |
        +------------------ service (interfaces + implementações, sem jakarta.servlet)
                                   |
                                  dao (JDBC, PreparedStatement)
                                   |
                       DataSource JNDI (pool) -> MySQL


- **model**: entidades (`Usuario`, `Laboratorio`, `Reserva`) e enums. **dto**: objetos de entrada e saída da API; o `Montador` é o único ponto de conversão entre entidade e DTO. O DTO de usuário não tem senha.
- **service**: todas as regras de negócio e de perfil. Cada serviço tem uma interface (`ReservaService`) e uma implementação (`ReservaServiceImpl`). Nenhuma classe de service importa `jakarta.servlet`: o usuário autenticado entra como parâmetro.
- **Erros**: os serviços lançam exceções da aplicação, e a web as traduz (`MapeadorErros`):

| Exceção | HTTP |
|---|---|
| `DadosInvalidosException` | 400 |
| `CredenciaisInvalidasException` | 401 |
| `AcessoNegadoException` | 403 |
| `RecursoNaoEncontradoException` | 404 |
| `ConflitoHorarioException` | 409 |
| `RegraNegocioException` | 422 |
| `ErroPersistenciaException` | 500 |

### Ordem dos filtros e justificativa

A ordem no `web.xml` é: **Encoding, Auditoria, Autenticação, Autorização**.

1. **Encoding** vem primeiro porque define UTF-8 antes de qualquer leitura de parâmetro; se outro filtro lesse um parâmetro antes, acentos ficariam corrompidos.
2. **Auditoria** vem antes dos filtros de segurança porque envolve a cadeia: assim registra também as requisições barradas com 401 ou 403, com o usuário, o método, a URI, o status e o tempo.
3. **Autenticação** vem antes da autorização porque verificar o perfil exige saber quem é o usuário. Ela deixa passar só `/login`, os arquivos de estilo, o login da API e a agenda pública; páginas redirecionam para `/login` e a API responde 401 em JSON.
4. **Autorização** vem por último, perto do servlet, e barra as rotas de administrador com 403.

### Onde ficam as transações

Nos serviços, não nos DAOs. Os DAOs recebem uma `Connection` no construtor e não decidem commit nem rollback. O `ReservaServiceImpl` abre a conexão, desliga o autocommit, usa o isolamento `READ_COMMITTED` e faz commit ou rollback (método `emTransacao`). Para criar, aprovar, recusar ou cancelar, a linha do laboratório é travada com `SELECT ... FOR UPDATE`: duas requisições para o mesmo laboratório são serializadas, então a verificação de conflito e a inserção da reserva não são ultrapassadas por outra requisição. A reserva recorrente é feita numa única transação (todas as ocorrências ou nenhuma).

### Cookie × sessão (S05)

O **último laboratório consultado** fica num **cookie** (`ultimoLab`, `HttpOnly`, `SameSite=Lax`, 30 dias) e não na sessão. É uma preferência do navegador, não um dado do usuário logado: precisa sobreviver ao logout e à expiração da sessão (que apaga tudo o que ela guarda), não é sensível e não ocupa memória do servidor. A **sessão** guarda só o que depende de estar autenticado: id, nome e perfil (`UsuarioLogado`), nunca a senha. O e-mail lembrado no login (`emailLembrado`) também é cookie; a senha nunca é guardada. Na sessão: novo identificador após o login (contra fixação de sessão), invalidação no logout, expiração em 30 minutos e cookie `HttpOnly`.

### Conexão do importador (N02)

A aplicação web obtém conexões por **JNDI** (`java:comp/env/jdbc/LabReservaDB`), pelo `ConnectionFactory`; não há `DriverManager` no código. Fora do Tomcat não existe JNDI, então o importador monta o seu próprio `DataSource` (`MysqlDataSource`, na classe `ConexaoCli`) com os dados das variáveis de ambiente `LABRESERVA_DB_URL`, `LABRESERVA_DB_USUARIO` e `LABRESERVA_DB_SENHA` (com padrões de desenvolvimento) e o entrega ao `ConnectionFactory.usar(...)`. Toda conexão é devolvida ao pool com `try-with-resources` (N03).

### Decisões e interpretações

- **Antecedência na recorrência**: a regra de no máximo 30 dias à frente vale para a **primeira** ocorrência. As demais (até 8 semanas) seguem a mesma faixa semanal.
- **Dashboard**: a ocupação da semana é calculada sobre 80 horas por laboratório (segunda a sexta, 16 horas por dia), contando reservas `PENDENTE` e `CONFIRMADA`, com `GROUP BY` no banco.
