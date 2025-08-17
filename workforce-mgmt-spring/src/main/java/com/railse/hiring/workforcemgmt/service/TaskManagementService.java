package com.railse.hiring.workforcemgmt.service;

import java.util.List;

import com.railse.hiring.workforcemgmt.dto.AssignByReferenceRequest;
import com.railse.hiring.workforcemgmt.dto.TaskFetchByDateRequest;
import com.railse.hiring.workforcemgmt.dto.TaskManagementDto;

import com.railse.hiring.workforcemgmt.model.Priority;

public interface TaskManagementService {
    TaskManagementDto getById(Long id);
    List<TaskManagementDto> assignByReference(AssignByReferenceRequest req);
    List<TaskManagementDto> fetchByDate(TaskFetchByDateRequest req);
    TaskManagementDto changePriority(Long id, Priority p, Long actorId);
    List<TaskManagementDto> findByPriority(Priority p, List<Long> assigneeIds);
    TaskManagementDto addComment(Long id, Long authorId, String message);
}
