const TeacherPage = {
  renderLimitation(containerId, title, message) {
    const container = document.getElementById(containerId);
    container.innerHTML = `
      <div class="empty-state">
        <i class="bi bi-info-circle fs-2 d-block mb-2"></i>
        <h2 class="h6">${SmartFixCommon.escapeHtml(title)}</h2>
        <p class="mb-0">${SmartFixCommon.escapeHtml(message)}</p>
      </div>
    `;
  }
};
