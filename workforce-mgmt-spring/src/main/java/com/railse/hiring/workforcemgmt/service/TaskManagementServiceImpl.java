package com.railse.hiring.workforcemgmt.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.railse.hiring.workforcemgmt.dto.AssignByReferenceRequest;
import com.railse.hiring.workforcemgmt.dto.TaskFetchByDateRequest;
import com.railse.hiring.workforcemgmt.dto.TaskManagementDto;
import com.railse.hiring.workforcemgmt.model.Activity;
import com.railse.hiring.workforcemgmt.model.Comment;
import com.railse.hiring.workforcemgmt.model.Priority;
import com.railse.hiring.workforcemgmt.model.ReferenceType;
import com.railse.hiring.workforcemgmt.model.Task;
import com.railse.hiring.workforcemgmt.model.TaskManagement;
import com.railse.hiring.workforcemgmt.model.TaskStatus;
import com.railse.hiring.workforcemgmt.repository.TaskRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TaskManagementServiceImpl implements TaskManagementService {

    private final TaskRepository taskRepository;

    @Override
    public TaskManagementDto getById(Long id) {
        TaskManagement t = taskRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Task not found: " + id));
        sortHistory(t);
        return toDto(t);
    }

    @Override
    public List<TaskManagementDto> assignByReference(AssignByReferenceRequest req) {
        if (req.getReferenceId() == null || req.getReferenceType() == null || req.getAssigneeId() == null) {
            throw new IllegalArgumentException("reference_id, reference_type, assignee_id are required.");
        }

        List<TaskManagement> existing = taskRepository.findByReferenceIdAndReferenceType(req.getReferenceId(), req.getReferenceType());

        List<TaskManagementDto> result = new ArrayList<>();

        for (Task type : Task.getTasksByReferenceType(req.getReferenceType())) {
            // Active = not COMPLETED/CANCELLED
            List<TaskManagement> active = existing.stream()
                .filter(t -> t.getTask() == type && t.getStatus() != TaskStatus.COMPLETED && t.getStatus() != TaskStatus.CANCELLED)
                .collect(Collectors.toList());

            if (!active.isEmpty()) {
                for (TaskManagement oldTask : active) {
                    oldTask.setStatus(TaskStatus.CANCELLED);
                    appendActivity(oldTask, null, "System: cancelled due to reassignment to " + req.getAssigneeId());
                    taskRepository.save(oldTask);
                }
            }

            TaskManagement newTask = new TaskManagement();
            newTask.setReferenceId(req.getReferenceId());
            newTask.setReferenceType(req.getReferenceType());
            newTask.setTask(type);
            newTask.setAssigneeId(req.getAssigneeId());
            newTask.setStatus(TaskStatus.ASSIGNED);
            newTask.setPriority(Priority.MEDIUM);
            newTask.setDescription("Assigned by reference");
            appendActivity(newTask, null, "System: created via reassignment");
            taskRepository.save(newTask);
            result.add(toDto(newTask));
        }

        return result;
    }

    @Override
    public List<TaskManagementDto> fetchByDate(TaskFetchByDateRequest req) {
        if (req.getStartDate() == null || req.getEndDate() == null) {
            throw new IllegalArgumentException("start_date and end_date are required.");
        }
        List<TaskManagement> tasks = taskRepository.findByAssigneeIdIn(req.getAssigneeIds());

        long start = req.getStartDate();
        long end   = req.getEndDate();

        List<TaskManagementDto> list = tasks.stream()
            .filter(t -> t.getStatus() != TaskStatus.CANCELLED) // Bug #2 fix
            .filter(t -> t.getStatus() != TaskStatus.COMPLETED) // active only
            .filter(t -> {
                long started = (t.getStartedTime() != null ? t.getStartedTime() : t.getCreatedTime());
                return (started >= start && started <= end) || (started < start);
            })
            .sorted(Comparator.comparing(TaskManagement::getPriority).thenComparing(TaskManagement::getCreatedTime))
            .map(this::toDto)
            .collect(Collectors.toList());

        return list;
    }

    @Override
    public TaskManagementDto changePriority(Long id, Priority p, Long actorId) {
        TaskManagement t = taskRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Task not found: " + id));
        t.setPriority(p);
        appendActivity(t, actorId, "Priority changed to " + p);
        taskRepository.save(t);
        return toDto(t);
    }

    @Override
    public List<TaskManagementDto> findByPriority(Priority p, List<Long> assigneeIds) {
        return taskRepository.findByAssigneeIdIn(assigneeIds).stream()
            .filter(t -> t.getPriority() == p)
            .map(this::toDto)
            .collect(Collectors.toList());
    }

    @Override
    public TaskManagementDto addComment(Long id, Long authorId, String message) {
        TaskManagement t = taskRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Task not found: " + id));
        Comment c = new Comment();
        c.setId(System.currentTimeMillis()); // simple unique id for demo
        c.setTime(System.currentTimeMillis());
        c.setAuthorId(authorId);
        c.setMessage(message);
        t.getComments().add(c);
        appendActivity(t, authorId, "Added a comment");
        taskRepository.save(t);
        return toDto(t);
    }

    // ---- helpers ----
    private void appendActivity(TaskManagement t, Long actorId, String note) {
        Activity a = new Activity();
        a.setTime(System.currentTimeMillis());
        a.setActorId(actorId);
        a.setNote(note);
        t.getActivities().add(a);
    }

    private void sortHistory(TaskManagement t) {
        t.getActivities().sort((a,b) -> Long.compare(a.getTime(), b.getTime()));
        t.getComments().sort((a,b) -> Long.compare(a.getTime(), b.getTime()));
    }

    private TaskManagementDto toDto(TaskManagement t) {
        TaskManagementDto d = new TaskManagementDto();
        d.setId(t.getId());
        d.setReferenceId(t.getReferenceId());
        d.setReferenceType(t.getReferenceType());
        d.setTask(t.getTask());
        d.setAssigneeId(t.getAssigneeId());
        d.setStatus(t.getStatus());
        d.setPriority(t.getPriority());
        d.setDescription(t.getDescription());
        d.setCreatedTime(t.getCreatedTime());
        d.setStartedTime(t.getStartedTime());
        d.setActivities(new ArrayList<>(t.getActivities()));
        d.setComments(new ArrayList<>(t.getComments()));
        return d;
    }
}
