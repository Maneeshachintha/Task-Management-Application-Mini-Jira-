package com.task.management.taskmanagement.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.task.management.taskmanagement.dto.TaskRequestDto;
import com.task.management.taskmanagement.dto.TaskResponseDto;
import com.task.management.taskmanagement.model.Task;
import com.task.management.taskmanagement.model.TaskStatus;
import com.task.management.taskmanagement.service.TaskService;

@RestController
@RequestMapping("/tasks")
public class TaskController {

	private final TaskService taskService;

	public TaskController(TaskService taskService) {
		this.taskService = taskService;
	}

	@GetMapping
	public List<TaskResponseDto> getTasks(@RequestParam(required = false) TaskStatus status) {
		return taskService.getAllTasks(status).stream()
				.map(this::toResponseDto)
				.collect(Collectors.toList());
	}

	@GetMapping("/{id}")
	public TaskResponseDto getTask(@PathVariable String id) {
		return toResponseDto(taskService.getTaskById(id));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public TaskResponseDto createTask(@RequestBody TaskRequestDto request) {
		return toResponseDto(taskService.createTask(toModel(request)));
	}

	@PutMapping("/{id}")
	public TaskResponseDto updateTask(@PathVariable String id, @RequestBody TaskRequestDto request) {
		return toResponseDto(taskService.updateTask(id, toModel(request)));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteTask(@PathVariable String id) {
		taskService.deleteTask(id);
	}

	private Task toModel(TaskRequestDto request) {
		Task task = new Task();
		task.setTitle(request.getTitle());
		task.setDescription(request.getDescription());
		task.setStatus(request.getStatus());
		task.setAssignee(request.getAssignee());
		task.setPriority(request.getPriority());
		task.setDueDate(request.getDueDate());
		return task;
	}

	private TaskResponseDto toResponseDto(Task task) {
		TaskResponseDto response = new TaskResponseDto();
		response.setId(task.getId());
		response.setTitle(task.getTitle());
		response.setDescription(task.getDescription());
		response.setStatus(task.getStatus());
		response.setAssignee(task.getAssignee());
		response.setPriority(task.getPriority());
		response.setDueDate(task.getDueDate());
		return response;
	}
}
