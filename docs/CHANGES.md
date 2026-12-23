# Изменения проекта (CHANGES)

## Добавленные файлы

### `src/main/java/org/springframework/samples/petclinic/owner/WeightHistory.java`
Сущность JPA для хранения замера массы:
- поля `id`, `measurementDate` (`@Temporal(DATE)`, `@DateTimeFormat("yyyy-MM-dd")`, `@NotNull`), `weightKg` (`@NotNull`), `pet` (`@ManyToOne` по `pet_id`);
- связь с таблицей `weight_history`.

### `src/main/java/org/springframework/samples/petclinic/owner/WeightHistoryRepository.java`
Репозиторий на `EntityManager`:
- `save(WeightHistory)` (`@Transactional`, `persist`/`merge`);
- `findById(Integer)` (`em.find`);
- `delete(WeightHistory)` (`@Transactional`, `remove`/`merge`);
- `findByPetIdOrderByDateAscIdAsc(Integer)` — JPQL-выборка истории по питомцу с сортировкой по дате и id.

### `src/main/java/org/springframework/samples/petclinic/owner/WeightHistoryController.java`
Контроллер Spring MVC, маршруты под `/owners/{ownerId}`:
- `GET /pets/{petId}/weights` — отображение формы и истории, расчёт разницы с предыдущим замером (округление до сотых), класс `WeightRow`;
- `POST /pets/{petId}/weights` — добавление замера: `@Valid`, проверка `weightKg <= 0` с `rejectValue`, сохранение и редирект;
- `POST /pets/{petId}/weights/{weightId}/delete` — удаление с проверкой принадлежности записи питомцу `petId`, редирект.

### `src/main/resources/templates/pets/weightHistory.html`
Шаблон Thymeleaf в общем макете `fragments/layout`:
- форма ввода даты и массы (`th:field`, вывод ошибок `#fields.hasErrors`, `th:errors`);
- таблица истории (`#calendars.format`, вывод разницы, кнопка удаления);
- сообщение при пустой истории.

## Изменённые файлы

### `src/main/resources/db/hsqldb/schema.sql`
- добавлено `DROP TABLE weight_history IF EXISTS;` до удаления `pets`;
- добавлено создание таблицы:
  - `weight_history (id INTEGER IDENTITY PRIMARY KEY, pet_id INTEGER NOT NULL, measurement_date DATE NOT NULL, weight_kg DOUBLE NOT NULL)`;
  - внешний ключ `fk_weight_history_pets` на `pets(id)`;
  - индекс `weight_history_pet_id` по `pet_id`.

### `src/main/resources/templates/owners/ownerDetails.html`
- в блок действий питомца добавлена ссылка «История массы» на `/owners/{ownerId}/pets/{petId}/weights`.

### `pom.xml`
- в `<dependencies>` плагина `wro4j-maven-plugin` добавлена зависимость `org.mockito:mockito-core:4.11.0`.

### `src/main/resources/application.properties`
- подтверждены/установлены параметры:
  - `database=hsqldb`;
  - `spring.jpa.hibernate.ddl-auto=none`;
  - `spring.devtools.restart.enabled=false`.

## Примечания по совместимости
- Проект собирается и запускается на **JDK 8** (Eclipse Temurin 8u514), т.к. Spring Boot 1.5.x и старые плагины несовместимы с Java 17.