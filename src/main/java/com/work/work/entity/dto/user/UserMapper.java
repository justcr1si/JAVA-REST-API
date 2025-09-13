package com.work.work.entity.dto.user;

import com.work.work.entity.User;
import com.work.work.entity.dto.task.TaskDto;

import java.util.List;

public class UserMapper {
    public static UserDto toDto(User u) {
        List<TaskDto> tasks = u.getTasks().stream().map(
                elem -> new TaskDto(
                        elem.getId(),
                        elem.getTitle(),
                        elem.getDescription(),
                        elem.getAuthor().getId())
                ).toList();
        return new UserDto(u.getId(), u.getUsername(), u.getPassword(), tasks);
    }
}
