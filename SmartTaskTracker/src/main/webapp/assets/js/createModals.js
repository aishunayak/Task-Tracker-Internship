// Member management variables
let memberCount = 0;
const maxIndividualMembers = 1;
const maxGroupMembers = 5;

// Open/Close Create Modal
function openCreateModal() {
    document.getElementById('createModal').style.display = 'flex';
}

function closeCreateModal() {
    document.getElementById('createModal').style.display = 'none';
}

// Open/Close Task Form
function openTaskForm() {
    closeCreateModal();
    document.getElementById('taskFormModal').style.display = 'flex';
    resetTaskForm();
}

function closeTaskForm() {
    document.getElementById('taskFormModal').style.display = 'none';
    resetTaskForm();
}

// Open/Close Issue Form
function openIssueForm() {
    closeCreateModal();
    document.getElementById('issueFormModal').style.display = 'flex';
}

function closeIssueForm() {
    document.getElementById('issueFormModal').style.display = 'none';
}

// Handle Assignment Type Change
function handleAssignmentChange() {
    const assignmentType = document.getElementById('assignmentType').value;
    const memberSection = document.getElementById('memberSection');
    const memberSectionTitle = document.getElementById('memberSectionTitle');

    memberCount = 0;
    document.getElementById('membersList').innerHTML = '';

    if (assignmentType === 'SELF') {
        memberSection.style.display = 'none';
    } else if (assignmentType === 'INDIVIDUAL') {
        memberSection.style.display = 'block';
        memberSectionTitle.textContent = 'Assign to Individual';
        addMemberRow(); // Automatically add one row
    } else if (assignmentType === 'GROUP') {
        memberSection.style.display = 'block';
        memberSectionTitle.textContent = 'Assign to Group (Max 5 members)';
        addMemberRow(); // Automatically add one row
    }
}

// Add Member Row
function addMemberRow() {
    const assignmentType = document.getElementById('assignmentType').value;
    const maxMembers = assignmentType === 'INDIVIDUAL' ? maxIndividualMembers : maxGroupMembers;

    if (memberCount >= maxMembers) {
        alert(`Maximum ${maxMembers} member(s) allowed for ${assignmentType} assignment`);
        return;
    }

    memberCount++;
    const membersList = document.getElementById('membersList');

    const memberRow = document.createElement('div');
    memberRow.className = 'member-row';
    memberRow.id = `member-${memberCount}`;

    memberRow.innerHTML = `
        <div class="member-input-group">
            <div class="form-group member-email-group">
                <label>Email <span class="required">*</span></label>
                <input type="email"
                       class="member-email"
                       placeholder="Enter email address"
                       onblur="fetchUserName(this)"
                       required>
            </div>
            <div class="form-group member-name-group">
                <label>Name</label>
                <input type="text"
                       class="member-name"
                       placeholder="Name will auto-fill"
                       readonly>
            </div>
            <button type="button"
                    class="btn-remove-member"
                    onclick="removeMemberRow(${memberCount})"
                    title="Remove Member">
                <i class="fas fa-times"></i>
            </button>
        </div>
    `;

    membersList.appendChild(memberRow);
}

// Remove Member Row
function removeMemberRow(id) {
    const memberRow = document.getElementById(`member-${id}`);
    if (memberRow) {
        memberRow.remove();
        memberCount--;
    }
}

// Fetch User Name by Email
function fetchUserName(emailInput) {
    const email = emailInput.value.trim();
    if (!email) return;

    const memberRow = emailInput.closest('.member-row');
    const nameInput = memberRow.querySelector('.member-name');

    // Show loading
    nameInput.value = 'Loading...';

    // Fetch user from server
    fetch(`getUserByEmail?email=${encodeURIComponent(email)}`)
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
            nameInput.value = 'Error fetching user';
            nameInput.style.color = '#721c24';
        });
}

// Reset Task Form
function resetTaskForm() {
    document.getElementById('createTaskForm').reset();
    memberCount = 0;
    document.getElementById('memberSection').style.display = 'none';
    document.getElementById('membersList').innerHTML = '';
}

// Collect Member Emails Before Submit
document.getElementById('createTaskForm').addEventListener('submit', function(e) {
    const assignmentType = document.getElementById('assignmentType').value;

    if (assignmentType === 'INDIVIDUAL' || assignmentType === 'GROUP') {
        const memberEmails = [];
        const emailInputs = document.querySelectorAll('.member-email');

        emailInputs.forEach(input => {
            const email = input.value.trim();
            if (email) {
                memberEmails.push(email);
            }
        });

        if (memberEmails.length === 0 && assignmentType !== 'SELF') {
            e.preventDefault();
            alert('Please add at least one member for ' + assignmentType + ' assignment');
            return false;
        }

        // Set hidden field with comma-separated emails
        document.getElementById('memberEmails').value = memberEmails.join(',');
    }
});

// Close modals when clicking outside
window.onclick = function(event) {
    const createModal = document.getElementById('createModal');
    const taskFormModal = document.getElementById('taskFormModal');
    const issueFormModal = document.getElementById('issueFormModal');

    if (event.target === createModal) {
        closeCreateModal();
    } else if (event.target === taskFormModal) {
        closeTaskForm();
    } else if (event.target === issueFormModal) {
        closeIssueForm();
    }
};
