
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
