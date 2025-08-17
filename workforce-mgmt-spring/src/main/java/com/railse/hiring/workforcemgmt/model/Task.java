package com.railse.hiring.workforcemgmt.model;

import java.util.Collections;
import java.util.List;

public enum Task {
    GENERIC;

    public static List<Task> getTasksByReferenceType(ReferenceType rt) {
        // Simplified: only one task type for demo. Extend as needed.
        return Collections.singletonList(Task.GENERIC);
    }
}
