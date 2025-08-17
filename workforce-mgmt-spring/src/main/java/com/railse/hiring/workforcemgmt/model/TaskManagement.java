package com.railse.hiring.workforcemgmt.model;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class TaskManagement {
    private Long id;
    private Long referenceId;
    private ReferenceType referenceType;
    private Task task;
    private Long assigneeId;
    private TaskStatus status;
    private Priority priority;
    private String description;

    // Times
    private Long createdTime;
    private Long startedTime;

    // History
    private List<Activity> activities = new ArrayList<>();
    private List<Comment> comments = new ArrayList<>();
}
