package com.synapse.services;

import com.synapse.domain.FileFormat;

// Factory: returns the right exporter, so callers never check the file format themselves
public class ReportExporterFactory {

    public ReportExporter getExporter(FileFormat format) {
        return switch (format) {
            case PDF -> new PdfReportExporter();
            case CSV -> new CsvReportExporter();
        };
    }
}