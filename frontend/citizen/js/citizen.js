/**
 * Government Office Queue Management System (GovQueue)
 * Citizen Portal Controller
 */

// Helper to get URL query parameters
function getQueryParam(param) {
  const urlParams = new URLSearchParams(window.location.search);
  return urlParams.get(param);
}

// -------------------------------------------------------------
// 1. APPOINTMENT BOOKING LOGIC (citizen/book.html)
// -------------------------------------------------------------
function initBookingWizard() {
  const officeSelect = document.getElementById("bookingOffice");
  const deptSelect = document.getElementById("bookingDept");
  const serviceSelect = document.getElementById("bookingService");
  const form = document.getElementById("appointmentForm");

  if (!officeSelect || !deptSelect || !serviceSelect) return;

  const offices = GovQueueStore.getOffices();

  // Populate Office dropdown
  officeSelect.innerHTML = '<option value="">-- Choose Government Office --</option>';
  offices.forEach(office => {
    const opt = document.createElement("option");
    opt.value = office.id;
    opt.textContent = office.name;
    officeSelect.appendChild(opt);
  });

  // Pre-select office if passed via URL param
  const preOffice = getQueryParam("office");
  if (preOffice) {
    officeSelect.value = preOffice;
    populateDepartments(preOffice);
  }

  // Handle Office change
  officeSelect.addEventListener("change", (e) => {
    populateDepartments(e.target.value);
  });

  // Handle Department change
  deptSelect.addEventListener("change", (e) => {
    populateServices(officeSelect.value, e.target.value);
  });

  function populateDepartments(officeId) {
    deptSelect.innerHTML = '<option value="">-- Choose Department --</option>';
    serviceSelect.innerHTML = '<option value="">-- Choose Service First --</option>';
    deptSelect.disabled = true;
    serviceSelect.disabled = true;

    if (!officeId) return;

    const office = offices.find(o => o.id === officeId);
    if (!office || !office.departments) return;

    office.departments.forEach(dept => {
      const opt = document.createElement("option");
      opt.value = dept.id;
      opt.textContent = dept.name;
      deptSelect.appendChild(opt);
    });

    deptSelect.disabled = false;
  }

  function populateServices(officeId, deptId) {
    serviceSelect.innerHTML = '<option value="">-- Choose Service --</option>';
    serviceSelect.disabled = true;

    if (!officeId || !deptId) return;

    const office = offices.find(o => o.id === officeId);
    if (!office) return;

    const dept = office.departments.find(d => d.id === deptId);
    if (!dept || !dept.services) return;

    dept.services.forEach(srv => {
      const opt = document.createElement("option");
      opt.value = srv.name;
      opt.textContent = `${srv.name} (~${srv.estMinutes} mins)`;
      serviceSelect.appendChild(opt);
    });

    serviceSelect.disabled = false;
  }

  // Form submission
  if (form) {
    form.addEventListener("submit", (e) => {
      e.preventDefault();

      const citizenName = document.getElementById("citizenName").value.trim();
      const phone = document.getElementById("citizenPhone").value.trim();
      const idNumber = document.getElementById("citizenId").value.trim();
      const officeId = officeSelect.value;
      const deptId = deptSelect.value;
      const serviceName = serviceSelect.value;
      const date = document.getElementById("bookingDate").value;
      const timeSlot = document.getElementById("bookingSlot").value;

      if (!officeId || !deptId || !serviceName || !date || !timeSlot || !citizenName || !phone) {
        showToast("Please fill in all mandatory fields.", "warning");
        return;
      }

      // Assign the primary desk for this department
      const office = offices.find(o => o.id === officeId);
      const dept = office.departments.find(d => d.id === deptId);
      const deskId = dept.desks && dept.desks.length > 0 ? dept.desks[0].id : "desk-1";

      const apt = GovQueueStore.createAppointment({
        citizenName,
        phone,
        idNumber,
        officeId,
        deptId,
        deskId,
        serviceName,
        date,
        timeSlot
      });

      // Show Confirmation Card
      displayBookingConfirmation(apt, office, dept);
    });
  }
}

function displayBookingConfirmation(apt, office, dept) {
  const wizardContainer = document.getElementById("bookingWizardContainer");
  const confirmContainer = document.getElementById("bookingSuccessContainer");

  if (wizardContainer) wizardContainer.style.display = "none";
  if (confirmContainer) {
    confirmContainer.style.display = "block";

    document.getElementById("confBookingId").textContent = apt.bookingId;
    document.getElementById("confCitizenName").textContent = apt.citizenName;
    document.getElementById("confOffice").textContent = office.name;
    document.getElementById("confDept").textContent = dept.name;
    document.getElementById("confService").textContent = apt.serviceName;
    document.getElementById("confDateSlot").textContent = `${apt.date} (${apt.timeSlot})`;
    document.getElementById("confDeskTarget").textContent = dept.desks[0].name;

    // Save in session for quick access
    sessionStorage.setItem("gov_last_booking", JSON.stringify(apt));
  }
}

// -------------------------------------------------------------
// 2. DESK QR SCANNER SIMULATION (citizen/scan.html)
// -------------------------------------------------------------
let cameraStream = null;
let cameraDetectorInterval = null;

function initDeskScanner() {
  const desks = GovQueueStore.getAllDesks();
  const deskSelect = document.getElementById("simulatedDeskSelect");
  const scanBtn = document.getElementById("executeScanBtn");
  const manualInput = document.getElementById("manualQrInput");
  const manualBtn = document.getElementById("manualQrBtn");
  const toggleCameraBtn = document.getElementById("toggleCameraBtn");
  const videoEl = document.getElementById("cameraVideo");
  const placeholderEl = document.getElementById("viewfinderPlaceholder");

  // Check if citizen scanned a real QR code URL from their phone (e.g., ?desk=GOV-TEH-DESK-01)
  const urlDesk = getQueryParam("desk") || getQueryParam("qr");
  if (urlDesk) {
    const matchedDesk = GovQueueStore.getDeskByQr(urlDesk) || GovQueueStore.getDeskById(urlDesk);
    if (matchedDesk) {
      showToast(`QR Code Scanned: ${matchedDesk.name}! Checking in...`, "success");
      setTimeout(() => {
        processDeskCheckIn(matchedDesk.id);
      }, 700);
      return;
    }
  }

  if (deskSelect) {
    deskSelect.innerHTML = '<option value="">-- Choose a Department Desk to Scan --</option>';
    desks.forEach(desk => {
      const opt = document.createElement("option");
      opt.value = desk.id;
      opt.textContent = `${desk.name} (${desk.officeName}) [QR: ${desk.qrCode}]`;
      deskSelect.appendChild(opt);
    });
  }

  // Pre-fill booking if citizen booked earlier in this session
  const lastBooking = JSON.parse(sessionStorage.getItem("gov_last_booking") || "null");
  const bookingInput = document.getElementById("bookingIdInput");
  if (lastBooking && bookingInput) {
    bookingInput.value = lastBooking.bookingId;
    verifyEnteredBooking();
  }

  // Pre-fill walk-in name if citizen is logged in
  const citizenUser = JSON.parse(sessionStorage.getItem("gov_citizen_user") || "null");
  const scanCitizenName = document.getElementById("scanCitizenName");
  if (citizenUser && scanCitizenName && !scanCitizenName.value) {
    scanCitizenName.value = citizenUser.name || "";
  }

  // Real Camera Scanner implementation using jsQR and HTML5 MediaDevices
  if (toggleCameraBtn && videoEl) {
    toggleCameraBtn.addEventListener("click", async () => {
      if (cameraStream) {
        // Stop Camera
        cameraStream.getTracks().forEach(track => track.stop());
        cameraStream = null;
        if (cameraDetectorInterval) clearInterval(cameraDetectorInterval);
        cameraDetectorInterval = null;
        videoEl.style.display = "none";
        if (placeholderEl) placeholderEl.style.display = "flex";
        toggleCameraBtn.textContent = "🎥 Start Live Device Camera Scanner";
        toggleCameraBtn.className = "btn btn-primary btn-block";
        return;
      }

      try {
        cameraStream = await navigator.mediaDevices.getUserMedia({
          video: { facingMode: "environment", width: { ideal: 640 }, height: { ideal: 480 } }
        });
        videoEl.srcObject = cameraStream;
        videoEl.setAttribute("playsinline", "true");
        await videoEl.play();
        videoEl.style.display = "block";
        if (placeholderEl) placeholderEl.style.display = "none";
        toggleCameraBtn.textContent = "⏹️ Stop Camera Scanner";
        toggleCameraBtn.className = "btn btn-danger btn-block";

        const scanCanvas = document.createElement("canvas");
        const scanCtx = scanCanvas.getContext("2d", { willReadFrequently: true });
        let barcodeDetector = null;
        if ("BarcodeDetector" in window) {
          try {
            barcodeDetector = new BarcodeDetector({ formats: ["qr_code"] });
          } catch (e) {}
        }

        cameraDetectorInterval = setInterval(async () => {
          if (!videoEl || videoEl.readyState < 2 || videoEl.videoWidth === 0) return;

          let rawVal = null;

          // 1. Try pure JavaScript jsQR (universal across all browsers)
          if (window.jsQR) {
            try {
              scanCanvas.width = videoEl.videoWidth;
              scanCanvas.height = videoEl.videoHeight;
              scanCtx.drawImage(videoEl, 0, 0, scanCanvas.width, scanCanvas.height);
              const imgData = scanCtx.getImageData(0, 0, scanCanvas.width, scanCanvas.height);
              const qrResult = jsQR(imgData.data, imgData.width, imgData.height, {
                inversionAttempts: "dontInvert"
              });
              if (qrResult && qrResult.data) {
                rawVal = qrResult.data.trim();
              }
            } catch (e) {}
          }

          // 2. Fallback to native BarcodeDetector if available
          if (!rawVal && barcodeDetector) {
            try {
              const barcodes = await barcodeDetector.detect(videoEl);
              if (barcodes && barcodes.length > 0) {
                rawVal = barcodes[0].rawValue.trim();
              }
            } catch (e) {}
          }

          if (rawVal) {
            let foundDesk = GovQueueStore.getDeskByQr(rawVal) || GovQueueStore.getDeskById(rawVal);
            if (!foundDesk && rawVal.includes("desk=")) {
              const match = rawVal.match(/desk=([^&]+)/);
              if (match) foundDesk = GovQueueStore.getDeskByQr(match[1]) || GovQueueStore.getDeskById(match[1]);
            }
            if (!foundDesk) {
              const desks = GovQueueStore.getAllDesks();
              foundDesk = desks.find(d =>
                d.qrCode.toUpperCase() === rawVal.toUpperCase() ||
                d.id.toUpperCase() === rawVal.toUpperCase() ||
                rawVal.toUpperCase().includes(d.qrCode.toUpperCase())
              );
            }

            if (foundDesk) {
              clearInterval(cameraDetectorInterval);
              cameraDetectorInterval = null;
              if (cameraStream) {
                cameraStream.getTracks().forEach(t => t.stop());
                cameraStream = null;
              }
              showToast(`✅ Counter Verified: ${foundDesk.name}!`, "success");
              processDeskCheckIn(foundDesk.id);
            }
          }
        }, 200);
      } catch (err) {
        showToast("Camera access: " + err.message + ". You can enter counter code below!", "warning");
      }
    });
  }

  // Handle simulated scan button
  if (scanBtn) {
    scanBtn.addEventListener("click", () => {
      const deskId = deskSelect.value;
      if (!deskId) {
        showToast("Please choose a department desk to simulate scanning.", "warning");
        return;
      }

      processDeskCheckIn(deskId);
    });
  }

  // Handle manual QR input
  if (manualBtn) {
    manualBtn.addEventListener("click", () => {
      const code = manualInput ? manualInput.value.trim() : "";
      if (!code) {
        showToast("Enter a desk QR code (e.g. GOV-TEH-DESK-01)", "warning");
        return;
      }

      const desk = GovQueueStore.getDeskByQr(code);
      if (!desk) {
        showToast(`QR Code "${code}" does not match any registered department desk.`, "danger");
        return;
      }

      processDeskCheckIn(desk.id);
    });
  }
}

// Toggle between online booking and walk-in
window.toggleCitizenType = function() {
  const isBooking = document.getElementById("typeBooking").checked;
  document.getElementById("bookingLookupSection").style.display = isBooking ? "block" : "none";
  document.getElementById("walkinSection").style.display = isBooking ? "none" : "block";
};

// Verify entered booking ID against store/database
window.verifyEnteredBooking = function() {
  const input = document.getElementById("bookingIdInput");
  const badge = document.getElementById("verifiedBookingBadge");
  if (!input) return;

  const id = input.value.trim().toUpperCase();
  if (!id) {
    showToast("Please enter a Booking Reference ID (e.g. BK-8942)", "warning");
    return;
  }

  const apts = GovQueueStore.getAppointments();
  const apt = apts.find(a => a.bookingId && a.bookingId.toUpperCase() === id);

  if (apt) {
    sessionStorage.setItem("gov_verified_booking", JSON.stringify(apt));
    if (badge) {
      badge.style.display = "block";
      badge.style.background = "#ecfdf5";
      badge.style.borderColor = "#6ee7b7";
      badge.style.color = "#065f46";
      badge.innerHTML = `
        <strong>✅ Verified Booking: ${apt.bookingId}</strong><br>
        <span>Applicant: <strong>${apt.citizenName}</strong> | Service: <strong>${apt.serviceName}</strong></span><br>
        <span style="font-size: 0.8rem; color: #047857;">Office: ${apt.officeId.toUpperCase()} | Slot: ${apt.timeSlot} | Current Status: <strong>${apt.status}</strong></span>
      `;
    }
    showToast(`Booking verified for ${apt.citizenName}!`, "success");
  } else {
    sessionStorage.removeItem("gov_verified_booking");
    if (badge) {
      badge.style.display = "block";
      badge.style.background = "#fef2f2";
      badge.style.borderColor = "#f87171";
      badge.style.color = "#991b1b";
      badge.innerHTML = `❌ No appointment found for reference <strong>${id}</strong>. Please check your booking ID or select Walk-in mode.`;
    }
    showToast("Booking ID not found in database.", "danger");
  }
};

function processDeskCheckIn(deskId) {
  const isBooking = document.getElementById("typeBooking") && document.getElementById("typeBooking").checked;
  const verifiedBooking = JSON.parse(sessionStorage.getItem("gov_verified_booking") || "null");
  const lastBooking = JSON.parse(sessionStorage.getItem("gov_last_booking") || "null");
  const loggedUser = JSON.parse(sessionStorage.getItem("gov_citizen_user") || "null");
  const bookingInput = document.getElementById("bookingIdInput");
  const enteredId = bookingInput ? bookingInput.value.trim().toUpperCase() : "";

  let citizenName = "";
  let serviceName = "General Counter Service";
  let aptId = null;

  if (verifiedBooking) {
    citizenName = verifiedBooking.citizenName;
    serviceName = verifiedBooking.serviceName;
    aptId = verifiedBooking.bookingId;
  } else if (lastBooking) {
    citizenName = lastBooking.citizenName;
    serviceName = lastBooking.serviceName;
    aptId = lastBooking.bookingId;
  } else if (enteredId) {
    const apt = GovQueueStore.getAppointments().find(a => a.bookingId && a.bookingId.toUpperCase() === enteredId);
    if (apt) {
      citizenName = apt.citizenName;
      serviceName = apt.serviceName;
      aptId = apt.bookingId;
    } else {
      citizenName = loggedUser ? loggedUser.name : `Applicant (${enteredId})`;
      serviceName = "Public Counter Service";
      aptId = enteredId;
    }
  } else if (loggedUser) {
    citizenName = loggedUser.name;
    serviceName = "General Counter Service";
  } else {
    const nameInput = document.getElementById("scanCitizenName");
    if (nameInput && nameInput.value.trim()) {
      citizenName = nameInput.value.trim();
    } else {
      citizenName = "Arrived Citizen";
    }
    const srvSelect = document.getElementById("scanServiceName");
    serviceName = srvSelect ? srvSelect.value : "General Counter Inquiry";
  }

  try {
    const token = GovQueueStore.generateTokenAtDesk(deskId, citizenName, serviceName, aptId);
    showToast(`QR Verified! Token ${token.tokenId} issued for ${citizenName}.`, "success");
    sessionStorage.setItem("gov_tracked_token", token.tokenId);

    // Redirect to queue live status
    setTimeout(() => {
      window.location.href = `queue.html?token=${encodeURIComponent(token.tokenId)}`;
    }, 1000);
  } catch (err) {
    showToast("Error checking in at desk: " + err.message, "danger");
  }
}

function renderDeskQrGallery() {
  const container = document.getElementById("deskQrGallery");
  if (!container) return;

  const desks = GovQueueStore.getAllDesks();
  container.innerHTML = "";

  desks.forEach(desk => {
    const card = document.createElement("div");
    card.className = "office-card";
    card.style.textAlign = "center";
    card.style.padding = "1.5rem";

    // Build URL payload so real smartphones scanning with Camera app open check-in directly!
    const directScanUrl = (window.location.origin && window.location.origin !== "null")
      ? `${window.location.origin}${window.location.pathname}?desk=${encodeURIComponent(desk.qrCode)}`
      : desk.qrCode;

    const svgQr = window.GovQR ? GovQR.generateSVG(directScanUrl, 160) : "<div>[QR Code]</div>";

    card.innerHTML = `
      <div style="font-size: 0.75rem; font-weight: 700; color: var(--gov-saffron-dark); text-transform: uppercase; margin-bottom: 0.25rem;">
        Official Desk Signboard
      </div>
      <h4 style="font-size: 1rem; margin-bottom: 0.25rem;">${desk.name}</h4>
      <div style="font-size: 0.8rem; color: var(--gov-slate-500); margin-bottom: 0.75rem;">${desk.officeName}</div>
      <div style="margin: 0 auto; display: inline-block; padding: 10px; background: white; border: 2px solid var(--gov-navy-900); border-radius: 8px; box-shadow: var(--shadow-sm);">
        ${svgQr}
      </div>
      <div style="font-family: var(--font-mono); font-size: 0.85rem; font-weight: 700; margin-top: 0.75rem; color: var(--gov-navy-900);">
        ${desk.qrCode}
      </div>
      <div style="font-size: 0.75rem; color: var(--gov-slate-500); margin-top: 0.25rem;">
        Scan counter sign or select counter
      </div>
      <button class="btn btn-outline btn-sm btn-block" style="margin-top: 0.75rem;" onclick="processDeskCheckIn('${desk.id}')">
        Check In at Counter
      </button>
    `;
    container.appendChild(card);
  });
}

// -------------------------------------------------------------
// 3. LIVE QUEUE TRACKER LOGIC (citizen/queue.html)
// -------------------------------------------------------------
let queuePollInterval = null;

function initLiveQueueTracker() {
  const tokenParam = getQueryParam("token") || sessionStorage.getItem("gov_tracked_token");
  
  if (!tokenParam) {
    const noTokenAlert = document.getElementById("noTokenAlert");
    if (noTokenAlert) noTokenAlert.style.display = "block";
    return;
  }

  // Load status immediately
  refreshQueueTracker(tokenParam);

  // Poll every 3 seconds for reactive updates when staff calls next
  if (queuePollInterval) clearInterval(queuePollInterval);
  queuePollInterval = setInterval(() => {
    refreshQueueTracker(tokenParam);
  }, 3000);
}

function refreshQueueTracker(tokenId) {
  const statusData = GovQueueStore.getTokenStatus(tokenId);
  const container = document.getElementById("tokenLiveView");
  const noTokenAlert = document.getElementById("noTokenAlert");

  if (!statusData) {
    if (container) container.style.display = "none";
    if (noTokenAlert) {
      noTokenAlert.style.display = "block";
      noTokenAlert.innerHTML = `<h4>Token Not Found</h4><p>No active token found matching <strong>${tokenId}</strong>. Please scan your department desk QR code to join the queue.</p>`;
    }
    return;
  }

  if (noTokenAlert) noTokenAlert.style.display = "none";
  if (container) container.style.display = "block";

  const { token, desk, currentServing, peopleAhead, estimatedWaitMinutes, status } = statusData;

  // Update DOM elements
  document.getElementById("liveTokenNumber").textContent = token.tokenId;
  document.getElementById("liveCitizenName").textContent = token.citizenName;
  document.getElementById("liveServiceName").textContent = token.serviceName;
  document.getElementById("liveDeskName").textContent = desk ? desk.name : "Assigned Desk";
  document.getElementById("liveOfficeName").textContent = desk ? desk.officeName : "Government Office";
  document.getElementById("liveOfficerName").textContent = desk ? desk.officerName : "Desk Officer";

  const currentServingEl = document.getElementById("liveCurrentServing");
  const peopleAheadEl = document.getElementById("livePeopleAhead");
  const estWaitEl = document.getElementById("liveEstWait");
  const statusBadge = document.getElementById("liveStatusBadge");

  if (currentServingEl) {
    currentServingEl.textContent = currentServing ? currentServing.tokenId : "None (Starting)";
  }

  if (peopleAheadEl) {
    peopleAheadEl.textContent = status === "SERVING" ? "0" : peopleAhead;
  }

  if (estWaitEl) {
    estWaitEl.textContent = status === "SERVING" ? "Now!" : `~${estimatedWaitMinutes}m`;
  }

  if (statusBadge) {
    if (status === "SERVING") {
      statusBadge.className = "token-badge-status token-badge-serving";
      statusBadge.innerHTML = `<span class="pulse-dot"></span> IT'S YOUR TURN - PROCEED TO ${desk.name.toUpperCase()}!`;
      // Play a gentle notification sound/vibrate if browser allows
      if (window.navigator && window.navigator.vibrate) {
        window.navigator.vibrate([200, 100, 200]);
      }
    } else if (status === "COMPLETED") {
      statusBadge.className = "token-badge-status";
      statusBadge.style.background = "#dcfce7";
      statusBadge.style.color = "#166534";
      statusBadge.textContent = "SERVICE COMPLETED";
    } else {
      statusBadge.className = "token-badge-status token-badge-waiting";
      statusBadge.textContent = `WAITING IN QUEUE (${peopleAhead} Ahead)`;
    }
  }
}
