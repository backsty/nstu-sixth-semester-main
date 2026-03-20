# 📚 Система книговыдачи школьной библиотеки с QR-кодами

> **Лабораторная работа №1** — Бизнес-анализ предметной области, разработка видения.
> Моделирование предметной области. Системная аналитика.
>
> Дисциплина: *Программная инженерия* | НГТУ | 6-й семестр
> Автор: **backsty**

---

## 📋 Задание по варианту

Система книговыдачи школьной библиотеки с использованием QR-кодов.

- Систематический и алфавитный каталог книг с учётом экземпляров
- Рекомендованные учебники по предметам
- Структура учебного процесса: класс, ученик, предметы, преподаватели, сторонние лица
- Формирование комплектов учебников
- Выдача литературы на абонемент
- QR-коды читательских билетов и экземпляров книг
- Выдача, приём, ведение формуляра с историей
- Уведомление о просрочках

---

## 🛠 Технологический стек

| Слой         | Технология                       | Версия          |
| ------------ | -------------------------------- | --------------- |
| Язык         | Java (JDK)                       | 25.0.2          |
| Сборка       | Gradle                           | 9.3.1           |
| UI-фреймворк | JavaFX                           | 25.0.2          |
| Иконки       | Ikonli + Material Design Icons 2 | 12.4.0          |
| QR-коды      | ZXing                            | 3.5.4           |
| Логирование  | SLF4J API + Logback              | 2.0.17 / 1.5.32 |
| Диаграммы    | PlantUML                         | —               |

---

## 🏗 Архитектура проекта

Проект построен по принципу **Layered Architecture** с элементами **Domain-Driven Design (DDD)**.
Каждый слой зависит только от слоя ниже — никаких обратных зависимостей.

```text
presentation   ← JavaFX UI: FXML-разметка, контроллеры, кастомные компоненты
     │
application    ← Сервисы бизнес-операций: выдача, QR, уведомления
     │
domain         ← Сущности, бизнес-правила, интерфейсы репозиториев (чистая Java)
     │
infrastructure ← Реализации: хранение в памяти, ZXing, логирование
```

---

## 📁 Полная структура проекта

```text
lab-01/
│
├── build.gradle.kts                        # Конфигурация Gradle: зависимости, JavaFX, Fat JAR
├── settings.gradle.kts                     # Имя проекта: lab-01
├── .gitignore                              # Исключения Git: .gradle/, build/, .idea/
│
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar              # Бинарник враппера (не редактировать)
│       └── gradle-wrapper.properties       # Версия дистрибутива: gradle-9.3.1-bin
│
├── out/
│   └── lab-01/                             # Сгенерированные PlantUML-диаграммы (PNG)
│       ├── class-diagram.png
│       ├── state-book-copy.png
│       ├── state-loan.png
│       ├── state-library-card.png
│       ├── dfd-book-lending.png
│       └── activity-book-return.png
│
├── report.docx                             # Отчёт по лабораторной работе (Word)
│
└── src/
    └── main/
        │
        ├── java/
        │   └── pw/backsty/
        │       │
        │       ├── Main.java               # Точка входа: Application.launch(App.class)
        │       ├── App.java                # JavaFX Application: загрузка FXML, открытие Stage
        │       ├── DataInitializer.java     # Заполнение тестовыми данными при запуске
        │       │
        │       ├── domain/                 # Бизнес-логика — НОЛЬ внешних зависимостей
        │       │   │
        │       │   ├── model/
        │       │   │   │
        │       │   │   ├── book/
        │       │   │   │   ├── Book.java              # Библиографическое описание издания
        │       │   │   │   ├── BookCopy.java           # Физический экземпляр с инв. номером
        │       │   │   │   ├── BookCopyStatus.java     # enum: AVAILABLE, ISSUED, RESERVED,
        │       │   │   │   │                           #        REPAIR, WRITTEN_OFF
        │       │   │   │   └── CatalogSection.java     # enum: разделы каталога по ББК
        │       │   │   │
        │       │   │   ├── lending/
        │       │   │   │   ├── Loan.java               # Абонемент: факт выдачи книги
        │       │   │   │   ├── LoanStatus.java         # enum: ACTIVE, OVERDUE, RETURNED, LOST
        │       │   │   │   ├── LoanHistoryEntry.java   # record: одна запись в формуляре
        │       │   │   │   ├── LibraryCard.java        # Читательский билет с QR-кодом
        │       │   │   │   └── LibraryCardStatus.java  # enum: ACTIVE, BLOCKED, EXPIRED, CANCELLED
        │       │   │   │
        │       │   │   ├── education/
        │       │   │   │   ├── SchoolClass.java        # Учебный класс (8А, 9Б...)
        │       │   │   │   ├── Subject.java            # Учебный предмет (математика, физика...)
        │       │   │   │   └── TextbookSet.java        # Комплект учебников для класса на год
        │       │   │   │
        │       │   │   ├── person/
        │       │   │   │   ├── Person.java             # abstract: id, ФИО, телефон, email
        │       │   │   │   ├── Student.java            # Ученик: класс, год поступления
        │       │   │   │   ├── Teacher.java            # Преподаватель: должность, предметы
        │       │   │   │   ├── Librarian.java          # Библиотекарь: логин, роль
        │       │   │   │   └── ExternalPerson.java     # Стороннее лицо: организация, документ
        │       │   │   │
        │       │   │   └── qr/
        │       │   │       ├── QrCode.java             # QR-код: payload, PNG-байты, тип, дата
        │       │   │       └── QrCodeType.java         # enum: LIBRARY_CARD, BOOK_COPY
        │       │   │
        │       │   └── repository/                     # Только интерфейсы — без реализаций!
        │       │       ├── BookRepository.java         # CRUD + поиск по автору/названию/ISBN
        │       │       ├── LoanRepository.java         # Поиск по читателю, статусу, просрочке
        │       │       ├── LibraryCardRepository.java  # CRUD + поиск по номеру, статусу
        │       │       └── PersonRepository.java       # CRUD + поиск по имени
        │       │
        │       ├── application/
        │       │   └── service/
        │       │       ├── LendingService.java         # Выдача, приём, продление, просрочки
        │       │       ├── QrCodeService.java          # Генерация QR для билета и экземпляра
        │       │       └── NotificationService.java    # interface: отправка уведомлений
        │       │
        │       ├── infrastructure/
        │       │   ├── persistence/
        │       │   │   ├── InMemoryLoanRepository.java        # Хранение в HashMap (для ЛР)
        │       │   │   ├── InMemoryLibraryCardRepository.java # Хранение в HashMap (для ЛР)
        │       │   │   ├── InMemoryPersonRepository.java      # Хранение в HashMap (для ЛР)
        │       │   │   └── InMemoryBookRepository.java        # Хранение в HashMap (для ЛР)
        │       │   │
        │       │   ├── qr/
        │       │   │   ├── QrCodeGenerator.java        # interface: generate(payload), decode(bytes)
        │       │   │   ├── ZxingQrCodeGenerator.java   # Реализация через ZXing
        │       │   │   └── QrCodeException.java        # RuntimeException для ошибок QR
        │       │   │
        │       │   └── notification/
        │       │       └── ConsoleNotificationService.java  # Логирование просрочек через SLF4J
        │       │
        │       └── presentation/                       # JavaFX UI — только отображение
        │           │
        │           ├── controller/                     # FXML-контроллеры (1 файл = 1 экран)
        │           │   ├── AppContext.java             # Контекст приложения: доступ к сервисам и репозиториям
        │           │   ├── MainController.java         # Главное окно: меню, переключение панелей
        │           │   ├── BookCatalogController.java  # Каталог: таблица книг, поиск, фильтры
        │           │   ├── LoanController.java         # Выдача/приём: сканирование QR
        │           │   ├── LibraryCardController.java  # Читательские билеты: список, создание
        │           │   ├── ReaderFormController.java   # Формуляр читателя: история выдач
        │           │   ├── TextbookSetController.java  # Комплекты учебников по классам
        │           │   └── OverdueController.java      # Просрочки: таблица + уведомление
        │           │
        │           ├── ui/                             # Кастомные JavaFX-компоненты и диалоги
        │           │   ├── BookFormDialog.java          # Диалог добавления/редактирования книги
        │           │   ├── PersonFormDialog.java        # Диалог добавления нового читателя
        │           │   ├── ConfirmDialog.java           # Универсальный диалог подтверждения
        │           │   ├── AddCopyDialog.java           # Диалог добавления экземпляра книги
        │           │   ├── RenewCardDialog.java         # Диалог продления читательского билета
        │           │   ├── ExtendLoanDialog.java        # Диалог продления абонемента
        │           │   ├── QrCodeDialog.java             # Диалог: показать PNG QR-кода
        │           │   └── BookCopyCell.java             # Ячейка ListView с иконкой статуса
        │           │
        │           └── util/                           # Утилиты только для UI-слоя
        │               ├── DialogHelper.java            # Центрирование диалогов в контентной области
        │               ├── DateFormatter.java           # LocalDate → "21 февраля 2025"
        │               ├── StatusStyleMapper.java       # LoanStatus → CSS-класс цвета
        │               └── AlertHelper.java             # Вызов JavaFX Alert в одну строку
        │
        └── resources/
            │
            ├── fxml/                                   # Разметка окон (редактируется в Scene Builder)
            │   ├── MainWindow.fxml                     # BorderPane: меню + центр + статусбар
            │   ├── BookCatalogView.fxml                # TableView книг + поиск
            │   ├── LoanView.fxml                       # Форма выдачи: QR читателя + QR книги
            │   ├── LibraryCardView.fxml                # Список читателей + создание билета
            │   ├── ReaderFormView.fxml                 # Формуляр: история выдач читателя
            │   ├── TextbookSetView.fxml                # Комплект учебников → класс
            │   └── OverdueView.fxml                    # Таблица просрочек
            │
            ├── css/
            │   └── style.css                           # Стили: цвета статусов, шрифты, отступы
            │
            ├── images/
            │   └── app-icon-1.svg                        # Иконка окна приложения svg (векторная, масштабируемая)
            │                                           # Остальные иконки — через Ikonli (шрифт)
            │
            └── logback.xml                             # Логирование: формат, уровни, файл/консоль
```

---

## 🚀 Быстрый старт

```powershell
# Перейти в папку проекта
cd путь\до\nstu-sixth-semester-main\lab-01

# Первая сборка — скачает все зависимости из Maven Central
.\gradlew.bat build

# Запустить приложение
.\gradlew.bat run

# Собрать Fat JAR (запуск без Gradle)
.\gradlew.bat jar
# → java -jar build\libs\lab-01-1.0-SNAPSHOT.jar
```

> **Требования к окружению:**
> - `JAVA_HOME` → `C:\Program Files\Java\jdk-25.0.2`
> - Gradle: `C:\Gradle\gradle-9.3.1\bin` (или через `gradlew.bat`)

---

## 📦 Зависимости

| Зависимость                      | Версия   | Назначение                                                               |
| -------------------------------- | -------- | ------------------------------------------------------------------------ |
| `org.openjfx.javafxplugin`       | `0.1.0`  | Gradle-плагин: автоматически добавляет `--module-path` и `--add-modules` |
| `javafx.controls`                | `25.0.2` | `TableView`, `Button`, `TextField`, `ComboBox`, `ListView`, `TreeView`   |
| `javafx.fxml`                    | `25.0.2` | `FXMLLoader`, `@FXML`, поддержка Scene Builder                           |
| `javafx.graphics`                | `25.0.2` | `Stage`, `Scene`, `Canvas`, базовый рендеринг                            |
| `com.google.zxing:core`          | `3.5.4`  | Алгоритмы генерации и декодирования QR-кода                              |
| `com.google.zxing:javase`        | `3.5.4`  | Работа с `BufferedImage`, запись QR в PNG                                |
| `org.slf4j:slf4j-api`            | `2.0.17` | API-фасад логирования (код не привязан к реализации)                     |
| `ch.qos.logback:logback-classic` | `1.5.32` | Реализация SLF4J: форматирование, ротация файлов                         |
| `ikonli-javafx`                  | `12.4.0` | JavaFX-интеграция Ikonli: класс `FontIcon` для FXML и кода               |
| `ikonli-materialdesign2-pack`    | `12.4.0` | ~7000 иконок MDI2: книги, QR, люди, поиск, уведомления                   |

---

## 🗂 PlantUML диаграммы

Исходники `.puml` — в репозитории. Сгенерированные PNG — в папке `out/lab-01/`.

Для рендера: плагин **PlantUML Integration** в IntelliJ IDEA / VS Code,
или онлайн: [plantuml.com](https://www.plantuml.com/plantuml)

| Файл                        | Тип      | Содержание                                           |
| --------------------------- | -------- | ---------------------------------------------------- |
| `class-diagram.puml`        | Class    | Полная диаграмма классов предметной области          |
| `state-book-copy.puml`      | State    | Состояния физического экземпляра книги (5 состояний) |
| `state-loan.puml`           | State    | Состояния абонемента (4 состояния)                   |
| `state-library-card.puml`   | State    | Состояния читательского билета (4 состояния)         |
| `dfd-book-lending.puml`     | Activity | Процесс выдачи книги на абонемент                    |
| `activity-book-return.puml` | Activity | Процесс приёма книги и ведения формуляра             |

---

## 📐 Ключевые сущности предметной области

| Сущность         | Состояния | Описание                                                  |
| ---------------- | :-------: | --------------------------------------------------------- |
| `Book`           |     —     | Библиографическое описание (ISBN, автор, раздел каталога) |
| `BookCopy`       |  ✅ 5 шт.  | Физический экземпляр с инвентарным номером и QR-кодом     |
| `LibraryCard`    |  ✅ 4 шт.  | Читательский билет с QR-кодом и историей выдач            |
| `Loan`           |  ✅ 4 шт.  | Абонемент с полным формуляром (`LoanHistoryEntry`)        |
| `TextbookSet`    |     —     | Комплект учебников для класса на учебный год              |
| `SchoolClass`    |     —     | Учебный класс (номер + литера, классный руководитель)     |
| `Subject`        |     —     | Учебный предмет                                           |
| `Person`         |     —     | Абстрактный базовый класс для всех участников             |
| `Student`        |     —     | Ученик (наследник `Person`)                               |
| `Teacher`        |     —     | Преподаватель (наследник `Person`)                        |
| `Librarian`      |     —     | Библиотекарь-оператор (наследник `Person`)                |
| `ExternalPerson` |     —     | Стороннее лицо (наследник `Person`)                       |
| `QrCode`         |     —     | QR-код: payload JSON + PNG-байты + тип + дата генерации   |

---

*НГТУ, 6-й семестр, Лабораторная работа №1 | backsty*
