package com.synapse.application;

import com.synapse.domain.NotificationType;
import com.synapse.domain.Priority;
import com.synapse.domain.Project;
import com.synapse.domain.StatusChange;
import com.synapse.domain.Task;
import com.synapse.domain.TaskStatus;
import com.synapse.domain.User;
import com.synapse.domain.ValidationException;
import com.synapse.persistence.RepositoryFactory;
import com.synapse.persistence.TaskRepository;
import com.synapse.services.NotificationService;

import java.time.LocalDate;
import java.util.List;

// UC7 Create and Assign Task, UC8 Update Task Status
public class TaskController extends UseCaseController {

    private final TaskRepository tasks = RepositoryFactory.tasks();
    private final NotificationService notifier = new NotificationService(RepositoryFactory.notifications(), projects);

    public List<User> requestNewTask(int projectId) {
        return loadProjectForLeader(projectId).getMembers();
    }

    public Task createTask(int projectId, String title, String description, Priority priority, LocalDate deadline,
                           Integer assigneeId) {
        Project project = loadProjectForLeader(projectId);
        User assignee = assigneeId == null ? null : project.findMember(assigneeId);
        Task task = project.createTask(title, description, priority, deadline, assignee);
        tasks.save(task);
        if (assignee != null) {
            notifier.notify(assignee, NotificationType.NEW_ASSIGNMENT, task);
        }
        return task;
    }

    public Task selectTask(int taskId) {
        Task task = tasks.findById(taskId);
        ValidationException.check(task != null, "Task not found.");
        ValidationException.check(task.getProject().isMember(currentUser()), "You are not a member of this project.");
        return task;
    }

    public List<Task> updateTaskStatus(int taskId, TaskStatus newStatus) {
        User user = currentUser();
        Task task = selectTask(taskId);
        StatusChange change = task.changeStatus(newStatus, user);
        tasks.update(task);
        tasks.saveStatusChange(change);
        User leader = task.getProject().getLeader();
        if (leader != null && leader.getUserId() != user.getUserId()) {
            notifier.notify(leader, NotificationType.STATUS_CHANGE, task);
        }
        return tasks.findByProject(task.getProject().getProjectId());
    }
}