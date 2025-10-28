// Global variables
let currentTaskId = null;
let currentDeleteTaskId = null;
let pendingCompletionTaskId = null;
let pendingCompletionCheckbox = null;

// View Task Details
function viewTaskDetails(taskId) {
    document.getElementById('modalTaskTitle').textContent = 'Loading...';
    document.getElementById('taskDetailsModal').style.display = 'flex';

    fetch('getTaskDetails?taskId=' + taskId)
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                document.getElementById('modalTaskTitle').textContent = data.task.title;
                document.getElementById('taskDescription').textContent = data.task.description || 'No description';
                document.getElementById('taskCreator').textContent = data.task.creatorName;
                document.getElementById('taskAssignmentType').innerHTML =
                    '<span class="assignment-badge assignment-' + data.task.assignmentType.toLowerCase() + '">' +
                    data.task.assignmentType + '</span>';
                document.getElementById('taskStatus').innerHTML =
                    '<span class="status-badge status-' + data.task.status.toLowerCase() + '">' +
                    data.task.status + '</span>';
                document.getElementById('taskPriority').innerHTML =
                    '<span class="priority-badge priority-' + data.task.priority.toLowerCase() + '">' +
                    data.task.priority + '</span>';
                document.getElementById('taskStartDate').textContent = data.task.startDate || 'N/A';
                document.getElementById('taskEndDate').textContent = data.task.endDate || 'N/A';

                if (data.task.filePath && data.task.filePath !== '') {
                    document.getElementById('fileAttachmentRow').style.display = 'flex';
                    document.getElementById('taskFileLink').href = data.task.filePath;
                    document.getElementById('taskFileName').textContent = data.task.fileName || 'Download File';
                } else {
                    document.getElementById('fileAttachmentRow').style.display = 'none';
                }
            } else {
                showNotification('Error loading task details: ' + data.message, 'error');
                closeTaskDetails();
            }
        })
        .catch(error => {
            console.error('Error:', error);
            showNotification('Failed to load task details', 'error');
            closeTaskDetails();
        });
}

function closeTaskDetails() {
    document.getElementById('taskDetailsModal').style.display = 'none';
}

// Open Edit Modal
function openEditModal(taskId) {
    currentTaskId = taskId;

    // Check if task is completed
    const checkbox = document.querySelector(`input[data-task-id="${taskId}"]`);
    if (checkbox && checkbox.disabled) {
        showNotification('Completed tasks cannot be edited', 'error');
        return;
    }

    document.getElementById('editTaskModal').style.display = 'flex';

    // Fetch task details and populate form
    fetch('getTaskDetails?taskId=' + taskId)
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                document.getElementById('editTaskId').value = data.task.id;
                document.getElementById('editTitle').value = data.task.title;
                document.getElementById('editDescription').value = data.task.description || '';
                document.getElementById('editPriority').value = data.task.priority;
                document.getElementById('editStatus').value = data.task.status;

                if (data.task.startDate && data.task.startDate !== 'N/A') {
                    document.getElementById('editStartDate').value = formatDateTimeLocal(data.task.startDate);
                }

                if (data.task.endDate && data.task.endDate !== 'N/A') {
                    document.getElementById('editEndDate').value = formatDateTimeLocal(data.task.endDate);
                }
            } else {
                showNotification('Error loading task details: ' + data.message, 'error');
                closeEditModal();
            }
        })
        .catch(error => {
            console.error('Error:', error);
            showNotification('Failed to load task details', 'error');
            closeEditModal();
        });
}

function closeEditModal() {
    document.getElementById('editTaskModal').style.display = 'none';
    document.getElementById('editTaskForm').reset();
    currentTaskId = null;
}

// Format date for datetime-local input
function formatDateTimeLocal(dateString) {
    const months = {
        'Jan': '01', 'Feb': '02', 'Mar': '03', 'Apr': '04', 'May': '05', 'Jun': '06',
        'Jul': '07', 'Aug': '08', 'Sep': '09', 'Oct': '10', 'Nov': '11', 'Dec': '12'
    };

    const parts = dateString.split(' ');
    if (parts.length < 4) return '';

    const day = parts[0].padStart(2, '0');
    const month = months[parts[1]];
    const year = parts[2];
    const time = parts[3];

    return year + '-' + month + '-' + day + 'T' + time;
}

// Confirm Delete
function confirmDelete(taskId, taskName) {
    // Check if task is completed
    const checkbox = document.querySelector(`input[data-task-id="${taskId}"]`);
    if (checkbox && checkbox.disabled) {
        showNotification('Completed tasks cannot be deleted', 'error');
        return;
    }

    currentDeleteTaskId = taskId;
    document.getElementById('deleteTaskName').textContent = taskName;
    document.getElementById('deleteConfirmModal').style.display = 'flex';
}

function closeDeleteModal() {
    document.getElementById('deleteConfirmModal').style.display = 'none';
    currentDeleteTaskId = null;
}

// Delete Task
function deleteTask() {
    if (!currentDeleteTaskId) return;

    fetch('deleteTask', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
        },
        body: 'taskId=' + currentDeleteTaskId
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            closeDeleteModal();
            showNotification('Task deleted successfully', 'success');
            setTimeout(() => {
                window.location.reload();
            }, 1000);
        } else {
            showNotification('Error: ' + data.message, 'error');
            closeDeleteModal();
        }
    })
    .catch(error => {
        console.error('Error:', error);
        showNotification('Failed to delete task', 'error');
        closeDeleteModal();
    });
}

// Toggle Completion - UPDATED VERSION
function toggleCompletion(taskId, isChecked) {
    const checkbox = document.querySelector(`input[data-task-id="${taskId}"]`);

    // If checkbox is disabled (already completed), prevent any action
    if (checkbox && checkbox.disabled) {
        return false;
    }

    if (isChecked) {
        // Show confirmation modal for completion
        pendingCompletionTaskId = taskId;
        pendingCompletionCheckbox = checkbox;
        document.getElementById('completionConfirmModal').style.display = 'flex';
    } else {
        // Prevent unchecking
        checkbox.checked = true;
        showNotification('Completed tasks cannot be marked as incomplete', 'error');
    }
}

function closeCompletionModal() {
    document.getElementById('completionConfirmModal').style.display = 'none';
    if (pendingCompletionCheckbox) {
        pendingCompletionCheckbox.checked = false;
    }
    pendingCompletionTaskId = null;
    pendingCompletionCheckbox = null;
}

function cancelCompletion() {
    if (pendingCompletionCheckbox) {
        pendingCompletionCheckbox.checked = false;
    }
    closeCompletionModal();
}

// Confirm Completion -
function confirmCompletion() {
    if (!pendingCompletionTaskId) return;

    // Show loading state
    const submitBtn = document.querySelector('.btn-complete-confirm');
    if (submitBtn) {
        submitBtn.disabled = true;
        submitBtn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Completing...';
    }

    fetch('toggleCompletion', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
        },
        body: 'taskId=' + pendingCompletionTaskId + '&isCompleted=true'
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            closeCompletionModal();
            showNotification('Task completed successfully!', 'success');

            // Reload page after 1 second
            setTimeout(() => {
                window.location.reload();
            }, 1000);
        } else {
            showNotification(data.message || 'Failed to complete task', 'error');
            if (pendingCompletionCheckbox) {
                pendingCompletionCheckbox.checked = false;
            }
            closeCompletionModal();
        }
    })
    .catch(error => {
        console.error('Error:', error);
        showNotification('Failed to mark task as completed', 'error');
        if (pendingCompletionCheckbox) {
            pendingCompletionCheckbox.checked = false;
        }
        closeCompletionModal();
    })
    .finally(() => {
        // Reset button state
        if (submitBtn) {
            submitBtn.disabled = false;
            submitBtn.innerHTML = 'Yes, Completed';
        }
    });
}

// Show Notification
function showNotification(message, type) {
    // Remove existing notification if any
    const existingNotif = document.querySelector('.notification-toast');
    if (existingNotif) {
        existingNotif.remove();
    }

    // Create notification element
    const notification = document.createElement('div');
    notification.className = `notification-toast notification-${type}`;
    notification.innerHTML = `
        <i class="fas fa-${type === 'success' ? 'check-circle' : 'exclamation-circle'}"></i>
        <span>${message}</span>
    `;

    // Add to body
    document.body.appendChild(notification);

    // Show notification
    setTimeout(() => {
        notification.classList.add('show');
    }, 100);

    // Hide and remove after 3 seconds
    setTimeout(() => {
        notification.classList.remove('show');
        setTimeout(() => {
            notification.remove();
        }, 300);
    }, 3000);
}

// Logout Confirmation
function confirmLogout() {
    document.getElementById('logoutConfirmModal').style.display = 'flex';
}

function cancelLogout() {
    document.getElementById('logoutConfirmModal').style.display = 'none';
}

function proceedLogout() {
    window.location.href = 'logout';
}

// Close modals when clicking outside
window.addEventListener('click', function(event) {
    const taskDetailsModal = document.getElementById('taskDetailsModal');
    const editTaskModal = document.getElementById('editTaskModal');
    const deleteConfirmModal = document.getElementById('deleteConfirmModal');
    const completionConfirmModal = document.getElementById('completionConfirmModal');

    if (event.target === taskDetailsModal) {
        closeTaskDetails();
    }

    if (event.target === editTaskModal) {
        closeEditModal();
    }

    if (event.target === deleteConfirmModal) {
        closeDeleteModal();
    }

    if (event.target === completionConfirmModal) {
        closeCompletionModal();
    }
});

// Auto-hide alerts after 5 seconds
document.addEventListener('DOMContentLoaded', function() {
    const alerts = document.querySelectorAll('.alert');
    alerts.forEach(function(alert) {
        setTimeout(function() {
            alert.style.opacity = '0';
            setTimeout(function() {
                alert.style.display = 'none';
            }, 300);
        }, 5000);
    });
});
