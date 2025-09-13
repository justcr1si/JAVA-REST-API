package com.work.work.controller;

import com.work.work.entity.dto.task.TaskCreateDto;
import com.work.work.entity.dto.task.TaskDto;
import com.work.work.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {
    private final TaskService service;

    @PostMapping
    public TaskDto create(@RequestBody TaskCreateDto dto) {
        return service.create(dto);
    }

    @GetMapping
    public Page<TaskDto> list(@RequestParam(required = false) Long authorId, @RequestParam(required = false) String q, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return service.list(authorId, q, pageable);
    }

    @GetMapping("/{id}")
    public TaskDto get(@PathVariable Long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public TaskDto update(@PathVariable Long id, @RequestBody TaskCreateDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
