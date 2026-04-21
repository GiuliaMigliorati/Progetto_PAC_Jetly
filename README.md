# Jetly ✈️ - Progetto PAC

**Jetly** è una piattaforma per la gestione e la prenotazione di jet privati, sviluppata come progetto per il corso di *Progettazione Algoritmi e Computabilità*. Il sistema permette ai clienti di cercare e prenotare voli e ai proprietari di gestire la propria flotta.

## Tecnologie Utilizzate
- **Backend**: Java 17, Spring Boot, PostgreSQL
- **Frontend**: React, Vite, Tailwind CSS
- **DevOps**: Docker, Docker Compose

## Come Avviare il Progetto
La presente guida descrive i passaggi necessari per configurare e avviare l'ecosistema Jetly in ambiente locale.

### 1. Avvio dell'infrastruttura
Il progetto utilizza PostgreSQL come sistema di gestione database. Per un avvio rapido tramite container:
1. Aprire un terminale nella cartella radice `codice/`
2. Eseguire il seguente comando:
   ```bash
   docker-compose up -d db-jetly
   ```

### 2. Avvio del backend 
1. Spostarsi nella cartella `codice/backend/`
2. Compilare e avviare il server applicativo tramite il wrapper Gradle:
   ```bash
   ./gradlew bootRun
   ```

### 3. Avvio del frontend 
1. Spostarsi nella cartella `codice/frontend/`
2. Installare le dipendenze necessarie (operazione richiesta solo al primo avvio):
   ```bash
   npm install
   ```
3. Avviare l'ambiente di sviluppo:
   ```bash
   npm run dev
   ```

### 4. Metodo "Docker All-in-One" (Alternativo)
Nel caso si desideri avviare l'intero stack tramite un unico processo di orchestrazione:
```bash
docker-compose up --build
```
*(Nota: restando tale configurazione, il frontend dovrà comunque essere avviato separatamente)*


