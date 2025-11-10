package com.aurora.todo.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents a to-do task with title, description, priority, due date, and completion status.
 */
public class Task implements Serializable {
	private static final long serialVersionUID = 1L;

	public enum Priority {
		HIGH, MEDIUM, LOW
	}

	private String title;
	private String description;
	private Priority priority;
	private LocalDate dueDate;
	private boolean completed;

	public Task() {
		this("", "", Priority.MEDIUM, null, false);
	}

	public Task(String title, String description, Priority priority, LocalDate dueDate, boolean completed) {
		this.title = title;
		this.description = description;
		this.priority = priority == null ? Priority.MEDIUM : priority;
		this.dueDate = dueDate;
		this.completed = completed;
	}

	public String getTitle() { return title; }
	public void setTitle(String title) { this.title = title; }

	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }

	public Priority getPriority() { return priority; }
	public void setPriority(Priority priority) { this.priority = priority; }

	public LocalDate getDueDate() { return dueDate; }
	public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

	public boolean isCompleted() { return completed; }
	public void setCompleted(boolean completed) { this.completed = completed; }

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof Task)) return false;
		Task task = (Task) o;
		return completed == task.completed &&
			Objects.equals(title, task.title) &&
			Objects.equals(description, task.description) &&
			priority == task.priority &&
			Objects.equals(dueDate, task.dueDate);
	}

	@Override
	public int hashCode() {
		return Objects.hash(title, description, priority, dueDate, completed);
	}
}

