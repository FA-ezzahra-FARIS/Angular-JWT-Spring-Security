# ============================================================
# TP05 — Gestion bancaire avec AI Chatbot (RAG)
# ============================================================

**Module :** Architecture JEE et Systèmes Distribués

**Vidéos :**
- [Présentation](https://www.youtube.com/watch?v=x6gFWmRxNPE)
- [Backend](https://www.youtube.com/watch?v=muuFQWnCQd0) | [Backend 2](https://www.youtube.com/watch?v=PTI8cniOXLc)
- [Client Angular](https://www.youtube.com/watch?v=bOoPKctcE0s)
- [JWT Security](https://www.youtube.com/watch?v=n65zFfl9dqA)
- [Chatbot Telegram RAG](https://www.youtube.com/watch?v=Q12plqwksxk) | [RAG](https://www.youtube.com/watch?v=iIdmOcZcapM)

---

## Objectif

Application full-stack de **gestion de comptes bancaires** avec :
- Backend **Spring Boot 3** (REST, JPA, Swagger)
- Frontend **Angular 18** (CRUD, dashboard Chart.js)
- **Spring Security + JWT**
- **Chatbot RAG** (OpenAI) intégré à l'application web
- Extension **Telegram** (optionnelle, voir ci-dessous)

---

## Prérequis

| Outil | Version |
|-------|---------|
| Java | 17+ |
| Maven | 3.x |
| Node.js | 18+ |
| Angular CLI | 18+ |
| MySQL | 8.x (optionnel, profil `mysql`) |
| Clé OpenAI | Variable `OPENAI_API_KEY` ou `application-local.properties` |

> **Important :** ne jamais committer la clé OpenAI sur GitHub.

---

## Structure du projet

```
tp05/
├── backend/                    # Spring Boot REST API
│   ├── pom.xml
│   └── src/main/java/ma/enset/tp05/
│       ├── entities/           # Customer, BankAccount, CurrentAccount, SavingAccount, AccountOperation
│       ├── repositories/       # Spring Data JPA
│       ├── services/           # Couche metier + DTOs
│       ├── web/                # RestControllers
│       ├── security/           # JWT + Spring Security
│       └── chat/               # RAG + OpenAI
├── frontend/                   # Angular 18 SPA
│   └── src/app/
│       ├── pages/              # dashboard, customers, accounts, operations, chat...
│       └── core/               # auth, API, guards
└── README.md
```

---

## Partie 1 — Backend

### Entités JPA

| Entité | Description |
|--------|-------------|
| `Customer` | Client (nom, email) |
| `BankAccount` | Classe mere (heritage SINGLE_TABLE) |
| `CurrentAccount` | Compte courant + decouvert |
| `SavingAccount` | Compte epargne + taux d'interet |
| `AccountOperation` | Operation DEBIT / CREDIT |
| `AppUser` / `Role` | Authentification |

Chaque entite metier etend `AuditableEntity` (`createdAt`, `createdBy`).

### Lancement backend

```bash
cd tp05/backend
mvn spring-boot:run
```

- API : [http://localhost:8080](http://localhost:8080)
- Swagger : [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- H2 Console : [http://localhost:8080/h2-console](http://localhost:8080/h2-console) (admin)

### Configuration OpenAI

Copier `application-local.properties.example` vers `application-local.properties` :

```properties
tp05.openai.api-key=sk-proj-...
```

Ou exporter la variable :

```bash
set OPENAI_API_KEY=sk-proj-...
```

### Tests DAO

```bash
cd tp05/backend
mvn test
```

### MySQL

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

---

## Partie 2 — Client Angular

```bash
cd tp05/frontend
npm install
npm start
```

Application : [http://localhost:4200](http://localhost:4200)

### Comptes demo

| Utilisateur | Mot de passe | Roles |
|-------------|--------------|-------|
| admin | admin | ADMIN, USER |
| user | user | USER |

---

## Partie 3 — Securite JWT

- `POST /api/auth/login` → token JWT
- Header : `Authorization: Bearer <token>`
- `POST /api/auth/change-password` → changement mot de passe
- Gestion utilisateurs (ADMIN) : `/api/users`

---

## Partie 4 — Chatbot RAG

- Base de connaissances : `backend/src/main/resources/rag/knowledge.txt`
- Embeddings OpenAI + recherche par similarite cosinus
- Endpoint web : `POST /api/chat`
- Questions statistiques → reponses depuis le dashboard en temps reel

### Telegram (optionnel)

1. Ajouter au `pom.xml` :

```xml
<dependency>
    <groupId>org.telegram</groupId>
    <artifactId>telegrambots</artifactId>
    <version>6.9.7.1</version>
</dependency>
```

2. Configurer :

```properties
tp05.telegram.enabled=true
tp05.telegram.bot-token=VOTRE_TOKEN
tp05.telegram.bot-username=VOTRE_BOT
```

3. Implementer l'enregistrement du bot (voir `TelegramBotPlaceholder.java` et videos du TP).

---

## Partie 5 — Fonctionnalites supplementaires

| Fonctionnalite | Description |
|----------------|-------------|
| Gestion clients | CRUD + recherche |
| Gestion comptes | Creation courant/epargne, activation, suspension |
| Operations | Debit/Credit avec controle de solde |
| Audit | `createdBy` sur client, compte, operation |
| Utilisateurs | CRUD admin + changement mot de passe |
| Dashboard | Chart.js : repartition comptes, operations/mois, KPIs |
| Chatbot integre | Page `/chat` dans Angular |

---

## Endpoints REST principaux

| Methode | URL | Description |
|---------|-----|-------------|
| POST | `/api/auth/login` | Authentification |
| GET | `/api/customers?keyword=` | Clients |
| GET | `/api/accounts?keyword=&customerId=` | Comptes |
| POST | `/api/operations` | Nouvelle operation |
| GET | `/api/dashboard/stats` | Statistiques |
| POST | `/api/chat` | Chatbot AI |

---

## Build production

```bash
cd tp05/backend && mvn package
cd tp05/frontend && npm run build
```

---

## Conclusion

Ce TP couvre l'architecture JEE complete : couche persistence JPA, services/DTOs, API REST documentee (Swagger), securisation JWT, client Angular SPA avec dashboard analytique, et assistant AI base sur RAG OpenAI.
