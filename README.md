# 🐛 botzinho_avisafreela

Bot de Telegram que me avisa **quando sai projeto novo no 99Freelas**, poucos minutos depois de ser publicado.

## 💡 Por que eu criei

No 99Freelas, um projeto novo recebe dezenas de propostas nas primeiras horas, e quem chega primeiro com uma proposta bem feita sai na frente. O aviso por e-mail da plataforma chegava tarde demais: quando eu abria o projeto, ele já tinha mais de 100 propostas.

Então programei um bot que verifica a lista de projetos a cada 10 minutos e me manda uma mensagem no Telegram assim que aparece algo que combina comigo:

```
🆕 Criação de site para clínica
⏱ há 4 min · 📨 2 propostas
https://www.99freelas.com.br/project/criacao-de-site-para-clinica-803520
```

## ⚙️ Como funciona

1. A cada 10 minutos, o bot baixa a página pública de projetos (categoria Web, Mobile & Software, ordenada por mais recentes).
2. Lê título, link, data de publicação e número de propostas de cada projeto com **Jsoup**.
3. Filtra pelo título: o projeto precisa ter pelo menos uma palavra de interesse e nenhuma palavra ignorada.
4. Confere no banco se já avisou sobre esse projeto antes. Se não, manda a mensagem no Telegram e marca como visto.

Na primeira execução, ele só marca os projetos atuais como vistos e avisa que está ligado. Assim não chega uma enxurrada de projetos antigos.

## 🛠️ Tecnologias

- **Java 21**
- **Spring Boot 4**: agendamento com `@Scheduled` e injeção de dependências
- **RestClient**: chamadas à API do Telegram
- **Jsoup**: leitura e extração de dados do HTML
- **Spring Data JPA + H2**: guarda os projetos já avisados (em arquivo, pra não repetir aviso depois de reiniciar)

## 📁 Estrutura

```
src/main/java/dev/vany/avisa_freela/
├── AvisaFreelaApplication.java   # classe principal, liga o agendamento
├── MonitorFreelas.java           # junta tudo: busca, filtra, avisa e salva
├── FreelasScraper.java           # lê a página do 99Freelas
├── TelegramClient.java           # envia mensagens pelo Telegram
├── Projeto.java                  # record com os dados de um projeto
├── ProjetoVisto.java             # entidade: projetos já avisados
└── ProjetoVistoRepository.java   # acesso ao banco
```

## 🚀 Como rodar

### 1. Crie seu bot no Telegram

1. No Telegram, fale com o **@BotFather**, mande `/newbot` e siga os passos. Ele te dá um **token**.
2. Mande qualquer mensagem pro seu bot novo.
3. Acesse `https://api.telegram.org/bot<SEU_TOKEN>/getUpdates` e copie o número em `"chat":{"id": ...}`. Esse é o seu **chat_id**.

### 2. Configure as variáveis de ambiente

O token **não fica no código**. O bot lê duas variáveis de ambiente:

| Variável | O que é |
|---|---|
| `TELEGRAM_TOKEN` | token do bot, dado pelo BotFather |
| `TELEGRAM_CHAT_ID` | o ID da conversa pra onde o bot manda os avisos |

### 3. Rode

Precisa do **Java 21** instalado.

```bash
export TELEGRAM_TOKEN=seu_token
export TELEGRAM_CHAT_ID=seu_chat_id
./mvnw spring-boot:run
```

No IntelliJ, dá pra colocar as variáveis em **Run → Edit Configurations → Environment variables**.

## 🔧 Personalizando

Tudo fica no `src/main/resources/application.properties`:

| Propriedade | Pra que serve |
|---|---|
| `freelas.url` | página de projetos que o bot lê (dá pra trocar a categoria) |
| `freelas.palavras` | palavras de interesse, separadas por vírgula. Se ficar vazio, avisa todos os projetos |
| `freelas.ignorar` | palavras que fazem o projeto ser descartado |
| `freelas.intervalo-ms` | intervalo entre verificações, em milissegundos (`600000` = 10 min) |

## 🧠 O que aprendi construindo

- **O Jsoup não roda JavaScript.** O texto "há 48 minutos" que aparece no navegador é calculado por JS. No HTML que chega do servidor, só existe um timestamp num atributo (`cp-datetime`). Ler esse timestamp acabou sendo melhor, porque é a data exata.
- **Filtros na sessão x filtros na URL.** Logada, o site guarda os filtros na minha sessão. O bot acessa sem login, então precisei achar a URL com os filtros na query string (`?order=mais-recentes&categoria=...`).
- **Ordem importa: primeiro avisa, depois salva.** Se o Telegram falhar, o projeto não é marcado como visto e o bot tenta de novo na próxima rodada.
- **Um bot que roda sozinho precisa de `try/catch` em volta da tarefa agendada.** Senão, um erro de rede pode derrubar o agendamento.

## ⚠️ Limitações

- O filtro olha só o **título**, não a descrição.
- O filtro procura pedaços de palavra: `api` também casa com "ter**api**a".
- Se o 99Freelas mudar o HTML da página, o scraper precisa ser ajustado.
- Por enquanto, roda só enquanto meu computador está ligado.

## 🗺️ Próximos passos

- [ ] Rodar 24h num servidor
- [ ] Filtrar também pela descrição
- [ ] Comandos no Telegram pra mudar as palavras sem reiniciar o bot

## 🤝 Uso responsável

O bot só **lê** a página pública de projetos, uma vez a cada 10 minutos, e **não envia propostas automaticamente**. Quem escreve e manda cada proposta sou eu.

---

Feito por **Vania Melo** 💜

[GitHub](https://github.com/Vany005) · [LinkedIn](https://www.linkedin.com/in/vania-melo/) · [TikTok @vany.dev](https://www.tiktok.com/@vany.dev)