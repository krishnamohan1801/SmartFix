const StaffPage = {
  loadAssignedComplaints() {
    return SmartFixApi.get("/api/assignments/assigned-to-me");
  },

  loadStatusCounts() {
    return SmartFixApi.get("/api/assignments/status-counts");
  },

  loadComplaint(id) {
    return SmartFixApi.get(`/api/complaints/${encodeURIComponent(id)}`);
  },

  loadHistory(id) {
    return SmartFixApi.get(`/api/complaints/${encodeURIComponent(id)}/history`);
  },

  updateStatus(id, status, remarks) {
    return SmartFixApi.patch(`/api/complaints/${encodeURIComponent(id)}/status`, {
      status,
      remarks
    });
  },

  renderTable(containerId, complaints) {
    const container = document.getElementById(containerId);
    if (!complaints.length) {
      container.innerHTML = `
        <div class="empty-state">
          <i class="bi bi-clipboard-check fs-2 d-block mb-2"></i>
          <h2 class="h6">No assigned complaints</h2>
          <p class="mb-0">Your assigned work list is currently empty.</p>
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
              <th>Location</th>
              <th>Priority</th>
              <th>Status</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            ${complaints.map(complaint => `
              <tr>
                <td>#${SmartFixCommon.escapeHtml(complaint.id)}</td>
                <td>${SmartFixCommon.escapeHtml(complaint.title)}</td>
                <td>${SmartFixCommon.escapeHtml(complaint.department?.name || "-")}</td>
                <td>${SmartFixCommon.escapeHtml(complaint.location)}</td>
                <td>${SmartFixCommon.escapeHtml(complaint.priority || "-")}</td>
                <td>${SmartFixCommon.statusBadge(complaint.status)}</td>
                <td>
                  <a class="btn btn-sm btn-outline-primary"
                     href="complaint-details.html?id=${encodeURIComponent(complaint.id)}">
                    Open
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
