package com.example.task_service.controller;

import com.example.task_service.entity.Task;
import com.example.task_service.enums.TaskStatus;
import com.example.task_service.exception.ResourceNotFoundException;
import com.example.task_service.exception.UnauthorizedException;
import com.example.task_service.repository.TaskRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/tasks")
public class TaskController {
    @Autowired
    private TaskRepository taskRepository;

    @PostMapping
    public ResponseEntity<?> createTask(@RequestBody @Valid Task task){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new UnauthorizedException("User not authenticated");
        }
        Long userId= (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        if (task.getStatus() == null) {
            task.setStatus(TaskStatus.PENDING);
        }
        task.setCreatedByUserId(userId);
        Task savedTask = taskRepository.save(task);
        return ResponseEntity.ok(savedTask);
    }

    @GetMapping("/admin")
    public String adminAccess(HttpServletRequest request){
        String role= (String) request.getAttribute("role");
        if(!"ADMIN".equals(role)){
            throw new RuntimeException("Access denied");
        }
        else{
            return "Welcome Admin";
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTask(@PathVariable Long id, @RequestBody Task updatedTask,HttpServletRequest request) {
        Task existingTask = taskRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        Long userId = (Long) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
        String role = (String) request.getAttribute("role");
        if (!"ADMIN".equals(role) && !existingTask.getCreatedByUserId().equals(userId)) {
            throw new UnauthorizedException("You are not allowed to update this task");
        }
        updatedTask.setCreatedAt(existingTask.getCreatedAt());
        updatedTask.setCreatedByUserId(existingTask.getCreatedByUserId());
        updatedTask.setId(id);
        updatedTask.setUpdatedAt(LocalDateTime.now());
        return ResponseEntity.ok(taskRepository.save(updatedTask));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getTaskById(@PathVariable Long id) {
        Task task = taskRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        return ResponseEntity.ok(task);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTask(@PathVariable Long id,HttpServletRequest request) {
        Task task = taskRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        Long userId = (Long) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
        String role = (String) request.getAttribute("role");
        if (!"ADMIN".equals(role) && !task.getCreatedByUserId().equals(userId)) {
            throw new UnauthorizedException("You are not allowed to delete this task");
        }
        taskRepository.delete(task);
        return ResponseEntity.ok("Task deleted successfully");
    }

    @GetMapping("/admin/tasks")
    public ResponseEntity<?> getAllTasksForAdmin(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"ADMIN".equals(role)) {
            throw new RuntimeException("Access denied");
        }
        List<Task> tasks = taskRepository.findAll();
        return ResponseEntity.ok(tasks);
    }

    @GetMapping
    public ResponseEntity<?> getTasks(HttpServletRequest request) {
        Long userId = (Long) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
        String role = (String) request.getAttribute("role");
        List<Task> tasks;
        if ("ADMIN".equals(role)) {
            tasks = taskRepository.findAll();
        } else {
            tasks = taskRepository.findByCreatedByUserId(userId);
        }
        return ResponseEntity.ok(tasks);
    }

}
