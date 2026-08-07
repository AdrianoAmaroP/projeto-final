[README.md](https://github.com/user-attachments/files/30840443/README.md)
# Gateway de API Seguro — projeto acadêmico local

Exemplo de API Gateway feito com Java, Spring Boot e Spring Security. Ele simula a proteção de um serviço interno de pedidos.

O gateway recebe a requisição na porta `8080`, valida o JWT, verifica o papel do usuário e limita requisições por IP. Quando tudo está correto, chama o serviço de pedidos na porta `8081` e adiciona o cabeçalho `X-Gateway-Authenticated: true`. O serviço interno recusa chamadas sem esse cabeçalho.

## O que o projeto demonstra

- JWT assinado com HS256, com validação de assinatura, emissor, expiração e usuário;
- RBAC: `USER` ou `ADMIN` acessa pedidos; somente `ADMIN` acessa `/api/admin`;
- API stateless: CSRF, sessão, formulário de login e HTTP Basic desabilitados;
- rate limit em memória: 10 chamadas por IP a cada minuto;
- headers `Content-Security-Policy`, `X-Content-Type-Options`, `X-Frame-Options`, `Referrer-Policy` e HSTS;
- erros padronizados em JSON, sem stack trace na resposta;
- proteção do backend pelo cabeçalho de confiança criado pelo gateway.

## Pré-requisitos

- JDK 17 ou superior;
- Maven 3.9 ou superior.

## Como executar

Abra dois terminais na pasta deste README.

No primeiro, inicie o serviço interno:

```powershell
mvn -pl pedidos-service spring-boot:run
```

No segundo, inicie o gateway:

```powershell
mvn -pl api-gateway spring-boot:run
```

## Teste rápido no PowerShell

Crie um token de demonstração para um usuário comum. Esse endpoint existe apenas para facilitar a apresentação local.

```powershell
$token = (Invoke-RestMethod -Method Post -Uri "http://localhost:8080/auth/demo-token?usuario=ana&role=USER").token
```

Use o token para acessar os pedidos pelo gateway:

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/pedidos" -Headers @{ Authorization = "Bearer $token" }
```

Crie um token de administrador e acesse a rota exclusiva:

```powershell
$adminToken = (Invoke-RestMethod -Method Post -Uri "http://localhost:8080/auth/demo-token?usuario=professor&role=ADMIN").token
Invoke-RestMethod -Uri "http://localhost:8080/api/admin" -Headers @{ Authorization = "Bearer $adminToken" }
```

## Cenários para demonstrar

| Cenário | Comando / resultado esperado |
| --- | --- |
| Sem token | `GET http://localhost:8080/api/pedidos` retorna `401`. |
| Token USER em pedidos | Retorna `200` e a lista de pedidos. |
| Token USER em admin | `GET /api/admin` retorna `403`. |
| Token ADMIN em admin | Retorna `200`. |
| Backend direto | `GET http://localhost:8081/api/pedidos` retorna `403`. |
| Excesso de chamadas | A 11ª chamada ao gateway dentro de um minuto retorna `429`. |

Exemplo com `curl` para testar o backend diretamente:

```powershell
curl.exe -i http://localhost:8081/api/pedidos
```

Para observar o rate limit, repita a chamada protegida 11 vezes. A resposta inclui `X-RateLimit-Limit`, `X-RateLimit-Remaining` e, ao bloquear, `Retry-After`.

## Rotas

| Aplicação | Método e rota | Acesso |
| --- | --- | --- |
| Gateway | `POST /auth/demo-token` | Público, somente demonstração local |
| Gateway | `GET /api/pedidos` | `USER` ou `ADMIN` |
| Gateway | `GET /api/admin` | `ADMIN` |
| Serviço de pedidos | `GET /api/pedidos` | Cabeçalho `X-Gateway-Authenticated: true` |


## Decisões de segurança e limites didáticos

O JWT usa um segredo local apenas para a demonstração. Em uma aplicação real, o segredo deve estar fora do repositório e o endpoint `/auth/demo-token` deve ser removido, sendo substituído por um provedor de identidade.

O rate limit usa memória da própria aplicação. É simples de estudar, mas não compartilha contadores entre várias instâncias. Em produção, seria necessário Redis, banco ou outro armazenamento compartilhado.

O projeto inicia em HTTP para reduzir a configuração local. Os headers de segurança, inclusive HSTS, já estão configurados; a propriedade `gateway.require-https` e `pedidos.require-https` ativa a exigência de canal seguro quando a aplicação receber uma configuração TLS válida. Para produção, use HTTPS com certificado e rede privada (ou mTLS) entre gateway e backend. O cabeçalho de confiança sozinho não substitui essa proteção de rede.
