const SmartFixAuth = {
  saveSession(loginData) {
    localStorage.setItem(SMARTFIX_CONFIG.tokenKey, loginData.token);
    localStorage.setItem(SMARTFIX_CONFIG.userKey, JSON.stringify({
      id: loginData.id,
      name: loginData.name,
      email: loginData.email,
      role: String(loginData.role || "").toUpperCase()
    }));
  },

  getToken() {
    return localStorage.getItem(SMARTFIX_CONFIG.tokenKey);
  },

  getUser() {
    const value = localStorage.getItem(SMARTFIX_CONFIG.userKey);
    if (!value) return null;

    try {
      return JSON.parse(value);
    } catch (error) {
      this.clearSession();
      return null;
    }
  },

  async login(email, password) {
    const result = await SmartFixApi.post("/api/auth/login", {
      email,
      password
    }, false);

    this.saveSession(result);
    return result;
  },

  async register(data) {
    return SmartFixApi.post("/api/auth/register", data, false);
  },

  getProfile() {
    return SmartFixApi.get("/api/profile");
  },

  updateProfileEmail(email) {
    return SmartFixApi.patch("/api/profile/email", { email });
  },

  changePassword(currentPassword, newPassword, confirmPassword) {
    return SmartFixApi.patch("/api/profile/password", {
      currentPassword,
      newPassword,
      confirmPassword
    });
  },

  clearSession() {
    localStorage.removeItem(SMARTFIX_CONFIG.tokenKey);
    localStorage.removeItem(SMARTFIX_CONFIG.userKey);
  },

  logout() {
    this.clearSession();
    window.location.href = SmartFixCommon.getRelativePath("login.html");
  },

  isAuthenticated() {
    return Boolean(this.getToken() && this.getUser());
  },

  requireAuth() {
    if (!this.isAuthenticated()) {
      window.location.replace(SmartFixCommon.getRelativePath("login.html"));
      return false;
    }
    return true;
  },

  requireRole(requiredRoles) {
    if (!this.requireAuth()) return false;

    const role = this.getUser().role;
    const allowed = Array.isArray(requiredRoles) ? requiredRoles : [requiredRoles];
    if (!allowed.includes(role)) {
      this.redirectToRoleDashboard(role);
      return false;
    }
    return true;
  },

  redirectToRoleDashboard(role) {
    const normalizedRole = String(role || "").toUpperCase();
    const dashboards = {
      STUDENT: "student/dashboard.html",
      TEACHER: "teacher/dashboard.html",
      STAFF: "staff/dashboard.html",
      ADMIN: "admin/dashboard.html"
    };

    const target = dashboards[normalizedRole] || "login.html";
    window.location.replace(SmartFixCommon.getRelativePath(target));
  }
};
