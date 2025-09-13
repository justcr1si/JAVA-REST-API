package com.work.work.entity.dto.user;

import com.work.work.entity.dto.task.TaskDto;

import java.util.List;

public record UserDto(Long id, String username, String password, List<TaskDto> tasks) {
}
