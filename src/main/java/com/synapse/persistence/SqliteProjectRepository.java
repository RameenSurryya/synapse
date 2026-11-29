package com.synapse.persistence;

import com.synapse.domain.Contribution;
import com.synapse.domain.Course;
import com.synapse.domain.Membership;
import com.synapse.domain.Priority;
import com.synapse.domain.Project;
import com.synapse.domain.Role;
import com.synapse.domain.Task;
import com.synapse.domain.TaskStatus;
import com.synapse.domain.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Loads a project together with its course, members, tasks and contributions
public class SqliteProjectRepository extends AbstractSqliteRepository<Project> implements ProjectRepository {

    private final UserRepository users;

    public SqliteProjectRepository(UserRepository users) {
        this.users = users;
    }

    @Override
    protected Project mapRow(ResultSet rs) throws SQLException {
        Course course = new Course(rs.getInt("course_id"), rs.getString("course_code"), rs.getString("course_name"));
        return new Project(rs.getInt("project_id"), rs.getString("title"), rs.getString("description"),
                rs.getString("project_code"), toDate(rs.getString("deadline")), course,
                toDateTime(rs.getString("created_at")));
    }

    @Override
    public Project findById(int projectId) {
        Project project = queryOne("SELECT p.*, c.course_code, c.course_name FROM PROJECTS p "
                + "JOIN COURSES c ON c.course_id = p.course_id WHERE p.project_id = ?", projectId);
        if (project != null) {
            loadMembers(project);
            loadTasks(project);
            loadContributions(project);
        }
        return project;
    }

    private void loadMembers(Project project) {
        List<Integer> userIds = new ArrayList<>();
        List<Membership> memberships = query("SELECT * FROM MEMBERSHIPS WHERE project_id = ? ORDER BY role, joined_at",
                rs -> {
                    userIds.add(rs.getInt("user_id"));
                    return new Membership(null, Role.valueOf(rs.getString("role")), toDateTime(rs.getString("joined_at")));
                }, project.getProjectId());
        for (int i = 0; i < memberships.size(); i++) {
            Membership m = memberships.get(i);
            project.attachMembership(new Membership(users.findById(userIds.get(i)), m.getRole(), m.getJoinedAt()));
        }
    }

    private void loadTasks(Project project) {
        query("SELECT * FROM TASKS WHERE project_id = ? ORDER BY deadline", rs -> {
            int assigneeId = rs.getInt("assignee_id");
            User assignee = rs.wasNull() ? null : findUser(project, assigneeId);
            Task task = new Task(rs.getInt("task_id"), project, rs.getString("title"), rs.getString("description"),
                    Priority.valueOf(rs.getString("priority")), toDate(rs.getString("deadline")),
                    TaskStatus.valueOf(rs.getString("status")), assignee,
                    toDateTime(rs.getString("created_at")), toDateTime(rs.getString("status_updated_at")));
            project.attachTask(task);
            return task;
        }, project.getProjectId());
    }

    private void loadContributions(Project project) {
        query("SELECT c.* FROM CONTRIBUTIONS c JOIN TASKS t ON t.task_id = c.task_id "
                + "WHERE t.project_id = ? ORDER BY c.work_date", rs -> {
            Task task = project.findTask(rs.getInt("task_id"));
            Contribution c = new Contribution(rs.getInt("contribution_id"), task, findUser(project, rs.getInt("user_id")),
                    toDate(rs.getString("work_date")), rs.getInt("duration_minutes"), rs.getString("description"),
                    toDateTime(rs.getString("logged_at")));
            task.attachContribution(c);
            return c;
        }, project.getProjectId());
    }

    // Removed members are no longer in the project, but their old work still needs a name
    private User findUser(Project project, int userId) {
        for (User member : project.getMembers()) {
            if (member.getUserId() == userId) {
                return member;
            }
        }
        return users.findById(userId);
    }

    @Override
    public Project findByCode(String projectCode) {
        int id = queryInt("SELECT project_id FROM PROJECTS WHERE UPPER(project_code) = UPPER(?)", projectCode.trim());
        return id == 0 ? null : findById(id);
    }

    @Override
    public boolean existsByCode(String projectCode) {
        return queryInt("SELECT COUNT(*) FROM PROJECTS WHERE UPPER(project_code) = UPPER(?)", projectCode) > 0;
    }

    @Override
    public List<Project> findByMember(int userId) {
        List<Integer> ids = query("SELECT m.project_id FROM MEMBERSHIPS m JOIN PROJECTS p ON p.project_id = m.project_id "
                + "WHERE m.user_id = ? ORDER BY p.deadline", rs -> rs.getInt(1), userId);
        List<Project> projects = new ArrayList<>();
        for (int id : ids) {
            projects.add(findById(id));
        }
        return projects;
    }

    @Override
    public void save(Project project) {
        inTransaction(() -> {
            saveCourse(project.getCourse());
            int id = insert("INSERT INTO PROJECTS (title, description, project_code, deadline, course_id, created_at) "
                            + "VALUES (?, ?, ?, ?, ?, ?)",
                    project.getTitle(), project.getDescription(), project.getProjectCode(),
                    text(project.getDeadline()), project.getCourse().getCourseId(), text(project.getCreatedAt()));
            project.setProjectId(id);
            for (Membership m : project.getMemberships()) {
                saveMembership(project, m);
            }
        });
    }

    @Override
    public void update(Project project) {
        inTransaction(() -> {
            saveCourse(project.getCourse());
            execute("UPDATE PROJECTS SET title = ?, deadline = ?, course_id = ? WHERE project_id = ?",
                    project.getTitle(), text(project.getDeadline()), project.getCourse().getCourseId(),
                    project.getProjectId());
        });
    }

    private void saveCourse(Course course) {
        if (course.getCourseId() == 0) {
            course.setCourseId(insert("INSERT INTO COURSES (course_code, course_name) VALUES (?, ?)",
                    course.getCourseCode(), course.getCourseName()));
        }
    }

    @Override
    public void saveMembership(Project project, Membership membership) {
        insert("INSERT INTO MEMBERSHIPS (project_id, user_id, role, joined_at) VALUES (?, ?, ?, ?)",
                project.getProjectId(), membership.getMember().getUserId(), membership.getRole().name(),
                text(membership.getJoinedAt()));
    }

    @Override
    public void removeMember(Project project, User member) {
        inTransaction(() -> {
            execute("DELETE FROM MEMBERSHIPS WHERE project_id = ? AND user_id = ?",
                    project.getProjectId(), member.getUserId());
            execute("UPDATE TASKS SET assignee_id = NULL WHERE project_id = ? AND assignee_id = ? AND status <> 'DONE'",
                    project.getProjectId(), member.getUserId());
        });
    }
}