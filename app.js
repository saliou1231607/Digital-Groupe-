const WHATSAPP_NUMBER = "221780116617";

const CATEGORY_LABELS = {
  canada: "Études au Canada",
  france: "Études en France",
  "web-mobile": "Site web / App mobile",
  logiciels: "Installation de logiciels",
  cv: "Création de CV",
};

const DEFAULT_NOTES = {
  canada:
    "Je souhaite préparer mon projet d’études au Canada et échanger sur les démarches d’accompagnement possibles.",
  france:
    "Je souhaite préparer mon projet d’études en France et échanger sur les démarches d’accompagnement possibles.",
  "web-mobile":
    "Bonjour, je souhaite présenter mon idée de site web ou d’application mobile.",
  logiciels:
    "Bonjour, j’ai besoin d’un accompagnement pour l’installation de logiciels.",
  cv: "Bonjour, je souhaite faire le point sur votre parcours et créer un CV clair.",
};

document.addEventListener("DOMContentLoaded", () => {
  initMobileNav();
  initStudyDestinationTabs();
  initContactBuilder();
});

function initMobileNav() {
  const toggle = document.getElementById("menuToggle");
  const nav = document.getElementById("primaryNav");
  if (!toggle || !nav) return;

  toggle.addEventListener("click", () => {
    const isOpen = nav.classList.toggle("open");
    toggle.setAttribute("aria-expanded", String(isOpen));
  });
}

function initStudyDestinationTabs() {
  const tabCanada = document.getElementById("tabCanada");
  const tabFrance = document.getElementById("tabFrance");
  const panelCanada = document.getElementById("panelCanada");
  const panelFrance = document.getElementById("panelFrance");

  if (!tabCanada || !tabFrance || !panelCanada || !panelFrance) return;

  function setActive(destination) {
    const isCanada = destination === "canada";
    tabCanada.classList.toggle("active", isCanada);
    tabFrance.classList.toggle("active", !isCanada);
    panelCanada.hidden = !isCanada;
    panelFrance.hidden = isCanada;
  }

  tabCanada.addEventListener("click", () => setActive("canada"));
  tabFrance.addEventListener("click", () => setActive("france"));
}

function initContactBuilder() {
  const chipsContainer = document.getElementById("contactCategoryChips");
  const nameInput = document.getElementById("contactName");
  const detailsInput = document.getElementById("contactDetails");
  const previewEl = document.getElementById("messagePreview");
  const whatsappBtn = document.getElementById("whatsappSendBtn");
  const copyBtn = document.getElementById("copyMessageBtn");
  const feedbackEl = document.getElementById("copyFeedback");

  if (!chipsContainer || !previewEl || !whatsappBtn) return;

  let selectedCategory = "canada";

  const params = new URLSearchParams(window.location.search);
  const requestedCategory = params.get("projet");
  if (requestedCategory && CATEGORY_LABELS[requestedCategory]) {
    selectedCategory = requestedCategory;
    if (detailsInput && !detailsInput.value.trim() && DEFAULT_NOTES[requestedCategory]) {
      detailsInput.value = DEFAULT_NOTES[requestedCategory];
    }
  }

  const chipButtons = chipsContainer.querySelectorAll("[data-category]");

  function syncChips() {
    chipButtons.forEach((btn) => {
      btn.classList.toggle("active", btn.dataset.category === selectedCategory);
    });
  }

  function buildMessage() {
    const lines = ["Bonjour Digitale Groupe,", ""];
    const fullName = nameInput ? nameInput.value.trim() : "";
    const details = detailsInput ? detailsInput.value.trim() : "";

    if (fullName) {
      lines.push(`Nom : ${fullName}`);
    }
    lines.push(`Projet : ${CATEGORY_LABELS[selectedCategory] || CATEGORY_LABELS.canada}`);
    lines.push("");
    if (details) {
      lines.push("Détails de mon besoin :");
      lines.push(details);
    } else {
      lines.push(
        "Je souhaite échanger avec vous concernant mon projet et connaître les prochaines étapes."
      );
    }
    return lines.join("\n");
  }

  function updatePreview() {
    const message = buildMessage();
    previewEl.textContent = message;
    whatsappBtn.href = `https://wa.me/${WHATSAPP_NUMBER}?text=${encodeURIComponent(message)}`;
  }

  chipButtons.forEach((btn) => {
    btn.addEventListener("click", () => {
      selectedCategory = btn.dataset.category;
      syncChips();
      updatePreview();
    });
  });

  if (nameInput) nameInput.addEventListener("input", updatePreview);
  if (detailsInput) detailsInput.addEventListener("input", updatePreview);

  if (copyBtn) {
    copyBtn.addEventListener("click", async () => {
      const message = buildMessage();
      try {
        await navigator.clipboard.writeText(message);
        if (feedbackEl) {
          feedbackEl.textContent = "Message copié dans le presse-papiers.";
        }
      } catch (_err) {
        if (feedbackEl) {
          feedbackEl.textContent = "Sélectionnez et copiez l’aperçu ci-dessus.";
        }
      }
    });
  }

  syncChips();
  updatePreview();
}
