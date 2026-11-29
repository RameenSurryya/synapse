package com.synapse.services;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.synapse.domain.FileFormat;
import com.synapse.domain.ProgressReport;
import com.synapse.domain.ValidationException;

import java.awt.Color;
import java.io.FileOutputStream;
import java.io.IOException;

public class PdfReportExporter implements ReportExporter {

    @Override
    public String export(ProgressReport report, String location) {
        String path = location.toLowerCase().endsWith(".pdf") ? location : location + ".pdf";
        Document document = new Document(PageSize.A4.rotate());
        try (FileOutputStream out = new FileOutputStream(path)) {
            PdfWriter.getInstance(document, out);
            document.open();
            document.add(new Paragraph(report.getTitle(), new Font(Font.HELVETICA, 18, Font.BOLD)));
            document.add(new Paragraph(report.getHeading(), new Font(Font.HELVETICA, 11)));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(report.getHeaders().length);
            table.setWidthPercentage(100);
            Font headerFont = new Font(Font.HELVETICA, 11, Font.BOLD, Color.WHITE);
            for (String header : report.getHeaders()) {
                PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
                cell.setBackgroundColor(new Color(47, 85, 151));
                cell.setPadding(5);
                table.addCell(cell);
            }
            Font cellFont = new Font(Font.HELVETICA, 10);
            for (String[] row : report.getRows()) {
                for (String value : row) {
                    PdfPCell cell = new PdfPCell(new Phrase(value, cellFont));
                    cell.setPadding(4);
                    table.addCell(cell);
                }
            }
            document.add(table);
            document.add(new Paragraph(" "));
            document.add(new Paragraph(report.getSummary(), new Font(Font.HELVETICA, 11, Font.BOLD)));
            document.close();
        } catch (IOException | DocumentException e) {
            throw new ValidationException("Could not write the file. Please choose another location.");
        }
        return path;
    }

    @Override
    public FileFormat getFormat() {
        return FileFormat.PDF;
    }

    @Override
    public String getFileExtension() {
        return "pdf";
    }
}