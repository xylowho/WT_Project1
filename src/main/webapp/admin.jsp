<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ include file="WEB-INF/views/common/header.jspf" %>
        <!DOCTYPE html>
        <html lang="en">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Admin Panel - SkillSwap</title>
            <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
            <link href="resources/css/custom.css" rel="stylesheet">
            <style>
                .sidebar {
                    background: #F8FAFC;
                    border-right: 1px solid #E2E8F0;
                    min-height: calc(100vh - 80px);
                    padding: 2rem 0;
                    position: fixed;
                    left: 0;
                    top: 80px;
                    width: 250px;
                }
                
                .main-content {
                    margin-left: 250px;
                    padding: 2rem;
                }
                
                .sidebar-menu {
                    list-style: none;
                    padding: 0;
                    margin: 0;
                }
                
                .sidebar-menu li {
                    margin: 0.5rem 0;
                }
                
                .sidebar-menu a {
                    display: block;
                    padding: 0.75rem 1.5rem;
                    color: #475569;
                    text-decoration: none;
                    border-left: 3px solid transparent;
                    transition: all 0.3s ease;
                }
                
                .sidebar-menu a:hover,
                .sidebar-menu a.active {
                    background: white;
                    border-left-color: #6366F1;
                    color: #6366F1;
                    font-weight: 600;
                }
                
                .page-header {
                    padding: 1.5rem 0;
                    margin-bottom: 2rem;
                    border-bottom: 1px solid #E2E8F0;
                }
                
                .page-title {
                    font-size: 1.75rem;
                    font-weight: 700;
                    margin-bottom: 0;
                }
                
                .stat-card {
                    background: white;
                    border-radius: 0.75rem;
                    padding: 1.5rem;
                    border: 1px solid #E2E8F0;
                    margin-bottom: 1rem;
                    animation: slideIn 0.5s ease-out;
                }
                
                .stat-value {
                    font-size: 2rem;
                    font-weight: 700;
                    color: #1E293B;
                    margin-bottom: 0.5rem;
                }
                
                .stat-label {
                    font-size: 0.875rem;
                    color: #64748B;
                    text-transform: uppercase;
                    letter-spacing: 0.05em;
                }
                
                .table-card {
                    background: white;
                    border-radius: 0.75rem;
                    padding: 1.5rem;
                    border: 1px solid #E2E8F0;
                    margin-bottom: 2rem;
                    animation: slideIn 0.5s ease-out;
                }
                
                .table-title {
                    font-size: 1.25rem;
                    font-weight: 600;
                    margin-bottom: 1.5rem;
                }
                
                .admin-table {
                    width: 100%;
                    border-collapse: collapse;
                }
                
                .admin-table thead {
                    background: #F8FAFC;
                    border-bottom: 2px solid #E2E8F0;
                }
                
                .admin-table th {
                    padding: 1rem;
                    text-align: left;
                    font-weight: 600;
                    color: #475569;
                    font-size: 0.875rem;
                    text-transform: uppercase;
                    letter-spacing: 0.05em;
                }
                
                .admin-table td {
                    padding: 1rem;
                    border-bottom: 1px solid #E2E8F0;
                }
                
                .admin-table tbody tr {
                    transition: all 0.2s ease;
                }
                
                .admin-table tbody tr:hover {
                    background: #F8FAFC;
                }
                
                .action-badge {
                    display: inline-block;
                    padding: 0.375rem 0.75rem;
                    border-radius: 0.375rem;
                    font-size: 0.75rem;
                    font-weight: 600;
                    text-transform: uppercase;
                    letter-spacing: 0.05em;
                }
                
                .badge-active {
                    background: #D1F4E0;
                    color: #065F46;
                }
                
                .badge-suspended {
                    background: #FED7AA;
                    color: #92400E;
                }
                
                .badge-pending {
                    background: #DBEAFE;
                    color: #0C4A6E;
                }
                
                .action-btn {
                    padding: 0.375rem 0.75rem;
                    font-size: 0.75rem;
                    margin-right: 0.5rem;
                }
                
                .search-box {
                    margin-bottom: 1.5rem;
                }
                
                .modal-backdrop {
                    animation: fadeIn 0.3s ease;
                }
                
                .section-tabs {
                    display: flex;
                    gap: 1rem;
                    margin-bottom: 2rem;
                    border-bottom: 2px solid #E2E8F0;
                }
                
                .section-tab {
                    padding: 0.75rem 1rem;
                    border: none;
                    background: transparent;
                    cursor: pointer;
                    color: #475569;
                    font-weight: 500;
                    border-bottom: 3px solid transparent;
                    transition: all 0.3s ease;
                    position: relative;
                    bottom: -2px;
                }
                
                .section-tab.active {
                    border-bottom-color: #6366F1;
                    color: #6366F1;
                }
                
                .section-tab:hover {
                    color: #1E293B;
                }
                
                @media (max-width: 768px) {
                    .sidebar {
                        position: relative;
                        width: 100%;
                        min-height: auto;
                        border-right: none;
                        border-bottom: 1px solid #E2E8F0;
                        padding: 1rem 0;
                        top: auto;
                    }
                    .main-content {
                        margin-left: 0;
                        padding: 1rem;
                    }
                    .sidebar-menu a {
                        display: inline-block;
                        padding: 0.5rem 1rem;
                        margin-right: 0.5rem;
                    }
                }
            </style>
        </head>

        <body>
            <div class="d-flex">
                <!-- Sidebar -->
                <aside class="sidebar" role="navigation" aria-label="Admin navigation">
                    <ul class="sidebar-menu">
                        <li><a href="#overview" class="sidebar-link active" data-section="overview">📊 Overview</a></li>
                        <li><a href="#users" class="sidebar-link" data-section="users">👥 Users</a></li>
                        <li><a href="#skills" class="sidebar-link" data-section="skills">⭐ Skills</a></li>
                        <li><a href="#transactions" class="sidebar-link" data-section="transactions">💳 Transactions</a></li>
                        <li><a href="#reports" class="sidebar-link" data-section="reports">📈 Reports</a></li>
                        <li><a href="#settings" class="sidebar-link" data-section="settings">⚙️ Settings</a></li>
                    </ul>
                </aside>

                <!-- Main Content -->
                <main class="main-content flex-grow-1" role="main">
                    <!-- Overview Section -->
                    <section id="overview" class="section-content">
                        <div class="page-header">
                            <h1 class="page-title">Admin Dashboard</h1>
                            <p class="text-muted mt-2">System overview and key metrics</p>
                        </div>

                        <div class="row">
                            <div class="col-md-3">
                                <div class="stat-card">
                                    <div class="stat-value" id="totalUsers">0</div>
                                    <div class="stat-label">Total Users</div>
                                </div>
                            </div>
                            <div class="col-md-3">
                                <div class="stat-card">
                                    <div class="stat-value" id="totalSkills">0</div>
                                    <div class="stat-label">Skills Listed</div>
                                </div>
                            </div>
                            <div class="col-md-3">
                                <div class="stat-card">
                                    <div class="stat-value" id="totalTransactions">0</div>
                                    <div class="stat-label">Transactions</div>
                                </div>
                            </div>
                            <div class="col-md-3">
                                <div class="stat-card">
                                    <div class="stat-value" id="activeUsers">0</div>
                                    <div class="stat-label">Active Users</div>
                                </div>
                            </div>
                        </div>
                    </section>

                    <!-- Users Management Section -->
                    <section id="users" class="section-content" style="display: none;">
                        <div class="page-header">
                            <h1 class="page-title">User Management</h1>
                        </div>

                        <div class="row mb-3">
                            <div class="col-md-6">
                                <input type="text" id="userSearch" class="form-control" placeholder="Search users by name or email...">
                            </div>
                            <div class="col-md-3">
                                <select id="userRoleFilter" class="form-select">
                            <option value="">All Roles</option>
                            <option value="admin">Admin</option>
                            <option value="user">User</option>
                        </select>
                            </div>
                        </div>

                        <div class="table-card">
                            <div class="table-title">Registered Users</div>
                            <div style="overflow-x: auto;">
                                <table class="admin-table">
                                    <thead>
                                        <tr>
                                            <th>Username</th>
                                            <th>Email</th>
                                            <th>Status</th>
                                            <th>Credits</th>
                                            <th>Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody id="usersList">
                                        <tr>
                                            <td colspan="5" class="text-center text-muted">Loading users...</td>
                                        </tr>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </section>

                    <!-- Skills Management Section -->
                    <section id="skills" class="section-content" style="display: none;">
                        <div class="page-header">
                            <h1 class="page-title">Skills Management</h1>
                        </div>

                        <div class="search-box">
                            <input type="text" id="skillSearch" class="form-control" placeholder="Search skills by name or category...">
                        </div>

                        <div class="table-card">
                            <div class="table-title">Active Skills</div>
                            <div style="overflow-x: auto;">
                                <table class="admin-table">
                                    <thead>
                                        <tr>
                                            <th>Skill</th>
                                            <th>Category</th>
                                            <th>Posted By</th>
                                            <th>Level</th>
                                            <th>Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody id="skillsList">
                                        <tr>
                                            <td colspan="6" class="text-center text-muted">Loading skills...</td>
                                        </tr>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </section>

                    <!-- Transactions Management Section -->
                    <section id="transactions" class="section-content" style="display: none;">
                        <div class="page-header">
                            <h1 class="page-title">Transactions</h1>
                        </div>

                        <div class="section-tabs">
                            <button class="section-tab active" data-status="all">All</button>
                            <button class="section-tab" data-status="pending">Pending</button>
                            <button class="section-tab" data-status="accepted">Accepted</button>
                            <button class="section-tab" data-status="completed">Completed</button>
                        </div>

                        <div class="table-card">
                            <div class="table-title">Transaction Log</div>
                            <div style="overflow-x: auto;">
                                <table class="admin-table">
                                    <thead>
                                        <tr>
                                            <th>ID</th>
                                            <th>Student</th>
                                            <th>Tutor</th>
                                            <th>Skill</th>
                                            <th>Hours</th>
                                            <th>Status</th>
                                            <th>Date</th>
                                        </tr>
                                    </thead>
                                    <tbody id="transactionsList">
                                        <tr>
                                            <td colspan="7" class="text-center text-muted">Loading transactions...</td>
                                        </tr>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </section>

                    <!-- Reports Section -->
                    <section id="reports" class="section-content" style="display: none;">
                        <div class="page-header">
                            <h1 class="page-title">Reports & Analytics</h1>
                        </div>

                        <div class="row">
                            <div class="col-md-6">
                                <div class="table-card">
                                    <div class="table-title">Top Skills</div>
                                    <div id="topSkills" style="height: 300px; display: flex; align-items: center; justify-content: center; color: #94A3B8;">
                                        Chart placeholder
                                    </div>
                                </div>
                            </div>
                            <div class="col-md-6">
                                <div class="table-card">
                                    <div class="table-title">User Activity</div>
                                    <div id="userActivity" style="height: 300px; display: flex; align-items: center; justify-content: center; color: #94A3B8;">
                                        Chart placeholder
                                    </div>
                                </div>
                            </div>
                        </div>

                        <div class="table-card">
                            <div class="table-title">Revenue Report</div>
                            <div id="revenueReport">
                                <p class="text-muted">Revenue analytics will be displayed here.</p>
                            </div>
                        </div>
                    </section>

                    <!-- Settings Section -->
                    <section id="settings" class="section-content" style="display: none;">
                        <div class="page-header">
                            <h1 class="page-title">System Settings</h1>
                        </div>

                        <div class="table-card">
                            <div class="table-title">Application Settings</div>
                            <form id="settingsForm">
                                <div class="mb-3">
                                    <label for="siteName" class="form-label">Site Name</label>
                                    <input type="text" class="form-control" id="siteName" value="SkillSwap" placeholder="Enter site name">
                                </div>
                                <div class="mb-3">
                                    <label for="maxCreditsPerHour" class="form-label">Max Credits Per Hour</label>
                                    <input type="number" class="form-control" id="maxCreditsPerHour" value="100" placeholder="Enter max credits">
                                </div>
                                <div class="mb-3">
                                    <label for="maintenanceMode" class="form-check-label">
                <input type="checkbox" class="form-check-input" id="maintenanceMode">
                Enable Maintenance Mode
            </label>
                                </div>
                                <button type="submit" class="btn btn-primary">Save Settings</button>
                            </form>
                        </div>

                        <div class="table-card">
                            <div class="table-title">Danger Zone</div>
                            <button class="btn btn-danger" onclick="confirmClearData()">Clear All Data</button>
                            <small class="d-block mt-2 text-muted">Warning: This action cannot be undone</small>
                        </div>
                    </section>
                </main>
            </div>

            <%@ include file="WEB-INF/views/common/footer.jspf" %>

                <!-- Edit User Modal -->
                <div class="modal fade" id="editUserModal" tabindex="-1" aria-labelledby="editUserModalLabel" aria-hidden="true">
                    <div class="modal-dialog">
                        <div class="modal-content">
                            <div class="modal-header">
                                <h5 class="modal-title" id="editUserModalLabel">Edit User</h5>
                                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                            </div>
                            <div class="modal-body">
                                <form id="editUserForm">
                                    <input type="hidden" id="editUserId">
                                    <div class="mb-3">
                                        <label for="editUserFullName" class="form-label">Full Name</label>
                                        <input type="text" class="form-control" id="editUserFullName" readonly>
                                    </div>
                                    <div class="mb-3">
                                        <label for="editUserEmail" class="form-label">Email</label>
                                        <input type="email" class="form-control" id="editUserEmail" readonly>
                                    </div>
                                    <div class="mb-3">
                                        <label for="editUserRole" class="form-label">Role</label>
                                        <select class="form-select" id="editUserRole">
                                <option value="user">User</option>
                                <option value="admin">Admin</option>
                            </select>
                                    </div>
                                    <div class="mb-3">
                                        <label for="editUserCredits" class="form-label">Credits</label>
                                        <input type="number" class="form-control" id="editUserCredits">
                                    </div>
                                </form>
                            </div>
                            <div class="modal-footer">
                                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                                <button type="button" class="btn btn-primary" onclick="saveUser()">Save Changes</button>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Dispute Modal -->
                <div class="modal fade" id="disputeModal" tabindex="-1" aria-labelledby="disputeModalLabel" aria-hidden="true">
                    <div class="modal-dialog modal-lg">
                        <div class="modal-content">
                            <div class="modal-header">
                                <h5 class="modal-title" id="disputeModalLabel">Resolve Dispute</h5>
                                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                            </div>
                            <div class="modal-body">
                                <div class="mb-3">
                                    <div id="disputeDetails" style="padding: 1rem; background: #F8FAFC; border-radius: 0.5rem;">
                                        Loading...
                                    </div>
                                </div>
                                <div class="mb-3">
                                    <label for="disputeResolution" class="form-label">Resolution</label>
                                    <select class="form-select" id="disputeResolution">
                            <option value="">Select a resolution...</option>
                            <option value="approved">Approve Transaction</option>
                            <option value="rejected">Reject Transaction</option>
                            <option value="refund">Issue Refund</option>
                        </select>
                                </div>
                                <div class="mb-3">
                                    <label for="disputeNotes" class="form-label">Notes</label>
                                    <textarea class="form-control" id="disputeNotes" rows="3" placeholder="Add admin notes..."></textarea>
                                </div>
                            </div>
                            <div class="modal-footer">
                                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                                <button type="button" class="btn btn-primary" onclick="saveDispute()">Save Resolution</button>
                            </div>
                        </div>
                    </div>
                </div>

                <script>
                    const contextPath = window.__CONTEXT_PATH__ || '';

                    // Data cache
                    let allUsers = [];
                    let allDisputes = [];

                    // Sidebar navigation
                    document.querySelectorAll('.sidebar-link').forEach(link => {
                        link.addEventListener('click', function(e) {
                            e.preventDefault();
                            const section = this.dataset.section;

                            document.querySelectorAll('.sidebar-link').forEach(l => l.classList.remove('active'));
                            document.querySelectorAll('.section-content').forEach(s => s.style.display = 'none');

                            this.classList.add('active');
                            document.getElementById(section).style.display = 'block';

                            loadSectionData(section);
                        });
                    });

                    // User search and filter
                    document.getElementById('userSearch') ? .addEventListener('input', filterUsers);
                    document.getElementById('userRoleFilter') ? .addEventListener('change', filterUsers);

                    function filterUsers() {
                        const searchVal = (document.getElementById('userSearch') ? .value || '').toLowerCase();
                        const roleVal = document.getElementById('userRoleFilter') ? .value || '';

                        const filtered = allUsers.filter(user => {
                            const nameMatch = (user.fullName || '').toLowerCase().includes(searchVal) || (user.email || '').toLowerCase().includes(searchVal);
                            const roleMatch = !roleVal || (user.role || 'user') === roleVal;
                            return nameMatch && roleMatch;
                        });

                        renderUsers(filtered);
                    }

                    async function loadSectionData(section) {
                        switch (section) {
                            case 'overview':
                                loadOverview();
                                break;
                            case 'users':
                                loadUsers();
                                break;
                            case 'skills':
                                loadSkills();
                                break;
                            case 'transactions':
                                loadTransactions();
                                break;
                            case 'reports':
                                loadReports();
                                break;
                        }
                    }

                    async function loadOverview() {
                        try {
                            const response = await fetch(`${contextPath}/api/admin/stats`);
                            if (!response.ok) throw new Error('Failed to load stats');
                            const stats = await response.json();

                            document.getElementById('totalUsers').textContent = stats.totalUsers || 0;
                            document.getElementById('totalSkills').textContent = stats.totalSkills || 0;
                            document.getElementById('totalTransactions').textContent = stats.totalTransactions || 0;
                            document.getElementById('activeUsers').textContent = stats.activeUsers || 0;
                        } catch (error) {
                            console.error('Error loading overview:', error);
                        }
                    }

                    async function loadUsers() {
                        try {
                            const response = await fetch(`${contextPath}/api/admin/users`);
                            if (!response.ok) throw new Error('Failed to load users');
                            allUsers = await response.json();
                            filterUsers();
                        } catch (error) {
                            console.error('Error loading users:', error);
                            document.getElementById('usersList').innerHTML = '<tr><td colspan="5" class="text-center text-danger">Error loading users</td></tr>';
                        }
                    }

                    function renderUsers(users) {
                        const html = users.map(user => `
            <tr>
                <td>${user.fullName || user.username || 'N/A'}</td>
                <td>${user.email || 'N/A'}</td>
                <td><span class="action-badge badge-active">Active</span></td>
                <td>${user.credits || 0}</td>
                <td>
                    <button class="btn btn-sm btn-info action-btn" onclick="editUserModal('${user.id}', '${user.fullName || ''}', '${user.email || ''}', '${user.role || 'user'}', ${user.credits || 0})">Edit</button>
                    <button class="btn btn-sm btn-danger action-btn" onclick="deleteUser('${user.id}')">Delete</button>
                </td>
            </tr>
        `).join('');
                        document.getElementById('usersList').innerHTML = html || '<tr><td colspan="5" class="text-center text-muted">No users found</td></tr>';
                    }

                    function editUserModal(id, fullName, email, role, credits) {
                        document.getElementById('editUserId').value = id;
                        document.getElementById('editUserFullName').value = fullName;
                        document.getElementById('editUserEmail').value = email;
                        document.getElementById('editUserRole').value = role;
                        document.getElementById('editUserCredits').value = credits;
                        new bootstrap.Modal(document.getElementById('editUserModal')).show();
                    }

                    function saveUser() {
                        const id = document.getElementById('editUserId').value;
                        const role = document.getElementById('editUserRole').value;
                        const credits = document.getElementById('editUserCredits').value;

                        fetch(`${contextPath}/api/admin/users/${id}`, {
                            method: 'PUT',
                            headers: {
                                'Content-Type': 'application/json'
                            },
                            body: JSON.stringify({
                                role,
                                credits: parseInt(credits)
                            })
                        }).then(r => {
                            if (r.ok) {
                                bootstrap.Modal.getInstance(document.getElementById('editUserModal')).hide();
                                loadUsers();
                                alert('User updated successfully');
                            } else alert('Failed to update user');
                        }).catch(e => {
                            console.error('Error:', e);
                            alert('Error updating user');
                        });
                    }

                    async function loadSkills() {
                        try {
                            const response = await fetch(`${contextPath}/api/admin/skills`);
                            if (!response.ok) throw new Error('Failed to load skills');
                            const skills = await response.json();

                            const html = skills.map(skill => `
            <tr>
                <td>${skill.name}</td>
                <td>${skill.category}</td>
                <td>${skill.postedBy}</td>
                <td>${skill.level}</td>
                <td>
                    <button class="btn btn-sm btn-info action-btn" onclick="viewSkill('${skill.id}')">View</button>
                    <button class="btn btn-sm btn-danger action-btn" onclick="removeSkill('${skill.id}')">Remove</button>
                </td>
            </tr>
        `).join('');
                            document.getElementById('skillsList').innerHTML = html || '<tr><td colspan="5" class="text-center text-muted">No skills found</td></tr>';
                        } catch (error) {
                            console.error('Error loading skills:', error);
                            document.getElementById('skillsList').innerHTML = '<tr><td colspan="5" class="text-center text-danger">Error loading skills</td></tr>';
                        }
                    }

                    async function loadTransactions() {
                        try {
                            const response = await fetch(`${contextPath}/api/admin/transactions`);
                            if (!response.ok) throw new Error('Failed to load transactions');
                            const transactions = await response.json();

                            const html = transactions.map(tx => `
            <tr>
                <td>${tx.id}</td>
                <td>${tx.studentName}</td>
                <td>${tx.tutorName}</td>
                <td>${tx.skillName}</td>
                <td>${tx.hours}</td>
                <td><span class="action-badge badge-${tx.status === 'completed' ? 'active' : tx.status === 'pending' ? 'pending' : 'suspended'}">${tx.status}</span></td>
                <td>${new Date(tx.date).toLocaleDateString()}</td>
            </tr>
        `).join('');
                            document.getElementById('transactionsList').innerHTML = html || '<tr><td colspan="7" class="text-center text-muted">No transactions found</td></tr>';
                        } catch (error) {
                            console.error('Error loading transactions:', error);
                            document.getElementById('transactionsList').innerHTML = '<tr><td colspan="7" class="text-center text-danger">Error loading transactions</td></tr>';
                        }
                    }

                    async function loadDisputes() {
                        try {
                            const response = await fetch(`${contextPath}/api/admin/disputes`);
                            if (!response.ok) throw new Error('Failed to load disputes');
                            allDisputes = await response.json();
                            console.log('Disputes loaded:', allDisputes);
                        } catch (error) {
                            console.error('Error loading disputes:', error);
                        }
                    }

                    function openDisputeModal(dispute) {
                        document.getElementById('disputeDetails').innerHTML = `
                <strong>Dispute ID:</strong> ${dispute.id}<br>
                <strong>Status:</strong> ${dispute.status || 'open'}<br>
                <strong>Description:</strong> ${dispute.description || 'N/A'}<br>
                <strong>Amount:</strong> ${dispute.amount || 0}
            `;
                        document.getElementById('disputeResolution').value = '';
                        document.getElementById('disputeNotes').value = '';
                        new bootstrap.Modal(document.getElementById('disputeModal')).show();
                    }

                    function saveDispute() {
                        const resolution = document.getElementById('disputeResolution').value;
                        const notes = document.getElementById('disputeNotes').value;

                        if (!resolution) {
                            alert('Please select a resolution');
                            return;
                        }

                        fetch(`${contextPath}/api/admin/disputes/resolve`, {
                            method: 'PUT',
                            headers: {
                                'Content-Type': 'application/json'
                            },
                            body: JSON.stringify({
                                resolution,
                                notes
                            })
                        }).then(r => {
                            if (r.ok) {
                                bootstrap.Modal.getInstance(document.getElementById('disputeModal')).hide();
                                alert('Dispute resolved successfully');
                            } else alert('Failed to resolve dispute');
                        }).catch(e => {
                            console.error('Error:', e);
                            alert('Error resolving dispute');
                        });
                    }

                    function loadReports() {
                        console.log('Loading reports...');
                    }

                    function suspendUser(userId) {
                        if (confirm('Suspend this user?')) {
                            console.log('Suspending user:', userId);
                            loadUsers();
                        }
                    }

                    function deleteUser(userId) {
                        if (confirm('Delete this user permanently?')) {
                            console.log('Deleting user:', userId);
                            loadUsers();
                        }
                    }

                    function viewSkill(skillId) {
                        console.log('Viewing skill:', skillId);
                    }

                    function removeSkill(skillId) {
                        if (confirm('Remove this skill?')) {
                            console.log('Removing skill:', skillId);
                            loadSkills();
                        }
                    }

                    function confirmClearData() {
                        if (confirm('Clear ALL data? This cannot be undone!')) {
                            console.log('Clearing all data');
                        }
                    }

                    document.getElementById('settingsForm').addEventListener('submit', function(e) {
                        e.preventDefault();
                        console.log('Settings saved');
                        alert('Settings saved successfully!');
                    });

                    // Load initial overview
                    loadOverview();
                </script>
        </body>

        </html>