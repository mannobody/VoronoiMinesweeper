# Minesweeper (Java Maven multi-module)

Короткое описание
- Java-реализация игры «Сапёр», разделённая на модули: `app`, `core`, `fields`, `ui-swing`.

Требования
- JDK 11 или выше
- Maven 3.6+

Сборка
Собрать и установить в локальный репозиторий:

```
mvn install -DskipTests
```

Компиляция (локально):

```
mvn clean compile
```

Запуск из исходников (модуль `app`):

```
mvn -pl app exec:java -Dexec.mainClass=com.minesweeper.app.App
```

Упаковать и запустить JAR с зависимостями:

```
mvn -pl app package
java -jar app/target/minesweeper-app-1.0-SNAPSHOT-jar-with-dependencies.jar
```

Структура репозитория
- `app` — точка входа приложения (класс `com.minesweeper.app.App`).
- `core` — логика игры: состояние, правила, рендеринг абстракций, хранилище рекордов.
- `fields` — реализации полей (квадратное поле, Вороной и т.д.).
- `ui-swing` — Swing GUI (окна, панели, обработка ввода).

Где смотреть архитектуру
См. `ARCHITECTURE.md` для описания модулей и взаимодействий.