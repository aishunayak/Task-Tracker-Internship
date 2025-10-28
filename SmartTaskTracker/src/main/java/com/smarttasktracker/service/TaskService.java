package com.smarttasktracker.service;

import com.smarttasktracker.dao.TaskDAO;
import com.smarttasktracker.model.Task;

import java.util.ArrayList;
import java.util.List;

public class TaskService {

    private TaskDAO taskDAO;

    public TaskService() {
        this.taskDAO = new TaskDAO();
    }

    // CREATE TASK
    public int createTask(Task task) {
        try {
            return taskDAO.createTask(task);
        } catch (Exception e) {
            System.err.println("Error in TaskService.createTask: " + e.getMessage());
            e.printStackTrace();
            return -1;
        }
    }

    // ASSIGN MEMBERS TO TASK
    public boolean assignMembersToTask(int taskId, List<Integer> userIds) {
        try {
            return taskDAO.assignMembersToTask(taskId, userIds);
        } catch (Exception e) {
            System.err.println("Error in TaskService.assignMembersToTask: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // GET TODAY'S TASKS
    public List<Task> getTodaysTasks(int userId) {
        try {
            return taskDAO.getTodaysTasks(userId);
        } catch (Exception e) {
            System.err.println("Error in TaskService.getTodaysTasks: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // GET ONGOING TASKS
    public List<Task> getOngoingTasks(int userId) {
        try {
            return taskDAO.getOngoingTasks(userId);
        } catch (Exception e) {
            System.err.println("Error in TaskService.getOngoingTasks: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // GET OVERDUE TASKS
    public List<Task> getOverdueTasks(int userId) {
        try {
            return taskDAO.getOverdueTasks(userId);
        } catch (Exception e) {
            System.err.println("Error in TaskService.getOverdueTasks: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // GET SCHEDULED TASKS
    public List<Task> getScheduledTasks(int userId) {
        try {
            return taskDAO.getScheduledTasks(userId);
        } catch (Exception e) {
            System.err.println("Error in TaskService.getScheduledTasks: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // GET COMPLETED TASKS
    public List<Task> getCompletedTasks(int userId) {
        try {
            return taskDAO.getCompletedTasks(userId);
        } catch (Exception e) {
            System.err.println("Error in TaskService.getCompletedTasks: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // GET TASKS WITH ISSUES
    public List<Task> getOngoingTasksWithIssues(int userId) {
        try {
            return taskDAO.getOngoingTasksWithIssues(userId);
        } catch (Exception e) {
            System.err.println("Error in TaskService.getOngoingTasksWithIssues: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // GET TASK BY ID
    public Task getTaskById(int taskId) {
        try {
            return taskDAO.getTaskById(taskId);
        } catch (Exception e) {
            System.err.println("Error in TaskService.getTaskById: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // UPDATE TASK
    public boolean updateTask(Task task) {
        try {
            return taskDAO.updateTask(task);
        } catch (Exception e) {
            System.err.println("Error in TaskService.updateTask: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // DELETE TASK (SOFT DELETE)
    public boolean deleteTask(int taskId) {
        try {
            return taskDAO.deleteTask(taskId);
        } catch (Exception e) {
            System.err.println("Error in TaskService.deleteTask: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // MARK TASK AS COMPLETED
    public boolean markTaskAsCompleted(int taskId) {
        try {
            return taskDAO.markTaskAsCompleted(taskId);
        } catch (Exception e) {
            System.err.println("Error in TaskService.markTaskAsCompleted: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // UPDATE TASK STATUS
    public boolean updateTaskStatus(int taskId, String status) {
        try {
            return taskDAO.updateTaskStatus(taskId, status);
        } catch (Exception e) {
            System.err.println("Error in TaskService.updateTaskStatus: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // GET ALL TASKS FOR USER
    public List<Task> getTasksByUserId(int userId) {
        try {
            return taskDAO.getTasksByUserId(userId);
        } catch (Exception e) {
            System.err.println("Error in TaskService.getTasksByUserId: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // GET TASK STATISTICS
    public int getTotalTaskCount(int userId) {
        try {
            List<Task> tasks = taskDAO.getTasksByUserId(userId);
            return tasks != null ? tasks.size() : 0;
        } catch (Exception e) {
            System.err.println("Error in TaskService.getTotalTaskCount: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }

    public int getOngoingTaskCount(int userId) {
        try {
            List<Task> tasks = taskDAO.getOngoingTasks(userId);
            return tasks != null ? tasks.size() : 0;
        } catch (Exception e) {
            System.err.println("Error in TaskService.getOngoingTaskCount: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }

    public int getOverdueTaskCount(int userId) {
        try {
            List<Task> tasks = taskDAO.getOverdueTasks(userId);
            return tasks != null ? tasks.size() : 0;
        } catch (Exception e) {
            System.err.println("Error in TaskService.getOverdueTaskCount: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }

    public int getCompletedTaskCount(int userId) {
        try {
            List<Task> tasks = taskDAO.getCompletedTasks(userId);
            return tasks != null ? tasks.size() : 0;
        } catch (Exception e) {
            System.err.println("Error in TaskService.getCompletedTaskCount: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }

    public int getScheduledTaskCount(int userId) {
        try {
            List<Task> tasks = taskDAO.getScheduledTasks(userId);
            return tasks != null ? tasks.size() : 0;
        } catch (Exception e) {
            System.err.println("Error in TaskService.getScheduledTaskCount: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }
}
