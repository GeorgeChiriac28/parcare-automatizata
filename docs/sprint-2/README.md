# Sprint 2 – Business Model Implementation

Implementarea în Java și Spring Boot a modelului de domeniu și a regulilor de business din [Sprint 1](../sprint-1/README.md).

Tot codul se află în `src/main/java/ro/parcare/parcare_automatizate/`, iar testele în `src/test/java/ro/parcare/parcare_automatizate/`.

## Livrabile cerute și unde se găsesc

| Livrabil | Unde |
| --- | --- |
| Clase de entități | `domain/model/` – 12 entități: `Parcare`, `Zona`, `LocParcare`, `Tarif`, `ZiSpeciala`, `SesiuneParcare`, `Plata`, `Sofer`, `Abonament`, `PerioadaAbonament`, `Vehicul`, `Notificare` |
| Value objects | `domain/model/NumarInmatriculare` și cele 11 enumerări din `domain/enums/` |
| Validări JavaBean (adnotări) | În entități: `@NotNull`, `@NotBlank`, `@Positive`, `@Min`, `@Max`, `@AssertTrue` (regulile V1–V9) |
| Factory-uri pentru agregate | `domain/factory/` – `ParcareFactory`, `SesiuneFactory`, `AbonamentFactory` (interfață + implementare) |
| Servicii de workflow | `services/ParcareWorkflowService` (UC1–UC4), `services/AbonamentWorkflowService` (UC5), `services/AdministrareWorkflowService` (UC6–UC8) |
| Serviciu de validare | `domain/services/ValidareService` – regulile pe agregate A1–A9, plus V2 și V3 |
| Serviciu de calcul | `domain/services/CalculService` – regulile C1–C7 (facturare pe ore, plafon pe zi, taxă de întârziere, rapoarte) |
| Serviciu de audit | `domain/services/AuditService` și interfața `domain/model/Auditabil` |
| Clasă de configurare Spring | `application/AppConfig` (datele parcării se citesc din `application.properties`) |
| Teste JUnit | `src/test/java/...` – 73 de teste |

## Organizarea pachetelor

| Pachet | Conținut |
| --- | --- |
| `domain` | Tot modelul de domeniu: entități, agregate, value objects, factory-uri și serviciile de domeniu (calcul, validare, audit) |
| `services` | Serviciile de workflow, câte unul pentru fiecare grup de use case-uri, plus notificările |
| `application` | Configurarea aplicației Spring |
| `infrastructure` | Persistența cu JPA și repository-urile (Sprint 3) |

## Agregate

| Agregat | Entitate root | Componente |
| --- | --- | --- |
| Parcare | `Parcare` | `Zona` cu `LocParcare`, `Tarif`, `ZiSpeciala` |
| SesiuneParcare | `SesiuneParcare` | `Plata` |
| Sofer | `Sofer` | – (vehiculele sunt value objects `NumarInmatriculare`) |
| Abonament | `Abonament` | `PerioadaAbonament` |
| Vehicul | `Vehicul` | – |
| Notificare | `Notificare` | – |

## Teste

Testele pentru factory-uri, serviciile de domeniu și serviciile de workflow folosesc `@SpringBootTest`: Spring pornește aplicația și dă testelor serviciile gata legate între ele, prin `@Autowired`. Testele de workflow folosesc o parcare mică (2 locuri abonați, 2 ocazionali, 1 pentru dizabilități), setată prin proprietăți, și `@DirtiesContext`, ca fiecare test să pornească cu date curate. Testele entităților sunt teste unitare simple, fără Spring.

| Clasă de test | Ce verifică |
| --- | --- |
| `NumarInmatriculareTest` | Formatul numărului de înmatriculare (V1) |
| `EntitatiTest` | Validările din entități (V2, V5–V9) și metodele simple din entități |
| `FactoryTest` | Construirea agregatelor |
| `CalculServiceTest` | Regulile de calcul C1–C7 |
| `ValidareServiceTest` | Regulile de validare A1–A9, V2, V3 |
| `ParcareWorkflowServiceTest` | Intrare, plată, ieșire, cele 15 minute de grație, taxa de întârziere |
| `AbonamentWorkflowServiceTest` | Înregistrarea șoferilor, cumpărarea, reînnoirea și expirarea abonamentelor |
| `AdministrareWorkflowServiceTest` | Senzori, notificări, tarife, zile de eveniment, rapoarte |
| `ParcareAutomatizateApplicationTests` | Pornirea aplicației Spring cu toate serviciile |

## Observație

Până în Sprint 3 datele sunt ținute în liste în memorie, iar id-urile sunt date de factory-uri. În Sprint 3 vor fi înlocuite cu persistența JPA și repository-uri Spring.
