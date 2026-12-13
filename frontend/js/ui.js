const UI = {
  escapeHtml(value) {
    if (value === null || value === undefined) return "";
    return String(value)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  },

  safeImageUrl(url) {
    if (!url || typeof url !== "string") return "";
    const trimmed = url.trim();
    if (/^(https?:\/\/|\/|\.\.?\/)/i.test(trimmed)) {
      return trimmed;
    }
    return "";
  },

  safeImageUrl(url) {
    if (!url || typeof url !== "string") return "";
    const trimmed = url.trim();
    if (/^(https?:\/\/|\/|\.\.?\/)/i.test(trimmed)) {
      return trimmed;
    }
    return "";
  },

  renderSkeletonCards(container, count = 6) {
    if (!container) return;
    let html = "";
    for (let i = 0; i < count; i++) {
      html += `
        <div class="col-md-6 col-lg-4">
          <div class="venue-card p-3">
            <div class="skeleton mb-3" style="height: 160px;"></div>
            <div class="skeleton mb-2" style="height: 22px; width: 70%;"></div>
            <div class="skeleton mb-3" style="height: 16px; width: 45%;"></div>
            <div class="skeleton" style="height: 36px; width: 100%;"></div>
          </div>
        </div>
      `;
    }
    container.innerHTML = html;
  },

  renderEmptyState(container, title, message, onReset) {
    if (!container) return;
    container.innerHTML = `
      <div class="col-12">
        <div class="text-center p-5 bg-white border rounded-4">
          <h3 class="h5 fw-bold mb-2">${this.escapeHtml(title)}</h3>
          <p class="text-muted mb-3">${this.escapeHtml(message)}</p>
          ${onReset ? '<button type="button" class="btn btn-bbsr btn-sm" id="uiResetBtn">Reset Filters</button>' : ""}
        </div>
      </div>
    `;
    if (onReset) {
      const btn = document.getElementById("uiResetBtn");
      if (btn) btn.addEventListener("click", onReset);
    }
  },

  renderErrorState(container, message, onRetry) {
    if (!container) return;
    container.innerHTML = `
      <div class="col-12">
        <div class="alert alert-danger d-flex flex-column flex-md-row align-items-md-center justify-content-between rounded-4 p-4" role="alert">
          <div>
            <strong>Unable to load venues</strong>
            <div class="small mt-1">${this.escapeHtml(message)}</div>
          </div>
          ${onRetry ? '<button type="button" class="btn btn-outline-danger btn-sm mt-3 mt-md-0" id="uiRetryBtn">Try Again</button>' : ""}
        </div>
      </div>
    `;
    if (onRetry) {
      const btn = document.getElementById("uiRetryBtn");
      if (btn) btn.addEventListener("click", onRetry);
    }
  },

  showToast(message, variant = "dark") {
    let host = document.getElementById("bbsrToastHost");
    if (!host) {
      host = document.createElement("div");
      host.id = "bbsrToastHost";
      host.className = "toast-container position-fixed bottom-0 end-0 p-3";
      host.style.zIndex = "1080";
      document.body.appendChild(host);
    }

    const toastEl = document.createElement("div");
    toastEl.className = `toast align-items-center text-bg-${variant} border-0`;
    toastEl.setAttribute("role", "status");
    toastEl.setAttribute("aria-live", "polite");
    toastEl.innerHTML = `
      <div class="d-flex">
        <div class="toast-body">${this.escapeHtml(message)}</div>
        <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
      </div>
    `;

    host.appendChild(toastEl);
    if (window.bootstrap && window.bootstrap.Toast) {
      const toast = new window.bootstrap.Toast(toastEl, { delay: 3000 });
      toast.show();
      toastEl.addEventListener("hidden.bs.toast", () => toastEl.remove());
    }
  }
};