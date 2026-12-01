# Sprint 3 – Persistence Model Implementation

Salvarea datelor într-o bază de date, cu JPA (Hibernate) și repository-uri Spring Data. Pornește de la codul din [Sprint 2](../sprint-2/README.md): entitățile primesc adnotări JPA, iar serviciile nu mai țin datele în liste în memorie, ci le citesc și le salvează prin repository-uri.

Baza de date este **H2 în memorie**: pornește odată cu aplicația, iar tabelele sunt create automat din entități (`spring.jpa.hibernate.ddl-auto=create-drop` în `application.properties`). Nu trebuie instalat nimic în plus.

## Livrabile cerute și unde se găsesc

| Livrabil | Unde |
| --- | --- |
| Clase `@Entity` | `domain/model/` – toate entitățile au `@Entity` și `@Id` generat de baza de date |
| Moștenire (`@Inheritance`) | `Plata` (abstractă) cu subclasele `PlataSesiune` și `PlataAbonament`, într-un singur tabel (`SINGLE_TABLE`, coloana `tip_plata`) |
| Value objects (`@Enumerated`, `@Convert`) | Enumerările se salvează ca text (`EnumType.STRING`); `NumarInmatriculare` se salvează ca text prin `NumarInmatriculareConverter` |
| Relații în agregate | `@OneToMany(mappedBy = ..., cascade = CascadeType.ALL, orphanRemoval = true)` de la root la componente și `@ManyToOne` înapoi (vezi tabelul de mai jos) |
| Repository-uri Spring (`JpaRepository`) | `infrastructure/` – câte un repository pentru fiecare root de agregat, plus `PlataRepository` pentru rapoarte |
| Operații custom (`findBy...`, `@Query`) | Metodele din tabelul „Repository-uri” de mai jos |
| Servicii și factory-uri actualizate | `services/` folosesc repository-urile; factory-urile nu mai dau id-uri (le dă baza de date) |
| Reguli cu `@EntityListeners` | `domain/model/AuditListener` – `@PrePersist` și `@PreUpdate` completează data creării și data modificării; `domain/model/StergereListener` – `@PreRemove` nu lasă să fie șterse o sesiune activă sau un abonament activ |
| Teste JUnit | Teste noi pentru repository-uri și pentru audit; testele serviciilor de workflow actualizate |

## Agregatele în baza de date

| Agregat | Root | Componente (salvate prin cascade) | Tabele |
| --- | --- | --- | --- |
| Parcare | `Parcare` | `Zona` → `LocParcare`, `Tarif`, `ZiSpeciala` | `parcare`, `zona`, `loc_parcare`, `tarif`, `zi_speciala` |
| SesiuneParcare | `SesiuneParcare` | `PlataSesiune` | `sesiune_parcare`, `plata` |
| Abonament | `Abonament` | `PlataAbonament` | `abonament`, `plata` |
| Sofer | `Sofer` | numerele mașinilor (`@ElementCollection`) | `sofer`, `sofer_vehicul` |
| Vehicul | `Vehicul` | – | `vehicul` |
| Notificare | `Notificare` | – | `notificare` |

Între agregate legătura se face prin id, nu prin obiect: sesiunea și abonamentul păstrează `idLoc`, abonamentul păstrează `idSofer`. Așa, fiecare agregat se salvează și se încarcă separat.

Componentele se salvează doar prin root: de exemplu, o plată nouă se adaugă cu `sesiune.adaugaPlata(plata)`, iar `cascade = CascadeType.ALL` o salvează împreună cu sesiunea. `orphanRemoval = true` șterge din baza de date o componentă scoasă din listă.

## Repository-uri

Toate se află în `infrastructure/` și extind `JpaRepository<Root, Long>`, deci au deja `save`, `findById`, `findAll`, `count`, `delete`. Metodele în plus:

| Repository | Metode custom | Folosită pentru |
| --- | --- | --- |
| `ParcareRepository` | `findByNume`, `findFirstByOrderByIdAsc` | Parcarea curentă (aplicația lucrează cu o singură parcare) |
| `SesiuneParcareRepository` | `findByNrAutoAndStare`, `findByStare`, `gasesteSesiuniExpirate` (`@Query`) | Sesiunea activă a unei mașini (A4), sesiunile cu perioada plătită depășită |
| `AbonamentRepository` | `findByNrAuto`, `findByStare`, `findByIdSofer`, `countByStare` | Abonamentul valabil la intrare, expirarea abonamentelor |
| `SoferRepository` | `findByEmail` | Căutarea unui șofer |
| `VehiculRepository` | `findByNrAuto` | Cardul pentru persoane cu dizabilități |
| `NotificareRepository` | `findByRezolvataFalse`, `findByTip` | Notificările nerezolvate ale administratorului |
| `PlataRepository` | `findByStare`, `sumaPlatilor` (`@Query`) | Raportul de încasări pe o zi (plăți de sesiune și de abonament) |

Metodele `findBy...` nu au cod: Spring Data construiește interogarea din numele metodei. Pentru `@Query` interogarea este scrisă în JPQL (cu numele claselor, nu ale tabelelor).

## Ce s-a schimbat în servicii

- Serviciile de workflow și `NotificareService` primesc repository-urile prin constructor și sunt marcate cu `@Transactional`: fiecare metodă lucrează într-o tranzacție.
- Obiectele noi (sesiune, abonament, șofer, vehicul, notificare) se salvează cu `save()`. Obiectele citite din baza de date sunt urmărite de JPA, așa că modificările lor (de exemplu starea unui loc sau un tarif nou) se salvează singure la sfârșitul tranzacției.
- Parcarea nu mai este un bean Spring: `AppConfig` are un `CommandLineRunner` care, la pornire, creează parcarea din `application.properties` și o salvează, dacă baza de date este goală.
- Raportul de încasări folosește interogarea `sumaPlatilor` din `PlataRepository`.
- Auditul nu mai este apelat manual din servicii: `AuditService` din Sprint 2 a fost înlocuit de `AuditListener`, pus pe entitățile `Parcare`, `SesiuneParcare` și `Abonament` cu `@EntityListeners(AuditListener.class)`.
- Regulă nouă de ștergere, cu `StergereListener` (`@PreRemove`): o sesiune activă (mașina e încă în parcare) și un abonament activ nu pot fi șterse din baza de date.

## Teste

Testele care folosesc baza de date au `@SpringBootTest` și `@Transactional`: la sfârșitul fiecărui test, tot ce s-a salvat se anulează (rollback), așa că fiecare test pornește cu date curate. Testele de workflow nu mai au nevoie de `@DirtiesContext`.

| Clasă de test | Teste | Ce verifică |
| --- | --- | --- |
| `ParcareRepositoryTest` | 2 | Salvarea parcării cu zone și locuri prin cascade, căutarea după nume |
| `SesiuneParcareRepositoryTest` | 3 | Salvarea sesiunii cu plăți, sesiunea activă a unei mașini, sesiunile expirate (`@Query`) |
| `AbonamentRepositoryTest` | 3 | Salvarea cu plăți, căutarea după număr și după șofer, numărarea după stare |
| `PlataRepositoryTest` | 4 | Plățile de sesiune și de abonament în același tabel, suma încasărilor (`@Query`) |
| `SoferRepositoryTest` | 1 | Șoferul cu lista de mașini (`@ElementCollection`) |
| `VehiculRepositoryTest` | 1 | Căutarea după număr (`@Convert`) |
| `NotificareRepositoryTest` | 1 | Notificările nerezolvate și după tip |
| `AuditListenerTest` | 3 | `@PrePersist` și `@PreUpdate` completează datele de audit |
| `StergereListenerTest` | 3 | `@PreRemove` refuză ștergerea unei sesiuni sau a unui abonament activ; o sesiune închisă se poate șterge |
| `ParcareWorkflowServiceTest`, `AbonamentWorkflowServiceTest`, `AdministrareWorkflowServiceTest` | 26 | Aceleași scenarii ca în Sprint 2, acum cu baza de date |

În total proiectul are **94 de teste**.
