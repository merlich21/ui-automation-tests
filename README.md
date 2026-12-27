# UI Automation Tests

## 1. Описание проекта

Учебный проект автоматизированного UI-тестирования на Java 17:

- Web — [Books to Scrape](https://books.toscrape.com/): Selenium WebDriver, 6 сценариев (8 запусков).
- Android — Wikipedia: Appium, 4 сценария (6 запусков).

Тесты используют TestNG, Page Object Model, DataProvider и явные ожидания. Два итоговых прогона завершились успешно — 14/14 тестов каждый. Подробнее — [отчёт о тестировании](docs/TEST_REPORT.md).

## 2. Требуемое окружение

- JDK 17 и Maven 3.9+; переменная JAVA_HOME указывает на JDK.
- Google Chrome; ChromeDriver подбирается автоматически через WebDriverManager.
- Android Studio, Android SDK, Platform-Tools (ADB), Build-Tools, Command-line Tools и Android Emulator.
- Android-эмулятор (рекомендуется Android 14, API 34) или тестовое устройство.
- Node.js 22 LTS (рекомендуется), npm, Appium Server 2.19.0 и UiAutomator2 4.2.9.
- Доступ в интернет.

Все Java-зависимости устанавливаются Maven. Запускайте команды из корневой папки проекта, где находится pom.xml.

## 3. Запуск веб-тестов

Установите Chrome и выполните:

```bash
mvn clean test -Pweb
```

Отчёт: `target/surefire-reports/web/index.html`.

## 4. Запуск мобильных тестов

**1. Подготовьте Android.** В Android Studio создайте и запустите эмулятор Android 14 (API 34). Укажите Android SDK в переменной ANDROID_HOME, добавьте platform-tools и emulator в PATH. Пример для Windows PowerShell (при стандартном пути SDK):

```powershell
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:Path += ";$env:ANDROID_HOME\platform-tools;$env:ANDROID_HOME\emulator;$env:ANDROID_HOME\cmdline-tools\latest\bin"
adb devices -l
```

Устройство должно отображаться со статусом `device`.

**2. Установите Wikipedia.** Скачайте [официальный APK версии 50626](https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50626-r-2026-12-16.apk), сохраните его как `apk/wikipedia.apk` и выполните:

```powershell
adb -s emulator-5554 install -r apk/wikipedia.apk
```

Откройте приложение, пройдите приветственные экраны и установите English (en) основным языком Wikipedia.

**3. Установите и запустите Appium.** В терминале с настроенными JAVA_HOME и ANDROID_HOME выполните:

```powershell
npm.cmd install -g appium@2.19.0
appium.cmd driver install uiautomator2@4.2.9
appium.cmd driver doctor uiautomator2
appium.cmd --address 127.0.0.1 --port 4723
```

В Linux/macOS используйте `npm` и `appium` вместо CMD-обёрток. Проверьте готовность сервера по адресу http://127.0.0.1:4723/status. Оставьте Appium и эмулятор запущенными.

**4. Запустите тесты** в отдельном терминале:

```powershell
mvn clean test -Pmobile "-Dmobile.udid=emulator-5554"
```

Подставьте фактический идентификатор из `adb devices -l`. Остальные параметры находятся в `src/test/resources/config.properties`.

Отчёт: `target/surefire-reports/mobile/index.html`.

Для запуска всех 14 тестов при работающих Appium и эмуляторе:

```powershell
mvn clean test -Pall "-Dmobile.udid=emulator-5554"
```
