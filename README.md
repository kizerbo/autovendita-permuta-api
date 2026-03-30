# AutoVenditaPermuta API

REST API sviluppata con Java e Spring Boot per la vendita online di automobili, con configurazione del veicolo e gestione dei preventivi, inclusa la possibilità di valutare la permuta dell’auto usata.

Il progetto nasce da una traccia universitaria ed è stato esteso come progetto personale per approfondire architettura backend, sicurezza e progettazione di API REST.

---

## Funzionalità implementate

- Registrazione e login utente
- Autenticazione stateless tramite JWT
- Gestione ruoli (USER, ADMIN, SECRETARY)
- Catalogo auto e optional
- Configurazione auto autenticata per utente
- Salvataggio configurazioni
- Creazione richiesta di preventivo
- Supporto a preventivi:
  - Senza permuta
  - Con permuta (con dati dell’auto usata)
- Gestione pickup location
- Salvataggio preventivi con stato iniziale `PENDING`
- Endpoint per backoffice (visualizzazione base preventivi)

---

## Funzionalità in sviluppo

- Finalizzazione del preventivo da parte del personale
- Generazione PDF del preventivo
- Conferma del preventivo e pagamento acconto
- Creazione ordine
- Calcolo automatico della data di consegna
- Workflow completo backoffice / segreteria
- Miglioramento validazioni e gestione errori
- Deployment online

---

## Architettura

Il progetto segue una struttura a layer:

- **Controller** → espongono gli endpoint REST
- **Service** → logica applicativa
- **Repository / Adapter** → accesso ai dati
- **DTO** → separazione tra modello interno e API
- **Security** → JWT + filtro personalizzato

L’applicazione è progettata per essere estendibile e modulare.

---

## Dominio principale

Entità principali:

- Car
- OptionalItem
- CarConfig
- QuoteRequest
- TradeInVehicle
- TradeInImage
- PickupLocation
- User

---

## Sicurezza

- Autenticazione tramite username e password
- Generazione token JWT
- Filtro personalizzato (`OncePerRequestFilter`)
- Accesso protetto alle API
- Gestione ruoli per autorizzazioni

---

## Tecnologie utilizzate

- Java 17
- Spring Boot
- Spring Web
- Spring Security
- JWT
- Spring Data JPA
- Hibernate
- PostgreSQL
- Supabase Storage (per immagini)
- Maven
- Postman

---

## Avvio del progetto

### Prerequisiti

- Java 17
- Maven
- PostgreSQL

### Configurazione

Creare un file `application.properties` partendo da `application-example.properties` e inserire:

- credenziali database
- configurazione JWT
- configurazione Supabase

### Avvio

bash
mvn spring-boot:run




## Main API Endpoints

### Authentication
	
- `POST /authenticationctr/registerUtente` → user registration
- `POST /authenticationctr/registerAdminOsegreteria` → admin/secretary registration (ADMIN only)
- `POST /authenticationctr/login` → login and JWT generation

### Cars
- `GET /api/cars` → list cars with optional filters (`brand`, `category`, `fuel`, `gearbox`)
- `GET /api/cars/{id}` → get car details by id
- `GET /api/cars/{id}/config-data` → get configuration data for a car
- `GET /api/cars/{id}/optional-data` → get optional configuration data

### Car Configurations
- `GET /api/configurations` → list authenticated user configurations
- `GET /api/configurations/{id}` → get configuration details
- `GET /api/configurations/{id}/summary` → get configuration summary
- `POST /api/configurations` → create a new car configuration
- `POST /api/configurations/{id}/delete` → delete a configuration
- `GET /api/configurations/pickup-locations` → list available pickup locations

### Quotes
- `POST /api/quotes` → create a new quote request (multipart request, optional trade-in images)
- `GET /api/quotes` → list authenticated user quotes
- `GET /api/quotes/backoffice` → list quotes for backoffice
- `GET /api/quotes/backoffice/{id}` → get quote details for backoffice

### Admin
- `POST /api/admin/optionals` → create a new optional with image (ADMIN only)
- `POST /api/admin/cars` → create a new car with images (ADMIN only)
- `POST /api/admin/pickup-locations` → create a new pickup location (ADMIN only)


Most business endpoints require JWT authentication. Admin endpoints are protected with role-based authorization using Spring Security.

