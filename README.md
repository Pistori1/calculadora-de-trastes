# 🎸 Calculador de Trastes

**API REST para cálculo de posição de trastes em instrumentos de cordas com afinação temperada**

---

## 📋 Visão Geral

Sistema desenvolvido para **Valderrama - Construção de Instrumentos Musicais Artesanais** que calcula com precisão a posição correta dos trastes em violões, guitarras e outros instrumentos de corda.

A aplicação implementa a fórmula matemática de afinação temperada, garantindo que cada traste esteja no posicionamento exato para manter a afinação do instrumento em perfeição acústica.

---

## 🎯 Funcionalidades

✅ **Cálculo de Posição de Trastes** - Baseado em fórmula matemática de acústica musical

✅ **Múltiplos Valores Calculados** - Espaçamento, distância à pestana e à ponte

✅ **Validação de Entrada** - Garante valores realistas (300-1000mm)

✅ **Interface Web Intuitiva** - Simples e fácil de usar para não-técnicos

✅ **API REST Documentada** - Pronta para integração

✅ **Resposta em JSON** - Estrutura clara e bem organizada

✅ **Status de Conexão** - Verifica disponibilidade da API em tempo real

✅ **Exportação de Dados** - Download da tabela em CSV

---

## 🏗️ Arquitetura

```
┌─────────────────────────────────────────┐
│         FRONTEND (HTML/CSS/JS)          │
│     Interface Web - Porta 8080          │
└────────────────┬────────────────────────┘
                 │ HTTP/REST
┌────────────────▼────────────────────────┐
│    API REST (Clojure + Ring + Jetty)    │
│         Porta 3000                      │
└────────────────┬────────────────────────┘
                 │
┌────────────────▼────────────────────────┐
│     LÓGICA DE CÁLCULOS (core.clj)       │
│  - Validações                           │
│  - Fórmulas Matemáticas                 │
│  - Processamento de Dados               │
└─────────────────────────────────────────┘
```

### Stack Tecnológico

| Camada | Tecnologia |
|--------|-----------|
| **Backend** | Clojure 1.11.1 |
| **Web Framework** | Ring + Compojure |
| **Frontend** | HTML5 + CSS3 + JavaScript Puro |
| **API** | REST com JSON |
| **Servidor** | Jetty |
| **Build** | Leiningen |
| **Container** | Docker + Docker Compose |

---

## 📐 Especificação Matemática

### Fórmula Principal

Para cada traste **n**, a distância da pestana é calculada por:

```
d_n = L * (1 - 1 / 2^(n / 12))
```

**Onde:**
- `d_n` = distância do traste n à pestana (mm)
- `L` = comprimento da escala do instrumento (mm)
- `n` = número do traste (1-22)
- Base matemática: **Afinação Temperada** (12 semitons iguais na oitava)

### Cálculos Secundários

**Distância até a Ponte (Rastilho):**
```
distância_ponte = L - d_n
```

**Espaçamento entre Trastes:**
```
Para o 1º traste: espaçamento_1 = d_1

Para demais trastes (n > 1): espaçamento_n = d_n - d_(n-1)
```

### Verificação

No **12º traste**, a distância deve ser **exatamente metade da escala**:
```
d_12 = L / 2
```

**Exemplo com escala de 650mm:**
- 12º traste à pestana: 325.0 mm ✓
- 12º traste à ponte: 325.0 mm ✓

---

## 🚀 Instalação

### Pré-requisitos

- **Java 8+** (para Clojure)
- **Leiningen** (gerenciador de dependências Clojure)
- **Docker + Docker Compose** (recomendado)

### Instalação Local (sem Docker)

```bash
# Clone o repositório
git clone https://github.com/seu-usuario/calculador-trastes.git
cd calculador-trastes

# Instale as dependências
lein deps

# Inicie a API (porta 3000)
lein run

# Em outro terminal, sirva o frontend (porta 8080)
cd frontend
python -m http.server 8080
# Ou use qualquer servidor HTTP (nginx, apache, etc)
```

**Acesse:** http://localhost:8080

### Instalação com Docker Compose (Recomendado)

```bash
# Clone o repositório
git clone https://github.com/seu-usuario/calculador-trastes.git
cd calculador-trastes

# Inicie os serviços
docker-compose up --build

# Aguarde as compilações (pode levar alguns minutos)
```

**Acesse:**
- Frontend: http://localhost:8080
- API: http://localhost:3000

**Para parar os serviços:**
```bash
docker-compose down
```

---

## 📡 Endpoints da API

### POST /calcular-trastes

Calcula a posição de todos os trastes de um instrumento.

**Request:**
```bash
curl -X POST http://localhost:3000/calcular-trastes \
  -H "Content-Type: application/json" \
  -d '{"escala": 650}'
```

**Body:**
```json
{
  "escala": 650
}
```

**Response (200 OK):**
```json
{
  "sucesso": true,
  "escala": 650.0,
  "num_trastes": 22,
  "formula": "d_n = L * (1 - 1 / 2^(n / 12))",
  "unidade": "mm",
  "trastes": [
    {
      "numero": 1,
      "espacamento": 36.48,
      "distancia_ponte": 613.52,
      "distancia_pestana": 36.48
    },
    {
      "numero": 2,
      "espacamento": 34.43,
      "distancia_ponte": 579.08,
      "distancia_pestana": 70.92
    },
    ...
    {
      "numero": 12,
      "espacamento": 19.47,
      "distancia_ponte": 325.0,
      "distancia_pestana": 325.0
    }
  ],
  "verificacao": {
    "12_traste_deve_ser_metade_escala": 325.0,
    "observacao": "No 12º traste, a distância deve ser exatamente metade da escala"
  }
}
```

**Response (400 Bad Request):**
```json
{
  "erro": "Escala muito pequena (mínimo 300mm)",
  "sucesso": false
}
```

### GET /info

Retorna informações sobre a API.

**Request:**
```bash
curl http://localhost:3000/info
```

**Response:**
```json
{
  "nome": "Calculador de Trastes",
  "versao": "1.0.0",
  "descricao": "API para calcular posição de trastes em instrumentos de cordas",
  "endpoints": {
    "calcular": {
      "metodo": "POST",
      "caminho": "/calcular-trastes"
    },
    "info": {
      "metodo": "GET",
      "caminho": "/info"
    }
  }
}
```

### GET /health

Verifica se a API está funcionando (status check).

**Request:**
```bash
curl http://localhost:3000/health
```

**Response:**
```json
{
  "status": "ok",
  "timestamp": "2026-06-03T10:30:45.123Z"
}
```

---

## 📊 Exemplos de Uso

### Exemplo 1: Violão Clássico (escala 650mm)

```bash
curl -X POST http://localhost:3000/calcular-trastes \
  -H "Content-Type: application/json" \
  -d '{"escala": 650}'
```

Retorna tabela com 22 trastes para um violão clássico padrão.

### Exemplo 2: Guitarra Elétrica (escala 635mm)

```bash
curl -X POST http://localhost:3000/calcular-trastes \
  -H "Content-Type: application/json" \
  -d '{"escala": 635}'
```

### Exemplo 3: Viola Caipira (escala 510mm)

```bash
curl -X POST http://localhost:3000/calcular-trastes \
  -H "Content-Type: application/json" \
  -d '{"escala": 510}'
```

---

## 🧪 Testes

Execute os testes unitários:

```bash
cd calculador-trastes
lein test
```

**Testes cobertos:**
- ✅ Validação de entrada (valores positivos, intervalo, tipo)
- ✅ Cálculo do 12º traste (deve ser metade da escala)
- ✅ Espaçamento decrescente (maior espaçamento no início)
- ✅ Estrutura de dados JSON
- ✅ Tratamento de erros

---

## 📁 Estrutura do Projeto

```
calculador-trastes/
├── src/
│   └── calculador/
│       ├── core.clj          # Lógica de cálculos (validações, fórmulas)
│       └── handler.clj       # API REST (endpoints, middleware)
├── frontend/
│   ├── index.html            # Interface web
│   ├── styles.css            # Estilo e responsividade
│   └── app.js                # Lógica JavaScript
├── test/
│   └── calculador/
│       └── core_test.clj     # Testes unitários
├── project.clj               # Configuração Leiningen (dependências)
├── Dockerfile                # Container da API
├── docker-compose.yml        # Orquestração dos serviços
└── README.md                 # Este arquivo
```

---

## 🎨 Interface Web

A aplicação frontend oferece uma experiência intuitiva:

1. **Campo de Entrada** - Digite a escala do instrumento (300-1000mm)
2. **Botão Calcular** - Dispara o cálculo
3. **Validação** - Feedback imediato sobre entrada inválida
4. **Tabela de Resultados** - Exibe todos os 22 trastes com:
   - Número do traste
   - Espaçamento entre trastes (mm)
   - Distância ao rastilho/ponte (mm)
   - Distância à pestana (mm)
5. **Verificação** - Mostra que o 12º traste é metade da escala
6. **Exportar CSV** - Baixa tabela para uso posterior
7. **Status de Conexão** - Indica se API está disponível

### Recursos Adicionais

- 📱 **Responsividade** - Funciona em desktop, tablet e mobile
- 🌙 **Modo Impressão** - Otimizado para imprimir tabela
- 🔄 **Verificação de Conexão** - Status em tempo real
- ♿ **Acessibilidade** - Semântica HTML adequada

---

## 🚀 Deployment

### Deployment Local (Desenvolvimento)

```bash
docker-compose up --build
```

### Deployment em Produção

#### Opção 1: AWS EC2

```bash
# Criar instância EC2 (t2.micro ou maior)
# SSH para a instância
ssh -i key.pem ubuntu@your-ec2-ip

# Instalar Docker e Docker Compose
sudo apt update
sudo apt install -y docker.io docker-compose

# Clone e inicie
git clone <repo>
cd calculador-trastes
sudo docker-compose up -d
```

#### Opção 2: Heroku

```bash
heroku login
heroku container:login
git clone <repo>
cd calculador-trastes
heroku create seu-app-name
heroku container:push web
heroku container:release web
```

#### Opção 3: DigitalOcean App Platform

Usando Docker Compose no painel do DigitalOcean.

---

## 📚 Documentação Técnica

### Funções Clojure Principais

#### `validar-escala [escala]`
Valida se a escala é um número positivo no intervalo realista.

#### `calcular-posicao-traste [escala n]`
Calcula a distância da pestana até o traste n usando a fórmula matemática.

#### `gerar-tabela-trastes [escala & options]`
Gera a tabela completa com todos os trastes e cálculos.

### API REST

Construída com:
- **Ring** - Framework web minimalista
- **Compojure** - Roteamento HTTP
- **ring-json** - Middleware JSON
- **ring-cors** - Suporte CORS

---

## 🐛 Troubleshooting

### Erro: "Port 3000 already in use"

```bash
# Encontre o processo
lsof -i :3000

# Mate o processo
kill -9 <PID>

# Ou use outra porta
lein run 3001
```

### Erro: "Connection refused"

1. Verifique se a API está rodando
2. Verifique se está na porta correta (3000)
3. Verifique CORS (já configurado no projeto)

### Frontend não conecta com API

1. Verifique se API está rodando em http://localhost:3000
2. Verifique console do navegador (F12) para erros
3. Verifique o endpoint /health

### Docker build falha

```bash
# Limpe containers e imagens
docker-compose down --rmi all

# Rebuild
docker-compose up --build
```

---

## 🔐 Segurança

- ✅ Validação de entrada no servidor (não confia no cliente)
- ✅ CORS configurado apropriadamente
- ✅ Tipos de dados verificados
- ✅ Tratamento de exceções com mensagens seguras
- ✅ Sem injeção SQL/código (API JSON)

---

## 📈 Roadmap de Melhorias Futuras

- [ ] **Banco de Dados** - Persistir cálculos anteriores
- [ ] **Múltiplos Instrumentos** - Suporte para diferentes afinações
- [ ] **Gráficos** - Visualização dos trastes
- [ ] **API GraphQL** - Alternativa a REST
- [ ] **Autenticação** - Usuários e histórico
- [ ] **Aplicativo Mobile** - React Native ou Flutter
- [ ] **Integração com 3D** - Modelo visual do instrumento
- [ ] **Suporte para Instrumento Sem Trastes** - Cálculos adicionais

---

## 📞 Suporte

**Valderrama - Construção de Instrumentos Musicais Artesanais**

- 📱 WhatsApp: +55 11 97334-4545
- 📧 Email: contato@valderramaluthier.com.br
- 🌐 Website: qualitsys.com.br/valderrama

---

## 👥 Equipe de Desenvolvimento

**Instituto Mauá de Tecnologia - Disciplina de Programação Funcional com Clojure**

- **Professor:** Prof. Dr. Aparecido V. de Freitas
- **Estudantes:** [Adicionar nomes dos componentes do grupo]
- **Parceira:** Valderrama - Construção de Instrumentos Musicais Artesanais

---

## 📄 Licença

MIT License - Use livremente em projetos pessoais e comerciais

---

## 🙏 Agradecimentos

Obrigado à Valderrama por fornecer o contexto real e domínio do problema de lutheria, tornando este projeto educacional e prático simultaneamente.

---

**Desenvolvido com ❤️ para a comunidade de músicos e luthiers**

*Versão 1.0.0 - Junho de 2026*
