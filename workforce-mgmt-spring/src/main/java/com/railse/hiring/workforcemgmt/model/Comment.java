package com.railse.hiring.workforcemgmt.model;

import lombok.Data;

@Data
public class Comment {
    private Long id;
    private Long time;
    private Long authorId;
    private String message;
}
