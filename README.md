# Nulvora — Geek E-commerce

Uma plataforma de e-commerce voltada para o universo geek, desenvolvida com foco em uma API robusta, segurança, integração com serviços externos e recursos de inteligência artificial.

O Nulvora tem como objetivo oferecer uma experiência completa de compra de produtos como mangás, figures, jogos e outros itens do universo geek.

Atualmente, a API e o frontend continuam em desenvolvimento.

Repositório do frontend: https://github.com/filipeavila7/Ecommerce-Nulvora-front.git

## Tecnologias utilizadas

### Backend
- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- Spring AI
- MySQL
- JWT (Access Token e Refresh Token)
- Lombok

### Frontend
- React
- TypeScript
- Vite
- TanStack Query

### Integrações externas
- **Stripe:** processamento de pagamentos, atualmente utilizando o ambiente Sandbox.
- **ViaCEP:** consulta de informações de endereço a partir do CEP.
- **Melhor Envio:** cálculo de fretes e opções de envio.
- **Google Gemini:** modelo de linguagem integrado através do Spring AI para o assistente virtual.

## Funcionalidades implementadas

### Autenticação e autorização
- Autenticação utilizando JWT.
- Controle de acesso baseado em roles com Spring Security.
- Ciclo de renovação de tokens utilizando Refresh Token.
- Diferenciação de permissões entre clientes e administradores.

### Área do cliente
- Cadastro e gerenciamento de endereços.
- Consulta automática de informações de endereço através do ViaCEP.
- Carrinho de compras.
- Lista de desejos (Wishlist).
- Checkout integrado ao Stripe.
- Consulta de pedidos e seus respectivos status.
- Acompanhamento de envios e eventos de rastreamento.
- Avaliações e comentários de produtos.

### Gestão de pedidos
- Criação e gerenciamento de pedidos.
- Armazenamento de snapshots das informações do pedido.
- Integração com Stripe para processamento de pagamentos.
- Controle de expiração de pagamentos pendentes.
- Gerenciamento dos status dos pedidos.
- Integração com Melhor Envio para cálculo de fretes.
- Registro e consulta de eventos de envio.
- Reserva temporária de estoque durante o processo de compra, com controle de concorrência para evitar inconsistências e vendas acima da disponibilidade.

### Catálogo de produtos
- Gerenciamento de produtos e categorias.
- Sistema de variantes e opções de variantes.
- Gerenciamento de imagens dos produtos.
- Sistema de avaliações.
- Cupons de desconto.
- Promoções.

### Área administrativa
- Acesso exclusivo através de permissões administrativas.
- Consulta e gerenciamento dos pedidos recebidos.
- Atualização do processamento dos pedidos.
- Preparação e encaminhamento dos pedidos para envio.

## Inteligência Artificial

Uma das funcionalidades do Nulvora é o **Nulvora AI**, um assistente virtual integrado à plataforma utilizando Spring AI e Google Gemini.

A integração utiliza Tool Calling, permitindo que o modelo de linguagem execute ferramentas disponibilizadas pelo backend para consultar informações reais do catálogo.

Entre suas funcionalidades estão:

- Busca de produtos utilizando filtros dinâmicos.
- Consulta de categorias disponíveis.
- Interpretação de solicitações em linguagem natural.
- Recomendações de produtos com base nas informações retornadas pelas ferramentas.
- Respostas contextualizadas para auxiliar o cliente durante a navegação e compra.

O objetivo é transformar a experiência de busca tradicional em uma interação mais natural, permitindo que o cliente encontre produtos através de uma conversa.

## Próximas implementações

O projeto continua em desenvolvimento e possui algumas funcionalidades planejadas:

- [ ] Finalização do frontend.
- [ ] Implementação da camada SuperAdmin.
- [ ] Gerenciamento administrativo de produtos, variantes e opções de variantes pelo SuperAdmin.
- [ ] Gerenciamento de promoções e cupons pelo SuperAdmin.
- [ ] Sistema de recomendação de produtos baseado em avaliações e visualizações.
- [ ] Ranking de produtos utilizando métricas de interação e avaliações.
- [ ] Relatórios administrativos para acompanhamento das vendas e desempenho da loja.
- [ ] Expansão das funcionalidades do Nulvora AI, delegando novas operações ao assistente.
- [ ] Integração com o ambiente de produção do Stripe.

## Objetivo do projeto

O Nulvora surgiu como um projeto para aplicar conhecimentos de desenvolvimento backend utilizando Java e Spring Boot em um cenário próximo de uma aplicação comercial real.

Durante seu desenvolvimento, foram explorados conceitos como autenticação e autorização, integração com APIs externas, persistência de dados, gerenciamento de transações, processamento de pagamentos, arquitetura de serviços e integração de inteligência artificial.

Mais do que desenvolver um CRUD, a proposta é construir uma aplicação completa, com regras de negócio, diferentes níveis de acesso e funcionalidades que possam evoluir conforme as necessidades da plataforma.

---

**Status:** Em desenvolvimento.

**Desenvolvido por:** Filipe Pereira Viana Ávila
