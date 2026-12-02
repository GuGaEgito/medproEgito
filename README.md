# medpro - API REST (Projeto 2)

API da clínica **medpro** em Spring Boot 3 (Java 17) com PostgreSQL, Flyway e autenticação JWT.

| Quadro *sistema-clinica* | Situação |
|---|---|
| Cadastro, listagem, atualização e exclusão de médicos | pronto |
| Cadastro, listagem, atualização e exclusão de pacientes | pronto |
| Agendamento de consultas | pronto |
| Cancelamento de consultas | pronto |

## Usuário de teste (gravado na migration `V3__create-table-usuarios.sql`)

- **login:** `admin@medpro.com`
- **senha:** `medpro123`

```http
POST /login
{ "login": "admin@medpro.com", "senha": "medpro123" }
```

Use o token devolvido no header `Authorization: Bearer <token>` em todas as outras rotas.
`POST /login` é a única rota pública. Sem token (ou com token inválido) a resposta é **401**.

## Rotas

| Método | Rota | Retorno |
|---|---|---|
| POST | `/login` | 200 + `{ "token": "..." }` |
| POST/GET/PUT | `/medicos`, `/medicos/{id}` | CRUD paginado (exclusão lógica em `DELETE /medicos/{id}`) |
| POST/GET/PUT | `/pacientes`, `/pacientes/{id}` | CRUD paginado (exclusão lógica em `DELETE /pacientes/{id}`) |
| POST | `/consultas` | **201 Created** + header `Location` + dados da consulta |
| GET | `/consultas?page=0&size=10` | página ordenada por data/hora, com `cancelada` e `motivoCancelamento` |
| GET | `/consultas/{id}` | detalhe de uma consulta |
| DELETE | `/consultas` | **204 No Content** |

### Agendar (`POST /consultas`)

```json
{ "idMedico": 1, "idPaciente": 1, "data": "2027-03-01T10:00" }
```

`idMedico` é opcional. Sem ele, o sistema sorteia um médico ativo livre naquela data/hora.

### Cancelar (`DELETE /consultas`)

```json
{ "idConsulta": 1, "motivo": "PACIENTE_DESISTIU" }
```

`motivo` é obrigatório: `PACIENTE_DESISTIU`, `MEDICO_CANCELOU` ou `OUTROS` (enum `MotivoCancelamento`).

## Regras de negócio

Cada regra é uma classe própria, e o Spring injeta todas como lista no serviço `AgendaDeConsultas`
(pacote `domain/consulta/validacoes`). Nenhuma regra fica no controller.

| Regra | Classe |
|---|---|
| Segunda a sábado, das 07:00 às 19:00 | `ValidadorHorarioFuncionamentoClinica` |
| Duração fixa de 1 hora (início em hora cheia, último horário 18:00) | `ValidadorDuracaoConsulta` |
| Antecedência mínima de 30 minutos | `ValidadorHorarioAntecedencia` |
| Paciente inativo não agenda | `ValidadorPacienteAtivo` |
| Médico inativo não agenda | `ValidadorMedicoAtivo` |
| Paciente com no máximo 1 consulta por dia | `ValidadorPacienteSemOutraConsultaNoDia` |
| Médico sem duas consultas na mesma data/hora | `ValidadorMedicoComOutraConsultaNoMesmoHorario` |
| Sorteio de médico disponível quando não informado | `EscolhaDeMedicoDisponivel` |
| Cancelamento com no mínimo 24 horas de antecedência | `ValidadorAntecedenciaCancelamento` |
| Consulta já cancelada não é cancelada de novo | `ValidadorConsultaJaCancelada` |

Consultas canceladas não ocupam horário: o paciente e o médico podem ser agendados de novo naquele horário.

## Erros (`TratadorDeErros`)

| Situação | Resposta |
|---|---|
| Regra de negócio violada | 400 `{ "mensagem": "..." }` |
| Campo inválido (`@Valid`) | 400 `[ { "campo": "...", "mensagem": "..." } ]` |
| Id inexistente | 404 sem corpo |
| Sem token / token inválido | 401 `{ "mensagem": "..." }` |

Nenhuma resposta traz stack trace.

## Migrations (Flyway)

| Arquivo | Conteúdo |
|---|---|
| `V1__create-table-medicos.sql` | tabela de médicos |
| `V2__create-table-pacientes.sql` | tabela de pacientes |
| `V3__create-table-usuarios.sql` | tabela de usuários + usuário de teste |
| `V4__create-table-consultas.sql` | **tabela de consultas** (médico, paciente, data, motivo de cancelamento) |
| `V5__insert-dados-de-exemplo.sql` | 4 médicos e 3 pacientes de exemplo (1 médico e 1 paciente inativos) |

## Rodando localmente com Docker

```bash
docker compose up --build
```

Sobe o PostgreSQL e a API em `http://localhost:8080`. O arquivo `requisicoes.http` tem exemplos prontos.

Sem Docker para a API (só o banco):

```bash
docker compose up -d db
./mvnw spring-boot:run      # Windows: mvnw.cmd spring-boot:run
```

## Deploy no Render

A aplicação lê o banco das variáveis de ambiente `DB_URL`, `DB_USER` e `DB_PASSWORD`, e a porta de `PORT`.
`DB_URL` pode vir no formato JDBC (`jdbc:postgresql://host:5432/banco`) ou no formato do Render
(`postgresql://usuario:senha@host/banco`): a classe `DatabaseUrlEnvironmentPostProcessor` converte automaticamente.

### Opção A: Blueprint (mais rápido)

O arquivo `render.yaml` cria o PostgreSQL e o Web Service (Docker) na mesma região (Oregon), já com as variáveis ligadas ao banco.

1. No Render: **New > Blueprint**.
2. Conecte o GitHub (ou cole o link público do repositório) e escolha este repositório.
3. Clique em **Apply**. Aguarde o banco e depois a API ficarem *Live*.
4. A URL base aparece na página do serviço `medpro-api` (ex.: `https://medpro-api.onrender.com`).

### Opção B: manual

1. **Banco:** no Render, *New > PostgreSQL*. Escolha um nome (ex.: `medpro-db`), a **região** (ex.: Ohio) e o plano Free. Crie.
2. Na página do banco, em *Connections*, anote: **Hostname** (interno), **Port**, **Database**, **Username** e **Password**.
3. **Web Service:** *New > Web Service*, conecte este repositório do GitHub. Em *Language* escolha **Docker**
   (o Render usa o `Dockerfile` da raiz). Use a **mesma região do banco** e o plano Free.
4. Em *Environment Variables*, cadastre:

   | Variável | Valor |
   |---|---|
   | `DB_URL` | `jdbc:postgresql://<Hostname interno>:5432/<Database>` |
   | `DB_USER` | `<Username>` |
   | `DB_PASSWORD` | `<Password>` |
   | `JWT_SECRET` | um texto longo e aleatório |

   Atenção: a *Internal Database URL* do Render começa com `postgresql://usuario:senha@...`.
   Para o Java é preciso o formato `jdbc:postgresql://host:5432/banco`, sem usuário e senha na URL.
5. Clique em *Create Web Service*. No log devem aparecer as 5 migrations aplicadas e `Started MedproApplication`.
6. Teste: `POST https://<seu-servico>.onrender.com/login` com o usuário de teste.

Observações do plano Free: o serviço "dorme" após 15 minutos sem uso (a primeira requisição demora cerca de 1 minuto)
e o PostgreSQL Free expira 30 dias após a criação. Confira se essa data cobre o encerramento da avaliação.

## Testes

```bash
./mvnw test
```

Testes unitários de todos os validadores de agendamento e cancelamento.
