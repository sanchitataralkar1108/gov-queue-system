/**
 * Government Office Queue Management System (GovQueue)
 * Staff Operator Controller
 */

function getQueryParam(param) {
  const urlParams = new URLSearchParams(window.location.search);
  return urlParams.get(param);
}

let activeDeskId = null;
let staffRefreshInterval = null;

function initStaffDashboard() {
  // Authentication Guard: ensure staff user is logged in
  const authUser = JSON.parse(sessionStorage.getItem("gov_staff_user") || "null");
  if (!authUser) {
    alert("⚠️ Access Restricted: Please log in with authorized government staff credentials.");
    window.location.href = "index.html";
    return;
  }

  activeDeskId = getQueryParam("desk") || sessionStorage.getItem("gov_staff_desk") || "desk-1";
  sessionStorage.setItem("gov_staff_desk", activeDeskId);

  // Populate desk switcher dropdown
  const deskSelect = document.getElementById("staffDeskSwitcher");
  if (deskSelect) {
    const desks = GovQueueStore.getAllDesks();
    deskSelect.innerHTML = "";
    desks.forEach(d => {
      const opt = document.createElement("option");
      opt.value = d.id;
      opt.textContent = `${d.name} (${d.officeName})`;
      if (d.id === activeDeskId) opt.selected = true;
      deskSelect.appendChild(opt);
    });

    deskSelect.addEventListener("change", (e) => {
      activeDeskId = e.target.value;
      sessionStorage.setItem("gov_staff_desk", activeDeskId);
      window.location.href = `dashboard.html?desk=${activeDeskId}`;
    });
  }

  // Bind Staff action buttons
  const callNextBtn = document.getElementById("staffCallNextBtn");
  const completeBtn = document.getElementById("staffCompleteBtn");
  const announceBtn = document.getElementById("staffAnnounceBtn");

  if (callNextBtn) {
    callNextBtn.addEventListener("click", () => {
      handleStaffCallNext();
    });
  }

  if (completeBtn) {
    completeBtn.addEventListener("click", () => {
      handleStaffComplete();
    });
  }

  if (announceBtn) {
    announceBtn.addEventListener("click", () => {
      handleStaffAnnounce();
    });
  }

  // Initial render
  refreshStaffDesk();

  // Auto-refresh every 3 seconds to catch citizens checking in at desk via QR
  if (staffRefreshInterval) clearInterval(staffRefreshInterval);
  staffRefreshInterval = setInterval(() => {
    refreshStaffDesk();
  }, 3000);
}

function refreshStaffDesk() {
  const desk = GovQueueStore.getDeskById(activeDeskId);
  if (!desk) return;

  const queueData = GovQueueStore.getQueueForDesk(activeDeskId);

  // Update desk header
  const titleEl = document.getElementById("deskTitle");
  const officerEl = document.getElementById("deskOfficerName");
  const officeEl = document.getElementById("deskOfficeName");

  if (titleEl) titleEl.textContent = desk.name;
  if (officerEl) officerEl.textContent = `${desk.officerName} (${desk.officerDesignation})`;
  if (officeEl) officeEl.textContent = desk.officeName;

  // Render Counter Physical Signboard QR Code
  const qrFrame = document.getElementById("staffDeskQrFrame");
  const qrCodeText = document.getElementById("staffDeskQrCode");
  const signTitle = document.getElementById("deskSignTitle");
  if (signTitle) signTitle.textContent = `${desk.name} Sign`;
  if (qrCodeText) qrCodeText.textContent = desk.qrCode;
  if (qrFrame && window.GovQR) {
    qrFrame.innerHTML = GovQR.generateSVG(desk.qrCode, 130);
  }

  // Update Currently Serving Box
  const servingTokenEl = document.getElementById("servingTokenNumber");
  const servingCitizenEl = document.getElementById("servingCitizenName");
  const servingServiceEl = document.getElementById("servingServiceName");
  const servingTimeEl = document.getElementById("servingSince");

  if (queueData.serving) {
    if (servingTokenEl) servingTokenEl.textContent = queueData.serving.tokenId;
    if (servingCitizenEl) servingCitizenEl.textContent = queueData.serving.citizenName;
    if (servingServiceEl) servingServiceEl.textContent = queueData.serving.serviceName;
    if (servingTimeEl) servingTimeEl.textContent = new Date(queueData.serving.calledAt || queueData.serving.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  } else {
    if (servingTokenEl) servingTokenEl.textContent = "IDLE";
    if (servingCitizenEl) servingCitizenEl.textContent = "No citizen currently at counter";
    if (servingServiceEl) servingServiceEl.textContent = "Click 'CALL NEXT CITIZEN' to begin";
    if (servingTimeEl) servingTimeEl.textContent = "--";
  }

  // Update Counters
  const waitingCountEl = document.getElementById("deskWaitingCount");
  const completedCountEl = document.getElementById("deskCompletedCount");

  if (waitingCountEl) waitingCountEl.textContent = queueData.waiting.length;
  if (completedCountEl) completedCountEl.textContent = queueData.completed.length;

  // Render Waiting Queue Table
  const tableBody = document.getElementById("deskQueueTableBody");
  if (tableBody) {
    tableBody.innerHTML = "";

    if (queueData.waiting.length === 0) {
      tableBody.innerHTML = `<tr><td colspan="5" style="text-align: center; color: var(--gov-slate-500); padding: 2rem;">No citizens currently waiting in queue for this desk.</td></tr>`;
    } else {
      queueData.waiting.forEach((token, index) => {
        const tr = document.createElement("tr");
        tr.innerHTML = `
          <td><strong>#${index + 1}</strong></td>
          <td><span style="font-family: var(--font-mono); font-weight: 700; color: var(--gov-navy-900); font-size: 1rem;">${token.tokenId}</span></td>
          <td><strong>${token.citizenName}</strong></td>
          <td>${token.serviceName}</td>
          <td><span class="token-badge-status token-badge-waiting" style="margin: 0; padding: 0.2rem 0.6rem; font-size: 0.75rem;">WAITING</span></td>
        `;
        tableBody.appendChild(tr);
      });
    }
  }
}

function handleStaffCallNext() {
  const result = GovQueueStore.callNext(activeDeskId);
  if (result.nowServing) {
    showToast(`Called Token ${result.nowServing.tokenId} (${result.nowServing.citizenName}) to counter.`, "success");
    // Play bell chime / alert
    playAnnouncementChime();
  } else {
    showToast("Queue is clear! No citizens currently waiting.", "info");
  }
  refreshStaffDesk();
}

function handleStaffComplete() {
  const completed = GovQueueStore.completeCurrentService(activeDeskId);
  if (completed) {
    showToast(`Service completed for Token ${completed.tokenId}. Counter ready.`, "success");
  } else {
    showToast("No citizen is currently being served at this counter.", "warning");
  }
  refreshStaffDesk();
}

function handleStaffAnnounce() {
  const queueData = GovQueueStore.getQueueForDesk(activeDeskId);
  if (queueData.serving) {
    showToast(`ANNOUNCING: Token ${queueData.serving.tokenId} please report to ${activeDeskId.toUpperCase()}!`, "warning");
    playAnnouncementChime();
  } else {
    showToast("No active token to announce.", "info");
  }
}

function playAnnouncementChime() {
  try {
    const audioCtx = new (window.AudioContext || window.webkitAudioContext)();
    const osc = audioCtx.createOscillator();
    const gain = audioCtx.createGain();
    osc.type = "sine";
    osc.frequency.setValueAtTime(587.33, audioCtx.currentTime); // D5
    osc.frequency.setValueAtTime(880, audioCtx.currentTime + 0.15); // A5
    gain.gain.setValueAtTime(0.3, audioCtx.currentTime);
    gain.gain.exponentialRampToValueAtTime(0.01, audioCtx.currentTime + 0.5);
    osc.connect(gain);
    gain.connect(audioCtx.destination);
    osc.start();
    osc.stop(audioCtx.currentTime + 0.5);
  } catch (e) {
    // Audio context may require user interaction
  }
}

window.handleStaffLogout = function() {
  sessionStorage.removeItem("gov_staff_user");
  sessionStorage.removeItem("gov_staff_desk");
  window.location.href = "index.html";
};
