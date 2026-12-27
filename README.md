# AutoVenditaPermuta API

REST API per un concessionario online. Gestisce il catalogo auto, il salvataggio delle configurazioni, i preventivi con e senza permuta e il successivo flusso di ordine e ritiro.

Il progetto nasce da una traccia universitaria ed è stato esteso come progetto personale per approfondire la progettazione di API REST, la persistenza e l’autorizzazione per ruolo.

## Funzionalità

- **Catalogo** — Ricerca per marca e modello, filtri per marca, categoria, alimentazione e cambio, paginazione e lista delle marche disponibili.
- **Configurazioni** — Selezione di colore e optional, salvataggio, consultazione ed eliminazione delle configurazioni del cliente.
- **Preventivi** — Richiesta con o senza permuta, scelta della sede di ritiro e caricamento facoltativo delle foto dell’usato.
- **Backoffice** — Consultazione paginata delle richieste in valutazione, filtro per utente, marca e sede, dettaglio e finalizzazione della permuta.
- **Ordini** — Creazione da un preventivo, registrazione dell’acconto, calcolo del saldo residuo e data prevista di consegna a 30 giorni dalla creazione dell’ordine. Il saldo viene gestito a livello applicativo, con pagamenti simulati.
- **Amministrazione** — Creazione di auto, optional e sedi di ritiro, gestione degli account del personale, ricerca paginata e resoconto di preventivi e ordini.

### Dal preventivo all’ordine

1. Il cliente salva una configurazione e chiede un preventivo, indicando la sede di ritiro.
2. Un preventivo **senza permuta** nasce `FINALIZED`. Un preventivo **con permuta** nasce `PENDING` e mantiene il prezzo della configurazione fino alla valutazione dell’usato.
3. Il personale inserisce il valore riconosciuto per la permuta. Il backend aggiorna il totale e porta il preventivo a `FINALIZED`.
4. Il cliente inserisce l’acconto e crea l’ordine. Il backend calcola il saldo residuo. Lo stato dell’ordine è `NOT_READY` finché resta un saldo da pagare e `READY` quando il saldo è a zero.

## Architettura e tecnologie

- **Controller REST** — Espongono gli endpoint e gestiscono i parametri HTTP.
- **Service** — Contengono le regole del catalogo, delle configurazioni, dei preventivi e degli ordini.
- **Repository e adapter** — Le interfacce di persistenza sono separate dagli adapter che usano Spring Data JPA e Hibernate.
- **DTO** — Definiscono il formato delle richieste, delle risposte paginate e dei resoconti.
- **Security** — Spring Security e un filtro JWT personalizzato gestiscono autenticazione stateless e autorizzazioni per ruolo.

Lo stack comprende **Java 17**, **Spring Boot 4.0.2**, **Spring MVC**, **Spring Security**, **Spring Data JPA**, **Hibernate**, **PostgreSQL**, **Supabase Storage** e **Maven**. Supabase ospita le immagini del catalogo e le foto dell’usato. Nel dettaglio delle permute, le foto vengono esposte tramite URL firmati.

## Avvio in locale

Servono **Java 17 o superiore**, un database **PostgreSQL** e un progetto **Supabase** con i bucket per catalogo e permute. Il repository include il Maven Wrapper.

Crea il file di configurazione locale a partire dal [modello di esempio](src/main/resources/application-example.properties).

```bash
test -e src/main/resources/application.properties || \
  cp src/main/resources/application-example.properties src/main/resources/application.properties
```

Nel file locale usa le proprietà lette dall’applicazione.

| Configurazione | Proprietà |
| --- | --- |
| Database PostgreSQL | `spring.datasource.url`, `spring.datasource.username`, `spring.datasource.password` |
| Profilo di persistenza | `spring.profiles.active=db` |
| Primo amministratore | `app.admin1.username=admin`, `app.admin1.password` |
| JWT | `security.jwt.secret`, `security.jwt.issuer`, `security.jwt.expiration-minutes`, `security.jwt.header`, `security.jwt.prefix` |
| Supabase Storage | `supabase.url`, `supabase.servicekey`, `supabase.bucket.catalog`, `supabase.bucket.tradein` |

Imposta password e chiavi nel file locale, escluso da Git. Per caricare i dati di esempio da CSV, abilita `app.import.enabled=true` e lascia `app.import.clear-before=false`.

```bash
./mvnw spring-boot:run
```

Su Windows usa `mvnw.cmd spring-boot:run`. L’API è disponibile su `http://localhost:8080`. La configurazione CORS locale consente al frontend di accedere da `http://localhost:5173`.

## Autenticazione e ruoli

La registrazione pubblica crea account `USER`. Il login restituisce un JWT con scadenza. Invia il token nelle richieste personali e riservate al personale.

```http
Authorization: Bearer <token>
```

| Ruolo | Accesso |
| --- | --- |
| `USER` | Configurazioni, preventivi e ordini del proprio account. |
| `SEGRETARY` | Coda del backoffice, dettaglio e valutazione delle permute. |
| `ADMIN` | Funzioni del backoffice, gestione del catalogo e del personale, consultazione di tutti i preventivi e ordini. |

## Endpoint principali

Le liste paginabili usano `page` con indice iniziale `0` e restituiscono `{ items, page, totalPages }`. I filtri valorizzati si applicano insieme.

### Accesso e catalogo

| Metodo e percorso | Descrizione |
| --- | --- |
| `POST /authenticationctr/registerUtente` | Registra un cliente. |
| `POST /authenticationctr/login` | Autentica l’utente e restituisce il JWT. |
| `POST /authenticationctr/registerAdminOsegreteria` | Crea un account `ADMIN` o `SEGRETARY`. Riservato ad `ADMIN`. |
| `GET /api/cars` | Elenco paginato con `search`, `brand`, `category`, `fuel` e `gearbox`. |
| `GET /api/cars/brands` | Marche disponibili, ordinate e senza duplicati. |
| `GET /api/cars/{id}` | Dettaglio auto. |
| `GET /api/cars/{id}/config-data` | Dati per il configuratore. |
| `GET /api/cars/{id}/optional-data` | Dati degli optional dell’auto. |
| `GET /api/configurations/pickup-locations` | Sedi di ritiro disponibili. |

### Area cliente

| Metodo e percorso | Descrizione |
| --- | --- |
| `GET /api/account/stats` | Numero di configurazioni, preventivi e ordini del cliente. |
| `GET /api/configurations` | Configurazioni salvate. |
| `GET /api/configurations/{id}` | Dettaglio configurazione. |
| `GET /api/configurations/{id}/summary` | Resoconto con dati auto, colore e optional. |
| `POST /api/configurations` | Salva una configurazione. |
| `POST /api/configurations/{id}/delete` | Elimina una configurazione. |
| `POST /api/quotes` | Crea un preventivo. Usa `multipart/form-data` con parte JSON `data` e foto facoltative `images`. |
| `GET /api/quotes` | Elenco dei preventivi del cliente. |
| `GET /api/quotes/{id}` | Dettaglio preventivo, prezzo finale e acconto minimo. |
| `POST /orders` | Crea un ordine con `quoteRequestId` e `accontoPagato`. |
| `GET /orders` | Elenco degli ordini del cliente. |
| `GET /orders/{id}` | Dettaglio ordine, saldo residuo e data prevista di consegna. |
| `PATCH /orders/{orderId}/pay-balance` | Registra il saldo dell’ordine. |

### Backoffice

| Metodo e percorso | Descrizione |
| --- | --- |
| `GET /api/quotes/backoffice` | Lista paginata dei preventivi `PENDING`, con `userId`, `brand`, `pickupLocationId` e `search`. |
| `GET /api/quotes/backoffice/users` | Utenti con almeno una permuta in valutazione. |
| `GET /api/quotes/backoffice/{id}` | Dettaglio di una permuta in valutazione e foto dell’usato. |
| `PATCH /api/quotes/backoffice/{id}/finalize` | Finalizza la permuta con il valore `tradeInValue`. |

### Amministrazione

| Metodo e percorso | Descrizione |
| --- | --- |
| `GET /api/admin/users` | Lista utenti con i relativi ruoli. |
| `GET /api/admin/quotes/users` | Utenti disponibili nel filtro dei preventivi. |
| `GET /api/admin/quotes` | Lista paginata con `status`, `quoteType`, `userId`, `brand`, `pickupLocationId` e `search`. |
| `GET /api/admin/quotes/{id}` | Resoconto del preventivo e della configurazione associata. |
| `GET /api/admin/orders` | Lista paginata con `status`, `userId`, `brand`, `pickupLocationId` e `search`. |
| `GET /api/admin/orders/{id}` | Resoconto dell’ordine con cliente, pagamento e ritiro. |
| `GET /api/admin/optionals` | Elenco paginato degli optional con ricerca per nome. |
| `POST /api/admin/optionals` | Crea un optional con parti multipart `data` e `photo`. |
| `POST /api/admin/cars` | Crea un’auto con parti multipart `data` e `photos`. |
| `POST /api/admin/pickup-locations` | Crea una sede di ritiro. |

### Esempi

```bash
curl 'http://localhost:8080/api/cars/brands'

curl -H "Authorization: Bearer $TOKEN" \
  'http://localhost:8080/api/admin/orders?status=NOT_READY&page=0'
```

Per il secondo esempio, usa in `TOKEN` il JWT ottenuto con un account `ADMIN`.

## Sviluppi previsti

- Generazione del PDF del preventivo.
- Integrazione con un servizio di pagamento e storico delle transazioni.
- Miglioramento delle validazioni, dei test di integrazione e della gestione degli errori.
- Deployment online.
