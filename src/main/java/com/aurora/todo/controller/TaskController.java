package com.aurora.todo.controller;

import com.aurora.todo.model.Task;
import com.aurora.todo.model.TaskManager;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import javafx.util.StringConverter;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Controller connecting the JavaFX view to the Task model.
 */
public class TaskController {
	@FXML private TableView<Task> taskTable;
	@FXML private TableColumn<Task, Boolean> completedCol;
	@FXML private TableColumn<Task, String> titleCol;
	@FXML private TableColumn<Task, String> descCol;
	@FXML private TableColumn<Task, Task.Priority> priorityCol;
	@FXML private TableColumn<Task, LocalDate> dueCol;
	@FXML private TextField searchField;
	@FXML private ComboBox<String> priorityFilter;
	@FXML private ToggleButton themeToggle;
	@FXML private Button addFloatingButton;
	@FXML private Label headerTitle;
	@FXML private ListView<String> sidebarList;
	@FXML private AnchorPane rootPane;

	private final TaskManager manager = new TaskManager();
	private final ObservableList<Task> shownTasks = FXCollections.observableArrayList();
	private final Path saveFile = Paths.get(System.getProperty("user.home"), "tasks.json");
	private Predicate<Task> currentSidebarFilter = t -> true;

	@FXML
	public void initialize() {
		// Sidebar items
		sidebarList.setItems(FXCollections.observableArrayList("All", "Today", "Completed", "Settings"));
		sidebarList.getSelectionModel().select(0);
		sidebarList.setOnMouseClicked(this::onSidebarSelect);

		// Filters
		priorityFilter.setItems(FXCollections.observableArrayList("All", "High", "Medium", "Low"));
		priorityFilter.getSelectionModel().selectFirst();
		priorityFilter.valueProperty().addListener((obs, o, n) -> refreshView());

		searchField.textProperty().addListener((obs, o, n) -> refreshView());

		// Table setup
		taskTable.setItems(shownTasks);
		taskTable.setEditable(true);
		completedCol.setCellValueFactory(param -> Bindings.createObjectBinding(param.getValue()::isCompleted));
		completedCol.setCellFactory(col -> new CheckBoxTableCell<Task, Boolean>() {
			@Override
			public void updateItem(Boolean item, boolean empty) {
				super.updateItem(item, empty);
				if (!empty) {
					TableRow<Task> row = getTableRow();
					if (row != null && row.getItem() != null) {
						row.getItem().setCompleted(Boolean.TRUE.equals(item));
					}
				}
			}
		});
		completedCol.setEditable(true);
		completedCol.setOnEditCommit(e -> {
			Task t = e.getRowValue();
			t.setCompleted(e.getNewValue());
			refreshView();
		});

		titleCol.setCellValueFactory(param -> Bindings.createObjectBinding(param.getValue()::getTitle));
		titleCol.setCellFactory(TextFieldTableCell.forTableColumn());
		titleCol.setOnEditCommit(e -> {
			e.getRowValue().setTitle(e.getNewValue());
			refreshView();
		});

		descCol.setCellValueFactory(param -> Bindings.createObjectBinding(param.getValue()::getDescription));
		descCol.setCellFactory(TextFieldTableCell.forTableColumn());
		descCol.setOnEditCommit(e -> {
			e.getRowValue().setDescription(e.getNewValue());
			refreshView();
		});

		priorityCol.setCellValueFactory(param -> Bindings.createObjectBinding(param.getValue()::getPriority));
		priorityCol.setCellFactory(col -> new TableCell<Task, Task.Priority>() {
			@Override protected void updateItem(Task.Priority item, boolean empty) {
				super.updateItem(item, empty);
				if (empty || item == null) {
					setText(null);
					setStyle("");
				} else {
					setText(item.name());
					switch (item) {
						case HIGH: setTextFill(Color.web("#FF4D4D")); break;
						case MEDIUM: setTextFill(Color.web("#FFC857")); break;
						case LOW: setTextFill(Color.web("#5BE37D")); break;
					}
				}
			}
		});
		priorityCol.setOnEditStart(e -> {}); // keep editable state

		dueCol.setCellValueFactory(param -> Bindings.createObjectBinding(param.getValue()::getDueDate));
		dueCol.setCellFactory(TextFieldTableCell.forTableColumn(new StringConverter<LocalDate>() {
			@Override public String toString(LocalDate object) { return object == null ? "" : object.toString(); }
			@Override public LocalDate fromString(String string) {
				if (string == null || string.trim().isEmpty()) return null;
				return LocalDate.parse(string.trim());
			}
		}));
		dueCol.setOnEditCommit(e -> {
			e.getRowValue().setDueDate(e.getNewValue());
			refreshView();
		});

		// Floating add button animations
		addFloatingButton.addEventHandler(MouseEvent.MOUSE_ENTERED, evt -> scaleNode(addFloatingButton, 1.0, 1.06, 120));
		addFloatingButton.addEventHandler(MouseEvent.MOUSE_EXITED, evt -> scaleNode(addFloatingButton, 1.06, 1.0, 120));

		// Load persisted tasks
		try {
			manager.loadFromJson(saveFile);
		} catch (Exception ignored) { }
		refreshView();
	}

	@FXML
	private void onAddTask(ActionEvent e) {
		Dialog<Task> dialog = buildTaskDialog(null);
		Optional<Task> res = dialog.showAndWait();
		res.ifPresent(task -> {
			manager.addTask(task);
			refreshView();
			fadeInRow(task);
		});
	}

	@FXML
	private void onEditTask(ActionEvent e) {
		Task selected = taskTable.getSelectionModel().getSelectedItem();
		if (selected == null) {
			alertInfo("No task selected", "Select a task to edit.");
			return;
		}
		Dialog<Task> dialog = buildTaskDialog(selected);
		Optional<Task> res = dialog.showAndWait();
		res.ifPresent(updated -> {
			manager.updateTask(selected, updated);
			refreshView();
		});
	}

	@FXML
	private void onDeleteTask(ActionEvent e) {
		Task selected = taskTable.getSelectionModel().getSelectedItem();
		if (selected == null) {
			alertInfo("No task selected", "Select a task to delete.");
		 return;
		}
		Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
		confirm.setTitle("Delete Task");
		confirm.setHeaderText("Are you sure you want to delete this task?");
		confirm.setContentText(selected.getTitle());
		Optional<ButtonType> result = confirm.showAndWait();
		if (result.isPresent() && result.get() == ButtonType.OK) {
			manager.deleteTask(selected);
			refreshView();
		}
	}

	@FXML
	private void onToggleTheme(ActionEvent e) {
		// CSS toggling handled by root stylesheets; here we just swap a style class
		if (themeToggle.isSelected()) {
			rootPane.getStyleClass().add("light");
		} else {
			rootPane.getStyleClass().remove("light");
		}
		FadeTransition ft = new FadeTransition(Duration.millis(250), rootPane);
		ft.setFromValue(0.85);
		ft.setToValue(1.0);
		ft.play();
	}

	@FXML
	private void onExit(ActionEvent e) {
		try { manager.saveToJson(saveFile); } catch (Exception ignored) { }
		taskTable.getScene().getWindow().hide();
	}

	private void onSidebarSelect(MouseEvent evt) {
		String sel = sidebarList.getSelectionModel().getSelectedItem();
		if (sel == null) return;
		switch (sel) {
			case "All":
				currentSidebarFilter = t -> true;
				break;
			case "Today":
				LocalDate today = LocalDate.now();
				currentSidebarFilter = t -> t.getDueDate() != null && t.getDueDate().isEqual(today);
				break;
			case "Completed":
				currentSidebarFilter = Task::isCompleted;
				break;
			case "Settings":
				alertInfo("Settings", "Theme toggle in header; preferences can be added.");
				return;
		}
		slideRefresh();
	}

	private void fadeInRow(Task task) {
		int idx = shownTasks.indexOf(task);
		if (idx >= 0) {
			TableRow<Task> row = (TableRow<Task>) taskTable.queryAccessibleAttribute(javafx.scene.AccessibleAttribute.ROW_AT_INDEX, idx);
			FadeTransition ft = new FadeTransition(Duration.millis(250), taskTable);
			ft.setFromValue(0.85);
			ft.setToValue(1.0);
			ft.play();
		}
	}

	private void scaleNode(javafx.scene.Node node, double from, double to, long ms) {
		ScaleTransition st = new ScaleTransition(Duration.millis(ms), node);
		st.setFromX(from); st.setFromY(from);
		st.setToX(to); st.setToY(to);
		st.play();
	}

	private void refreshView() {
		List<Task> base = manager.getAllTasks().stream().filter(currentSidebarFilter).collect(Collectors.toList());
		String q = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
		String pf = priorityFilter.getValue();
		shownTasks.setAll(base.stream()
			.filter(t -> q.isEmpty() || (safe(t.getTitle()).contains(q) || safe(t.getDescription()).contains(q)))
			.filter(t -> {
				if ("High".equals(pf)) return t.getPriority() == Task.Priority.HIGH;
				if ("Medium".equals(pf)) return t.getPriority() == Task.Priority.MEDIUM;
				if ("Low".equals(pf)) return t.getPriority() == Task.Priority.LOW;
				return true;
			})
			.collect(Collectors.toList()));
	}

	private void slideRefresh() {
		refreshView();
		// Simple slide illusion using fade + small scale
		rootPane.setOpacity(0.9);
		FadeTransition ft = new FadeTransition(Duration.millis(220), rootPane);
		ft.setFromValue(0.9);
		ft.setToValue(1.0);
		ft.play();
	}

	private String safe(String s) { return s == null ? "" : s.toLowerCase(); }

	private Dialog<Task> buildTaskDialog(Task existing) {
		Dialog<Task> dialog = new Dialog<>();
		dialog.setTitle(existing == null ? "Add Task" : "Edit Task");
		dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

		TextField title = new TextField();
		title.setPromptText("Title");
		TextArea desc = new TextArea();
		desc.setPromptText("Description");
		ComboBox<Task.Priority> pr = new ComboBox<>(FXCollections.observableArrayList(Task.Priority.values()));
		pr.getSelectionModel().select(Task.Priority.MEDIUM);
		DatePicker due = new DatePicker();
		CheckBox done = new CheckBox("Completed");

		if (existing != null) {
			title.setText(existing.getTitle());
			desc.setText(existing.getDescription());
			pr.getSelectionModel().select(existing.getPriority());
			due.setValue(existing.getDueDate());
			done.setSelected(existing.isCompleted());
		}

		GridPane gp = new GridPane();
		gp.setHgap(10); gp.setVgap(10);
		gp.addRow(0, new Label("Title:"), title);
		gp.addRow(1, new Label("Description:"), desc);
		gp.addRow(2, new Label("Priority:"), pr);
		gp.addRow(3, new Label("Due Date:"), due);
		gp.add(done, 1, 4);
		dialog.getDialogPane().setContent(gp);

		dialog.setResultConverter(btn -> {
			if (btn == ButtonType.OK) {
				Task t = new Task();
				t.setTitle(title.getText());
				t.setDescription(desc.getText());
				t.setPriority(pr.getValue());
				t.setDueDate(due.getValue());
				t.setCompleted(done.isSelected());
				return t;
			}
			return null;
		});
		return dialog;
	}

	private void alertInfo(String header, String content) {
		Alert a = new Alert(Alert.AlertType.INFORMATION);
		a.setTitle("Info");
		a.setHeaderText(header);
		a.setContentText(content);
		a.showAndWait();
	}
}

