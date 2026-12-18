# FleetManager

Applicazione web full stack per la gestione di una flotta di veicoli a noleggio: catalogo, prenotazioni, pagamenti e manutenzioni, con un'area per i clienti e una per gli amministratori.

## Funzionalità

**Clienti (privati e aziende)**
- Registrazione come privato (codice fiscale) o azienda (partita IVA), con vincoli di unicità.
- Catalogo dei veicoli disponibili con immagini, categoria e prezzo.
- Prenotazione con calcolo automatico del totale e controllo di validità delle date.
- Pagamento della prenotazione e consultazione delle proprie prenotazioni.

**Amministratori**
- Inserimento, modifica ed eliminazione dei veicoli, con caricamento dell'immagine. L'eliminazione rimuove a cascata prenotazioni e manutenzioni collegate.
- Gestione delle prenotazioni e aggiornamento dello stato dei pagamenti.
- Pianificazione delle manutenzioni e controllo di assicurazioni e revisioni scadute.

**Logica automatica**
- Lo stato di ogni veicolo (disponibile, prenotato, in manutenzione) si aggiorna subito a ogni operazione e viene riallineato ogni notte alle 2:00 da un job schedulato, anche se il server è rimasto spento.
- Un secondo job orario controlla lo stato dei pagamenti.

## Architettura

```
Angular 20 (SSR)  ──HTTP + JWT──▶  Spring Boot 3 REST API  ──JPA──▶  MySQL
```

Il backend è organizzato a strati:

| Package | Ruolo |
|---|---|
| `controller` | Endpoint REST (`/api/vehicles`, `/api/Prenotazioni`, `/api/pagamenti`, `/api/manutenzioni`, …) |
| `services` | Logica di business e job schedulati |
| `repository` | Accesso ai dati con Spring Data JPA |
| `model` | Entità JPA |
| `dto` + `mapper` | Oggetti di richiesta e risposta, separati dalle entità |
| `security` | Generazione e validazione del token JWT, filtro di autenticazione |
| `config` | Spring Security, CORS, scheduler |

**Sicurezza**: autenticazione stateless con JWT, password salvate con BCrypt, autorizzazione per ruolo (`PRIVATO`, `AZIENDA`, `AMMINISTRATORE`) definita in `SecurityConfig`. Credenziali del database e segreto JWT sono letti da variabili d'ambiente.

## Come eseguirlo

**Prerequisiti**: Java 17, Node.js 20+, MySQL 8.

1. Crea il database:
   ```sql
   CREATE DATABASE fleetdb;
   ```
2. Imposta le variabili d'ambiente:
   ```bash
   export DB_PASSWORD=la_tua_password
   export JWT_SECRET=una_stringa_casuale_di_almeno_64_caratteri
   ```
3. Avvia il backend (le tabelle vengono create in automatico):
   ```bash
   ./mvnw spring-boot:run          # API su http://localhost:8080
   ```
4. Avvia il frontend:
   ```bash
   cd fleetmanager-frontend
   npm install
   npm start                       # app su http://localhost:4200
   ```

## Tecnologie

**Backend**: Java 17 · Spring Boot 3.5 · Spring Security · Spring Data JPA / Hibernate · JWT (jjwt) · Bean Validation · Maven
**Frontend**: Angular 20 · TypeScript · RxJS · SSR
**Database**: MySQL
