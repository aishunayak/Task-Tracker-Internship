// ==================================
// ISSUE PAGE - JAVASCRIPT FUNCTIONS
// ==================================

// Global Variables
let currentIssueId = null;
let deleteIssueIdTemp = null;
let issueMemberCount = 0;

// ==================================
// ISSUE FORM FUNCTIONS
// ==================================

// Open Issue Form
function openIssueForm() {
    console.log('Opening issue form...');
    const modal = document.getElementById('issueFormModal');
    if (!modal) {
        console.error('Issue form modal not found!');
        return;
    }
    modal.style.display = 'flex';
    loadUserTasks();
    resetIssueForm();
}

// Close Issue Form
function closeIssueForm() {
    document.getElementById('issueFormModal').style.display = 'none';
    resetIssueForm();
}

// Reset Issue Form
function resetIssueForm() {
    document.getElementById('createIssueForm').reset();
    document.getElementById('issueMemberSection').style.display = 'none';
    document.getElementById('issueMembersList').innerHTML = '';
    issueMemberCount = 0;
}

// Load User Tasks for Dropdown
function loadUserTasks() {
    fetch('getUserTasks')
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                const taskSelect = document.getElementById('issueTaskSelect');
                taskSelect.innerHTML = '<option value="">Select Task (Optional)</option>';

                data.tasks.forEach(task => {
                    const option = document.createElement('option');
                    option.value = task.id;
                    option.textContent = task.title;
                    taskSelect.appendChild(option);
                });
            }
        })
        .catch(error => console.error('Error loading tasks:', error));
}

// ==================================
// ASSIGNMENT TYPE HANDLING
// ==================================

// Handle Assignment Type Change
function handleIssueAssignmentChange() {
    const assignmentType = document.getElementById('issueAssignmentType').value;
    const memberSection = document.getElementById('issueMemberSection');
    const memberSectionTitle = document.getElementById('issueMemberSectionTitle');

    document.getElementById('issueMembersList').innerHTML = '';
    issueMemberCount = 0;

    if (assignmentType === 'SELF') {
        memberSection.style.display = 'none';
    } else if (assignmentType === 'INDIVIDUAL') {
        memberSection.style.display = 'block';
        memberSectionTitle.textContent = 'Assign to Individual';
        addIssueMemberRow();
    } else if (assignmentType === 'GROUP') {
        memberSection.style.display = 'block';
        memberSectionTitle.textContent = 'Assign to Group (Max 5 members)';
        addIssueMemberRow();
    }
}

// Add Member Row
function addIssueMemberRow() {
    const assignmentType = document.getElementById('issueAssignmentType').value;
    const maxMembers = assignmentType === 'INDIVIDUAL' ? 1 : 5;

    if (issueMemberCount >= maxMembers) {
        alert('Maximum ' + maxMembers + ' member(s) allowed for ' + assignmentType + ' assignment');
        return;
    }

    issueMemberCount++;
    const membersList = document.getElementById('issueMembersList');

    const memberRow = document.createElement('div');
    memberRow.className = 'member-row';
    memberRow.id = 'issue-member-' + issueMemberCount;

    memberRow.innerHTML =
        '<div class="member-input-group">' +
            '<div class="form-group member-email-group">' +
                '<label>Email <span class="required">*</span></label>' +
                '<input type="email" class="issue-member-email" placeholder="Enter email address" onblur="fetchIssueUserName(this)" required>' +
            '</div>' +
            '<div class="form-group member-name-group">' +
                '<label>Name</label>' +
                '<input type="text" class="issue-member-name" placeholder="Name will auto-fill" readonly>' +
            '</div>' +
            '<button type="button" class="btn-remove-member" onclick="removeIssueMemberRow(' + issueMemberCount + ')" title="Remove Member">' +
                '<i class="fas fa-times"></i>' +
            '</button>' +
        '</div>';

    membersList.appendChild(memberRow);
}

// Remove Member Row
function removeIssueMemberRow(id) {
    const memberRow = document.getElementById('issue-member-' + id);
    if (memberRow) {
        memberRow.remove();
        issueMemberCount--;
    }
}

// Fetch User Name by Email
function fetchIssueUserName(emailInput) {
    const email = emailInput.value.trim();
    if (!email) return;

    const memberRow = emailInput.closest('.member-row');
    const nameInput = memberRow.querySelector('.issue-member-name');

    nameInput.value = 'Loading...';

    fetch('getUserByEmail?email=' + encodeURIComponent(email))
        .then(response => response.json())
        .then(data => {
            if (data.success && data.user) {
                nameInput.value = data.user.name;
                nameInput.style.color = '#155724';
                emailInput.style.borderColor = '#28a745';
            } else {
                nameInput.value = 'User not found';
                nameInput.style.color = '#721c24';
                emailInput.style.borderColor = '#dc3545';
            }
        })
        .catch(error => {
            console.error('Error fetching user:', error);
            nameInput.value = 'Error';
            nameInput.style.color = '#721c24';
        });
}

// ==================================
// FORM SUBMISSION
// ==================================

// Collect Member Emails Before Submit
document.addEventListener('DOMContentLoaded', function() {
    const form = document.getElementById('createIssueForm');
    if (form) {
        form.addEventListener('submit', function(e) {
            const assignmentType = document.getElementById('issueAssignmentType').value;

            if (assignmentType === 'INDIVIDUAL' || assignmentType === 'GROUP') {
                const memberEmails = [];
                const emailInputs = document.querySelectorAll('#issueMembersList .issue-member-email');

                emailInputs.forEach(input => {
                    const email = input.value.trim();
                    if (email) {
                        memberEmails.push(email);
                    }
                });

                if (memberEmails.length === 0) {
                    e.preventDefault();
                    alert('Please add at least one member for ' + assignmentType + ' assignment');
                    return false;
                }

                document.getElementById('issueMemberEmails').value = memberEmails.join(',');
            }
        });
    }
});

// ==================================
// ISSUE CLOSE FUNCTIONS
// ==================================

function toggleIssueClose(issueId, isChecked) {
    const checkbox = document.querySelector('input[data-issue-id="' + issueId + '"]');
    if (checkbox && checkbox.disabled) return false;

    if (isChecked) {
        currentIssueId = issueId;
        document.getElementById('closeIssueConfirmModal').style.display = 'flex';
    } else {
        checkbox.checked = true;
        alert('Closed issues cannot be reopened.');
    }
}

function cancelIssueClose() {
    if (currentIssueId) {
        const checkbox = document.querySelector('input[data-issue-id="' + currentIssueId + '"]');
        if (checkbox) checkbox.checked = false;
    }
    document.getElementById('closeIssueConfirmModal').style.display = 'none';
    currentIssueId = null;
}

function confirmIssueClose() {
    if (currentIssueId) {
        const form = document.createElement('form');
        form.method = 'POST';
        form.action = 'closeIssue';
        const input = document.createElement('input');
        input.type = 'hidden';
        input.name = 'issueId';
        input.value = currentIssueId;
        form.appendChild(input);
        document.body.appendChild(form);
        form.submit();
    }
}

// ==================================
// ISSUE DETAILS
// ==================================

function viewIssueDetails(issueId) {
    fetch('getIssueDetails?issueId=' + issueId)
        .then(response => response.json())
        .then(data => {
            document.getElementById('modalIssueTitle').textContent = data.issueName || 'Issue Details';
            document.getElementById('issueNameDetail').textContent = data.issueName || 'N/A';
            document.getElementById('issueStatusDetail').textContent = data.status || 'N/A';
            document.getElementById('issuePriorityDetail').textContent = data.priority || 'N/A';
            document.getElementById('issueDescriptionDetail').textContent = data.description || 'No description';
            document.getElementById('issueDetailsModal').style.display = 'flex';
        })
        .catch(error => {
            console.error('Error:', error);
            alert('Failed to load issue details');
        });
}

function closeIssueDetails() {
    document.getElementById('issueDetailsModal').style.display = 'none';
}

// ==================================
// DELETE ISSUE
// ==================================

function confirmDeleteIssue(issueId, issueName) {
    deleteIssueIdTemp = issueId;
    document.getElementById('deleteIssueName').textContent = issueName;
    document.getElementById('deleteIssueModal').style.display = 'flex';
}

function deleteIssue() {
    if (deleteIssueIdTemp) {
        window.location.href = 'deleteIssue?issueId=' + deleteIssueIdTemp;
    }
}

function closeDeleteIssueModal() {
    document.getElementById('deleteIssueModal').style.display = 'none';
    deleteIssueIdTemp = null;
}

// ==================================
// UTILITY FUNCTIONS
// ==================================

// Close modals on outside click
window.addEventListener('click', function(event) {
    if (event.target.classList.contains('modal-overlay')) {
        event.target.style.display = 'none';
    }
});
