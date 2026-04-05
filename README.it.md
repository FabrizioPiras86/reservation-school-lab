# School Room Booking

[English version](./README.md)

Sistema semplice per la prenotazione di aule e laboratori in ambito scolastico.

Il backend è una REST API Spring Boot con persistenza solo in memoria.
Il frontend è un’app Angular con Bootstrap, pensata per essere pubblicata come SPA statica su Vercel.
Vercel serve solo per il frontend; l’API Spring Boot va esposta separatamente.

## Stack

- Java 17
- Spring Boot
- Maven
- Angular
- Bootstrap

## Funzionalità principali

- CRUD di aule e laboratori
- CRUD di prenotazioni
- Filtri sulle prenotazioni per data, aula, tipo e stato
- Endpoint di annullamento per le prenotazioni attive
- Validazione input e risposte di errore JSON leggibili
- Dati di esempio caricati all’avvio
- Nessun database, nessuna persistenza permanente

## Struttura del repository

```text
school-room-booking/
├── backend/
└── frontend/
```

## Avvio in locale

### Backend

```bash
cd backend
mvn spring-boot:run
```

L’API è disponibile su `http://localhost:8080`.

### Frontend

```bash
cd frontend
npm install
npm start
```

L’app è disponibile su `http://localhost:4200`.

## Nota importante

I dati vengono salvati solo in memoria lato backend.
Alla chiusura o al riavvio dell’applicazione le stanze e le prenotazioni vengono persi.

## Endpoint principali

### Stanze

- `GET /api/rooms`
- `GET /api/rooms/{id}`
- `POST /api/rooms`
- `PUT /api/rooms/{id}`
- `DELETE /api/rooms/{id}`

### Prenotazioni

- `GET /api/reservations`
- `GET /api/reservations/{id}`
- `POST /api/reservations`
- `PUT /api/reservations/{id}`
- `DELETE /api/reservations/{id}`
- `PATCH /api/reservations/{id}/cancel`

## Deploy su Vercel

Il frontend è configurato come SPA statica con rewrite lato client in `frontend/vercel.json`.
Prima del deploy, imposta la `apiBaseUrl` del build di produzione sul backend che vuoi esporre. Il valore locale è definito in `frontend/src/environments/environment.ts`.

## Possibili miglioramenti futuri

- Persistenza su database
- Paginazione delle prenotazioni
- Vista calendario per gli slot orari
- Autorizzazione per ruoli
- Export in CSV o PDF
