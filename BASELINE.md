# Исходное состояние проекта (BASELINE)

## Источник и версия
- Проект: **Spring PetClinic** (учебный проект Spring).
- Источник: https://github.com/spring-projects/spring-petclinic (ветка `1.5.x`, архив `spring-petclinic-1.5.x`).
- Версия артефакта: `petclinic 1.5.1`.
- Лицензия: Apache License 2.0.

## Технологический стек до интеграции
- Java 8 (проект несовместим с Java 17: удалён JAXB, старый `wro4j-maven-plugin`, DevTools);
- Spring Boot 1.5.4.RELEASE (Spring MVC 4.3.9);
- Hibernate 5.0.12.Final (JPA, пакеты `javax.persistence`);
- Встроенная СУБД HSQLDB 2.3.5 (`database=hsqldb`);
- Шаблонизатор Thymeleaf + общий макет `fragments/layout.html`;
- Сборка: Maven Wrapper (`mvnw.cmd`);
- Сборка статики: `wro4j-maven-plugin` 1.8.0.

## Исходные функции приложения
- Просмотр/поиск/добавление/редактирование владельцев;
- Добавление/редактирование питомцев (кличка, дата рождения, тип);
- Регистрация визитов питомцев;
- Просмотр ветеринаров и специализаций.

## Исходная схема БД (`src/main/resources/db/hsqldb/schema.sql`)
Таблицы: `vets`, `specialties`, `vet_specialties`, `types`, `owners`, `pets`, `visits`.
Таблицы для учёта массы питомца в исходной версии отсутствуют.

## Настройки запуска
В `application.properties`:
- `database=hsqldb`
- `spring.datasource.schema=classpath*:db/${database}/schema.sql`
- `spring.datasource.data=classpath*:db/${database}/data.sql`
- `spring.jpa.hibernate.ddl-auto=none`
- `spring.devtools.restart.enabled=false`

## Проверка запуска baseline
1. Установить JDK 8 (Eclipse Temurin).
2. В CMD из корня проекта:
   ```cmd
   set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-8.0.514.1-hotspot
   set PATH=%JAVA_HOME%\bin;%PATH%
   mvnw.cmd spring-boot:run
   ```
3. В консоли появится строка `Started PetClinicApplication in ... seconds`.
4. Открыть http://localhost:8080 — должны работать разделы «Найти владельцев» и «Ветеринары».

## Необходимые правки для стабильной сборки в текущем окружении
- В `pom.xml` в `<dependencies>` плагина `wro4j-maven-plugin` добавлен `org.mockito:mockito-core:4.11.0`.
- Проект запускается на JDK 8 (путь `jdk-8.0.514.1-hotspot`).