# GuitarManager

Клиент-серверное мобильное приложение для музыкантов и владельцев студий, позволяющее вести личный каталог гитарного оборудования (гитары, усилители, кабинеты, педали) и сохранять готовые настройки пресетов с порядком цепи эффектов и параметрами усилителя.

## Возможности

- **Авторизация и безопасность:** регистрация и вход по email или имени пользователя, JWT access-токены + refresh-токены с ротацией и хешированием SHA-256, хранение паролей через BCrypt, ролевой доступ (`ROLE_USER`, `ROLE_ADMIN`).
- **Личный каталог оборудования:** CRUD-операции для гитар, усилителей, кабинетов и педалей с загрузкой фотографий в Cloudinary и защитой от удаления оборудования, используемого в пресетах.
- **Пресеты (Setups):** создание и редактирование пресетов (выбор гитары, усилителя, кабинета, параметров эквалайзера/гейна и цепи педалей с зонами), быстрый поиск и список недавно открытых пресетов.
- **AI-генерация пресетов:** подбор настроек оборудования и цепи эффектов по текстовому описанию желаемого звучания через Google Gemini API на основе реального каталога пользователя.
- **Веб-админ-панель (`ROLE_ADMIN`):** просмотр каталога оборудования и пресетов всех пользователей и удаление записей.
- **Мониторинг:** сбор метрик JVM, CPU, HTTP- и SQL-запросов через JavaMelody (`/monitoring`, доступ защищён учётной записью администратора).

## Стек технологий

- **Backend:** Java 21, Spring Boot 3.3.4 (Web, Data JPA, Security, Validation, Actuator), PostgreSQL, Hibernate, JJWT, Springdoc OpenAPI (Swagger), JavaMelody, Cloudinary SDK, Google GenAI SDK (Gemini), Gradle (Kotlin DSL).
- **Android:** Kotlin, Jetpack Compose (Material 3), MVVM, Hilt, Navigation Compose, Retrofit 2 + OkHttp + Moshi (KSP codegen), DataStore Preferences, Coroutines & StateFlow, Coil.
- **Admin Web:** React 19, TypeScript, Vite (собирается в статику Spring Boot).
- **Тестирование:** JUnit 5, Mockito, RestAssured (`RestAssuredMockMvc`), Jetpack Compose UI Testing.
- **Инфраструктура:** Docker (multi-stage build), Docker Compose.

## Структура проекта

```text
GuitarManager/
├── backend/              # Spring Boot REST API + JPA + тесты
├── android/              # Android-клиент на Jetpack Compose (MVVM)
├── admin-web/            # SPA админ-панель (React + Vite)
├── Dockerfile            # Multi-stage сборка admin-web + backend
├── docker-compose.yaml   # Запуск PostgreSQL + backend одной командой
└── .env.example          # Шаблон переменных окружения для Docker
```

## Запуск сервера и базы данных (Docker)

1. Клонируйте репозиторий и перейдите в директорию проекта:
   ```bash
   git clone https://github.com/V1HSnik74/GuitarManager.git
   cd GuitarManager
   ```
2. Скопируйте шаблон переменных окружения и заполните секреты (JWT-ключ, ключи Cloudinary и Gemini, пароль администратора):
   ```bash
   cp .env.example .env
   ```
3. Соберите и запустите PostgreSQL + Backend (включая встроенную веб-админку):
   ```bash
   docker compose up --build
   ```
4. После запуска доступны:
    - Веб-админка и REST API: `http://localhost:8080`
    - Мониторинг (JavaMelody, вход под логином/паролем администратора): `http://localhost:8080/monitoring`
    - PostgreSQL: `localhost:5432`

Для остановки контейнеров с сохранением данных БД:
```bash
docker compose down
```

## Сборка и запуск Android-приложения

1. Откройте папку **`android/`** в **Android Studio** — IDE автоматически создаст `android/local.properties` с путём к Android SDK (`sdk.dir=...`).
2. Добавьте в `android/local.properties` адрес запущенного бэкенда *(обязательно со слешем `/` на конце)*:
    - **Для Android-эмулятора:**
      ```properties
      API_BASE_URL=http://10.0.2.2:8080/
      ```
    - **Для физического устройства по Wi-Fi** (телефон и компьютер в одной сети): укажите локальный IPv4-адрес компьютера (`API_BASE_URL=http://<IP>:8080/`). Узнать IP:
        - **Linux:** `hostname -I`
        - **Windows:** `ipconfig` → `IPv4 Address`
        - **macOS:** `ipconfig getifaddr en0`
    - **Для физического устройства по USB:** выполните `adb reverse tcp:8080 tcp:8080` и укажите `API_BASE_URL=http://127.0.0.1:8080/`.
3. Запустите приложение из Android Studio или соберите APK из терминала (из корня репозитория):
   ```bash
   ./gradlew -p android :app:assembleDebug
   ```
   Готовый APK появится в `android/app/build/outputs/apk/debug/`.

## Тестирование и документация

- **Unit- и контроллер-тесты backend (JUnit 5 + Mockito + RestAssured):**
  ```bash
  ./gradlew -p backend test
  ```
- **Генерация Javadoc (HTML-документация для сервисов, репозиториев и клиентов):**
  ```bash
  ./gradlew -p backend javadoc
  ```
  Результат генерируется в `backend/build/docs/javadoc/index.html`.

## Автор

Сотникова Ксения