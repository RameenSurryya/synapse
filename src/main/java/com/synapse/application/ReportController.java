package com.synapse.application;

import com.synapse.domain.FileFormat;
import com.synapse.domain.ProgressReport;
import com.synapse.domain.Project;
import com.synapse.domain.ReportType;
import com.synapse.domain.User;
import com.synapse.domain.ValidationException;
import com.synapse.persistence.ReportRepository;
import com.synapse.persistence.RepositoryFactory;
import com.synapse.services.ReportExporter;
import com.synapse.services.ReportExporterFactory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// UC12 Generate Progress Report
public class ReportController extends UseCaseController {

    private final ReportRepository reports = RepositoryFactory.reports();
    private final ReportExporterFactory exporters = new ReportExporterFactory();
    private Project currentProject;
    private ProgressReport draft;
    private FileFormat draftFormat;

    public List<User> requestReport(int projectId) {
        currentProject = loadProjectForLeader(projectId);
        return currentProject.getMembers();
    }

    public String generateReport(ReportType reportType, List<Integer> memberIds, LocalDate startDate, LocalDate endDate,
                                 FileFormat fileFormat) {
        ValidationException.check(currentProject != null, "Please open a project first.");
        ValidationException.check(fileFormat != null, "Please choose a file format.");
        User leader = currentUser();
        List<User> members = new ArrayList<>();
        for (int id : memberIds) {
            members.add(currentProject.findMember(id));
        }
        ProgressReport report = currentProject.createReport(reportType, members, startDate, endDate, leader);
        report.build();
        ValidationException.check(!report.isEmpty(), "No data exists for the chosen members or dates.");
        draft = report;
        draftFormat = fileFormat;
        return report.getPreview();
    }

    public String getFileExtension() {
        ValidationException.check(draftFormat != null, "Please generate the report first.");
        return exporters.getExporter(draftFormat).getFileExtension();
    }

    public String saveReport(String saveLocation) {
        ValidationException.check(draft != null, "Please generate the report first.");
        ValidationException.check(saveLocation != null && !saveLocation.isBlank(), "Please choose where to save.");
        ReportExporter exporter = exporters.getExporter(draftFormat);
        String filePath = exporter.export(draft, saveLocation);
        draft.setFilePath(filePath);
        reports.save(draft);
        return filePath;
    }

    public ProgressReport getDraft() {
        return draft;
    }
}