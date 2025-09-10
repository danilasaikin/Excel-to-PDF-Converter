package ru.dan.lib;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.encryption.AccessPermission;
import org.apache.pdfbox.pdmodel.encryption.StandardProtectionPolicy;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState;
import org.apache.pdfbox.util.Matrix;
import org.apache.poi.poifs.crypt.Decryptor;
import org.apache.poi.poifs.crypt.EncryptionInfo;
import org.apache.poi.poifs.filesystem.OfficeXmlFileException;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Internal class that performs the actual conversion logic.
 * <p>
 * [RU] Внутренний класс, выполняющий всю логику конвертации.
 */
class ConversionEngine {

    private static final Logger log = LoggerFactory.getLogger(ConversionEngine.class);
    private final ConversionConfig config;

    public ConversionEngine(ConversionConfig config) {
        this.config = config;
    }

    public void execute() throws ConversionException {
        File tempInputFile = null;
        File tempProcessedExcelFile = null;
        File tempPdfFile = null;

        try {
            // Step 1: Prepare the input file from InputStream if necessary
            if (config.getInputStream() != null) {
                tempInputFile = File.createTempFile("excel_to_pdf_input_", ".xlsx");
                try (OutputStream os = new FileOutputStream(tempInputFile)) {
                    config.getInputStream().transferTo(os);
                }
            } else {
                tempInputFile = config.getInputFile();
            }

            // Step 2: Pre-process the Excel file (apply print settings, filter sheets)
            tempProcessedExcelFile = processExcel(tempInputFile);

            // Step 3: Convert to PDF using LibreOffice
            tempPdfFile = convertToPdfUsingLibreOffice(tempProcessedExcelFile);

            // Step 4: Post-process the PDF (add watermarks, footers, etc.)
            postProcessPdf(tempPdfFile);

        } catch (IOException | GeneralSecurityException | InterruptedException e) {
            throw new ConversionException("An error occurred during the conversion process.", e);
        } finally {
            // Step 5: Cleanup temporary files
            if (config.getInputStream() != null && tempInputFile != null) {
                tempInputFile.delete();
            }
            // tempProcessedExcelFile is deleted inside convertToPdfUsingLibreOffice
            if (tempPdfFile != null) {
                tempPdfFile.delete();
            }
        }
    }

    private File processExcel(File inputFile) throws IOException, GeneralSecurityException {
        File tempOutputFile = File.createTempFile("excel_to_pdf_processed_", ".xlsx");
        try (InputStream fis = new FileInputStream(inputFile);
             Workbook workbook = openWorkbook(fis)) {

            List<String> sheetsToProcess = filterSheets(workbook);

            // Hide all sheets except the ones we need to process
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                if (!sheetsToProcess.contains(sheet.getSheetName())) {
                    workbook.setSheetHidden(i, true);
                }
            }

            // Apply settings to the selected sheets
            for (String sheetName : sheetsToProcess) {
                Sheet sheet = workbook.getSheet(sheetName);
                if (sheet != null) {
                    setPrintAreaAndRemoveBreaks(sheet);
                    configurePageSetup(sheet, config);
                }
            }

            if (!sheetsToProcess.isEmpty()) {
                int firstSheetIndex = workbook.getSheetIndex(sheetsToProcess.get(0));
                if (firstSheetIndex >= 0) {
                    workbook.setActiveSheet(firstSheetIndex);
                }
            } else {
                log.warn("No sheets found for conversion after applying filters.");
            }

            try (FileOutputStream fos = new FileOutputStream(tempOutputFile)) {
                workbook.write(fos);
            }
        }
        return tempOutputFile;
    }

    private Workbook openWorkbook(InputStream fis) throws IOException, GeneralSecurityException {
        // Buffer the stream to allow multiple reads
        byte[] fileBytes = IOUtils.toByteArray(fis);
        InputStream bufferedIs = new ByteArrayInputStream(fileBytes);

        if (config.getExcelPassword() != null && !config.getExcelPassword().isEmpty()) {
            try {
                POIFSFileSystem fs = new POIFSFileSystem(bufferedIs);
                EncryptionInfo info = new EncryptionInfo(fs);
                Decryptor d = Decryptor.getInstance(info);

                if (!d.verifyPassword(config.getExcelPassword())) {
                    throw new GeneralSecurityException("Invalid password provided for the Excel file.");
                }

                InputStream dataStream = d.getDataStream(fs);
                return new XSSFWorkbook(dataStream);
            } catch (OfficeXmlFileException e) {
                log.warn("Password was provided, but the file is not an encrypted OLE2 container. Trying to open as a standard XLSX.");
                return new XSSFWorkbook(new ByteArrayInputStream(fileBytes));
            }
        } else {
            return new XSSFWorkbook(bufferedIs);
        }
    }

    private List<String> filterSheets(Workbook workbook) {
        List<String> visibleSheets = new ArrayList<>();
        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            if (!workbook.isSheetHidden(i)) {
                visibleSheets.add(workbook.getSheetName(i));
            }
        }

        if (config.getIncludeSheets() != null && config.getIncludeSheets().length > 0) {
            return Arrays.asList(config.getIncludeSheets());
        }

        if (config.getExcludeSheets() != null && config.getExcludeSheets().length > 0) {
            Set<String> excluded = new HashSet<>(Arrays.asList(config.getExcludeSheets()));
            return visibleSheets.stream().filter(s -> !excluded.contains(s)).collect(Collectors.toList());
        }

        return visibleSheets;
    }

    private File convertToPdfUsingLibreOffice(File sourceFile) throws IOException, InterruptedException, ConversionException {
        Path tempProfilePath = Files.createTempDirectory("lo_profile_");
        File outputDir = sourceFile.getParentFile();
        try {
            String userProfileArgument = "-env:UserInstallation=file:///" + tempProfilePath.toAbsolutePath().toString().replace("\\", "/");
            ProcessBuilder processBuilder = new ProcessBuilder(
                    config.getLibreOfficePath(),
                    userProfileArgument,
                    "--headless",
                    "--convert-to", "pdf",
                    "--outdir", outputDir.getAbsolutePath(),
                    sourceFile.getAbsolutePath()
            );

            Process process = processBuilder.start();
            int exitCode = process.waitFor();

            if (exitCode != 0) {
                throw new ConversionException("LibreOffice process failed with exit code: " + exitCode);
            }
            String pdfFileName = sourceFile.getName().replaceAll("\\.xlsx?$", ".pdf");
            return new File(outputDir, pdfFileName);
        } finally {
            sourceFile.delete(); // Delete the processed excel file
            try {
                // Clean up the temporary LibreOffice profile directory
                Files.walk(tempProfilePath)
                        .sorted(Comparator.reverseOrder())
                        .map(Path::toFile)
                        .forEach(File::delete);
            } catch (IOException e) {
                log.warn("Failed to delete temporary LibreOffice profile: {}", tempProfilePath, e);
            }
        }
    }

    private void postProcessPdf(File pdfFile) throws IOException {
        try (PDDocument document = Loader.loadPDF(pdfFile)) {
            if (config.getWatermark() != null) addWatermark(document);
            if (config.getFooterOptions() != null) addFooters(document);
            if (config.getMetadata() != null) addMetadata(document);
            if (config.getPdfProtection() != null) protectPdf(document);

            // Save the final result
            if (config.getOutputStream() != null) {
                document.save(config.getOutputStream());
            } else {
                document.save(config.getOutputFile());
            }
        }
    }

    private void addMetadata(PDDocument document) {
        PDDocumentInformation info = document.getDocumentInformation();
        PdfMetadata data = config.getMetadata();
        if (data.getTitle() != null) info.setTitle(data.getTitle());
        if (data.getAuthor() != null) info.setAuthor(data.getAuthor());
        if (data.getSubject() != null) info.setSubject(data.getSubject());
        info.setCreator("Excel to PDF Converter Library");
        info.setCreationDate(Calendar.getInstance());
    }

    private void addWatermark(PDDocument document) throws IOException {
        PdfWatermark watermark = config.getWatermark();
        PDType0Font font = PDType0Font.load(document, new File(watermark.getFontPath()));

        for (PDPage page : document.getPages()) {
            try (PDPageContentStream cs = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true, true)) {
                PDExtendedGraphicsState gs = new PDExtendedGraphicsState();
                gs.setNonStrokingAlphaConstant(watermark.getOpacity());
                cs.setGraphicsStateParameters(gs);

                PDRectangle pageSize = page.getMediaBox();
                float centerX = pageSize.getWidth() / 2;
                float centerY = pageSize.getHeight() / 2;
                float textWidth = font.getStringWidth(watermark.getText()) / 1000 * watermark.getFontSize();

                cs.beginText();
                cs.setFont(font, watermark.getFontSize());
                cs.setNonStrokingColor(watermark.getColor());
                cs.setTextMatrix(Matrix.getRotateInstance(Math.toRadians(watermark.getRotationDegrees()), centerX, centerY));
                cs.newLineAtOffset(centerX - (textWidth / 2), centerY);
                cs.showText(watermark.getText());
                cs.endText();
            }
        }
    }

    private void addFooters(PDDocument document) throws IOException {
        FooterOptions options = config.getFooterOptions();
        PDType0Font font = PDType0Font.load(document, new File(options.getFontPath()));
        for (int i = 0; i < document.getNumberOfPages(); i++) {
            PDPage page = document.getPage(i);
            try (PDPageContentStream contentStream = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true, true)) {
                drawFooterContent(contentStream, font, page.getMediaBox(), options, i + 1, document.getNumberOfPages());
            }
        }
    }

    private void protectPdf(PDDocument document) throws IOException {
        AccessPermission ap = new AccessPermission();
        StandardProtectionPolicy spp = new StandardProtectionPolicy(
                config.getPdfProtection().getOwnerPassword(),
                config.getPdfProtection().getUserPassword(),
                ap
        );
        spp.setEncryptionKeyLength(128); // 128-bit encryption
        document.protect(spp);
    }

    private void configurePageSetup(Sheet sheet, ConversionConfig config) {
        PrintSetup printSetup = sheet.getPrintSetup();
        printSetup.setPaperSize(config.getPaperSize().getPoiPaperSize());
        printSetup.setLandscape(config.getOrientation() == Orientation.LANDSCAPE);

        Margins margins = config.getPageMargins();
        if (margins != null) {
            sheet.setMargin(Sheet.TopMargin, margins.getTopInInches());
            sheet.setMargin(Sheet.BottomMargin, margins.getBottomInInches());
            sheet.setMargin(Sheet.LeftMargin, margins.getLeftInInches());
            sheet.setMargin(Sheet.RightMargin, margins.getRightInInches());
        }

        sheet.setFitToPage(true);
        printSetup.setFitWidth((short) 1);
        printSetup.setFitHeight((short) 0); // Allow multiple pages vertically
        sheet.setHorizontallyCenter(true);

        int[] repeatingRowsRange = config.getRepeatingRowsRange();
        if (repeatingRowsRange != null) {
            sheet.setRepeatingRows(new CellRangeAddress(repeatingRowsRange[0], repeatingRowsRange[1], -1, -1));
        }
    }

    private void setPrintAreaAndRemoveBreaks(Sheet sheet) {
        // Remove any existing page breaks
        for (int rowBreak : sheet.getRowBreaks()) sheet.removeRowBreak(rowBreak);
        for (int colBreak : sheet.getColumnBreaks()) sheet.removeColumnBreak(colBreak);

        // Set print area to cover all content
        int lastRow = sheet.getLastRowNum();
        int lastCol = 0;
        if (lastRow > 0) {
            for (int i = 0; i <= lastRow; i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    lastCol = Math.max(lastCol, row.getLastCellNum());
                }
            }
        }
        if (lastCol > 0) {
            lastCol--;
        }
        sheet.getWorkbook().setPrintArea(sheet.getWorkbook().getSheetIndex(sheet), 0, lastCol, 0, lastRow);
    }

    private void drawFooterContent(PDPageContentStream stream, PDType0Font font, PDRectangle mediaBox, FooterOptions options, int currentPage, int totalPages) throws IOException {
        float fontSize = options.getFontSize();
        float y = (float) (options.getMarginCm() / Constants.CM_TO_INCH_FACTOR * 72); // From bottom
        float sideMargin = 36; // Points

        String pageNum = String.valueOf(currentPage);
        String totalPagesNum = String.valueOf(totalPages);

        // Left text
        String leftText = options.getLeftText();
        if (leftText != null) {
            String processedText = leftText.replace("{{currentPage}}", pageNum).replace("{{totalPages}}", totalPagesNum);
            stream.beginText();
            stream.setFont(font, fontSize);
            stream.newLineAtOffset(sideMargin, y);
            stream.showText(processedText);
            stream.endText();
        }

        // Center text
        String centerText = options.getCenterText();
        if (centerText != null) {
            String processedText = centerText.replace("{{currentPage}}", pageNum).replace("{{totalPages}}", totalPagesNum);
            float textWidth = font.getStringWidth(processedText) / 1000 * fontSize;
            float x = (mediaBox.getWidth() - textWidth) / 2;
            stream.beginText();
            stream.setFont(font, fontSize);
            stream.newLineAtOffset(x, y);
            stream.showText(processedText);
            stream.endText();
        }

        // Right text
        String rightText = options.getRightText();
        if (rightText != null) {
            String processedText = rightText.replace("{{currentPage}}", pageNum).replace("{{totalPages}}", totalPagesNum);
            float textWidth = font.getStringWidth(processedText) / 1000 * fontSize;
            float x = mediaBox.getWidth() - sideMargin - textWidth;
            stream.beginText();
            stream.setFont(font, fontSize);
            stream.newLineAtOffset(x, y);
            stream.showText(processedText);
            stream.endText();
        }
    }
}
