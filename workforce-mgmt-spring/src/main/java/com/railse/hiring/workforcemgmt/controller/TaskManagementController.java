package com.railse.hiring.workforcemgmt.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.railse.hiring.workforcemgmt.dto.AddCommentRequest;
import com.railse.hiring.workforcemgmt.dto.AssignByReferenceRequest;
import com.railse.hiring.workforcemgmt.dto.ChangePriorityRequest;
import com.railse.hiring.workforcemgmt.dto.TaskFetchByDateRequest;
import com.railse.hiring.workforcemgmt.dto.TaskManagementDto;
import com.railse.hiring.workforcemgmt.model.Priority;
import com.railse.hiring.workforcemgmt.service.TaskManagementService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/task-mgmt")
@RequiredArgsConstructor
public class TaskManagementController {

    private final TaskManagementService service;

    @GetMapping("/{id}")
    public ResponseEntity<TaskManagementDto> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping("/assign-by-ref")
    public ResponseEntity<List<TaskManagementDto>> assignByRef(@RequestBody AssignByReferenceRequest req) {
        return ResponseEntity.ok(service.assignByReference(req));
    }

    @PostMapping("/fetch-by-date/v2")
    public ResponseEntity<List<TaskManagementDto>> fetchByDate(@RequestBody TaskFetchByDateRequest req) {
        return ResponseEntity.ok(service.fetchByDate(req));
    }

    @PatchMapping("/{id}/priority")
    public ResponseEntity<TaskManagementDto> changePriority(@PathVariable Long id, @RequestBody ChangePriorityRequest req) {
        return ResponseEntity.ok(service.changePriority(id, Priority.valueOf(req.getPriority()), req.getActorId()));
    }

    @GetMapping("/priority/{level}")
    public ResponseEntity<List<TaskManagementDto>> byPriority(@PathVariable String level, @RequestParam(required=false) List<Long> assigneeIds) {
        return ResponseEntity.ok(service.findByPriority(Priority.valueOf(level), assigneeIds));
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<TaskManagementDto> addComment(@PathVariable Long id, @RequestBody AddCommentRequest req) {
        return ResponseEntity.ok(service.addComment(id, req.getAuthorId(), req.getMessage()));
    }
}
