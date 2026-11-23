const SmartFixApi = {
  async request(path, options = {}) {
    const headers = new Headers(options.headers || {});

    if (options.body && !headers.has("Content-Type")) {
      headers.set("Content-Type", "application/json");
    }
    headers.set("Accept", "application/json");

    const token = SmartFixAuth.getToken();
    if (token && options.auth !== false) {
      headers.set("Authorization", `Bearer ${token}`);
    }

    let response;
    try {
      response = await fetch(`${SMARTFIX_CONFIG.baseUrl}${path}`, {
        ...options,
        headers
      });
    } catch (error) {
      throw new Error("Unable to connect to the SmartFix server.");
    }

    let data = null;
    const text = await response.text();
    if (text) {
      try {
        data = JSON.parse(text);
      } catch (error) {
        data = text;
      }
    }

    if (!response.ok) {
      if (response.status === 401) {
        SmartFixAuth.clearSession();
        const loginUrl = window.location.pathname.includes("/student/")
          || window.location.pathname.includes("/teacher/")
          || window.location.pathname.includes("/staff/")
          || window.location.pathname.includes("/admin/")
          ? "../login.html"
          : "login.html";
        window.location.replace(loginUrl);
      }

      const message = typeof data === "object" && data && data.error
        ? data.error
        : `Request failed with status ${response.status}`;

      const error = new Error(message);
      error.status = response.status;
      error.data = data;
      throw error;
    }

    return data;
  },

  get(path, auth = true) {
    return this.request(path, { method: "GET", auth });
  },

  post(path, body, auth = true) {
    return this.request(path, {
      method: "POST",
      auth,
      body: body === undefined ? undefined : JSON.stringify(body)
    });
  },

  patch(path, body, auth = true) {
    return this.request(path, {
      method: "PATCH",
      auth,
      body: body === undefined ? undefined : JSON.stringify(body)
    });
  },

  put(path, body, auth = true) {
    return this.request(path, {
      method: "PUT",
      auth,
      body: body === undefined ? undefined : JSON.stringify(body)
    });
  },

  delete(path, auth = true) {
    return this.request(path, { method: "DELETE", auth });
  }
};
