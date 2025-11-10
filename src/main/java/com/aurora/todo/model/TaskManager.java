package com.aurora.todo.model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Manages a collection of {@link Task} with CRUD operations and simple JSON persistence.
 */
public class TaskManager {
	private final List<Task> tasks = new ArrayList<>();

	public void addTask(Task task) {
		Objects.requireNonNull(task, "task");
		tasks.add(task);
	}

	public void deleteTask(Task task) {
		tasks.remove(task);
	}

	public void updateTask(Task original, Task updated) {
		int idx = tasks.indexOf(original);
		if (idx >= 0) {
			tasks.set(idx, updated);
		}
	}

	public List<Task> getAllTasks() {
		return Collections.unmodifiableList(tasks);
	}

	public List<Task> getTasksByPriority(Task.Priority priority) {
		return tasks.stream().filter(t -> t.getPriority() == priority).collect(Collectors.toList());
	}

	public List<Task> getCompletedTasks() {
		return tasks.stream().filter(Task::isCompleted).collect(Collectors.toList());
	}

	public List<Task> getActiveTasks() {
		return tasks.stream().filter(t -> !t.isCompleted()).collect(Collectors.toList());
	}

	public List<Task> search(String query) {
		String q = query == null ? "" : query.trim().toLowerCase();
		if (q.isEmpty()) return getAllTasks();
		return tasks.stream().filter(t ->
			(t.getTitle() != null && t.getTitle().toLowerCase().contains(q)) ||
				(t.getDescription() != null && t.getDescription().toLowerCase().contains(q))
		).collect(Collectors.toList());
	}

	public void clear() {
		tasks.clear();
	}

	// ----------------- Persistence (simple JSON without external libs) -----------------

	public void saveToJson(Path file) throws IOException {
		try (BufferedWriter bw = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
			bw.write("[\n");
			for (int i = 0; i < tasks.size(); i++) {
				Task t = tasks.get(i);
				bw.write("  {\n");
				bw.write("    \"title\": \"" + escape(t.getTitle()) + "\",\n");
				bw.write("    \"description\": \"" + escape(t.getDescription()) + "\",\n");
				bw.write("    \"priority\": \"" + (t.getPriority() == null ? "MEDIUM" : t.getPriority().name()) + "\",\n");
				bw.write("    \"dueDate\": \"" + (t.getDueDate() == null ? "" : t.getDueDate().toString()) + "\",\n");
				bw.write("    \"completed\": " + (t.isCompleted() ? "true" : "false") + "\n");
				bw.write("  }" + (i < tasks.size() - 1 ? "," : "") + "\n");
			}
			bw.write("]\n");
		}
	}

	public void loadFromJson(Path file) throws IOException {
		if (!Files.exists(file)) return;
		List<Task> loaded = new ArrayList<>();
		try (BufferedReader br = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
			// Very small hand-rolled tolerant JSON array parser for the expected shape
			String line;
			Task current = null;
			while ((line = br.readLine()) != null) {
				String s = line.trim();
				if (s.startsWith("{")) {
					current = new Task();
				} else if (s.startsWith("}")) {
					if (current != null) {
						loaded.add(current);
						current = null;
					}
				} else if (current != null && s.contains(":")) {
					int idx = s.indexOf(':');
					String key = s.substring(0, idx).trim().replace("\"", "");
					String rawVal = s.substring(idx + 1).trim();
					if (rawVal.endsWith(",")) rawVal = rawVal.substring(0, rawVal.length() - 1).trim();
					String val = rawVal;
					if (val.startsWith("\"") && val.endsWith("\"")) {
						val = val.substring(1, val.length() - 1);
						val = unescape(val);
					}
					switch (key) {
						case "title":
							current.setTitle(val);
							break;
						case "description":
							current.setDescription(val);
							break;
						case "priority":
							try {
								current.setPriority(Task.Priority.valueOf(val.isEmpty() ? "MEDIUM" : val));
							} catch (Exception e) {
								current.setPriority(Task.Priority.MEDIUM);
							}
							break;
						case "dueDate":
							current.setDueDate(val.isEmpty() ? null : LocalDate.parse(val));
							break;
						case "completed":
							if ("true".equalsIgnoreCase(val) || "false".equalsIgnoreCase(val)) {
								current.setCompleted(Boolean.parseBoolean(val));
							} else {
								// handle unquoted boolean
								current.setCompleted("true".equalsIgnoreCase(rawVal));
							}
							break;
						default:
							// ignore unknown
					}
				}
			}
		}
		tasks.clear();
		tasks.addAll(loaded);
	}

	private static String escape(String s) {
		if (s == null) return "";
		StringBuilder out = new StringBuilder();
		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);
			switch (c) {
				case '\\': out.append("\\\\"); break;
				case '\"': out.append("\\\""); break;
				case '\n': out.append("\\n"); break;
				case '\r': out.append("\\r"); break;
				case '\t': out.append("\\t"); break;
				default:
					if (c < 32) {
						out.append(String.format("\\u%04x", (int)c));
					} else {
						out.append(c);
					}
			}
		}
		return out.toString();
	}

	private static String unescape(String s) {
		StringBuilder out = new StringBuilder();
		boolean esc = false;
		for (int i = 0; i < s.length(); i++) {
			char ch = s.charAt(i);
			if (!esc) {
				if (ch == '\\') esc = true; else out.append(ch);
			} else {
				switch (ch) {
					case 'n': out.append('\n'); break;
					case 'r': out.append('\r'); break;
					case 't': out.append('\t'); break;
					case '\"': out.append('\"'); break;
					case '\\': out.append('\\'); break;
					default: out.append(ch);
				}
				esc = false;
			}
		}
		if (esc) out.append('\\');
		return out.toString();
	}
}

