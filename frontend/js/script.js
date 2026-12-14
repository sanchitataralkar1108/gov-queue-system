/**
 * Government Office Queue Management System (GovQueue)
 * Landing Page & Shared Frontend Controller
 */

document.addEventListener("DOMContentLoaded", () => {
  // Ensure store initialized
  if (window.GovQueueStore) {
    GovQueueStore.init();
    updateLiveHeroWidget();
  }

  // Handle Token Quick Search on Homepage
  const trackForm = document.getElementById("homeTrackForm");
  if (trackForm) {
    trackForm.addEventListener("submit", (e) => {
      e.preventDefault();
      const tokenInput = document.getElementById("homeTokenInput");
      const tokenId = tokenInput ? tokenInput.value.trim().toUpperCase() : "";

      if (!tokenId) {
        showToast("Please enter a valid Token ID (e.g. REV-103)", "warning");
        return;
      }

      const status = GovQueueStore.getTokenStatus(tokenId);
      if (!status) {
        showToast(`Token "${tokenId}" was not found in the live queue.`, "danger");
        return;
      }

      // Store in session and redirect to live tracking page
      sessionStorage.setItem("gov_tracked_token", tokenId);
      window.location.href = `citizen/queue.html?token=${encodeURIComponent(tokenId)}`;
    });
  }
});

/**
 * Updates the hero section live counters dynamically from localStorage
 */
function updateLiveHeroWidget() {
  const offices = GovQueueStore.getOffices();
  const tokens = GovQueueStore.getTokens();

  const tehsildarWaitCount = tokens.filter(t => t.officeId === "tehsildar" && t.status === "WAITING").length;
  const rtoWaitCount = tokens.filter(t => t.officeId === "rto" && t.status === "WAITING").length;
  const municipalWaitCount = tokens.filter(t => t.officeId === "municipal" && t.status === "WAITING").length;

  const tehEl = document.getElementById("liveTehCount");
  const rtoEl = document.getElementById("liveRtoCount");
  const munEl = document.getElementById("liveMunCount");

  if (tehEl) tehEl.textContent = `${tehsildarWaitCount} citizens waiting`;
  if (rtoEl) rtoEl.textContent = `${rtoWaitCount} citizens waiting`;
  if (munEl) munEl.textContent = `${municipalWaitCount} citizens waiting`;
}

/**
 * Toast Notification System
 */
function showToast(message, type = "info") {
  let container = document.getElementById("toast-container");
  if (!container) {
    container = document.createElement("div");
    container.id = "toast-container";
    document.body.appendChild(container);
  }

  const toast = document.createElement("div");
  toast.className = `toast toast-${type}`;
  toast.textContent = message;

  container.appendChild(toast);

  setTimeout(() => {
    toast.style.opacity = "0";
    toast.style.transform = "translateX(100%)";
    toast.style.transition = "all 0.3s ease";
    setTimeout(() => toast.remove(), 300);
  }, 4000);
}
