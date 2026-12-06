# Sistema de Cinema — Microserviços

## 1. Sobre o projeto
Projeto desenvolvido como trabalho final da disciplina, com o objetivo de implementar um sistema de cinema
utilizando uma arquitetura de microserviços.

O sistema é composto por dois microserviços independentes:

- Catálogo de Filmes: responsável pelo cadastro, atualização, exclusão e consulta de filmes.
- Sessões e Ingressos: responsável pelo cadastro  e consulta de sessões, gerenciamento de assentos
e compra e consulta de ingressos.

Cada microserviço possui seu próprio banco de dados. A comunicação entre os serviços é realizada por meio
de um REST Client.

## 2. Tecnologias utilizadas
- Java 21
- Quarkus 4.0.1
- Maven Wrapper
- PostgreSQL
- Hibernate ORM com Panache
- Jakarta REST
- Jakarta Bean Validation
- MicroProfile REST Client
- SmallRye JWT
- SmallRye Fault Tolerance
- SmallRye Health
- SmallRye OpenAPI e Swagger UI
- Micrometer e Prometheus
- Python

## 3. Arquitetura
|     Microserviço    | Porta | Banco de dados  |
| Catálogo de Filmes  |  8080 | cinema_catalogo |
| Sessões e Ingressos |  8081 | cinema_sessoes  |

## 4. Pré-requisitos
Para executar o projeto, é necessário possuir:
- JDK 21.
- PostgreSQL instalado e em execução.
- Python 3 com pip.
- Conexão com a internet para baixar as dependências.

Não é necessário instalar o Maven separadamente,
pois os microserviços possuem o Maven Wrapper.

Também não é necessário utilizar Docker.


## 5. Configuração dos bancos de dados
Antes de iniciar os microserviços, certifique-se de que o PostgreSQL esteja em execução na porta 5432.


### 5.1. Criação dos bancos e usuários
Abra um terminal na pasta principal do projeto e execute:
```bash
psql -h localhost -p 5432 -U postgres -d postgres -v ON_ERROR_STOP=1 -f configurar_bancos.sql
```

Informe a senha do administrador do PostgreSQL quando solicitada.

O script criará os seguintes bancos e usuários:
| Banco de dados  |    Usuário    |
| cinema_catalogo | catalogo_user |
| cinema_sessoes  | sessoes_user  |


### 5.2. Definição das senhas
Acesse o PostgreSQL como administrador:
```bash
psql -h localhost -p 5432 -U postgres -d postgres
```

Defina a senha do usuário do Catálogo de Filmes:
```sql
\password catalogo_user
```

Defina a senha do usuário de Sessões e Ingressos:
```sql
\password sessoes_user
```

Informe e confirme as senhas solicitadas.

Para sair do PostgreSQL, execute:
```sql
\q
```

As senhas serão informadas posteriormente por meio de variáveis de ambiente.

As tabelas serão criadas automaticamente pelo Hibernate durante a inicialização dos microserviços.

**Observação:** o script de configuração deve ser executado somente na instalação inicial, quando
os bancos e usuários ainda não existem.


## 6. Configuração da autenticação JWT
O sistema utiliza tokens JWT assinados com chaves RSA para autenticação e controle de acesso aos endpoints.

### 6.1. Instalação das dependências Python
Abra um terminal na pasta principal do projeto e execute:
```bash
python -m pip install -r requirements.txt
```

### 6.2. Geração das chaves
Execute:

```bash
python gerar_chaves.py
```

O script realizará automaticamente:
- Geração da chave privada RSA.
- Geração da chave pública correspondente.
- Distribuição da chave pública para os dois microserviços.

A chave privada não deve ser compartilhada ou incluída no versionamento do projeto.

### 6.3. Geração dos tokens
Execute:
```bash
python gerar_token.py
```

Serão gerados três tokens para demonstração do sistema:

|    Usuário    | Perfil |      E-mail      |
| Administrador | ADMIN  | admin@cinema.com |
|     Maria     |  USER  | maria@email.com  |
|     João      |  USER  | joao@email.com   |

Os tokens possuem validade de uma hora. Após esse período, execute novamente o script 
para gerar novos tokens.


### 6.4. Perfis de acesso
**ADMIN:**
- Cadastrar, atualizar e excluir filmes.
- Cadastrar sessões.
- Consultar filmes, sessões e assentos.
- Consultar ingressos de qualquer cliente.

**USER:**
- Consultar filmes, sessões e assentos.
- Comprar ingressos utilizando seu próprio e-mail.
- Consultar somente seus próprios ingressos.

A autenticação é realizada por meio do cabeçalho HTTP: 
```text
Authorization: Bearer TOKEN
```

### 6.5. Observação sobre a autenticação 
Os scripts de geração de chaves e tokens foram desenvolvidos para fins acadêmicos e de demonstração.

O projeto não possui uma interface de login ou um serviço de cadastro de usuários.

## 7. Execução dos microserviços
Antes de iniciar os microserviços, certifique-se de que:

- O PostgreSQL esteja em execução.
- Os bancos de dados e usuários tenham sido criados.
- As senhas dos usuários tenham sido definidas.
- As chaves JWT tenham sido geradas.

### 7.1. Execução no Windows (PowerShell)
#### Terminal 1 — Catálogo de Filmes
A partir da pasta principal do projeto, execute:
```powershell
cd catalogo-filmes
```

Execute o comando abaixo e informe a senha do banco de dados:
```powershell
$env:CATALOGO_DB_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'Senha do catalogo_user' -AsSecureString)).Password
```

Digite a mesma senha definida para o respectivo usuário do PostgreSQL na seção 5.2. A senha será armazenada temporariamente em uma variável de ambiente.


Inicie o microserviço:
```powershell
.\mvnw.cmd quarkus:dev
```

O serviço estará disponível em:
http://localhost:8080

#### Terminal 2 — Sessões e Ingressos
Abra outro terminal na pasta principal do projeto
e execute:
```powershell
cd sessoes-ingressos
```

Execute o comando abaixo e informe a senha do banco de dados:
```powershell
$env:SESSOES_DB_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'Senha do sessoes_user' -AsSecureString)).Password
```

Digite a mesma senha definida para o respectivo usuário do PostgreSQL na seção 5.2. A senha será armazenada temporariamente em uma variável de ambiente.

Inicie o microserviço:
```powershell
.\mvnw.cmd quarkus:dev '-Ddebug=false'
```

O serviço estará disponível em:
http://localhost:8081


### 7.2. Observações
Os dois microserviços devem permanecer em execução em terminais separados.

A desativação do modo de depuração no segundo microserviço evita conflitos na porta de debug.

As senhas dos bancos de dados são armazenadas temporariamente nas variáveis de ambiente de cada
terminal, evitando sua exposição no código-fonte.

Recomenda-se iniciar primeiro o Catálogo de Filmes e depois o serviço de Sessões e Ingressos.

Para encerrar os serviços, utilize Ctrl+C nos respectivos terminais.


## 8. Endpoints da API
### 8.1. Catálogo de Filmes
URL base: http://localhost:8080

| Método  |                 Endpoint                  |      Funcionalidade       |    Perfil   |
|   POST  | /filmes                                   | Cadastrar filme           | ADMIN       |
|   GET   | /filmes                                   | Listar filmes             | ADMIN, USER |
|   GET   | /filmes/{id}                              | Buscar filme por ID       | ADMIN, USER |
|   PUT   | /filmes/{id}                              | Atualizar filme           | ADMIN       |
|  DELETE | /filmes/{id}                              | Excluir filme             | ADMIN       |
|   GET   | /filmes/buscar?titulo=valor               | Buscar por título         | ADMIN, USER |
|   GET   | /filmes?genero=valor                      | Filtrar por gênero        | ADMIN, USER |
|   GET   | /filmes?classificacao=valor               | Filtrar por classificação | ADMIN, USER |
|   GET   | /filmes?genero=valor&classificacao=valor  | Combinar filtros          | ADMIN, USER |

### 8.2. Sessões e Ingressos
URL base: http://localhost:8081

| Método |       Endpoint         |       Funcionalidade           |   Perfil    |
|  POST  | /sessoes               | Cadastrar sessão               | ADMIN       |
|  GET   | /sessoes               | Listar sessões                 | ADMIN, USER |
|  GET   | /sessoes/{id}          | Buscar sessão por ID           | ADMIN, USER |
|  GET   | /sessoes?filmeId=valor | Listar sessões por filme       | ADMIN, USER |
|  GET   | /sessoes/{id}/assentos | Consultar assentos             | ADMIN, USER |
|  POST  | /sessoes/{id}/compras  | Comprar ingresso               | USER        |
|  GET   | /ingressos/{id}        | Buscar ingresso por ID         | ADMIN, USER |
|  GET   | /ingressos?email=valor | Consultar ingressos por e-mail | ADMIN, USER |

Os usuários com perfil USER somente podem consultar seus próprios ingressos.


### 8.3. Códigos de resposta HTTP
| Código |            Significado                                 |
|   200  | Requisição realizada com sucesso                       |
|   201  | Recurso criado com sucesso                             |
|   204  | Recurso excluído com sucesso                           |
|   400  | Dados inválidos                                        |
|   401  | Autenticação ausente ou inválida                       |
|   403  | Acesso não autorizado                                  |
|   404  | Recurso não encontrado                                 |
|   409  | Conflito, como tentativa de comprar um assento ocupado |
|   500  | Erro interno do servidor                               |
|   503  | Serviço temporariamente indisponível                   |


## 9. Regras de negócio
### 9.1. Catálogo de Filmes
- Todos os campos obrigatórios devem ser preenchidos.
- A duração do filme deve ser maior que zero.
- O filme deve existir para ser atualizado ou excluído.
- A busca por título permite correspondências parciais.
- Os filtros de gênero e classificação não diferenciam letras maiúsculas de minúsculas.

### 9.2. Sessões
- O filme informado deve existir no Catálogo de Filmes.
- A existência do filme é validada por meio do REST Client.
- A data e o horário devem ser futuros no momento do cadastro da sessão.
- O valor do ingresso deve ser maior que zero.
- A capacidade deve estar entre 1 e 100 assentos.
- Os assentos são gerados automaticamente durante o cadastro da sessão.
- Todos os assentos são inicialmente disponibilizados para compra.
- Caso o Catálogo esteja indisponível, o cadastro da sessão não será realizado.

### 9.3. Assentos e ingressos
- O assento deve pertencer à sessão informada.
- Somente assentos disponíveis podem ser comprados.
- O nome e o e-mail do cliente são obrigatórios para compra
- O e-mail deve possuir um formato válido.
- O valor do ingresso corresponde ao valor da sessão.
- Após a compra, o assento recebe o status OCUPADO.
- O ingresso recebe o status COMPRADO.
- Cada assento pode estar associado a apenas um ingresso.
- A compra é realizada dentro de uma transação.
- O bloqueio pessimista e a restrição de unicidade no banco de dados evitam vendas duplicadas.

### 9.4. Segurança
- Os endpoints são protegidos por autenticação JWT.
- As operações são autorizadas conforme o perfil do usuário autenticado.
- O cliente somente pode comprar ingressos utilizando o e-mail associado ao seu token.
- O cliente somente pode consultar seus próprios ingressos.
- O administrador pode consultar os ingressos de qualquer cliente.

### 9.5. Delimitação do escopo
- O sistema realiza a compra direta de ingressos, sem reserva temporária de assentos.
- A compra é registrada no sistema, sem integração com plataformas de pagamento.
- Não existe uma restrição de horário para a compra de ingressos após o início da sessão.


## 10. Requisitos não funcionais
### 10.1. Segurança
- Autenticação utilizando JWT com assinatura RSA.
- Controle de acesso baseado nos perfis ADMIN e USER.
- Isolamento dos bancos de dados por usuários distintos.
- Senhas configuradas por variáveis de ambiente.

### 10.2. Persistência
- Utilização do PostgreSQL.
- Banco de dados independente para cada microserviço.
- Mapeamento objeto-relacional com Hibernate ORM e Panache.
- Controle de transações e integridade dos dados.

### 10.3. Comunicação entre microserviços
- Comunicação HTTP utilizando REST Client.
- Troca de informações no formato JSON.
- Encaminhamento do token JWT para autenticação entre os microserviços.

### 10.4. Tolerância a falhas
Utilização do SmallRye Fault Tolerance:
- Timeout de conexão de 3 segundos.
- Timeout de leitura de 5 segundos.
- Até duas novas tentativas em caso de falha de comunicação.
- Intervalo de 1 segundo entre as tentativas.
- Circuit Breaker para interromper chamadas ao Catálogo quando são identificadas falhas recorrentes.
- Retorno HTTP 503 em caso de indisponibilidade do Catálogo.

### 10.5. Logging
- Registro das requisições HTTP.
- Registro dos códigos de resposta HTTP.
- Identificação do usuário autenticado.
- Registro das operações SQL realizadas pelo Hibernate.

### 10.6. Monitoramento
Utilização do Micrometer com Prometheus para disponibilizar métricas relacionadas a:
- Quantidade de requisições HTTP.
- Tempo de resposta.
- Códigos de resposta HTTP.
- Utilização de memória e CPU.
- Tentativas de comunicação e falhas do Circuit Breaker.

Endpoints de métricas:
- Catálogo: http://localhost:8080/q/metrics
- Sessões: http://localhost:8081/q/metrics

### 10.7. Health Check
Utilização do SmallRye Health para verificar a disponibilidade dos microserviços e suas conexões
com os respectivos bancos de dados.

Endpoints de verificação:
- Catálogo: http://localhost:8080/q/health
- Sessões: http://localhost:8081/q/health

### 10.8. Documentação da API
Utilização do OpenAPI e Swagger UI para disponibilizar a documentação interativa dos endpoints.

Swagger UI:
- Catálogo: http://localhost:8080/q/swagger-ui/
- Sessões: http://localhost:8081/q/swagger-ui/

Documentação OpenAPI:
- Catálogo: http://localhost:8080/q/openapi
- Sessões: http://localhost:8081/q/openapi


## 11. Exemplos de utilização
Com os dois microserviços em execução, gere os tokens conforme as instruções da seção 6.

### 11.1. Cadastrar um filme
Acesse:
http://localhost:8080/q/swagger-ui/

Clique em Authorize e informe o token ADMIN.
Selecione o endpoint POST /filmes, clique em Try it out e informe o seguinte JSON:
```json
{
  "titulo": "Interestelar",
  "sinopse": "Exploradores viajam pelo espaço em busca de um novo lar.",
  "genero": "Ficção Científica",
  "duracao": 169,
  "classificacao": "10",
  "diretor": "Christopher Nolan",
  "dataLancamento": "2014-11-06"
}
```

Resposta esperada: HTTP 201.

Anote o ID do filme retornado.


### 11.2. Cadastrar uma sessão
Acesse:
http://localhost:8081/q/swagger-ui/

Clique em Authorize e informe o token ADMIN.
Selecione o endpoint POST /sessoes e informe:
```json
{
  "filmeId": 1,
  "sala": "Sala 01",
  "dataHora": "2030-01-15T19:00:00",
  "valor": 30.00,
  "capacidade": 10
}
```

Substitua o filmeId pelo ID do filme cadastrado anteriormente e utilize uma data futura.

Resposta esperada: HTTP 201.

Anote o ID da sessão retornada.


### 11.3. Consultar os assentos
Selecione o endpoint GET /sessoes/{id}/assentos.

Informe o ID da sessão cadastrada.

Resposta esperada: HTTP 200, contendo os dez assentos disponíveis.

Anote o ID de um assento disponível.


### 11.4. Comprar um ingresso
Altere a autenticação no Swagger UI para o token USER correspondente à cliente Maria.

Selecione o endpoint POST /sessoes/{id}/compras.
Informe o ID da sessão e o seguinte JSON:
```json
{
  "assentoId": 1,
  "nomeCliente": "Maria",
  "emailCliente": "maria@email.com"
}
```

Substitua o assentoId pelo ID do assento disponível.

Resposta esperada: HTTP 201.

O ingresso será registrado com o status COMPRADO e o assento receberá o status OCUPADO.


### 11.5. Consultar os ingressos
Utilizando o token USER da cliente Maria, selecione o endpoint GET /ingressos.

Informe o parâmetro email: 
maria@email.com

Resposta esperada: HTTP 200, contendo os ingressos da cliente.


### 11.6. Verificar a proteção contra vendas duplicadas
Repita a compra utilizando o mesmo assento.

Resposta esperada: HTTP 409, indicando que o assento não está disponível.


## 12. Testes realizados
Os testes foram realizados manualmente por meio de requisições HTTP utilizando o curl, consultas
ao PostgreSQL e verificações dos recursos de monitoramento.

### 12.1. Catálogo de Filmes
|             Teste             | Resultado |
| Cadastro de filme             | Sucesso   |
| Listagem de filmes            | Sucesso   |
| Consulta por ID               | Sucesso   |
| Atualização de filme          | Sucesso   |
| Exclusão de filme             | Sucesso   |
| Busca por título              | Sucesso   |
| Filtro por gênero             | Sucesso   |
| Filtro por classificação      | Sucesso   |
| Combinação de filtros         | Sucesso   |
| Cadastro com dados inválidos  | HTTP 400  |
| Consulta de filme inexistente | HTTP 404  |


### 12.2. Sessões e Ingressos
|                   Teste                  |             Resultado               |
| Cadastro de sessão                       | Sucesso                             |
| Geração automática de assentos           | Sucesso                             |
| Consulta de sessões                      | Sucesso                             |
| Filtro de sessões por filme              | Sucesso                             |
| Consulta de assentos                     | Sucesso                             |
| Compra de ingresso                       | Sucesso                             |
| Consulta de ingresso por ID              | Sucesso                             |
| Consulta de ingressos por e-mail         | Sucesso                             |
| Cadastro de sessão com filme inexistente | HTTP 400                            |
| Cadastro com capacidade inválida         | HTTP 400                            |
| Cadastro com data passada                | HTTP 400                            |
| Cadastro com valor inválido              | HTTP 400                            |
| Compra com e-mail inválido               | HTTP 400                            |
| Compra de assento inexistente            | HTTP 404                            |
| Compra de assento de outra sessão        | HTTP 404                            |
| Compra de assento ocupado                | HTTP 409                            |
| Tentativas concorrentes de compra        | Uma compra aceita e outra rejeitada |

### 12.3. Segurança
|                Teste                      | Resultado |
| Requisição sem token                      | HTTP 401  |
| Requisição com token inválido             | HTTP 401  |
| Acesso com perfil autorizado              | Sucesso   |
| Acesso com perfil não autorizado          | HTTP 403  |
| Consulta de ingresso de outro cliente     | HTTP 403  |
| Compra utilizando e-mail de outro cliente | HTTP 403  |
| Acesso cruzado entre bancos de dados      | Negado    |


### 12.4. Comunicação e monitoramento
|                  Teste                      |  Resultado  |
| Comunicação entre os microserviços          | Sucesso     |
| Indisponibilidade do Catálogo               | HTTP 503    |
| Tentativas automáticas de comunicação       | Verificadas |
| Abertura do Circuit Breaker                 | Verificada  |
| Independência dos microserviços             | Verificada  |
| Health Check dos dois serviços              | UP          |
| Disponibilidade das métricas                | Sucesso     |
| Registro das requisições nos logs           | Verificado  |
| Disponibilidade do Swagger UI               | Sucesso     |
| Restrição UNIQUE para ingressos por assento | Verificada  |


### 12.5. Considerações sobre os testes
- Os testes foram realizados durante o desenvolvimento do projeto, em ambiente Windows.
- A execução integrada dos dois microserviços foi validada no Windows.
- Não foi implementada uma suíte de testes automatizados. 
- Os resultados apresentados correspondem às verificações manuais realizadas durante o desenvolvimento.

### 12.6 Validação da instalação a partir do GitHub
O projeto foi clonado em um novo diretório para validar as instruções de instalação e execução.

| Verificação | Resultado |
| Clonagem do repositório | Aprovado |
| Instalação das dependências Python em ambiente virtual isolado | Aprovado |
| Geração das chaves JWT | Aprovado |
| Geração dos tokens de autenticação | Aprovado |
| Compilação e inicialização dos dois microserviços | Aprovado |
| Health Check dos dois microserviços | Aprovado |
| Autenticação JWT nos dois microserviços | Aprovado |
| Criação automática das tabelas em bancos vazios | Aprovado |
| Criação automática da restrição de unicidade de ingressos por assento | Aprovado |

A validação foi realizada no Windows, utilizando bancos de dados temporários inicialmente vazios e os usuários do PostgreSQL previamente configurados.

Após a conclusão dos testes, os bancos temporários foram removidos, preservando os bancos e os dados originais do projeto.


## 13. Referências
- Quarkus — Documentação oficial:
  https://quarkus.io/guides/

- Hibernate ORM com Panache:
  https://quarkus.io/guides/hibernate-orm-panache

- REST Client:
  https://quarkus.io/guides/rest-client

- Bean Validation:
  https://quarkus.io/guides/validation

- Segurança com JWT:
  https://quarkus.io/guides/security-jwt

- SmallRye Fault Tolerance:
  https://quarkus.io/guides/smallrye-fault-tolerance

- SmallRye Health:
  https://quarkus.io/guides/smallrye-health

- Micrometer:
  https://quarkus.io/guides/telemetry-micrometer

- OpenAPI e Swagger UI:
  https://quarkus.io/guides/openapi-swaggerui

- PostgreSQL — Documentação oficial:
  https://www.postgresql.org/docs/

- PyJWT:
  https://pyjwt.readthedocs.io/

- Cryptography:
  https://cryptography.io/en/latest/