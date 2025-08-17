package com.railse.hiring.workforcemgmt.repository;

import java.util.List;
import java.util.Optional;

import com.railse.hiring.workforcemgmt.model.TaskManagement;

public interface TaskRepository {
    TaskManagement save(TaskManagement t);
    Optional<TaskManagement> findById(Long id);
    List<TaskManagement> findAll();
    List<TaskManagement> findByAssigneeIdIn(List<Long> assigneeIds);
    List<TaskManagement> findByReferenceIdAndReferenceType(Long refId, Enum<?> refType);
}
