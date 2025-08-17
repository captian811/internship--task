package com.railse.hiring.workforcemgmt.dto;

import java.util.List;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.railse.hiring.workforcemgmt.model.Activity;
import com.railse.hiring.workforcemgmt.model.Comment;
import com.railse.hiring.workforcemgmt.model.Priority;
import com.railse.hiring.workforcemgmt.model.ReferenceType;
import com.railse.hiring.workforcemgmt.model.Task;
import com.railse.hiring.workforcemgmt.model.TaskStatus;

import lombok.Data;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class TaskManagementDto {
    private Long id;
    private Long referenceId;
    private ReferenceType referenceType;
    private Task task;
    private Long assigneeId;
    private TaskStatus status;
    private Priority priority;
    private String description;
    private Long createdTime;
    private Long startedTime;
    private List<Activity> activities;
    private List<Comment> comments;
}
