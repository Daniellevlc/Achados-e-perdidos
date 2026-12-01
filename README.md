# Achados e Perdidos — API

API REST para anunciar objetos **perdidos** e **encontrados**. Projeto integrador.

**Tecnologias:** Java 17, Spring Boot, Spring Security + JWT, Spring Data JPA, MySQL, Swagger.

## Como rodar

1. Tenha o **Java 17+** e o **MySQL** instalados e em execução.
2. Defina as variáveis de ambiente:

| Variável | Obrigatória | Descrição |
|---|---|---|
| `DB_PASSWORD` | sim | Senha do usuário `root` do MySQL |
| `JWT_SECRET` | sim | Chave do JWT **em Base64**, com pelo menos 32 bytes. Para gerar: `openssl rand -base64 32` |
| `ADMIN_EMAIL` | não | E-mail do administrador criado na primeira execução |
| `ADMIN_SENHA` | não | Senha do administrador (mínimo 8 caracteres) |
| `ADMIN_NOME` | não | Nome do administrador (padrão: `Administrador`) |
| `UPLOAD_DIR` | não | Pasta das fotos (padrão: `uploads`) |
| `CORS_ORIGENS` | não | Endereços do front-end, separados por vírgula (padrão: `localhost` nas portas 3000, 5173 e 4200) |

3. Execute:

```bash
./mvnw spring-boot:run
```

O banco `achados_perdidos` é criado automaticamente. A API sobe em `http://localhost:8080`
e a documentação (Swagger) fica em `http://localhost:8080/swagger-ui.html`.

Para rodar os testes: `./mvnw test` (não precisam de banco).

## Autenticação

Faça login em `/auth/login`, copie o `token` e envie nas demais requisições:

```
Authorization: Bearer <token>
```

O token vale por 2 horas. Quem se cadastra pela API é sempre `USER`; o `ADMIN` é criado pelas variáveis `ADMIN_EMAIL` e `ADMIN_SENHA`.

## Endpoints

| Método | Rota | Quem acessa | Descrição |
|---|---|---|---|
| POST | `/auth/cadastro` | público | Cadastra usuário e devolve o token |
| POST | `/auth/login` | público | Faz login e devolve o token |
| GET | `/usuarios/me` | logado | Dados do usuário logado |
| GET | `/usuarios` | ADMIN | Lista usuários |
| GET | `/usuarios/{id}` | ADMIN | Busca usuário |
| POST | `/objetos` | logado | Cadastra anúncio |
| GET | `/objetos` | logado | Lista anúncios pendentes |
| GET | `/objetos/meus` | logado | Lista os próprios anúncios (qualquer status) |
| GET | `/objetos/pesquisar?termo=` | logado | Pesquisa pendentes por nome, cor ou categoria |
| GET | `/objetos/{id}` | logado | Busca anúncio (não pendentes: só dono e admin) |
| PUT | `/objetos/{id}` | dono ou ADMIN | Edita anúncio e/ou muda o status |
| DELETE | `/objetos/{id}` | dono ou ADMIN | Exclui anúncio e fotos |
| POST | `/objetos/{id}/fotos` | dono ou ADMIN | Envia uma foto (`multipart/form-data`, campo `arquivo`) |
| DELETE | `/objetos/{id}/fotos/{arquivo}` | dono ou ADMIN | Remove uma foto |
| GET | `/fotos/{arquivo}` | público | Exibe a foto |

## Regras do sistema

- **Cadastrar um anúncio:** `tipo` é `PERDIDO` ou `ENCONTRADO`. Se for `ENCONTRADO`, informe `localEntrega` (`APOIO` ou `OUTRO`); se for `OUTRO`, informe também `outroLocal`. Para `PERDIDO`, o local é ignorado.
- **Fotos:** primeiro crie o anúncio, depois envie cada foto em `POST /objetos/{id}/fotos`. Aceita JPG, PNG e WEBP, até 5 MB cada, no máximo 5 por anúncio. O anúncio devolve as fotos como `"/fotos/<arquivo>"`.
- **Status:** todo anúncio nasce `PENDENTE`. O dono ou o admin muda para `DEVOLVIDO` ou `ENCERRADO` enviando `{ "status": "DEVOLVIDO" }` no `PUT /objetos/{id}`.
- **Anúncio finalizado:** `DEVOLVIDO` e `ENCERRADO` não podem mais ser editados (só excluídos) e deixam de aparecer nas listagens e na pesquisa. Dono e admin continuam vendo por `/objetos/meus` e `/objetos/{id}`.

## Erros

Todos os erros seguem o mesmo formato:

```json
{ "status": 400, "mensagem": "A cor é obrigatória." }
```

Códigos usados: 400 (dados inválidos), 401 (sem login ou token inválido), 403 (sem permissão), 404 (não encontrado), 409 (registro duplicado), 413 (foto grande demais), 500 (erro interno).

## Estrutura

```
controller/   Recebem as requisições HTTP
service/      Regras de negócio
repository/   Acesso ao banco (Spring Data JPA)
entity/       Tabelas (Usuario, Objeto)
dto/          Objetos de entrada e saída da API
enums/        Tipo, status, local de entrega e perfil
security/     JWT, filtro de autenticação e regras de acesso
exception/    Exceções e tratamento global de erros
config/       Swagger e criação do admin inicial
```
