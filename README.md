# Trouble Ticket API

Implementacja profilu Trouble Ticket v1 z pliku [`trouble-ticket-api.yaml`](trouble-ticket-api.yaml), zbudowana na Spring Boot, Java 21 i PostgreSQL.

## Uruchomienie lokalne

Wymagany Docker z Compose:

```sh
docker compose up --build
```

API będzie dostępne pod `http://localhost:8080/api/v1`. Zatrzymanie: `docker compose down`; trwałe dane bazy są w wolumenie `postgres_data` (do usunięcia wraz z danymi: `docker compose down -v`).

Można też uruchomić testy i aplikację lokalnie przez Maven:

```sh
mvn test
mvn spring-boot:run
```

Lokalny proces oczekuje PostgreSQL na `localhost:5432`; testy używają H2.

## Uwierzytelnianie

Każda ścieżka wymaga Bearer tokenu JWT podpisanego algorytmem HS256. Claim `tenant_id` określa zakres danych. Compose udostępnia wyłącznie wygodny klucz developerski; przed użyciem poza lokalnym środowiskiem należy ustawić własny losowy `JWT_SECRET` i integrować walidację z zaufanym dostawcą tożsamości. Przykładowy token można wygenerować lokalnie narzędziem zgodnym z JWT, z claimem `tenant_id` i podpisem HS256 kluczem z `JWT_SECRET`.

## Decyzje i założenia

- Unikalność `(tenant_id, external_id)` jest wymuszana ograniczeniem bazy, a ponowne utworzenie zgłoszenia w tym tenantcie zwraca istniejący zasób. Nowy ticket zaczyna jako `acknowledged`; to dozwolone przez opis odpowiedzi w kontrakcie.
- Tenant pochodzi wyłącznie ze zweryfikowanego claimu tokenu. Nieznany ticket i ticket innego tenanta oba zwracają `404`.
- Specyfikacja nie definiuje integracji katalogu usług, dlatego `serviceId` jest walidowane jako dodatnia liczba, ale istnienie i aktywność usługi nie są sprawdzane. W tym profilu nie występuje odpowiedź `SERVICE_NOT_FOUND`.
- Kontrakt wymaga `403`, ale nie definiuje uprawnień/zakresów; ten prototyp egzekwuje uwierzytelnienie i tenant scope, bez modelu ról. Brak `tenant_id` daje `403`.
- Tworzenie przyjmuje `new`, lecz przechowuje status `acknowledged` jako uproszczony efekt przetwarzania SOZ. Publiczny PATCH akceptuje wyłącznie `closed`; dodawanie notatki nie zmienia statusu.
- Identyfikatory są UUID z czytelnym prefiksem, daty notatek UTC. Brak paginacji i filtrowania zgodnie z v1.
- Dla zwięzłości schemat bazy jest aktualizowany przez Hibernate (`ddl-auto: update`). Produkcyjny rozwój powinien zastąpić to migracjami Flyway/Liquibase, dodać rotację kluczy, obserwowalność i testy integracyjne z PostgreSQL.

## Testy

`mvn test` uruchamia testy MockMvc z bazą H2: tworzenie/idempotencję, izolację tenantów, walidację statusów, uwierzytelnienie, zamykanie, dodanie notatki i ukrycie cudzych zgłoszeń.
