package ru.dan.lib;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Внутренний класс для хранения всех параметров задачи конвертации.
 */
class ConversionConfig {
    // Input/Output
    private File inputFile;
    private InputStream inputStream;
    private File outputFile;
    private OutputStream outputStream;

    // Core settings
    private String libreOfficePath;
    private boolean mergeSheets = false;
    private String excelPassword;

    // Sheet selection
    private String[] includeSheets;
    private String[] excludeSheets;

    // Page setup
    private int[] repeatingRowsRange;
    private PaperSize paperSize = PaperSize.A4;
    private Orientation orientation = Orientation.LANDSCAPE;
    private Margins pageMargins;
    private Double headerMarginCm;
    private Double footerMarginCm;

    // PDF Post-processing
    private FooterOptions footerOptions;
    private PdfProtection pdfProtection;
    private PdfWatermark watermark;
    private PdfMetadata metadata;

    // --- Getters and Setters ---
    public File getInputFile() { return inputFile; }
    public void setInputFile(File inputFile) { this.inputFile = inputFile; }
    public InputStream getInputStream() { return inputStream; }
    public void setInputStream(InputStream inputStream) { this.inputStream = inputStream; }
    public File getOutputFile() { return outputFile; }
    public void setOutputFile(File outputFile) { this.outputFile = outputFile; }
    public OutputStream getOutputStream() { return outputStream; }
    public void setOutputStream(OutputStream outputStream) { this.outputStream = outputStream; }
    public String getLibreOfficePath() { return libreOfficePath; }
    public void setLibreOfficePath(String libreOfficePath) { this.libreOfficePath = libreOfficePath; }
    public boolean isMergeSheets() { return mergeSheets; }
    public void setMergeSheets(boolean mergeSheets) { this.mergeSheets = mergeSheets; }
    public String getExcelPassword() { return excelPassword; }
    public void setExcelPassword(String excelPassword) { this.excelPassword = excelPassword; }
    public String[] getIncludeSheets() { return includeSheets; }
    public void setIncludeSheets(String[] includeSheets) { this.includeSheets = includeSheets; }
    public String[] getExcludeSheets() { return excludeSheets; }
    public void setExcludeSheets(String[] excludeSheets) { this.excludeSheets = excludeSheets; }
    public int[] getRepeatingRowsRange() { return repeatingRowsRange; }
    public void setRepeatingRowsRange(int[] repeatingRowsRange) { this.repeatingRowsRange = repeatingRowsRange; }
    public PaperSize getPaperSize() { return paperSize; }
    public void setPaperSize(PaperSize paperSize) { this.paperSize = paperSize; }
    public Orientation getOrientation() { return orientation; }
    public void setOrientation(Orientation orientation) { this.orientation = orientation; }
    public Margins getPageMargins() { return pageMargins; }
    public void setPageMargins(Margins pageMargins) { this.pageMargins = pageMargins; }
    public Double getHeaderMarginCm() { return headerMarginCm; }
    public void setHeaderMarginCm(Double headerMarginCm) { this.headerMarginCm = headerMarginCm; }
    public Double getFooterMarginCm() { return footerMarginCm; }
    public void setFooterMarginCm(Double footerMarginCm) { this.footerMarginCm = footerMarginCm; }
    public FooterOptions getFooterOptions() { return footerOptions; }
    public void setFooterOptions(FooterOptions footerOptions) { this.footerOptions = footerOptions; }
    public PdfProtection getPdfProtection() { return pdfProtection; }
    public void setPdfProtection(PdfProtection pdfProtection) { this.pdfProtection = pdfProtection; }
    public PdfWatermark getWatermark() { return watermark; }
    public void setWatermark(PdfWatermark watermark) { this.watermark = watermark; }
    public PdfMetadata getMetadata() { return metadata; }
    public void setMetadata(PdfMetadata metadata) { this.metadata = metadata; }
}

