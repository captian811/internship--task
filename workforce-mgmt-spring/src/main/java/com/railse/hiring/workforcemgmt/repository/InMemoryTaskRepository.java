package com.railse.hiring.workforcemgmt.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import com.railse.hiring.workforcemgmt.model.ReferenceType;
import com.railse.hiring.workforcemgmt.model.TaskManagement;

@Repository
public class InMemoryTaskRepository implements TaskRepository {
    private final List<TaskManagement> store = new ArrayList<>();
    private final AtomicLong seq = new AtomicLong(1);

    @Override
    public synchronized TaskManagement save(TaskManagement t) {
        if (t.getId() == null) {
            t.setId(seq.getAndIncrement());
            if (t.getCreatedTime() == null) {
                t.setCreatedTime(System.currentTimeMillis());
            }
        }
        // upsert
        store.removeIf(x -> Objects.equals(x.getId(), t.getId()));
        store.add(t);
        return t;
    }

    @Override
    public synchronized Optional<TaskManagement> findById(Long id) {
        return store.stream().filter(t -> Objects.equals(t.getId(), id)).findFirst();
    }

    @Override
    public synchronized List<TaskManagement> findAll() {
        return new ArrayList<>(store);
    }

    @Override
    public synchronized List<TaskManagement> findByAssigneeIdIn(List<Long> assigneeIds) {
        if (assigneeIds == null || assigneeIds.isEmpty()) return findAll();
        return store.stream().filter(t -> assigneeIds.contains(t.getAssigneeId())).collect(Collectors.toList());
    }

    @Override
    public synchronized List<TaskManagement> findByReferenceIdAndReferenceType(Long refId, Enum<?> refType) {
        return store.stream()
            .filter(t -> Objects.equals(t.getReferenceId(), refId) && t.getReferenceType() == (ReferenceType) refType)
            .collect(Collectors.toList());
    }
}
