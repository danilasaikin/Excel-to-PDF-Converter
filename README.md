# Excel to PDF Converter

### 🇷🇺 Русский
Мощная Java-библиотека для качественной конвертации Excel-файлов в PDF с широкими возможностями кастомизации.

Эта библиотека предоставляет простой и гибкий API для программного преобразования `.xlsx` файлов в PDF. Она решает сложную задачу сохранения форматирования, разметки и стилей исходного документа, предоставляя при этом инструменты для модификации и защиты итогового PDF-файла.

### 🇬🇧 English
A powerful Java library for high-quality Excel to PDF conversion with extensive customization options.

This library provides a simple and flexible API for programmatically converting `.xlsx` files to PDF. It solves the complex challenge of preserving the formatting, layout, and styles of the source document while providing tools to modify and protect the final PDF file.

---

## 🚀 Особенности (Features)

* **⛓️ Fluent API:** Создавайте читаемые и логичные цепочки вызовов для настройки конвертации. / *Create readable and logical call chains to configure conversions.*
* **🔄 Гибкие источники данных:** Конвертируйте из `File`, `InputStream` или пути к файлу (`String`). / *Convert from a `File`, `InputStream`, or file path (`String`).*
* **🔐 Поддержка зашифрованных файлов:** Работайте с Excel-файлами, защищенными паролем. / *Work with password-protected Excel files.*
* **📑 Управление листами:** Включайте или исключайте определенные листы из документа. / *Include or exclude specific sheets from the document.*
* **📄 Настройка страниц:** Управляйте размером, ориентацией и полями страниц. / *Control page size, orientation, and margins.*
* **🔝 Повтор заголовков:** Закрепляйте строки "шапки" таблицы на каждой странице. / *Repeat header rows on every page.*
* **💧 Водяные знаки:** Добавляйте настраиваемые текстовые водяные знаки. / *Add customizable text watermarks.*
* **✒️ Колонтитулы:** Вставляйте текст, номера страниц (`{{currentPage}}` / `{{totalPages}}`) в нижние колонтитулы. / *Insert text and page numbers (`{{currentPage}}` / `{{totalPages}}`) into footers.*
* **🛡️ Защита PDF:** Устанавливайте пароли на открытие и редактирование PDF. / *Set passwords for opening and editing the PDF.*
* **✍️ Метаданные:** Редактируйте информацию о документе (автор, заголовок). / *Edit document information (author, title).*
* **⚡ Асинхронность:** Выполняйте конвертацию в фоновом режиме без блокировки основного потока. / *Perform conversions asynchronously without blocking the main thread.*

---

## 🤔 Как это работает? (How it Works?)

### 🇷🇺 Русский
Библиотека работает в три этапа, используя установленный LibreOffice / OpenOffice для наиболее точной конвертации:

1.  **Предобработка Excel:** Библиотека открывает исходный `.xlsx` файл, применяет к нему все заданные настройки (выбор листов, параметры печати, повторяемые строки) и сохраняет его во временный файл.
2.  **Конвертация в PDF:** "Безголовый" (headless) режим LibreOffice используется для конвертации обработанного Excel-файла в PDF. Это гарантирует максимальное соответствие внешнего вида.
3.  **Постобработка PDF:** К полученному PDF-файлу применяются дополнительные модификации: добавляются водяные знаки, колонтитулы, метаданные и устанавливается защита.

### 🇬🇧 English
The library operates in three stages, leveraging an installed LibreOffice / OpenOffice for the most accurate conversion:

1.  **Excel Pre-processing:** The library opens the source `.xlsx` file, applies all specified settings (sheet selection, print options, repeating rows), and saves it to a temporary file.
2.  **PDF Conversion:** The headless mode of LibreOffice is used to convert the processed Excel file to PDF. This ensures the highest fidelity in appearance.
3.  **PDF Post-processing:** Additional modifications are applied to the resulting PDF: watermarks, footers, metadata, and protection are added.

---

## 📋 Требования (Requirements)

* Java 11 или новее. / *Java 11 or newer.*
* Установленный LibreOffice или Apache OpenOffice. Путь к исполняемому файлу (`soffice.exe` или `soffice`) должен быть доступен. / *An installed version of LibreOffice or Apache OpenOffice. The path to the executable (`soffice.exe` or `soffice`) must be accessible.*

---

## 📦 Установка (Installation)

Эта библиотека опубликована в GitHub Packages. Для подключения зависимости требуется предварительная настройка.

This library is published to GitHub Packages. Some initial setup is required to use it as a dependency.

**Для пользователей Maven / For Maven Users**
1. Настройка аутентификации / Authentication Setup

Вам понадобится персональный токен доступа (classic) с правом (scope) `read:packages`. Добавьте в ваш глобальный файл `~/.m2/settings.xml` данные для аутентификации. Если у вас нет этого файла, создайте его.

You will need a personal access token (classic) with the `read:packages` scope. Add your authentication details to your global `~/.m2/settings.xml` file. If this file doesn't exist, create it.
```xml
<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"
          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
          xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0
                              https://maven.apache.org/xsd/settings-1.0.0.xsd">
    <servers>
        <server>
            <id>github</id>
            <username>ВАШЕ_ИМЯ_ПОЛЬЗОВАТЕЛЯ_GITHUB / YOUR_GITHUB_USERNAME</username>
            <password>ВАШ_ПЕРСОНАЛЬНЫЙ_ТОКЕН / YOUR_PERSONAL_ACCESS_TOKEN</password>
        </server>
    </servers>
</settings>
```
2. Подключение зависимости / Add the Dependency

Добавьте репозиторий и саму зависимость в `pom.xml` вашего проекта.

Add the repository and the dependency itself to your project's `pom.xml`.

```xml
<repositories>
    <repository>
        <id>github</id>
        <name>GitHub danilasaikin Apache Maven Packages</name>
        <url>https://maven.pkg.github.com/danilasaikin/excel-to-pdf-converter</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>ru.dan.lib</groupId>
        <artifactId>excel-to-pdf</artifactId>
        <version>1.0.0</version>
    </dependency>
</dependencies>
```


**Gradle**
1. Настройка аутентификации / Authentication Setup`~/.gradle/gradle.properties`
```properties
# В файле ~/.gradle/gradle.properties
gpr.user=ВАШЕ_ИМЯ_GITHUB/YOUR_NAME_GITHUB
gpr.key=ВАШ_ТОКЕН/YOUR_TOKEN
```
2. Подключение зависимости / Add the Dependency`build.gradle`
```groovy
repositories {
    mavenCentral()
    maven {
        name = "GitHubPackages"
        url = uri("https://maven.pkg.github.com/danilasaikin/excel-to-pdf-converter")
        credentials {
            username = project.findProperty("gpr.user") ?: System.getenv("GPR_USER")
            password = project.findProperty("gpr.key") ?: System.getenv("GPR_KEY")
        }
    }
}

dependencies {
    implementation 'ru.dan.lib:excel-to-pdf:1.0.0'
}
```
---

## 💡 Примеры использования (Usage Examples)
## 1. Простая конвертация (Quick Start)
```java
import ru.dan.lib.ExcelToPdf;
import ru.dan.lib.Orientation;

public class BasicExample {
    public static void main(String[] args) {
        // Укажите путь к исполняемому файлу LibreOffice
        // Specify the path to your LibreOffice executable
        String libreOfficePath = "C:/Program Files/LibreOffice/program/soffice.exe";

        try {
            ExcelToPdf.convert("input.xlsx")
                    .using(libreOfficePath)
                    .orientation(Orientation.LANDSCAPE)
                    .to("output.pdf");
            
            System.out.println("Файл успешно сконвертирован!");
            System.out.println("File converted successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```
## 2. Расширенная настройка (Advanced Usage)
```java
import ru.dan.lib.*;
import java.awt.Color;
import java.time.LocalDate;

public class AdvancedExample {
    public static void main(String[] args) {
        String libreOfficePath = "/usr/bin/soffice"; // Пример для Linux / Example for Linux
        String fontPath = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf";

        try {
            // Настройка водяного знака / Configure watermark
            PdfWatermark watermark = new PdfWatermark.Builder("CONFIDENTIAL")
                    .fontPath(fontPath)
                    .fontSize(60)
                    .color(new Color(0, 0, 0, 25)) // Черный с низкой прозрачностью / Black with low opacity
                    .opacity(0.1f)
                    .rotationDegrees(45)
                    .build();

            // Настройка колонтитула / Configure footer
            FooterOptions footer = new FooterOptions.Builder()
                    .fontPath(fontPath)
                    .fontSize(8)
                    .centerText("Page {{currentPage}} of {{totalPages}}")
                    .rightText("Generated: " + LocalDate.now())
                    .build();
            
            // Запуск конвертации со всеми настройками / Run conversion with all settings
            ExcelToPdf.convert("financial_report.xlsx")
                    .using(libreOfficePath)
                    .withPassword("excel-password")      // Пароль для исходного Excel / Password for the source Excel
                    .includeSheets("Summary", "Data")    // Выбрать нужные листы / Select specific sheets
                    .withRepeatingRows(1, 2)             // Повторять строки 1-2 / Repeat rows 1-2
                    .pageMargins(Margins.of(2, 2, 1.5, 1.5)) // Поля в см (верх, низ, лево, право) / Margins in cm (top, bottom, left, right)
                    .withWatermark(watermark)
                    .withFooter(footer)
                    .protect(new PdfProtection("user_pass", "owner_pass"))
                    .withMetadata(new PdfMetadata("Quarterly Report", "Finance Dept.", "Q3"))
                    .to("protected_report.pdf");
            
            System.out.println("Расширенная конвертация завершена успешно!");
            System.out.println("Advanced conversion completed successfully!");

        } catch (ConversionException e) {
            System.err.println("Ошибка конвертации: " + e.getMessage());
            System.err.println("Conversion failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
```
## 3. Асинхронная конвертация (Async Conversion)
```java
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.io.File;

public class AsyncExample {
    public void runConversion() {
        Executor executor = Executors.newFixedThreadPool(2);
        String libreOfficePath = "...";

        System.out.println("Starting asynchronous conversion...");

        CompletableFuture<File> future = ExcelToPdf.convert("big_file.xlsx")
                .using(libreOfficePath)
                .toAsync("big_file_async.pdf", executor);

        future.whenComplete((file, ex) -> {
            if (ex != null) {
                System.err.println("Async conversion failed: " + ex.getMessage());
            } else {
                System.out.println("File is ready: " + file.getAbsolutePath());
            }
        });

        System.out.println("... main thread continues its work ...");
    }
}
```
---
## 🤝 Участие в разработке (Contributing)
### 🇷🇺 Русский
Мы приветствуем любой вклад в развитие проекта. Если вы хотите помочь, пожалуйста, создайте Fork репозитория, внесите свои изменения и отправьте Pull Request.
### 🇬🇧 English
Contributions are welcome. If you'd like to help, please fork the repository, make your changes, and submit a Pull Request.