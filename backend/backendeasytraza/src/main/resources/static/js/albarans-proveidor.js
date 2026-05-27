function openCreateModal() {
  document.getElementById("modalTitle").innerText = msgNou;
  document.getElementById("albaraForm").action = "/albarans-proveidor/create";

  document.getElementById("albaraForm").reset();
  document.getElementById("liniesContainer").innerHTML = "";

  addLinia();
}

function openDeleteModal(btn) {
  const id = btn.dataset.id;
  document.getElementById("confirmDeleteBtn").href =
    "/albarans-proveidor/delete/" + id;
}

function openEditModal(btn) {
  const id = btn.dataset.id;
  const proveidorId = btn.dataset.proveidor;
  const data = btn.dataset.data;
  const linies = btn.dataset.linies ? JSON.parse(btn.dataset.linies) : [];

  document.getElementById("modalTitle").innerText = msgEditar;
  document.getElementById("albaraForm").action = "/albarans-proveidor/update";

  let input = document.getElementById("albaraId");

  if (!input) {
    input = document.createElement("input");
    input.type = "hidden";
    input.name = "id";
    input.id = "albaraId";
    document.getElementById("albaraForm").appendChild(input);
  }

  input.value = id;

  document.querySelector("select[name='proveidorId']").value = proveidorId;
  document.querySelector("input[name='dataRecepcio']").value = data;

  const container = document.getElementById("liniesContainer");
  container.innerHTML = "";

  linies.forEach((l) => {
    addLinia();

    const items = document.querySelectorAll(".linia-item");
    const current = items[items.length - 1];

    current.querySelector("select[name='materiaPrimeraId']").value =
      l.materiaPrimeraId;

    current.querySelector("input[name='quantitat']").value = l.quantitat;
    current.querySelector("input[name='unitat']").value = l.unitat;
    current.querySelector("input[name='idLot']").value = l.idLot;

    if (l.dataCaducitat) {
      current.querySelector("input[name='dataCaducitat']").value =
        l.dataCaducitat;
    }
  });
}

function getMateriesOptions() {
  const materies = window.materies || [];

  return materies
    .map((m) => `<option value="${m.id}">${m.nomMateria}</option>`)
    .join("");
}

document.addEventListener("DOMContentLoaded", () => {
  const input = document.getElementById("ocrFileInput");
  if (input) input.addEventListener("change", uploadOCR);
});

async function uploadOCR(event) {
  const file = event.target.files[0];
  if (!file) return;

  const formData = new FormData();
  formData.append("file", file);

  try {
    const response = await fetch("/ocr/process", {
      method: "POST",
      body: formData,
    });

    if (!response.ok) throw new Error(msgOCRShort);

    const data = await response.json();
    fillCreateFormFromOCR(data);
  } catch (err) {
    console.error(err);
    alert(msgOCR);
  }

  event.target.value = "";
}

function fillCreateFormFromOCR(data) {
  openCreateModal();

  fillProveidor(data);
  fillDataRecepcio(data);
  fillLinies(data.linies || []);

  const modalElement = document.getElementById("albaraModal");
  const modal = bootstrap.Modal.getOrCreateInstance(modalElement);
  modal.show();
}

function fillProveidor(data) {
  if (!data.proveidorNom) return;

  const select = document.querySelector("select[name='proveidorId']");
  const proveidors = window.proveidors || [];

  const match = proveidors.find((p) =>
    p.nomProveidor?.toLowerCase().includes(data.proveidorNom.toLowerCase())
  );

  if (match) select.value = match.id;
}

function fillDataRecepcio(data) {
  if (!data.dataRecepcio) return;
  document.querySelector("input[name='dataRecepcio']").value =
    data.dataRecepcio;
}

function fillLinies(linies) {
  const container = document.getElementById("liniesContainer");
  container.innerHTML = "";

  linies.forEach((l) => {
    addLinia();

    const items = document.querySelectorAll(".linia-item");
    const current = items[items.length - 1];

    fillLinia(current, l);
  });
}

function fillLinia(element, linia) {
  element.querySelector("input[name='idLot']").value = linia.idLot || "";
  element.querySelector("input[name='quantitat']").value =
    linia.quantitat || "";
  element.querySelector("input[name='unitat']").value = linia.unitat || "";

  if (linia.dataCaducitat) {
    element.querySelector("input[name='dataCaducitat']").value =
      linia.dataCaducitat;
  }

  fillMateriaSelect(element, linia);
}

function fillMateriaSelect(element, linia) {
  if (!linia.materiaPrimeraNom) return;

  const select = element.querySelector("select[name='materiaPrimeraId']");
  const materies = window.materies || [];

  const match = materies.find((m) =>
    m.nomMateria.toLowerCase().includes(linia.materiaPrimeraNom.toLowerCase())
  );

  if (match) select.value = match.id;
}

function triggerOCRUpload() {
  document.getElementById("ocrFileInput").click();
}

window.triggerOCRUpload = triggerOCRUpload;

document.addEventListener("DOMContentLoaded", () => {
  const form = document.getElementById("albaraForm");

  form.addEventListener("submit", () => {
    document.querySelectorAll("input[name='unitat']").forEach((input) => {
      if (!input.value.trim()) {
        input.value = msgUnitatIndeterminada;
      }
    });
  });
});

document.addEventListener("DOMContentLoaded", () => {
  const container = document.getElementById("liniesContainer");
  const saveBtn = document.querySelector("#albaraForm button[type='submit']");

  function updateSaveButtonState() {
    const hasLines = container.querySelectorAll(".linia-item").length > 0;
    saveBtn.disabled = !hasLines;
  }

  updateSaveButtonState();

  const observer = new MutationObserver(updateSaveButtonState);
  observer.observe(container, { childList: true });
});
