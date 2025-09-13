package com.work.work.service;

import com.work.work.entity.Task;
import com.work.work.entity.User;
import com.work.work.entity.dto.task.TaskCreateDto;
import com.work.work.entity.dto.task.TaskDto;
import com.work.work.entity.dto.task.TaskMapper;
import com.work.work.entity.repo.TaskRepository;
import com.work.work.entity.repo.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TaskService {
    private final TaskRepository tasks;
    private final UserRepository users;

    @Transactional
    public TaskDto create(TaskCreateDto dto) {
        User author = users.findById(dto.authorId()).orElseThrow(() -> new EntityNotFoundException("User not found " + dto.authorId()));
        Task t = new Task();
        t.setTitle(dto.title());
        t.setDescription(dto.description());
        t.setAuthor(author);
        return TaskMapper.toDto(tasks.save(t));
    }

    @Transactional
    public Page<TaskDto> list(Long authorId, String q, Pageable pageable) {
        Page<Task> page;

        if (authorId != null) {
            page = tasks.findByAuthorId(authorId, pageable);
        } else if (q != null && !q.isBlank()) {
            page = tasks.findByTitleContainingIgnoreCase(q, pageable);
        } else {
            page = tasks.findAll(pageable);
        }
        return page.map(TaskMapper::toDto);
    }

    @Transactional
    public TaskDto get(Long taskId) {
        Task t = tasks.findById(taskId).orElseThrow(() -> new EntityNotFoundException("Task not found: " + taskId));
        return TaskMapper.toDto(t);
    }

    @Transactional
    public TaskDto update(Long taskId, TaskCreateDto dto) {
        Task t = tasks.findById(taskId).orElseThrow(() -> new EntityNotFoundException("Task not found " + taskId));
        if (dto.authorId() != null && !dto.authorId().equals(t.getAuthor().getId())) {
            User newAuthor = users.findById(dto.authorId()).orElseThrow(() -> new EntityNotFoundException("User not found " + dto.authorId()));
            t.setAuthor(newAuthor);
        }

        if (dto.title() != null) t.setTitle(dto.title());
        if (dto.description() != null) t.setDescription(dto.description());

        return TaskMapper.toDto(t);
    }

    @Transactional
    public void delete(Long id) {
        tasks.deleteById(id);
    }
}
