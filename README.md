Звіт до лабораторної роботи 7

У цій лабораторній роботі проєкт магазину іграшок було переведено з одного Maven-модуля у multi-module Maven-проєкт. Мета зміни полягала в тому, щоб мати один репозиторій і один загальний процес збірки, але запускати та тестувати окремі сервіси незалежно один від одного.

На першому кроці кореневий pom.xml було перетворено на батьківський POM з типом packaging pom. Він більше не збирає прикладну програму самостійно, а об’єднує модулі common, order-service і catalog-service. У секції modules перелічені всі три модулі. У кореневому POM залишені спільні властивості версії Java, кодування, MapStruct, Lombok, WireMock і Jacoco, а також спільні налаштування компілятора, тестів, покриття коду та Spring Boot. Це дає можливість усім дочірнім модулям використовувати однакові правила збірки.

На другому кроці створено модуль common. Він має власний pom.xml і не містить головного класу Spring Boot, контролерів, репозиторіїв або бізнес-логіки. У цей модуль винесено клас ToyResponse, тому що це DTO, який може використовуватися різними сервісами. Модуль common збирається у власний артефакт common-1.0.0-SNAPSHOT і підключається як залежність до order-service та catalog-service. Завдяки цьому спільний DTO не дублюється у коді сервісів.

На третьому кроці попередній код магазину було перенесено у модуль order-service. У ньому залишилися головний клас ToyStoreApplication, контролери замовлень, іграшок і токенів, сервіси, доменні моделі, репозиторії, конфігурація безпеки, асинхронна обробка, Quartz-задачі, Liquibase-ресурси та всі попередні тести. Зовнішня поведінка цього сервісу збережена. Для нього створено власний pom.xml з усіма залежностями, потрібними для JPA, Web, AOP, OAuth2, Actuator, Validation, Quartz, MariaDB, Liquibase, MapStruct, тестів і WireMock. У власному application.yml сервіс працює на порту 8081 і має назву toy-store-service.

На четвертому кроці для order-service створено окремий Dockerfile. Він використовує Java 17 runtime, копіює зібраний order-service-1.0.0-SNAPSHOT.jar у контейнер, відкриває порт 8081 і запускає застосунок командою java -jar. Таким чином order-service можна пакувати та запускати незалежно від інших модулів.

На п’ятому кроці створено окремий модуль catalog-service. Це самостійний Spring Boot застосунок зі своїм класом CatalogServiceApplication, власним pom.xml, власним application.yml, власним тестом і власним Dockerfile. Він не залежить від order-service. Єдиною спільною залежністю між ними є модуль common. Catalog service використовує DTO ToyResponse з common і має окремий контролер CatalogController.

У CatalogController додано endpoint GET /api/catalog/health. Він повертає текст catalog-service is running і дає змогу швидко перевірити, що саме каталог запущений. Також додано endpoint GET /api/catalog/toys. Він повертає демонстраційний список іграшок у форматі спільного DTO ToyResponse. Каталог працює на порту 8082, тому його порт не перетинається з портом order-service. У його application.yml задано назву toy-catalog-service та окремий файл логу logs/toy-catalog-service.log.

Для catalog-service додано CatalogControllerTest. Тест перевіряє доступність health endpoint і перевіряє, що endpoint зі списком іграшок повертає поля sku та name з DTO, який прийшов із common-модуля. Це підтверджує не тільки роботу контролера, а й підключення спільного модуля як Maven-залежності.

На шостому кроці для catalog-service створено Dockerfile. Він використовує Java 17 runtime, копіює catalog-service-1.0.0-SNAPSHOT.jar, відкриває порт 8082 і запускає сервіс незалежно від order-service. У результаті кожен прикладний модуль має свій головний клас, свій POM, свої ресурси, свої тести та свій Dockerfile.

Після зміни структури було перевірено батьківські зв’язки. У common, order-service і catalog-service секція parent посилається на ../pom.xml. Це означає, що кожен дочірній POM використовує кореневий POM як спільний parent. При цьому кореневий POM використовує Spring Boot parent і не є parent одного конкретного сервісу. Така схема дозволяє об’єднати модулі одним процесом збірки та не робить один прикладний сервіс батьківським для іншого.

Залежності між модулями направлені тільки від сервісів до common. order-service залежить від common, catalog-service залежить від common, а залежності order-service від catalog-service і catalog-service від order-service немає. Спільний модуль містить тільки спільний DTO, тому він не містить сервісної логіки та не створює циклічних залежностей.

Після внесення змін було запущено mvn validate з кореневої директорії. Команда успішно прочитала структуру reactor і побачила чотири проєкти: кореневий агрегатор, common, order-service і catalog-service.

Після цього було запущено повну команду mvn verify. Maven спочатку зібрав common, потім order-service, а потім catalog-service. У order-service успішно пройшли всі 93 наявні тести. У catalog-service успішно пройшли 2 нові тести. Загальний процес завершився зі статусом BUILD SUCCESS. Для order-service та catalog-service також виконалася перевірка покриття Jacoco, і мінімальне обмеження покриття було виконано в обох модулях.

Під час першої повної збірки в catalog-service виникла помилка запуску тестового JVM, тому що загальне налаштування Surefire очікувало шлях до Mockito-агента, а каталог не мав плагіна, який обчислює цей шлях. Це було виправлено додаванням тестової залежності Mockito та maven-dependency-plugin у catalog-service. Після цього модульний запуск mvn -pl catalog-service -am verify завершився успішно, а повторна повна перевірка підтвердила працездатність усієї структури.

Для ручної перевірки після збірки order-service можна запускати з order-service/target командою java -jar order-service-1.0.0-SNAPSHOT.jar. Він буде доступний на порту 8081. Catalog service можна запускати з catalog-service/target командою java -jar catalog-service-1.0.0-SNAPSHOT.jar. Він буде доступний на порту 8082. Після запуску каталогу його роботу можна перевірити через GET http://localhost:8082/api/catalog/health, а список іграшок отримати через GET http://localhost:8082/api/catalog/toys.

У підсумку один великий Maven-проєкт тепер має кореневий агрегатор, спільний модуль DTO та два окремі сервіси. Кожен сервіс має власний життєвий цикл збірки, власну точку входу, власні ресурси, власний порт, власні тести та власний Dockerfile. Спільні класи не копіюються між сервісами, а підключаються через common. Збірка з кореня, тести та перевірка покриття проходять успішно.

Звіт до лабораторної роботи 8

У цій лабораторній роботі до двох сервісів додано обмін повідомленнями через RabbitMQ. Для бізнес-події використано момент успішного оформлення замовлення. Після створення замовлення order-service створює OrderPlacedEvent зі стабільним ідентифікатором події, ідентифікатором замовлення, користувачем, сумою та часом створення.

Подію OrderPlacedEvent винесено у модуль common. Завдяки цьому order-service і catalog-service використовують спільний DTO для серіалізації та десеріалізації повідомлення, але не імпортують класи один одного. У common немає HTTP-клієнтів, RabbitMQ-конфігурації або бізнес-логіки сервісів.

У order-service додано RabbitMessagingConfiguration. Він створює durable topic exchange toy-store.order-events, JSON message converter і RabbitTemplate. OrderPlacedEventPublisher отримує події через ApplicationEventPublisher, але відправляє повідомлення в RabbitMQ лише через метод, позначений @TransactionalEventListener з фазою AFTER_COMMIT. Тому якщо транзакція оформлення замовлення завершується помилкою або rollback, публікація події не виконується. Якщо замовлення успішно зафіксоване, повідомлення відправляється з routing key order.placed і позначається як persistent.

У OrderService подія створюється після збереження замовлення та до завершення транзакції. Саме application event не є прямим викликом catalog-service. Після commit Spring передає його OrderPlacedEventPublisher, який працює з RabbitTemplate. Це відокремлює транзакцію бази даних від споживача повідомлення і не створює прямої HTTP-залежності між сервісами.

У catalog-service додано власну RabbitMessagingConfiguration. Вона оголошує такий самий durable exchange, durable queue toy-store.catalog.order-placed і binding з routing key order.placed. OrderPlacedEventConsumer слухає queue через @RabbitListener. Коли подія приходить, consumer записує її у ProcessedOrderEventStore. Для демонстрації результату додано GET /api/catalog/order-events, який повертає вже оброблені події.

ProcessedOrderEventStore використовує eventId як ключ. Метод recordIfNew додає подію лише якщо такого UUID ще не було. Якщо RabbitMQ повторно доставить те саме повідомлення, consumer не виконає бізнес-обробку вдруге, а запише в лог, що дубль проігнорований. Це забезпечує ідемпотентність споживача.

У compose.yml додано контейнер rabbitmq на базі rabbitmq:3.13-management. Для нього описані порти 5672 для AMQP і 15672 для management interface, а також volume toy-store-rabbitmq-data для збереження стану брокера. У compose також додані order-service і catalog-service. Усередині Docker вони отримують змінну TOY_STORE_RABBITMQ_HOST зі значенням rabbitmq, тобто використовують ім’я сервісу з compose, а не localhost.

У application.yml обох сервісів адреса брокера читається зі змінних середовища TOY_STORE_RABBITMQ_HOST, TOY_STORE_RABBITMQ_PORT, TOY_STORE_RABBITMQ_USERNAME і TOY_STORE_RABBITMQ_PASSWORD. Якщо сервіс запускається з IDE, використовуються значення за замовчуванням, зокрема localhost. Для exchange, routing key і queue також задані змінні середовища з локальними default-значеннями.

Поведінку producer перевірено в OrderPlacedEventPublisherTest. Тест перевіряє, що подія відправляється у потрібний exchange з routing key order.placed, а також перевіряє наявність фази AFTER_COMMIT. Поведінку consumer перевірено в OrderPlacedEventConsumerTest. У ньому одна й та сама подія передається двічі, але ProcessedOrderEventStore залишає тільки один запис.

Роботу нового спільного event flow додатково перевірено в OrderServiceTest. Під час успішного оформлення замовлення тест перевіряє виклик ApplicationEventPublisher. При цьому помилки оформлення замовлення завершують метод раніше, тому подія не створюється і не публікується.

Після змін було виконано mvn -pl order-service -am test. У order-service пройшли 95 тестів без failures та errors. Потім виконано mvn -pl catalog-service -am test. У catalog-service пройшли 3 тести без failures та errors, включно з MVC-тестами контролера та тестом повторної доставки події.

Для запуску брокера використовується команда docker compose up -d rabbitmq. Для запуску всіх контейнерів після попередньої Maven-збірки використовується docker compose up --build. Перевірити оброблені повідомлення можна через GET http://localhost:8082/api/catalog/order-events. RabbitMQ management interface доступний на http://localhost:15672 з обліковими даними guest і guest.

У результаті order-service та catalog-service обмінюються бізнес-подіями через RabbitMQ, не викликають один одного через HTTP і не залежать від класів один одного. Повідомлення зберігається в durable queue, тому producer може успішно опублікувати подію, коли consumer тимчасово вимкнений. Після запуску consumer накопичені повідомлення будуть отримані, а повторна доставка тієї самої події не створить дубль завдяки перевірці eventId.

Звіт до лабораторної роботи 9

У цій лабораторній роботі додано синхронну взаємодію між order-service і catalog-service. Сценарієм взаємодії обрано отримання ціни іграшки. Ціна належить catalog-service, а order-service звертається до нього через один внутрішній інтерфейс і не залежить від конкретного способу передачі даних.

На першому кроці у модулі common створено файл common/src/main/proto/price_lookup.proto. У ньому описані GetToyPriceRequest, GetToyPriceResponse і сервіс PriceLookupService з методом GetToyPrice. Maven генерує Java-класи та gRPC-заглушки під час збірки через protobuf-maven-plugin. Згенеровані файли залишаються у target і не додаються до репозиторію. У common також створено ToyPriceResponse для REST-відповіді.

На другому кроці у catalog-service винесено роботу з цінами у ToyPriceCatalog. Каталог має REST endpoint GET /api/catalog/toys/{toyId}/price. Для відомих іграшок endpoint повертає sku, назву, ціну та валюту. Якщо іграшка відсутня, ToyPriceNotFoundException означає відсутність даних.

На третьому кроці у catalog-service додано PriceLookupGrpcService. Він реалізує згенерований gRPC-сервіс, приймає GetToyPriceRequest і повертає GetToyPriceResponse. Значення ціни передається у мінорних одиницях, тому формат не залежить від похибок floating point. Відсутня іграшка перетворюється у статус gRPC NOT_FOUND.

На четвертому кроці створено GrpcServerLifecycle. Він запускає Netty gRPC server разом із Spring Boot застосунком і коректно завершує його під час зупинки застосунку. Порт береться з toy-store.interservice.grpc.port. У локальному запуску використовується порт 9091, а у Docker він перевизначається змінною TOY_STORE_INTERSERVICE_GRPC_PORT.

На п’ятому кроці у order-service створено порт PriceLookup і модель ToyPrice. Контролер InterservicePriceController працює тільки з PriceLookup і не знає, чи ціна отримана через REST, чи через gRPC. Для REST реалізовано CatalogHttpClient як декларативний HTTP-клієнт Spring HTTP Interface. RestPriceLookupAdapter перетворює відповідь common у ToyPrice.

На шостому кроці додано GrpcPriceLookupAdapter. Він використовує blocking stub, згенерований з proto-контракту, і для кожного виклику встановлює deadline з конфігурації. Канал створюється з host і port, тому код не містить зашитої адреси catalog-service. Обидва адаптери реалізують той самий PriceLookup.

На сьомому кроці додано InterserviceClientConfiguration. Значення toy-store.interservice.adapter=rest вибирає REST-адаптер, а значення grpc вибирає gRPC-адаптер. Невідоме значення викликає IllegalStateException під час створення контексту, тому застосунок не стартує з непомітним fallback. Для REST задані окремі connection і read timeout, для gRPC заданий deadline.

У локальному application.yml адреса REST за замовчуванням має значення http://localhost:8082, gRPC використовує localhost:9091. У compose.yaml для order-service вказані catalog-service:8082 і catalog-service:9091. Таким чином IDE та Docker використовують різні адреси без зміни коду.

На восьмому кроці додано єдину обробку помилок. REST-адаптер перетворює HTTP 404 на PriceLookupNotFoundException, а помилки з’єднання, timeout і неуспішні HTTP-відповіді на PriceLookupUnavailableException. gRPC-адаптер перетворює NOT_FOUND на перший виняток, а UNAVAILABLE, DEADLINE_EXCEEDED та інші помилки на другий. GlobalExceptionHandler повертає для цих винятків HTTP 404 і HTTP 503. Контролери та інший код застосунку не працюють безпосередньо з FeignException, RestClientException або StatusRuntimeException.

Для перевірки додано тести RestPriceLookupAdapterTest, GrpcPriceLookupAdapterTest та InterserviceClientConfigurationTest. Вони перевіряють нормальне отримання ціни, перетворення NOT_FOUND, відмову з’єднання, використання gRPC deadline, вибір обох адаптерів і відмову від невідомої конфігурації. CatalogControllerTest додатково перевіряє REST endpoint ціни, а GlobalExceptionHandlerTest перевіряє відповіді 404 і 503.

Після змін виконано mvn test. Усі тести order-service і catalog-service завершилися без failures та errors. Окремо перевірено компіляцію protobuf і gRPC-коду під час Maven-збірки. У результаті два сервіси мають один спільний порт для отримання ціни, дві взаємозамінні реалізації клієнта, контроль часу очікування, єдиний формат помилок і конфігурацію для локального запуску та Docker.

Звіт до лабораторної роботи 10

У цій лабораторній роботі до магазину іграшок додано захист від тимчасових збоїв між сервісами, повторних запитів і паралельного виконання запланованої задачі на кількох інстансах.

Для взаємодії з catalog-service створено ResilientPriceLookupDecorator, який реалізує той самий інтерфейс PriceLookup, що й попередні REST та gRPC адаптери. Контролер не знає про retry, circuit breaker або fallback. У конфігурації через Resilience4j задано максимальну кількість спроб, паузу між спробами, розмір sliding window, поріг помилок, час відкритого стану та кількість пробних викликів у half-open стані.

Повторні спроби виконуються лише для PriceLookupUnavailableException, тобто для тимчасової недоступності catalog-service, timeout або deadline. PriceLookupNotFoundException ігнорується retry та circuit breaker, тому відсутня іграшка не створює зайві повторні виклики. Після переходу circuit breaker у відкритий стан виклик не доходить до catalog-service, а fallback повертає власний PriceLookupUnavailableException. GlobalExceptionHandler перетворює його на HTTP 503.

Усі числові та часові параметри resilience винесені до application.yml і можуть бути змінені змінними середовища. Для локального запуску залишені значення за замовчуванням, а для Docker задані окремі змінні у compose.yaml. У логах Resilience4j може показувати повторні виклики та перехід circuit breaker між станами.

Для ідемпотентності використано вже наявний POST /api/orders. Контролер приймає необов’язковий header Idempotency-Key. IdempotencyService зберігає відповідь у зв’язці username і ключ. Повторний запит того самого користувача з тим самим ключем повертає збережену OrderResponse і не викликає OrderService повторно. Такий самий ключ іншого користувача є окремим запитом. Якщо перше виконання завершилося винятком, відповідь не зберігається, тому клієнт може повторити запит.

Для захисту запланованої задачі додано ShedLock. MaintenanceScheduledTask містить один Scheduled-метод і SchedulerLock з іменем toy-store-maintenance. LockProvider використовує JdbcTemplate і час бази даних. Таблиця shedlock додається Liquibase-зміною. Якщо два інстанси запущені одночасно, тільки один отримує запис блокування і виконує задачу, другий пропускає цей запуск. Параметри interval, lock-at-most і lock-at-least винесені в application.yml.

Перевірено ResilientPriceLookupDecoratorTest, який підтверджує наявність retry та circuit breaker на декораторі, IdempotencyServiceTest для однакового ключа, різних користувачів і невдалого першого запиту, а також MaintenanceScheduledTaskTest для Scheduled і ShedLock-анотацій. Після змін виконано Maven-тести: 121 тест, 0 failures і 0 errors. Збірка також перевіряє компіляцію обох сервісів та Liquibase-ресурсів.

Звіт до лабораторної роботи 11

У цій лабораторній роботі до магазину іграшок додано аудит змін і пакетний імпорт іграшок з CSV-файлу. Реалізація виконана в order-service, а всі таблиці для нової функціональності створюються через Liquibase.

Для трьох сутностей Toy, Order та OrderItem створено спільну аудитовну модель AuditableEntity. Вона автоматично зберігає дату і користувача створення, а також дату і користувача останньої зміни. Користувач береться з SecurityContext. Якщо запит виконується без авторизованого користувача або з anonymous authentication, для аудиту використовується system. Окремий тест перевіряє обидва варіанти поведінки.

Для історії станів сутностей підключено Hibernate Envers. Створено власну ревізійну сутність, у якій зберігаються номер ревізії, дата ревізії та ім’я користувача. Для Toy, Order та OrderItem створено audit-таблиці з типом ревізії, а поле stock у Toy позначено як NotAudited, оскільки воно не є цінним для історії змін. Для адміністратора додано GET /api/admin/audit/{entity}/{id}. Доступ до нього дозволений тільки ролі ADMIN, а відповідь містить послідовність ревізій, автора, час і знімок простих полів сутності.

Для пакетного імпорту створено Spring Batch job з одним chunk-oriented step. FlatFileItemReader читає CSV після заголовка, LineMapper перетворює рядок у ImportRow, ToyImportProcessor перевіряє обов’язкові поля, ціну та залишок, а RepositoryItemWriter зберігає результат через ToyRepository. Розмір chunk і максимальна кількість пропущених рядків винесені в application.yml та можуть змінюватися змінними середовища.

Processor створює нову іграшку, якщо SKU ще немає в базі, оновлює існуючу іграшку при зміні значень і повертає null, якщо рядок не змінив дані. Повернення null фільтрує рядок, тому він не потрапляє у writer. Некоректні рядки пропускаються в межах skip-limit. Skip listener записує номер або ідентифікатор рядка та причину пропуску, щоб її можна було побачити у статусі імпорту й у логах.

Запуск імпорту винесено в BatchImportController. POST /api/admin/imports приймає CSV, перевіряє розширення, захищає шлях від directory traversal, зберігає файл у налаштованій директорії та запускає job асинхронно. Клієнт одразу отримує HTTP 202 і ідентифікатор виконання. GET /api/admin/imports/{id} повертає стан job, exit code та лічильники прочитаних, записаних, відфільтрованих і пропущених рядків разом із причинами пропусків.

Однаковий файл повторно не запускається: його SHA-256 зберігається в ImportRegistry, а повторний звичайний запуск повертає HTTP 409. Для свідомого повторного імпорту додано параметр rerun=true. У параметри job також передається окрема ідентичність імпорту, тому зміни, зроблені batch-процесом, мають власного автора в аудиті.

Таблиці Spring Batch створюються не автоматично під час старту застосунку. Їхню схему для MariaDB додано в Liquibase, так само як revinfo, таблиці ревізій Envers і нові аудитові колонки. В application.yml автоматичне створення Spring Batch-схеми вимкнено.

Для перевірки додано тести AuditorAware, ToyImportProcessor та CSV LineMapper. Вони перевіряють визначення користувача, створення нової іграшки, фільтрацію незміненого рядка, валідацію помилкового рядка, правильне читання CSV і відмову для неправильного числа колонок. Після внесення змін виконано mvn test: усі 119 тестів order-service та 3 тести catalog-service завершилися без failures і errors.

Звіт до лабораторної роботи 12

У цій лабораторній роботі до магазину іграшок додано формування документів у PDF і експорт адміністративного звіту у CSV. Для HTML-шаблонів використано FreeMarker, а для перетворення XHTML у PDF підключено openhtmltopdf. Версії бібліотек задані в кореневому pom.xml і завантажуються Maven з центрального репозиторію.

Для рахунка за замовлення створено окремий ReportingService. Він бере дані замовлення з бази, формує DTO-подібну модель для друку, передає її у FreeMarker-шаблон invoice.ftlh, а потім передає готовий HTML у PdfRendererBuilder. Шаблон не отримує JPA entity напряму: у нього передаються прості значення рахунка, покупця, статусу, рядків, цін і підсумку.

У шаблонах винесено спільний файл _style.ftlh через include. У ньому описані шрифт Arial, таблиця, кольори, відступи та правило @page. Для адміністративного PDF-звіту таблиця має thead з display: table-header-group, тому заголовок повторюється на наступних сторінках. У нижньому колонтитулі формується номер поточної сторінки та загальна кількість сторінок.

Вбудований файл Arial.ttf додано до resources/fonts. ReportingService реєструє його у openhtmltopdf, тому український текст не залежить від шрифтів операційної системи. XHTML-шаблони використовують закриті XML-теги, що дозволяє renderer-у коректно обробляти документ.

Для клієнта додано GET /api/orders/{id}/invoice. Endpoint перевіряє власника замовлення або роль ADMIN, повертає application/pdf та inline-ім’я invoice-{id}.pdf. Якщо шаблон або PDF renderer завершується помилкою, сервіс не повертає частково сформований файл: помилка перетворюється на зрозумілу HTTP-відповідь через GlobalExceptionHandler.

Для адміністратора додано GET /api/admin/reports/orders.pdf. Перед рендерингом перевіряється обмеження toy-store.reporting.max-records. Якщо кількість записів більша за ліміт, клієнт отримує помилку з поясненням замість неповного звіту. Endpoint захищений вже наявною анотацією AdminEndpoint.

Другий адміністративний формат доступний через GET /api/admin/reports/orders.csv. Відповідь формується як StreamingResponseBody, дані записуються у Writer у форматі CSV з заголовком і коректним екрануванням лапок. Для кожного рядка передаються замовлення, покупець, статус, дата, SKU, назва іграшки, кількість, ціна та сума.

Для ідемпотентності створено ReportExportStore. PDF-файл зберігається у директорії toy-store.reporting.export-directory. При повторному запиті з тим самим ключем вже збережений файл читається з диска, тому не створюється новий документ і не запускається повторний рендеринг. Для рахунка ключем є номер замовлення, а для адміністративного звіту використовується кількість записів.

Перевірено ReportingServiceTest. Тест підтверджує, що рахунок дійсно починається з PDF-сигнатури, повторний виклик повертає ідентичний збережений результат, CSV має заголовок і дані, а перевищення ліміту відхиляється. Також повністю виконано Maven-тести для order-service та catalog-service.
