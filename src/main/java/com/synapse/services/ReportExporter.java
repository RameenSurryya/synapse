package com.synapse.services;

import com.synapse.domain.FileFormat;
import com.synapse.domain.ProgressReport;

public interface ReportExporter {
    String export(ProgressReport report, String location);

    FileFormat getFormat();

    String getFileExtension();
}