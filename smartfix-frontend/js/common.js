const SmartFixCommon = {
  getRelativePath(target) {
    const path = window.location.pathname;
    const depth = path.includes("/student/")
      || path.includes("/teacher/")
      || path.includes("/staff/")
      || path.includes("/admin/")
      ? "../"
      : "";
    return depth + target;
  },

  escapeHtml(value) {
    if (value === null || value === undefined) return "";
    return String(value)
      .replaceAll("&", "&amp;")
      .replaceAll("<", "&lt;")
      .replaceAll(">", "&gt;")
      .replaceAll('"', "&quot;")
      .replaceAll("'", "&#039;");
  },

  formatDate(value) {
    if (!value) return "-";

    let year;
    let month;
    let day;
    let hour;
    let minute;

    if (typeof value === "string") {
      const match = value.match(/^(\d{4})-(\d{2})-(\d{2})(?:[T\s](\d{2}):(\d{2})(?::\d{2})?)?/);
      if (match) {
        year = Number(match[1]);
        month = Number(match[2]);
        day = Number(match[3]);
        hour = match[4] === undefined ? null : Number(match[4]);
        minute = match[5] === undefined ? null : Number(match[5]);
      }
    }

    if (year === undefined || month === undefined || day === undefined) {
      const date = new Date(value);
      if (Number.isNaN(date.getTime())) return "-";
      year = date.getFullYear();
      month = date.getMonth() + 1;
      day = date.getDate();
      hour = date.getHours();
      minute = date.getMinutes();
    }

    const datePart = `${String(day).padStart(2, "0")}-${String(month).padStart(2, "0")}-${year}`;
    if (hour === null || minute === null) return datePart;

    const period = hour >= 12 ? "PM" : "AM";
    const displayHour = hour % 12 || 12;
    return `${datePart}, ${String(displayHour).padStart(2, "0")}:${String(minute).padStart(2, "0")} ${period}`;
  },

  setupPasswordToggle(inputId) {
    const input = document.getElementById(inputId);
    if (!input) return;

    const group = document.createElement("div");
    group.className = "input-group";
    input.parentNode.insertBefore(group, input);
    group.appendChild(input);

    const button = document.createElement("button");
    button.type = "button";
    button.className = "btn btn-outline-secondary";
    button.setAttribute("aria-label", "Show password");
    button.setAttribute("title", "Show password");
    button.innerHTML = '<i class="bi bi-eye" aria-hidden="true"></i>';

    button.addEventListener("click", () => {
      const show = input.type === "password";
      input.type = show ? "text" : "password";
      button.setAttribute("aria-label", show ? "Hide password" : "Show password");
      button.setAttribute("title", show ? "Hide password" : "Show password");
      button.innerHTML = show
        ? '<i class="bi bi-eye-slash" aria-hidden="true"></i>'
        : '<i class="bi bi-eye" aria-hidden="true"></i>';
    });

    group.appendChild(button);
  },

  setupPasswordRequirements(passwordId, containerId, confirmPasswordId) {
    const password = document.getElementById(passwordId);
    const container = document.getElementById(containerId);
    if (!password || !container) return;

    container.innerHTML = `
      <div class="password-requirements small mt-2">
        <div data-rule="length"><span class="requirement-icon" aria-hidden="true">○</span> At least 8 characters</div>
        <div data-rule="uppercase"><span class="requirement-icon" aria-hidden="true">○</span> At least one uppercase letter (A-Z)</div>
        <div data-rule="lowercase"><span class="requirement-icon" aria-hidden="true">○</span> At least one lowercase letter (a-z)</div>
        <div data-rule="digit"><span class="requirement-icon" aria-hidden="true">○</span> At least one digit (0-9)</div>
        ${confirmPasswordId ? '<div data-rule="match"><span class="requirement-icon" aria-hidden="true">○</span> Passwords match</div>' : ""}
      </div>
    `;

    const confirmPassword = confirmPasswordId
      ? document.getElementById(confirmPasswordId)
      : null;

    const update = () => {
      const value = password.value;
      const rules = {
        length: value.length >= 8,
        uppercase: /[A-Z]/.test(value),
        lowercase: /[a-z]/.test(value),
        digit: /[0-9]/.test(value),
        match: Boolean(confirmPassword && value && confirmPassword.value === value)
      };

      Object.entries(rules).forEach(([rule, satisfied]) => {
        const row = container.querySelector(`[data-rule="${rule}"]`);
        if (!row) return;
        const icon = row.querySelector(".requirement-icon");
        icon.textContent = satisfied ? "✓" : "○";
        row.classList.toggle("text-success", satisfied);
        row.classList.toggle("text-muted", !satisfied);
      });
    };

    password.addEventListener("input", update);
    if (confirmPassword) confirmPassword.addEventListener("input", update);
    update();
  },

  statusBadge(status) {
    const safeStatus = String(status || "UNKNOWN");
    return `<span class="status-badge status-${this.escapeHtml(safeStatus)}">${this.escapeHtml(safeStatus)}</span>`;
  },

  showAlert(containerId, message, type = "danger") {
    const container = document.getElementById(containerId);
    if (!container) return;
    container.innerHTML = `
      <div class="alert alert-${type} alert-dismissible fade show" role="alert">
        ${this.escapeHtml(message)}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
      </div>
    `;
  },

  setLoading(containerId, message = "Loading...") {
    const container = document.getElementById(containerId);
    if (!container) return;
    container.innerHTML = `<div class="loading-row"><div class="spinner-border spinner-border-sm me-2"></div>${this.escapeHtml(message)}</div>`;
  },

  confirmAction(message) {
    return window.confirm(message);
  },

  renderShell(roleLabel, navItems, activePath) {
    const user = SmartFixAuth.getUser();
    const navHtml = navItems.map(item => `
      <a class="nav-link ${item.path === activePath ? "active" : ""}"
         href="${this.escapeHtml(item.path)}">
        <i class="bi ${this.escapeHtml(item.icon)}"></i>
        ${this.escapeHtml(item.label)}
      </a>
    `).join("");

    document.body.innerHTML = `
      <div class="app-shell">
        <aside class="sidebar" id="sidebar">
          <div class="brand">
            <span class="brand-mark me-2"><i class="bi bi-tools"></i></span>
            <div>
              <strong>SmartFix</strong>
              <div class="small opacity-75">Campus Maintenance</div>
            </div>
          </div>
          <nav class="nav flex-column mt-3">${navHtml}</nav>
        </aside>
        <div class="sidebar-backdrop" id="sidebarBackdrop"></div>
        <main class="main-area">
          <header class="topbar">
            <button class="btn btn-outline-secondary d-lg-none me-3" id="sidebarToggle">
              <i class="bi bi-list"></i>
            </button>
            <div class="ms-auto d-flex align-items-center gap-3">
              <div class="text-end d-none d-sm-block">
                <div class="fw-semibold">${this.escapeHtml(user ? user.name : "")}</div>
                <div class="small text-muted">${this.escapeHtml(roleLabel)}</div>
              </div>
              <button class="btn btn-outline-danger btn-sm" id="logoutButton">
                <i class="bi bi-box-arrow-right me-1"></i> Logout
              </button>
            </div>
          </header>
          <div class="page-content" id="pageContent"></div>
        </main>
      </div>
    `;

    document.getElementById("logoutButton").addEventListener("click", () => SmartFixAuth.logout());

    const sidebar = document.getElementById("sidebar");
    const backdrop = document.getElementById("sidebarBackdrop");
    document.getElementById("sidebarToggle").addEventListener("click", () => {
      sidebar.classList.add("open");
      backdrop.classList.add("show");
    });
    backdrop.addEventListener("click", () => {
      sidebar.classList.remove("open");
      backdrop.classList.remove("show");
    });
  }
};
