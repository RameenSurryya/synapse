package com.synapse.persistence;

import com.synapse.domain.Project;
import com.synapse.domain.StatusChange;
import com.synapse.domain.Task;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class SqliteTaskRepository extends AbstractSqliteRepository<Integer> implements TaskRepository {

    private final ProjectRepository projects;

    public SqliteTaskRepository(ProjectRepository projects) {
        this.projects = projects;
    }

    // Tasks are loaded through their project, so this repository only reads the project id here
    @Override
    protected Integer mapRow(ResultSet rs) throws SQLException {
        return rs.getInt("project_id");
    }

    @Override
    public Task findById(int taskId) {
        Integer projectId = queryOne("SELECT project_id FROM TASKS WHERE task_id = ?", taskId);
        if (projectId == null) {
            return null;
        }
        return projects.findById(projectId).findTask(taskId);
    }

    @Override
    public List<Task> findByProject(int projectId) {
        Project project = projects.findById(projectId);
        return project == null ? List.of() : project.getTasks();
    }

    @Override
    public void save(Task task) {
        Integer assigneeId = task.getAssignee() == null ? null : task.getAssignee().getUserId();
        int id = insert("INSERT INTO TASKS (project_id, title, description, priority, deadline, status, assignee_id, "
                        + "created_at, status_updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                task.getProject().getProjectId(), task.getTitle(), task.getDescription(), task.getPriority().name(),
                text(task.getDeadline()), task.getStatus().name(), assigneeId,
                text(task.getCreatedAt()), text(task.getStatusUpdatedAt()));
        task.setTaskId(id);
    }

    @Override
    public void update(Task task) {
        Integer assigneeId = task.getAssignee() == null ? null : task.getAssignee().getUserId();
        execute("UPDATE TASKS SET status = ?, assignee_id = ?, status_updated_at = ? WHERE task_id = ?",
                task.getStatus().name(), assigneeId, text(task.getStatusUpdatedAt()), task.getTaskId());
    }

    @Override
    public void saveStatusChange(StatusChange change) {
        insert("INSERT INTO STATUS_CHANGES (task_id, from_status, to_status, changed_by, changed_at) VALUES (?, ?, ?, ?, ?)",
                change.getTask().getTaskId(), change.getFromStatus().name(), change.getToStatus().name(),
                change.getChangedBy().getUserId(), text(change.getChangedAt()));
    }
}