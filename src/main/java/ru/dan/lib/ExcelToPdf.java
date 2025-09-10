package ru.dan.lib;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * The main API class for creating and configuring conversion tasks.
 * Uses a fluent interface for convenience.
 * <p>
 * [RU] Главный API класс для создания и настройки задач по конвертации.
 * Использует "текучий интерфейс" (Fluent API) для удобства.
 */
public class ExcelToPdf {

    private final ConversionConfig config = new ConversionConfig();
    private static Executor defaultExecutor;

    private ExcelToPdf(Object input) {
        if (input instanceof File) {
            File inputFile = (File) input;
            if (!inputFile.exists()) {
                throw new IllegalArgumentException("Input file does not exist: " + inputFile.getAbsolutePath());
            }
            this.config.setInputFile(inputFile);
        } else if (input instanceof InputStream) {
            this.config.setInputStream((InputStream) input);
        } else {
            throw new IllegalArgumentException("Unsupported input type. Use File or InputStream.");
        }
    }

    /**
     * Starts a conversion process from a {@link File}.
     * <p>
     * [RU] Начинает процесс конвертации из объекта {@link File}.
     *
     * @param inputFile The source Excel file. / [RU] Исходный Excel-файл.
     * @return A new {@link ExcelToPdf} instance for configuration. / [RU] Новый экземпляр {@link ExcelToPdf} для дальнейшей настройки.
     */
    public static ExcelToPdf convert(File inputFile) {
        return new ExcelToPdf(inputFile);
    }

    /**
     * Starts a conversion process from a file path.
     * <p>
     * [RU] Начинает процесс конвертации по пути к файлу.
     *
     * @param inputPath The path to the source Excel file. / [RU] Путь к исходному Excel-файлу.
     * @return A new {@link ExcelToPdf} instance for configuration. / [RU] Новый экземпляр {@link ExcelToPdf} для дальнейшей настройки.
     */
    public static ExcelToPdf convert(String inputPath) {
        return new ExcelToPdf(new File(inputPath));
    }

    /**
     * Starts a conversion process from an {@link InputStream}.
     * <p>
     * [RU] Начинает процесс конвертации из {@link InputStream}.
     *
     * @param inputStream The input stream of the source Excel file. / [RU] Входной поток исходного Excel-файла.
     * @return A new {@link ExcelToPdf} instance for configuration. / [RU] Новый экземпляр {@link ExcelToPdf} для дальнейшей настройки.
     */
    public static ExcelToPdf convert(InputStream inputStream) {
        return new ExcelToPdf(inputStream);
    }

    /**
     * Sets the path to the LibreOffice/OpenOffice executable. This is a mandatory setting.
     * <p>
     * [RU] Устанавливает путь к исполняемому файлу LibreOffice/OpenOffice. Это обязательный параметр.
     *
     * @param libreOfficePath The full path to the 'soffice' or 'soffice.exe' executable. / [RU] Полный путь к исполняемому файлу 'soffice' или 'soffice.exe'.
     * @return This instance for chaining. / [RU] Этот экземпляр для цепочки вызовов.
     */
    public ExcelToPdf using(String libreOfficePath) {
        this.config.setLibreOfficePath(libreOfficePath);
        return this;
    }

    /**
     * Specifies which sheets to include in the conversion. All other sheets will be ignored.
     * This setting is mutually exclusive with {@link #excludeSheets(String...)}.
     * <p>
     * [RU] Указывает, какие листы включить в конвертацию. Все остальные листы будут проигнорированы.
     * Этот параметр является взаимоисключающим с {@link #excludeSheets(String...)}.
     *
     * @param sheetNames The names of the sheets to include. / [RU] Имена листов для включения.
     * @return This instance for chaining. / [RU] Этот экземпляр для цепочки вызовов.
     */
    public ExcelToPdf includeSheets(String... sheetNames) {
        this.config.setIncludeSheets(sheetNames);
        return this;
    }

    /**
     * Specifies which sheets to exclude from the conversion. All other visible sheets will be included.
     * This setting is mutually exclusive with {@link #includeSheets(String...)}.
     * <p>
     * [RU] Указывает, какие листы исключить из конвертации. Все остальные видимые листы будут включены.
     * Этот параметр является взаимоисключающим с {@link #includeSheets(String...)}.
     *
     * @param sheetNames The names of the sheets to exclude. / [RU] Имена листов для исключения.
     * @return This instance for chaining. / [RU] Этот экземпляр для цепочки вызовов.
     */
    public ExcelToPdf excludeSheets(String... sheetNames) {
        this.config.setExcludeSheets(sheetNames);
        return this;
    }

    /**
     * Sets the password for opening an encrypted Excel file.
     * <p>
     * [RU] Устанавливает пароль для открытия зашифрованного Excel-файла.
     *
     * @param password The password for the source Excel file. / [RU] Пароль для исходного Excel-файла.
     * @return This instance for chaining. / [RU] Этот экземпляр для цепочки вызовов.
     */
    public ExcelToPdf withPassword(String password) {
        this.config.setExcelPassword(password);
        return this;
    }

    /**
     * Specifies rows to be repeated on each page, typically for table headers.
     * <p>
     * [RU] Указывает строки, которые будут повторяться на каждой странице, обычно для заголовков таблиц.
     *
     * @param firstRow The 1-based index of the first row to repeat. / [RU] 1-основанный индекс первой строки для повторения.
     * @param lastRow The 1-based index of the last row to repeat. / [RU] 1-основанный индекс последней строки для повторения.
     * @return This instance for chaining. / [RU] Этот экземпляр для цепочки вызовов.
     */
    public ExcelToPdf withRepeatingRows(int firstRow, int lastRow) {
        if (firstRow < 1 || lastRow < firstRow) {
            throw new IllegalArgumentException("Invalid repeating rows range.");
        }
        this.config.setRepeatingRowsRange(new int[]{firstRow - 1, lastRow - 1});
        return this;
    }

    /**
     * Sets the paper size for the output PDF. Default is A4.
     * <p>
     * [RU] Устанавливает размер бумаги для итогового PDF. По умолчанию A4.
     *
     * @param paperSize The desired paper size. / [RU] Желаемый размер бумаги.
     * @return This instance for chaining. / [RU] Этот экземпляр для цепочки вызовов.
     */
    public ExcelToPdf paperSize(PaperSize paperSize) {
        this.config.setPaperSize(paperSize);
        return this;
    }

    /**
     * Sets the page orientation for the output PDF. Default is LANDSCAPE.
     * <p>
     * [RU] Устанавливает ориентацию страницы для итогового PDF. По умолчанию LANDSCAPE.
     *
     * @param orientation The desired page orientation. / [RU] Желаемая ориентация страницы.
     * @return This instance for chaining. / [RU] Этот экземпляр для цепочки вызовов.
     */
    public ExcelToPdf orientation(Orientation orientation) {
        this.config.setOrientation(orientation);
        return this;
    }

    /**
     * Sets the page margins in centimeters.
     * <p>
     * [RU] Устанавливает поля страницы в сантиметрах.
     *
     * @param margins The margins object. / [RU] Объект с настройками полей.
     * @return This instance for chaining. / [RU] Этот экземпляр для цепочки вызовов.
     */
    public ExcelToPdf pageMargins(Margins margins) {
        this.config.setPageMargins(margins);
        return this;
    }

    /**
     * Applies a watermark to every page of the generated PDF.
     * <p>
     * [RU] Применяет водяной знак к каждой странице сгенерированного PDF.
     *
     * @param watermark The watermark configuration. / [RU] Конфигурация водяного знака.
     * @return This instance for chaining. / [RU] Этот экземпляр для цепочки вызовов.
     */
    public ExcelToPdf withWatermark(PdfWatermark watermark) {
        this.config.setWatermark(watermark);
        return this;
    }

    /**
     * Adds a footer to every page of the generated PDF.
     * <p>
     * [RU] Добавляет нижний колонтитул к каждой странице сгенерированного PDF.
     *
     * @param options The footer configuration. / [RU] Конфигурация колонтитула.
     * @return This instance for chaining. / [RU] Этот экземпляр для цепочки вызовов.
     */
    public ExcelToPdf withFooter(FooterOptions options) {
        this.config.setFooterOptions(options);
        return this;
    }

    /**
     * Protects the output PDF with passwords.
     * <p>
     * [RU] Защищает итоговый PDF паролями.
     *
     * @param protection The protection configuration. / [RU] Конфигурация защиты.
     * @return This instance for chaining. / [RU] Этот экземпляр для цепочки вызовов.
     */
    public ExcelToPdf protect(PdfProtection protection) {
        this.config.setPdfProtection(protection);
        return this;
    }

    /**
     * Sets the metadata for the output PDF document.
     * <p>
     * [RU] Устанавливает метаданные для итогового PDF-документа.
     *
     * @param metadata The metadata configuration. / [RU] Конфигурация метаданных.
     * @return This instance for chaining. / [RU] Этот экземпляр для цепочки вызовов.
     */
    public ExcelToPdf withMetadata(PdfMetadata metadata) {
        this.config.setMetadata(metadata);
        return this;
    }

    private void executeConversion() throws ConversionException {
        if (config.getLibreOfficePath() == null || config.getLibreOfficePath().isEmpty()) {
            throw new IllegalStateException("Path to LibreOffice executable must be specified using .using()");
        }
        ConversionEngine engine = new ConversionEngine(this.config);
        engine.execute();
    }

    /**
     * Executes the conversion and saves the result to a file.
     * <p>
     * [RU] Выполняет конвертацию и сохраняет результат в файл.
     *
     * @param outputFile The destination file. / [RU] Файл назначения.
     * @throws ConversionException if any error occurs during the conversion process. / [RU] если в процессе конвертации возникает ошибка.
     */
    public void to(File outputFile) throws ConversionException {
        this.config.setOutputFile(outputFile);
        executeConversion();
    }

    /**
     * Executes the conversion and saves the result to a file path.
     * <p>
     * [RU] Выполняет конвертацию и сохраняет результат по указанному пути.
     *
     * @param outputPath The path to the destination file. / [RU] Путь к файлу назначения.
     * @throws ConversionException if any error occurs during the conversion process. / [RU] если в процессе конвертации возникает ошибка.
     */
    public void to(String outputPath) throws ConversionException {
        to(new File(outputPath));
    }

    /**
     * Executes the conversion and writes the result to an output stream.
     * <p>
     * [RU] Выполняет конвертацию и записывает результат в выходной поток.
     *
     * @param outputStream The destination stream. / [RU] Поток назначения.
     * @throws ConversionException if any error occurs during the conversion process. / [RU] если в процессе конвертации возникает ошибка.
     */
    public void to(OutputStream outputStream) throws ConversionException {
        this.config.setOutputStream(outputStream);
        executeConversion();
    }

    /**
     * Executes the conversion asynchronously and writes the result to an output stream.
     * <p>
     * [RU] Выполняет конвертацию асинхронно и записывает результат в выходной поток.
     *
     * @param outputStream The destination stream. / [RU] Поток назначения.
     * @param executor     The executor to run the task on. / [RU] Исполнитель для выполнения задачи.
     * @return A {@link CompletableFuture} that completes when the conversion is finished. / [RU] {@link CompletableFuture}, который завершается по окончании конвертации.
     */
    public CompletableFuture<Void> toAsync(OutputStream outputStream, Executor executor) {
        this.config.setOutputStream(outputStream);
        return CompletableFuture.runAsync(() -> {
            try {
                executeConversion();
            } catch (ConversionException e) {
                throw new CompletionException(e);
            }
        }, executor);
    }

    /**
     * Executes the conversion asynchronously and saves the result to a file.
     * <p>
     * [RU] Выполняет конвертацию асинхронно и сохраняет результат в файл.
     *
     * @param outputFile The destination file. / [RU] Файл назначения.
     * @param executor   The executor to run the task on. / [RU] Исполнитель для выполнения задачи.
     * @return A {@link CompletableFuture} that completes with the output file. / [RU] {@link CompletableFuture}, который завершается с итоговым файлом.
     */
    public CompletableFuture<File> toAsync(File outputFile, Executor executor) {
        this.config.setOutputFile(outputFile);
        return CompletableFuture.supplyAsync(() -> {
            try {
                executeConversion();
                return outputFile;
            } catch (ConversionException e) {
                throw new CompletionException(e);
            }
        }, executor);
    }

    /**
     * Executes the conversion asynchronously and saves the result to a file path.
     * <p>
     * [RU] Выполняет конвертацию асинхронно и сохраняет результат по указанному пути.
     *
     * @param outputPath The path to the destination file. / [RU] Путь к файлу назначения.
     * @param executor   The executor to run the task on. / [RU] Исполнитель для выполнения задачи.
     * @return A {@link CompletableFuture} that completes with the output file. / [RU] {@link CompletableFuture}, который завершается с итоговым файлом.
     */
    public CompletableFuture<File> toAsync(String outputPath, Executor executor) {
        return toAsync(new File(outputPath), executor);
    }

    /**
     * Creates and returns a default thread pool executor.
     * The executor is created only once and then reused.
     * <p>
     * [RU] Создает и возвращает стандартный исполнитель с пулом потоков.
     * Исполнитель создается один раз и используется повторно.
     *
     * @return A default {@link Executor}. / [RU] Стандартный {@link Executor}.
     */
    public static synchronized Executor createDefaultExecutor() {
        if (defaultExecutor == null) {
            defaultExecutor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
        }
        return defaultExecutor;
    }
}
