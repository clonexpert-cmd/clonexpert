# Configuração do Sistema de Pagamento BlackCat

## Visão Geral
O sistema agora está integrado com o gateway de pagamento BlackCat para processar depósitos de créditos via PIX.

## Características Implementadas

### Sistema de Créditos
- **1 crédito = R$ 1,00**
- **Depósito mínimo: R$ 15,00 (15 créditos)**
- **Clonagem básica (static): 10 créditos**
- **Clonagem avançada (headless): 20 créditos**

### Funcionalidades
- ✅ Criação de pagamentos PIX via BlackCat API
- ✅ Geração de QR Code automático
- ✅ Webhook para confirmação automática de pagamentos
- ✅ Atualização de créditos em tempo real
- ✅ Histórico de transações
- ✅ Interface moderna para depósitos

## Configuração

### 1. Obter Credenciais da BlackCat
1. Acesse o painel da BlackCat
2. Obtenha sua **API Key**
3. Configure a **URL do Webhook**

### 2. Configurar application.properties

Edite o arquivo `src/main/resources/application.properties`:

```properties
# BlackCat Payment Gateway Configuration
blackcat.api.url=https://api.blackcatpagamentos.online/api
blackcat.api.key=SUA_API_KEY_AQUI
blackcat.webhook.url=https://seu-dominio.com/api/webhook/blackcat
```

**Importante:**
- Substitua `SUA_API_KEY_AQUI` pela sua API Key da BlackCat
- Substitua `https://seu-dominio.com` pelo domínio real da sua aplicação
- A URL do webhook DEVE ser acessível publicamente para que a BlackCat possa enviar notificações

### 3. Configurar Webhook na BlackCat

No painel da BlackCat, configure o webhook com:
- **URL:** `https://seu-dominio.com/api/webhook/blackcat`
- **Eventos:** Selecione `transaction.paid` e `transaction.failed`

### 4. Dados do Cliente (Opcional)

O serviço atualmente usa dados fictícios para email, telefone e CPF. Para produção, você deve:

1. Adicionar campos no formulário de depósito
2. Modificar `PaymentService.java` linha 32-35:

```java
BlackCatCreateSaleResponse response = blackCatService.createPixPayment(
    profile.getName(),
    profile.getEmail(), // Adicione campo email no Profile
    profile.getPhone(), // Adicione campo phone no Profile
    profile.getDocument(), // Adicione campo document no Profile
    amountInCents,
    credits,
    externalRef
);
```

## Estrutura Criada

### Entidades
- `Transaction.java` - Armazena transações de pagamento
- `TransactionStatus.java` - Status das transações (PENDING, PAID, CANCELLED, REFUNDED)

### DTOs
- `BlackCatCreateSaleRequest.java` - Request para criar venda
- `BlackCatCreateSaleResponse.java` - Response da criação
- `BlackCatWebhookPayload.java` - Payload do webhook

### Services
- `BlackCatService.java` - Integração com API BlackCat
- `PaymentService.java` - Gerenciamento de pagamentos e transações

### Controllers
- `PaymentController.java` - Rotas de depósito e visualização de pagamento
- `WebhookController.java` - Endpoint para receber webhooks da BlackCat

### Views
- `depositar.html` - Página de seleção de créditos
- `pagamento.html` - Página com QR Code PIX e status

## Rotas Disponíveis

### Páginas
- `GET /depositar` - Página para depositar créditos
- `GET /pagamento/{transactionId}` - Página de pagamento com QR Code
- `POST /depositar` - Criar novo depósito

### API
- `GET /api/transaction/{transactionId}/status` - Consultar status da transação
- `POST /api/webhook/blackcat` - Webhook para BlackCat (pública)

## Testando

### 1. Usuário Admin
Um usuário admin é criado automaticamente ao iniciar a aplicação:
- **Usuário:** admin
- **Senha:** admin
- **Créditos:** 3000

### 2. Fluxo de Teste
1. Faça login com usuário admin
2. Clique em "Depositar" no painel
3. Selecione quantidade de créditos (mínimo 15)
4. Clique em "Gerar PIX"
5. Visualize o QR Code e código PIX
6. Após o pagamento, o webhook atualizará automaticamente os créditos

### 3. Teste de Webhook Local

Para testar localmente, use ferramentas como:
- **ngrok**: Expõe sua aplicação local para a internet
- **localtunnel**: Alternativa ao ngrok

Exemplo com ngrok:
```bash
ngrok http 8080
```

Use a URL gerada no `blackcat.webhook.url`

## Segurança

### Implementado
- ✅ CSRF desabilitado para endpoint de webhook
- ✅ Webhook é público (necessário para BlackCat)
- ✅ Validação de valores mínimos
- ✅ Verificação de propriedade da transação

### Recomendações para Produção
1. **Validar assinatura do webhook** - Adicione verificação de assinatura se disponível na BlackCat
2. **HTTPS obrigatório** - Use certificado SSL em produção
3. **Rate limiting** - Implemente limitação de requisições
4. **Logs de auditoria** - Registre todas as operações financeiras
5. **Backup de dados** - Configure backup automático do banco de dados

## Removido
- ❌ Todos os botões e referências ao WhatsApp foram removidos

## Suporte

Para problemas com a integração BlackCat:
- Documentação: https://docs.blackcatpagamentos.online
- Suporte BlackCat: Contate através do painel

Para problemas com a aplicação:
- Verifique os logs da aplicação
- Confirme as configurações no application.properties
- Teste a conectividade com a API BlackCat
