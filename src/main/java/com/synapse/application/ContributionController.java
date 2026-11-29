package com.synapse.application;

import com.synapse.domain.Contribution;
import com.synapse.domain.Task;
import com.synapse.domain.ValidationException;
import com.synapse.persistence.ContributionRepository;
import com.synapse.persistence.RepositoryFactory;
import com.synapse.persistence.TaskRepository;

import java.time.LocalDate;
import java.util.List;

// UC9 Log Contribution
public class ContributionController extends UseCaseController {

    private final TaskRepository tasks = RepositoryFactory.tasks();
    private final ContributionRepository contributions = RepositoryFactory.contributions();

    public List<Task> requestLogContribution(int projectId) {
        return loadProjectForMember(projectId).getTasks();
    }

    // Returns the task's total logged minutes after saving
    public int logContribution(int taskId, LocalDate workDate, int durationMinutes, String description) {
        Task task = tasks.findById(taskId);
        ValidationException.check(task != null, "Please choose a task.");
        Contribution contribution = task.logContribution(currentUser(), workDate, durationMinutes, description);
        contributions.save(contribution);
        return task.getTotalLoggedMinutes();
    }
}