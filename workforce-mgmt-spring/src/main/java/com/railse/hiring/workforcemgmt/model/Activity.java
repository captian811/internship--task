package com.railse.hiring.workforcemgmt.model;

import lombok.Data;

@Data
public class Activity {
    private Long time;
    private Long actorId; // null -> System
    private String note;
}
