const StudentPage = {
  createComplaint(body) {
    return SmartFixApi.post("/api/complaints", body);
  },

  async loadOwnComplaints() {
    return SmartFixApi.get("/api/complaints/my-complaints");
  },

  async loadStatusCounts() {
    return SmartFixApi.get("/api/complaints/my-status-counts");
  },

  async loadPublicComplaints(filters = {}) {
    const params = new URLSearchParams();
    if (filters.departmentId) params.set("departmentId", filters.departmentId);
    if (filters.status) params.set("status", filters.status);
    if (filters.location) params.set("location", filters.location);
    if (filters.search) params.set("search", filters.search);
    const query = params.toString();
    return SmartFixApi.get(`/api/complaints/public${query ? `?${query}` : ""}`);
  },

  async findSimilarComplaints(body) {
    return SmartFixApi.post("/api/complaints/similar", body);
  },

  async loadDepartments() {
    return SmartFixApi.get("/api/departments");
  },

  async loadComplaint(id) {
    return SmartFixApi.get(`/api/complaints/${encodeURIComponent(id)}`);
  },

  async loadHistory(id) {
    return SmartFixApi.get(`/api/complaints/${encodeURIComponent(id)}/history`);
  },

  async submitFeedback(id, body) {
    return SmartFixApi.post(`/api/complaints/${encodeURIComponent(id)}/feedback`, body);
  },

  async loadFeedback(id) {
    return SmartFixApi.get(`/api/complaints/${encodeURIComponent(id)}/feedback`);
  },

  renderComplaintTable(containerId, complaints) {
    const container = document.getElementById(containerId);
    if (!complaints.length) {
      container.innerHTML = `
        <div class="empty-state">
          <i class="bi bi-inbox fs-2 d-block mb-2"></i>
          <h2 class="h6">No complaints found</h2>
          <p class="mb-0">There are no complaints matching this view.</p>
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
                     href="complaint-details.html?id=${encodeURIComponent(complaint.id)}">
                    View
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
