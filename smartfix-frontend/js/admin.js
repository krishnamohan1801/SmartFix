const AdminPage = {
  getSummary() {
    return SmartFixApi.get("/api/admin/dashboard/summary");
  },

  getComplaints(status, priority, departmentId) {
    const params = new URLSearchParams();
    if (status) params.set("status", status);
    if (priority) params.set("priority", priority);
    if (departmentId) params.set("departmentId", departmentId);
    const query = params.toString();
    return SmartFixApi.get(`/api/complaints${query ? `?${query}` : ""}`);
  },

  getComplaint(id) {
    return SmartFixApi.get(`/api/complaints/${encodeURIComponent(id)}`);
  },

  getHistory(id) {
    return SmartFixApi.get(`/api/complaints/${encodeURIComponent(id)}/history`);
  },

  updatePriority(id, priority) {
    return SmartFixApi.patch(`/api/complaints/${encodeURIComponent(id)}/priority`, { priority });
  },

  closeComplaint(id) {
    return SmartFixApi.patch(`/api/complaints/${encodeURIComponent(id)}/close`);
  },

  reopenComplaint(id) {
    return SmartFixApi.patch(`/api/complaints/${encodeURIComponent(id)}/reopen`);
  },

  getUsers() {
    return SmartFixApi.get("/api/admin/dashboard/users");
  },

  getStaff() {
    return SmartFixApi.get("/api/admin/dashboard/staff");
  },

  getManagedStaff(search, departmentId) {
    const params = new URLSearchParams();
    if (search) params.set("search", search);
    if (departmentId) params.set("departmentId", departmentId);
    const query = params.toString();
    return SmartFixApi.get(`/api/admin/staff${query ? `?${query}` : ""}`);
  },

  createStaff(data) {
    return SmartFixApi.post("/api/admin/staff", data);
  },

  updateStaff(id, data) {
    return SmartFixApi.put(`/api/admin/staff/${encodeURIComponent(id)}`, data);
  },

  setStaffActive(id, active) {
    return SmartFixApi.patch(`/api/admin/staff/${encodeURIComponent(id)}/${active ? "activate" : "deactivate"}`);
  },

  updateUserStatus(id, active) {
    return SmartFixApi.patch(`/api/admin/dashboard/users/${encodeURIComponent(id)}/status`, { active });
  },

  getDepartments() {
    return SmartFixApi.get("/api/departments");
  },

  getAssignments() {
    return SmartFixApi.get("/api/admin/dashboard/assignments");
  },

  assignComplaint(complaintId, staffId) {
    return SmartFixApi.post("/api/assignments", { complaintId, staffId });
  },

  getFeedback(id) {
    return SmartFixApi.get(`/api/complaints/${encodeURIComponent(id)}/feedback`);
  },

  createAdmin(data) {
    return SmartFixApi.post("/api/admin/admins", data);
  },

  renderComplaintTable(containerId, complaints) {
    const container = document.getElementById(containerId);
    if (!complaints.length) {
      container.innerHTML = `
        <div class="empty-state">
          <i class="bi bi-search fs-2 d-block mb-2"></i>
          <h2 class="h6">No complaints found</h2>
          <p class="mb-0">Try changing the current filters.</p>
        </div>
      `;
      return;
    }

    container.innerHTML = `
      <div class="table-responsive">
        <table class="table align-middle mb-0">
          <thead class="table-light">
            <tr>
              <th>ID</th>
              <th>Title</th>
              <th>Department</th>
              <th>Priority</th>
              <th>Status</th>
              <th>Created</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            ${complaints.map(complaint => `
              <tr>
                <td>#${SmartFixCommon.escapeHtml(complaint.id)}</td>
                <td>${SmartFixCommon.escapeHtml(complaint.title)}</td>
                <td>${SmartFixCommon.escapeHtml(complaint.department?.name || "-")}</td>
                <td>${SmartFixCommon.escapeHtml(complaint.priority || "-")}</td>
                <td>${SmartFixCommon.statusBadge(complaint.status)}</td>
                <td>${SmartFixCommon.formatDate(complaint.createdAt)}</td>
                <td>
                  <a class="btn btn-sm btn-outline-primary"
                     href="complaints.html?id=${encodeURIComponent(complaint.id)}">
                    Manage
                  </a>
                </td>
              </tr>
            `).join("")}
          </tbody>
        </table>
      </div>
    `;
  }
};
