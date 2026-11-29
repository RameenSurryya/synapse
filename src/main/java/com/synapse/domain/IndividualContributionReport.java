package com.synapse.domain;

import java.time.LocalDate;
import java.util.List;

public class IndividualContributionReport extends ProgressReport {

    private final List<User> members;

    public IndividualContributionReport(Project project, List<User> members, LocalDate startDate, LocalDate endDate,
                                        User generatedBy) {
        super(ReportType.INDIVIDUAL_CONTRIBUTION, project, startDate, endDate, generatedBy);
        ValidationException.check(members != null && !members.isEmpty(), "Please select at least one member.");
        this.members = members;
    }

    @Override
    public void build() {
        rows.clear();
        for (User member : members) {
            for (Task task : project.getTasks()) {
                for (Contribution c : task.getContributions()) {
                    if (c.getAuthor().getUserId() == member.getUserId() && c.isWithin(startDate, endDate)) {
                        rows.add(new String[] {
                                member.getFullName(), task.getTitle(), c.getWorkDate().format(DATE_FORMAT),
                                hours(c.getDurationMinutes()), c.getDescription()
                        });
                    }
                }
            }
        }
    }

    @Override
    public String getTitle() {
        return "Individual Contribution Report";
    }

    @Override
    public String[] getHeaders() {
        return new String[] {"Member", "Task", "Date", "Hours", "Work Done"};
    }

    @Override
    public String getSummary() {
        StringBuilder summary = new StringBuilder("Total hours: ");
        for (User member : members) {
            int minutes = 0;
            for (Task task : project.getTasks()) {
                minutes += task.getLoggedMinutesFor(member, startDate, endDate);
            }
            summary.append(member.getFullName()).append(" ").append(hours(minutes)).append(" h; ");
        }
        return summary.toString();
    }

    public List<User> getMembers() { return members; }
}