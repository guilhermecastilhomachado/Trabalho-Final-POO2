# 📚 Sistema de Biblioteca UFU - Versão 3.0 ⚡

## 🌟 Visão Geral

O **Sistema de Biblioteca UFU** é uma aplicação web robusta desenvolvida em **Spring Boot** que oferece uma solução completa para gerenciamento de bibliotecas universitárias. Com uma interface moderna e intuitiva, o sistema implementa múltiplos padrões de projeto e princípios de desenvolvimento, proporcionando uma experiência rica tanto para usuários quanto para administradores.

## ✨ Principais Funcionalidades

### 🎯 Para Usuários (Estudantes e Professores)
- **📖 Catálogo de Livros**: Navegação completa pelo acervo com busca avançada e filtros por categoria
- **🔍 Busca Inteligente**: Campo de pesquisa em tempo real por título, autor ou categoria
- **🔄 Sistema de Empréstimos**: Processo simplificado com validação anti-duplicação
- **📅 Calendário Lateral Integrado**: Acompanhamento visual de prazos e vencimentos em todas as páginas
- **🔔 Notificações Inteligentes**: Avisos automáticos com cores diferenciadas por status
- **💰 Gestão de Multas**: Sistema transparente com cálculo automático de juros
- **👤 Cadastro Personalizado**: Seleção entre perfil de Estudante ou Professor

### 🛡️ Para Administradores
- **👥 Gestão de Usuários**: Controle completo de cadastros e permissões
- **📊 Dashboard Administrativo**: Visualização de estatísticas em tempo real
- **🔧 Configurações Avançadas**: Parâmetros personalizáveis do sistema
- **📈 Relatórios Detalhados**: Análises de uso e performance
- **📚 Gerenciamento de Livros**: CRUD completo com modal elegante

## 🚀 Funcionalidades Principais (Versão 3.0)

### 📅 **Calendário Lateral Revolucionário**
- **🎨 Design Moderno**: Calendário fixo no lado esquerdo da tela com visual elegante
- **📱 Responsivo**: Adaptável para diferentes tamanhos de tela
- **🎯 Minimizável**: Botão para expandir/recolher o calendário
- **🎨 Eventos Categorizados com Cores**: 
  - 📚 **Verde**: Empréstimos realizados
  - ⚠️ **Amarelo**: Vencimento próximo (2 dias)
  - 🚨 **Vermelho**: Empréstimos vencidos
  - 📅 **Azul**: Dia atual
- **📊 Estatísticas Dinâmicas**: 
  - Contador de empréstimos ativos
  - Avisos de vencimentos próximos
  - Alertas de empréstimos vencidos
- **🎭 Interativo**: Clique nos eventos para ver detalhes
- **🌍 Localizado**: Interface em português brasileiro

### 🔍 **Sistema de Busca Avançado**
- **⚡ Busca em Tempo Real**: Filtragem instantânea conforme você digita
- **🏷️ Filtros por Categoria**: Botões elegantes para filtrar por gênero
- **📊 Contador Dinâmico**: Mostra quantos livros foram encontrados
- **❌ Limpar Filtros**: Botão para resetar busca e filtros
- **🔍 Placeholder Intuitivo**: Orientações claras sobre como buscar

### 🛡️ **Sistema Anti-Duplicação Avançado**
- **🚫 Validação Inteligente**: Impede empréstimos duplicados do mesmo livro
- **💬 Mensagens Contextuais**: Feedback específico sobre o status do empréstimo
- **📊 Controle de Estoque**: Atualização automática de quantidades disponíveis
- **⚠️ Alertas Visuais**: Indicadores de disponibilidade por cores

### 💾 **Banco de Dados Robusto**
- **📚 100+ Livros**: Catálogo diversificado com obras clássicas e modernas
- **👥 Usuários Padrão**: Admin, professores e estudantes pré-cadastrados
- **🔐 Senhas Criptografadas**: Segurança com BCrypt
- **💽 Persistência H2**: Banco de dados embarcado com dados mantidos

### 🎨 **Interface Moderna e Elegante**
- **🌈 Gradientes Modernos**: Visual profissional e atraente
- **🎭 Animações Suaves**: Hover effects e transições
- **📱 Bootstrap 5.3**: Framework CSS mais recente
- **🎯 UX Intuitiva**: Interface clara e fácil de usar
- **🔥 Navbar Fixa**: Navegação sempre acessível

## 🛠️ Tecnologias Utilizadas

### Backend
- **☕ Java 17** - Linguagem principal
- **🌱 Spring Boot 3.1.5** - Framework web
- **🔒 Spring Security** - Autenticação e autorização
- **🗄️ Spring Data JPA** - Persistência de dados
- **🐘 H2 Database** - Banco de dados em memória/arquivo
- **🔧 Maven** - Gerenciamento de dependências

### Frontend
- **🎨 Thymeleaf** - Template engine
- **📱 Bootstrap 5.3** - Framework CSS
- **🎭 Bootstrap Icons** - Ícones elegantes
- **📅 FullCalendar.js 6.1** - Calendário avançado
- **⚡ JavaScript ES6** - Interatividade
- **🎯 CSS3** - Estilos personalizados

### Padrões de Projeto Implementados
- **🏭 Factory Method** - Criação de diferentes tipos de usuários
- **🎨 Decorator** - Cálculo dinâmico de multas
- **🏗️ Builder** - Construção de objetos complexos
- **📋 Strategy** - Diferentes estratégias de empréstimo por tipo de usuário
- **🔄 State** - Gerenciamento de estados de multas
- **⛓️ Chain of Responsibility** - Validação em cadeia
- **🏛️ MVC** - Arquitetura Model-View-Controller
- **🎯 Repository** - Abstração de acesso a dados
- **💼 Service Layer** - Lógica de negócio

### Princípios SOLID Aplicados
- **S** - Single Responsibility Principle
- **O** - Open/Closed Principle
- **L** - Liskov Substitution Principle
- **I** - Interface Segregation Principle
- **D** - Dependency Inversion Principle

## 🚀 Como Executar o Projeto

### ✅ Pré-requisitos
- **☕ Java 17 ou superior**
- **📦 Maven 3.6+** (ou usar o wrapper incluído)
- **💻 IDE** (IntelliJ IDEA, Eclipse, VS Code)
- **🌐 Navegador moderno**

### 📥 Instalação

1. **📂 Clone o repositório:**
   ```bash
   git clone https://github.com/seu-usuario/ufu_poo2_trabalho_final.git
   cd ufu_poo2_trabalho_final
   ```

2. **🔧 Execute o projeto:**
   ```bash
   # Windows
   .\mvnw.cmd spring-boot:run
   
   # Linux/Mac
   ./mvnw spring-boot:run
   ```

3. **🌐 Acesse a aplicação:**
   - URL: `http://localhost:8080`
   - H2 Console: `http://localhost:8080/h2-console`

### 🔑 Credenciais de Acesso

#### 👑 Administrador
- **Email:** `admin@ufu.br`
- **Senha:** `admin`

#### 👨‍🏫 Professores
- **Email:** `prof.silva@ufu.br` | **Senha:** `123456`
- **Email:** `prof.oliveira@ufu.br` | **Senha:** `123456`

#### 🎓 Estudantes
- **Email:** `ana.costa@ufu.br` | **Senha:** `123456`
- **Email:** `carlos.santos@ufu.br` | **Senha:** `123456`

## 📊 Funcionalidades Detalhadas

### 📚 Gestão de Livros
- ✅ Cadastro com categorização automática
- ✅ Busca por título, autor ou categoria
- ✅ Controle de disponibilidade em tempo real
- ✅ Validação de empréstimos duplicados
- ✅ Interface admin para CRUD completo

### 👥 Gestão de Usuários
- ✅ Cadastro com seleção de perfil (Estudante/Professor)
- ✅ Autenticação segura com Spring Security
- ✅ Diferentes níveis de acesso por tipo de usuário
- ✅ Criptografia de senhas com BCrypt

### 📅 Sistema de Calendário
- ✅ Calendário lateral com FullCalendar.js
- ✅ Eventos coloridos por status de empréstimo
- ✅ Estatísticas em tempo real
- ✅ Navegação temporal intuitiva
- ✅ Responsivo para mobile

### 🔔 Notificações e Alertas
- ✅ Avisos visuais de vencimento
- ✅ Códigos de cores por urgência
- ✅ Contadores dinâmicos
- ✅ Feedback contextual

## 🎯 Diferenciais do Sistema

### 🏆 Qualidade de Código
- **📏 Código Limpo**: Seguindo boas práticas
- **🧪 Testabilidade**: Arquitetura preparada para testes
- **📚 Documentação**: Comentários e README detalhados
- **🔄 Manutenibilidade**: Estrutura modular e organizada

### 🎨 Experiência do Usuário
- **🎭 Interface Intuitiva**: Design centrado no usuário
- **⚡ Performance**: Carregamento rápido e responsivo
- **📱 Mobile-First**: Funciona perfeitamente em dispositivos móveis
- **🌈 Visual Atraente**: Gradientes e animações modernas

### 🛡️ Segurança
- **🔐 Autenticação Robusta**: Spring Security
- **🔒 Autorização por Perfil**: Controle granular de acesso
- **🛡️ Validação de Dados**: Proteção contra entradas maliciosas
- **🔑 Senhas Criptografadas**: Hash seguro com BCrypt

## 🔄 Próximas Versões

### 📋 Roadmap
- **📊 Relatórios Avançados**: Dashboards com gráficos
- **📱 PWA**: Progressive Web App
- **🔔 Notificações Push**: Alertas em tempo real
- **🌐 API REST**: Endpoints para integração
- **📄 Exportação PDF**: Relatórios em PDF
- **🔍 Busca Elasticsearch**: Busca mais avançada

## 👨‍💻 Desenvolvimento do Projeto

Este projeto foi desenvolvido com muito carinho para a disciplina **Programação Orientada a Objetos II** da 
**Universidade Federal de Uberlândia (UFU)**.

---

## 📄 Licença

Este projeto é desenvolvido para fins acadêmicos na disciplina de POO2 - UFU.

**© 2024 Universidade Federal de Uberlândia - Todos os direitos reservados.**
