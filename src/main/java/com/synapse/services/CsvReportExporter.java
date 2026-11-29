package com.synapse.services;

import com.synapse.domain.FileFormat;
import com.synapse.domain.ProgressReport;
import com.synapse.domain.ValidationException;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

public class CsvReportExporter implements ReportExporter {

    @Override
    public String export(ProgressReport report, String location) {
        String path = location.toLowerCase().endsWith(".csv") ? location : location + ".csv";
        try (PrintWriter out = new PrintWriter(path, StandardCharsets.UTF_8)) {
            out.println(csv(report.getTitle()));
            for (String line : report.getHeading().split("\n")) {
                out.println(csv(line));
            }
            out.println();
            out.println(csvRow(report.getHeaders()));
            for (String[] row : report.getRows()) {
                out.println(csvRow(row));
            }
            out.println();
            out.println(csv(report.getSummary()));
        } catch (IOException e) {
            throw new ValidationException("Could not write the file. Please choose another location.");
        }
        return path;
    }

    private static String csvRow(String[] values) {
        StringBuilder row = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                row.append(",");
            }
            row.append(csv(values[i]));
        }
        return row.toString();
    }

    private static String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    @Override
    public FileFormat getFormat() {
        return FileFormat.CSV;
    }

    @Override
    public String getFileExtension() {
        return "csv";
    }
}