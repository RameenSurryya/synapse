package com.synapse.persistence;

import com.synapse.domain.Membership;
import com.synapse.domain.Project;
import com.synapse.domain.User;

import java.util.List;

public interface ProjectRepository extends Repository<Project> {
    Project findById(int projectId);

    Project findByCode(String projectCode);

    boolean existsByCode(String projectCode);

    List<Project> findByMember(int userId);

    void update(Project project);

    void saveMembership(Project project, Membership membership);

    void removeMember(Project project, User member);
}