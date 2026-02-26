package com.task.management.taskmanagement.exception;

public class TaskNotFoundException extends RuntimeException {

	public TaskNotFoundException(String id) {
		super("Task not found with id: " + id);
	}
}
