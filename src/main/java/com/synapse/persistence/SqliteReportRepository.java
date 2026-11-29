package com.synapse.persistence;

import com.synapse.domain.ProgressReport;

import java.sql.ResultSet;
import java.sql.SQLException;

public class SqliteReportRepository extends AbstractSqliteRepository<Integer> implements ReportRepository {

    @Override
    protected Integer mapRow(ResultSet rs) throws SQLException {
        return rs.getInt("report_id");
    }

    @Override
    public void save(ProgressReport report) {
        int id = insert("INSERT INTO REPORTS (project_id, generated_by, report_type, start_date, end_date, file_format, "
                        + "file_path, generated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                report.getProject().getProjectId(), report.getGeneratedBy().getUserId(),
                report.getReportType().name(), text(report.getStartDate()), text(report.getEndDate()),
                report.getFilePath().toLowerCase().endsWith(".pdf") ? "PDF" : "CSV", report.getFilePath(),
                text(report.getGeneratedAt()));
        report.setReportId(id);
    }
}