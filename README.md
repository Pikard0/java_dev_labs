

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
