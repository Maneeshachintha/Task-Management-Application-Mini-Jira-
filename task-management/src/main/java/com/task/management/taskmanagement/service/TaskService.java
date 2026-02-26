package com.task.management.taskmanagement.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.task.management.taskmanagement.exception.BadRequestException;
import com.task.management.taskmanagement.exception.TaskNotFoundException;
import com.task.management.taskmanagement.model.Task;
import com.task.management.taskmanagement.model.TaskStatus;

@Service
public class TaskService {

	private final Map<String, Task> tasks = new ConcurrentHashMap<>();

	public List<Task> getAllTasks(TaskStatus status) {
		List<Task> result = new ArrayList<>(tasks.values());
		if (status != null) {
			result = result.stream()
					.filter(task -> task.getStatus() == status)
					.collect(Collectors.toList());
		}
		result.sort(Comparator.comparing(Task::getId));
		return result;
	}

	public Task getTaskById(String id) {
		Task task = tasks.get(id);
		if (task == null) {
			throw new TaskNotFoundException(id);
		}
		return task;
	}

	public Task createTask(Task task) {
		validateTask(task);
		String id = generateRandomId();
		Task newTask = copyTask(task);
		newTask.setId(id);
		tasks.put(id, newTask);
		return newTask;
	}

	public Task updateTask(String id, Task task) {
		if (!tasks.containsKey(id)) {
			throw new TaskNotFoundException(id);
		}
		validateTask(task);
		Task updatedTask = copyTask(task);
		updatedTask.setId(id);
		tasks.put(id, updatedTask);
		return updatedTask;
	}

	public void deleteTask(String id) {
		Task removed = tasks.remove(id);
		if (removed == null) {
			throw new TaskNotFoundException(id);
		}
	}

	private void validateTask(Task task) {
		if (task == null) {
			throw new BadRequestException("Task body is required");
		}
		if (isBlank(task.getTitle())) {
			throw new BadRequestException("Title is required");
		}
		if (task.getStatus() == null) {
			throw new BadRequestException("Status is required");
		}
		if (task.getPriority() == null) {
			throw new BadRequestException("Priority is required");
		}
	}

	private boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}

	private Task copyTask(Task source) {
		Task copy = new Task();
		copy.setTitle(source.getTitle().trim());
		copy.setDescription(source.getDescription());
		copy.setStatus(source.getStatus());
		copy.setAssignee(source.getAssignee());
		copy.setPriority(source.getPriority());
		copy.setDueDate(source.getDueDate());
		return copy;
	}

	private String generateRandomId() {
		String id;
		do {
			id = UUID.randomUUID().toString();
		} while (tasks.containsKey(id));
		return id;
	}
}
