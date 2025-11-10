package com.aurora.todo;

import com.aurora.todo.model.Task;
import com.aurora.todo.model.TaskManager;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

/**
 * JUnit 5 tests for TaskManager core operations.
 */
public class TaskManagerTest {
	@Test
	void addTask_shouldIncreaseCount() {
		TaskManager tm = new TaskManager();
		int before = tm.getAllTasks().size();
		tm.addTask(new Task("A", "desc", Task.Priority.MEDIUM, LocalDate.now(), false));
		Assertions.assertEquals(before + 1, tm.getAllTasks().size());
	}

	@Test
	void deleteTask_shouldDecreaseCount() {
		TaskManager tm = new TaskManager();
		Task t = new Task("A", "desc", Task.Priority.MEDIUM, LocalDate.now(), false);
		tm.addTask(t);
		int before = tm.getAllTasks().size();
		tm.deleteTask(t);
		Assertions.assertEquals(before - 1, tm.getAllTasks().size());
	}

	@Test
	void updateTask_shouldReplace() {
		TaskManager tm = new TaskManager();
		Task t = new Task("A", "desc", Task.Priority.MEDIUM, LocalDate.now(), false);
		tm.addTask(t);
		Task updated = new Task("B", "new", Task.Priority.HIGH, LocalDate.now().plusDays(1), true);
		tm.updateTask(t, updated);
		Assertions.assertTrue(tm.getAllTasks().contains(updated));
	}

	@Test
	void getTasksByPriority_shouldFilter() {
		TaskManager tm = new TaskManager();
		tm.addTask(new Task("H", "desc", Task.Priority.HIGH, null, false));
		tm.addTask(new Task("M", "desc", Task.Priority.MEDIUM, null, false));
		List<Task> highs = tm.getTasksByPriority(Task.Priority.HIGH);
		Assertions.assertTrue(highs.stream().allMatch(t -> t.getPriority() == Task.Priority.HIGH));
		Assertions.assertFalse(highs.isEmpty());
	}
}

