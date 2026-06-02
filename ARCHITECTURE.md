# Архитектура проекта

Общий обзор
- Это Maven multi-module проект, разделённый на логические модули: `app`, `core`, `fields`, `ui-swing`.
- Модули разделяют ответственность: `core` — бизнес-логика игры; `fields` — разные реализации игрового поля/ячеек; `ui-swing` — графический интерфейс; `app` — точка входа и запуск конфигурации.

Основные компоненты
- `com.minesweeper.app.App` — класс `main`, отвечает за инициализацию приложения и запуск UI/игры.
- `core`:
  - `MinesweeperGame` — предметно-ориентированная модель игры: запускает игровую логику, отслеживает состояние `GameState`.
  - `GameBoard`, `GameCell` — абстракции поля и ячейки, общие для разных типов полей.
  - `GameInitializer` / `GameConfig` — создание и конфигурирование новой игры (размеры, количество мин, тип поля).
  - `CellRevealer` — алгоритм открытия соседних ячеек при открытии пустой ячейки.
  - `BoardRenderer` — абстрактный рендерер состояния доски для UI (не рисует, а предоставляет представленние для отображения).
  - `BestTimesStore` — простое локальное хранилище рекордов.

- `fields`:
  - Реализации `BoardFactory`, `GameBoard`, `GameCell` для разных геометрий поля:
    - `square` — квадратное поле: `SquareBoardFactory`, `SquareGameBoard`, `SquareCell`, `SquareRenderer`.
    - `voronoi` — поле по диаграмме Вороного: `VoronoiBoardFactory`, `VoronoiGameBoard`, `VoronoiCell`, `VoronoiRenderer`.
  - Эти реализации обеспечивают конкретные соседства, позиционирование ячеек и визуальную информацию для `BoardRenderer`.

- `ui-swing`:
  - Swing-окна и панели: `StartWindow`, `MinesweeperFrame`, `GameControlPanel`, `MinesweeperPanel`.
  - UI подписывается на события модели (`MinesweeperGame`) и запрашивает представление доски через `BoardRenderer`.
  - Обработчики ввода вызывают методы игры (`reveal`, `toggleFlag`, `reset`), модель изменяет `GameState` и уведомляет UI.

Взаимодействие модулей (поток запуска)
1. `app` читает конфигурацию (например, из `GameConfig`) и вызывает `GameInitializer`.
2. `GameInitializer` использует фабрику из `fields` (например, `SquareBoardFactory`) для создания `GameBoard` и `GameCell`.
3. `MinesweeperGame` инкапсулирует правила игры и использует `CellRevealer` для разворачивания областей при клике.
4. UI (`ui-swing`) создаёт визуальные компоненты и периодически/по событиям получает у `BoardRenderer` представление для отрисовки.
5. По завершении игры `BestTimesStore` сохраняет рекорды.

Точки расширения
- Добавление новой геометрии поля: реализовать `BoardFactory`, `GameBoard`, `GameCell` и опционально `Renderer` в модуле `fields`.
- Замена UI: можно добавить другой UI-модуль (например, `ui-javafx`) — он будет взаимодействовать с `core` через публичные API (MinesweeperGame, BoardRenderer).

Советы по навигации по коду
- Логика запуска: смотреть `app/src/main/java/com/minesweeper/app/App.java`.
- Основные классы: `core/src/main/java/com/minesweeper/core/`.
- Различные поля: `fields/src/main/java/com/minesweeper/` (папки `square`, `voronoi`).
- GUI: `ui-swing/src/main/java/com/minesweeper/ui/`.
