package com.work.work.entity.dto.task;

import com.work.work.entity.Task;

public class TaskMapper {
    public static TaskDto toDto(Task t) {
        return new TaskDto(t.getId(), t.getTitle(), t.getDescription(), t.getAuthor().getId());
    }
}
