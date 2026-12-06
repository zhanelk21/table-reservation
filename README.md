# Үстел брондау жүйесі (23-тақырып) — 2-жоба: GUI + PostgreSQL (Clean Architecture)

Алдыңғы консольдік жоба (Customer, Restaurant, Table, Reservation, Order) жаңа талаптарға сай дамытылды:
коллекциялар, көпағынды бағдарламалау, паттерндер мен SOLID, PostgreSQL + CRUD, Swing интерфейсі.
Жобаның идеясы мен пәндік саласы сақталды: **мейрамханада үстел брондау, депозит төлеу, тағамға тапсырыс**.

## Іске қосу
1. JDK 17+ және PostgreSQL. Дерекқор жасаңыз: `CREATE DATABASE restaurant;` (кестелерді қосымша өзі жасайды, `database/schema.sql`).
2. `resources/db.properties.example` файлын `resources/db.properties` деп көшіріп, құпиясөзіңізді жазыңыз (git-ке түспейді).
   Не болмаса `DB_URL`, `DB_USER`, `DB_PASSWORD` орта айнымалыларын қолданыңыз.
3. JDBC драйвері: IntelliJ-де `pom.xml` арқылы Maven жобасы ретінде ашыңыз (драйвер өзі жүктеледі)
   немесе `postgresql-*.jar` файлын `Project Structure → Libraries` арқылы қосыңыз.
4. `Main.java` файлын іске қосыңыз. VM options: `-Dfile.encoding=UTF-8`.

Әкімші: `admin` / `admin123`. Клиентті «Тіркелу» батырмасы арқылы жасаңыз.
Егер PostgreSQL-ге қосыла алмаса, бағдарлама жедел жадта жұмыс істейді де, кіру терезесінде **қызыл ескерту**
көрсетеді (деректер сақталмайды). Қорғауда міндетті түрде «PostgreSQL (...)» жазуы көрінуі тиіс.

## Талаптар қайда орындалған
| Талап | Қайда |
|---|---|
| **3.1 List** | `application/service/ReservationService` (`List<Table>`, `List<Reservation>`), репозиторийлер |
| **3.1 Set** | `ReservationService.busyTableIds()` — `HashSet<Integer>` бос емес үстелдер ID-і |
| **3.1 Map** | `OrderService.placeOrder(Map<Integer,Integer>)`, `StatisticsService` (`EnumMap`, `LinkedHashMap`), `InMemory*Repository` |
| **3.1 Iterator / for-each** | `ReservationService.expirePendingReservations()` (Iterator + `remove()`), барлық сервистерде for-each |
| **3.2 Thread** | `infrastructure/thread/PendingReservationCleaner` (`Runnable`, daemon `Thread`): 15 минут ішінде депозит төленбеген брондарды әр 30 секунд сайын `EXPIRED` етіп, үстелді босатады |
| **3.3 Factory** | `domain/factory/TableFactory` — дерекқордағы `table_type` бойынша `StandardTable/VipTable/TerraceTable` жасайды (репозиторийде `if/switch` қайталанбайды) |
| **3.3 Observer** | `domain/observer/ReservationListener`: `ReservationService` оқиға жібереді, `MainFrame` (GUI, `ReservationController` арқылы) және `ConsoleAuditListener` тыңдайды. Фондық ағыннан келген өзгеріс GUI-ға `invokeLater` арқылы жетеді |
| **3.3 Singleton** | `infrastructure/datasource/Database` — қосылу баптаулары бір рет оқылады |
| **3.3 SOLID** | **S**: әр сервис бір іске жауап береді (`AuthService`, `ReservationService`, `OrderService`, `MenuService`, `StatisticsService`). **O**: жаңа үстел түрі = жаңа класс + `TableFactory`. **D**: сервистер `domain/repository` интерфейстеріне тәуелді, PostgreSQL/жедел жад алмастырылады (`infrastructure/repository/RepositorySet`) |
| **3.4 PostgreSQL + CRUD** | `infrastructure/repository/jdbc/*` (PreparedStatement, транзакциялар). Create: тіркелу, брондау, тапсырыс, тағам қосу. Read: тізімдер. Update: растау, бас тарту, тағамды өзгерту. Delete: бронь жою (әкімші), тағам жою |
| **3.5 GUI** | `presentation/ui/*` (Swing): кіру/тіркелу, брондау, брондарым, тапсырыс, әкімші панелі, мәзір CRUD, статистика |
| **4 Таза архитектура** | төменде «Архитектура» бөлімін қараңыз: `domain`, `application`, `infrastructure`, `presentation` қабаттары, controller және DTO |
| `Main` | тек `new Application().run()` — барлығын `Application` байланыстырады |

ООП (алдыңғы жобадан сақталды): инкапсуляция (`User`), абстракция (`User`, `Table`), мұрагерлік, `@Override`,
полиморфизм (`getDepositAmount()`), ассоциация (`Reservation → Customer, Table`), композиция (`Reservation` ⊃ `ReservationDetails`,
`Order` ⊃ `OrderItem`), агрегация (`OrderItem → MenuItem`), тәуелділік (`ReservationService` → `Payment`).

## Архитектура (Clean Architecture)
Тәуелділік тек ішке қарай бағытталған: `presentation → application → domain`, `infrastructure → domain`.
`domain` ешбір басқа қабатты білмейді.

```
src/
├── Main.java                         кіру нүктесі
├── app/                              composition root: Application, DataSeeder
├── domain/                           Domain: бизнес-ережелер
│   ├── entity/                       сущностьтер (User, Table, Reservation, Order, ...)
│   ├── repository/                   репозиторий интерфейстері (DIP)
│   ├── factory/  observer/  exception/  util/
├── application/                      Application: use case-тер
│   ├── service/                      AuthService, ReservationService, OrderService, MenuService, StatisticsService
│   └── dto/                          UserDto, TableDto, ReservationDto, OrderDto, MenuItemDto, ...
├── infrastructure/                   Infrastructure: сыртқы әлем
│   ├── repository/jdbc, memory       репозиторийлердің іске асуы, RepositorySet
│   ├── datasource/                   Database (Singleton), Schema
│   ├── thread/                       PendingReservationCleaner (фондық ағын)
│   └── audit/                        ConsoleAuditListener
└── presentation/                     Interface Adapters
    ├── controller/                   AuthController, ReservationController, OrderController,
    │                                 MenuController, StatsController, DtoMapper (Entity → DTO), AppContext
    └── ui/                           Swing: LoginFrame, MainFrame, панельдер
resources/db.properties.example       DB баптауы (resources/db.properties git-ке түспейді)
```

Деректер ағыны (мысалы, брондау): `BookingPanel` (GUI) → `ReservationController` → `ReservationService`
(бизнес-логика) → `ReservationRepository` интерфейсі → `JdbcReservationRepository` (PostgreSQL) → нәтиже
`DtoMapper` арқылы `ReservationDto` болып GUI-ға қайтады. `ui` пакеті `domain.entity`, `domain.repository`
және `application.service` классын **импорттамайды** — тек controller мен DTO-ны пайдаланады.
`RepositorySet` (PostgreSQL/жедел жад таңдау) `infrastructure`-те тұр, сондықтан `domain` инфрақұрылымды білмейді.

## Алдыңғы нұсқадан өзгерістер
- Консольдік `ConsoleUI`, `InputReader` Swing интерфейсімен ауыстырылды.
- 2.1: пакеттер Clean Architecture қабаттарына қайта топтастырылды, `presentation/controller` және `application/dto` қосылды, `RepositorySet` `infrastructure`-ке көшірілді.
- `Restaurant` енді тек атау мен жұмыс уақыты; үстелдер мен мәзір дерекқорда (`Menu` класы `MenuRepository`-ге ауысты).
- Құпиясөз хэштеліп (PBKDF2) сақталады; толық карта нөмірі сақталмайды (тек соңғы 4 таңба).
- Жаңа күй `EXPIRED` (төлем уақыты өтті).

## Бизнес-ережелер
Бронь ұзақтығы — 2 сағат; жұмыс уақыты 10:00–23:00; бір үстелді қиылысатын уақытқа екі рет броньдауға болмайды;
қонақ саны сыйымдылықтан аспауы тиіс; бронь `Төлем күтілуде` күйінде жасалады, депозит төленген соң `Расталды`;
тапсырыс тек расталған броньға; расталған броньнан бас тарту — басталуына 1 сағаттан көп қалғанда (депозит қайтарылады).

## Қорғау сценарийі
1. Тіркелу → қате құпиясөзбен кіру → дұрыс кіру.
2. «Үстел брондау»: ертеңгі 19:00, 4 қонақ → бос үстелдер → үстелді таңдап брондау.
3. Басқа клиентпен кіріп, сол уақытты іздеу: үстел тізімде жоқ (Set + Observer жаңартуы).
4. «Менің брондарым» → қате карта нөмірі (қате) → 16 таңбалы нөмірмен төлеу → `Расталды`.
5. Тағамға тапсырыс → тапсырыстар тарихы.
6. Қосымшаны жауып қайта ашу — деректер сақталған (PostgreSQL).
7. Әкімші: барлық брондар, бас тарту/жою, мәзірге тағам қосу/өзгерту/жою, статистика.
8. Ағынды көрсету: брондап төлемеу → 15 минуттан кейін күйі `Төлем уақыты өтті` болады (`ReservationService.DEFAULT_HOLD_MINUTES`).

## GitHub
```
git init
git add .
git commit -m "Table reservation: GUI + PostgreSQL"
git branch -M main
git remote add origin https://github.com/<логин>/table-reservation.git
git push -u origin main
```
Репозиторийге серіктесті және оқытушыны Settings → Collaborators арқылы шақырыңыз. `resources/db.properties` `.gitignore`-да тұр — құпиясөз жүктелмейді.
