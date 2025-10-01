import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class ToDoListApp {

    private JFrame frame;
    private DefaultListModel<Task> taskListModel;
    private JList<Task> taskList;
    private JTextField taskInput;
    private JSpinner dateSpinner;
    private JComboBox<String> priorityBox;
    private final String FILE_NAME = "tasks.dat";

    public ToDoListApp() {
        frame = new JFrame("To-Do List");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(550, 400);

        taskListModel = new DefaultListModel<>();
        taskList = new JList<>(taskListModel);
        JScrollPane scrollPane = new JScrollPane(taskList);

        taskInput = new JTextField();
        priorityBox = new JComboBox<>(new String[]{"High", "Medium", "Low"});

        // 📅 Date picker using JSpinner
        dateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(dateEditor);

        JButton addButton = new JButton("Add Task");
        JButton deleteButton = new JButton("Delete Selected");
        JButton saveButton = new JButton("Save");
        JButton loadButton = new JButton("Load");
        JButton sortButton = new JButton("Sort by Priority");
        JButton exitButton = new JButton("Exit");

        addButton.addActionListener(e -> {
            String desc = taskInput.getText().trim();
            String date = new SimpleDateFormat("yyyy-MM-dd").format(dateSpinner.getValue());
            String priority = (String) priorityBox.getSelectedItem();
            if (!desc.isEmpty()) {
                taskListModel.addElement(new Task(desc, date, priority));
                taskInput.setText("");
            }
        });

        deleteButton.addActionListener(e -> {
            int index = taskList.getSelectedIndex();
            if (index != -1) taskListModel.remove(index);
        });

        saveButton.addActionListener(e -> saveTasks());
        loadButton.addActionListener(e -> loadTasks());

        sortButton.addActionListener(e -> sortTasksByPriority());

        exitButton.addActionListener(e -> frame.dispose());

        JPanel inputPanel = new JPanel(new GridLayout(2, 2));
        inputPanel.add(taskInput);
        inputPanel.add(dateSpinner);
        inputPanel.add(priorityBox);
        inputPanel.add(addButton);

        JPanel controlPanel = new JPanel();
        controlPanel.add(deleteButton);
        controlPanel.add(saveButton);
        controlPanel.add(loadButton);
        controlPanel.add(sortButton);
        controlPanel.add(exitButton);

        frame.getContentPane().add(scrollPane, BorderLayout.CENTER);
        frame.getContentPane().add(inputPanel, BorderLayout.NORTH);
        frame.getContentPane().add(controlPanel, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    private void sortTasksByPriority() {
        List<Task> tasks = Collections.list(taskListModel.elements());
        tasks.sort(Comparator.comparing(Task::getPriorityValue));
        taskListModel.clear();
        for (Task t : tasks) taskListModel.addElement(t);
    }

    private void saveTasks() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            ArrayList<Task> tasks = new ArrayList<>(Collections.list(taskListModel.elements()));
            out.writeObject(tasks);
            JOptionPane.showMessageDialog(frame, "Tasks saved!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Error saving tasks.");
        }
    }

    private void loadTasks() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            ArrayList<Task> tasks = (ArrayList<Task>) in.readObject();
            taskListModel.clear();
            for (Task t : tasks) taskListModel.addElement(t);
            JOptionPane.showMessageDialog(frame, "Tasks loaded!");
        } catch (IOException | ClassNotFoundException e) {
            JOptionPane.showMessageDialog(frame, "Error loading tasks.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ToDoListApp::new);
    }
}

// 🧠 Enhanced Task class with priority sorting
class Task implements Serializable {
    private String description;
    private String dueDate;
    private String priority;

    public Task(String description, String dueDate, String priority) {
        this.description = description;
        this.dueDate = dueDate;
        this.priority = priority;
    }

    public int getPriorityValue() {
        return switch (priority) {
            case "High" -> 1;
            case "Medium" -> 2;
            case "Low" -> 3;
            default -> 4;
        };
    }

    public String toString() {
        return description + " | Due: " + dueDate + " | Priority: " + priority;
    }
}