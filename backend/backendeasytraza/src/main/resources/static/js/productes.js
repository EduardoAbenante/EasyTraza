function openCreateModal() {
  document.getElementById("producteModalTitle").innerText = msgCrearProducte;
  document.getElementById("producteForm").action = "/productes/create";

  document.getElementById("producteId").value = "";
  document.getElementById("nomProducte").value = "";
  document.getElementById("descripcio").value = "";
}

function openEditFromButton(btn) {
  const id = btn.dataset.id;
  const nom = btn.dataset.nom;
  const descripcio = btn.dataset.descripcio;

  openEditModal(id, nom, descripcio);
}

function openEditModal(id, nom, descripcio) {
  document.getElementById("producteModalTitle").innerText = msgEditarProducte;
  document.getElementById("producteForm").action = "/productes/update";

  document.getElementById("producteId").value = id;
  document.getElementById("nomProducte").value = nom;
  document.getElementById("descripcio").value = descripcio || "";
}

function openDeleteModal(btn) {
  const id = btn.dataset.id;
  document.getElementById("confirmDeleteBtn").href = "/productes/delete/" + id;
}

document.addEventListener("DOMContentLoaded", () => {
  const modal = document.getElementById("producteModal");

  modal.addEventListener("hidden.bs.modal", () => {
    resetProducteModal();
  });
});

function resetProducteModal() {
  document.getElementById("producteModalTitle").innerText = msgProducteTitol;
  document.getElementById("producteForm").action = "";

  document.getElementById("producteId").value = "";
  document.getElementById("nomProducte").value = "";
  document.getElementById("descripcio").value = "";

  document.getElementById("nomProducte").required = true;

  const errorBox = document.querySelector("#producteModal .alert-danger");
  if (errorBox) {
    errorBox.remove();
  }
}

function sortTableByColumn(table, columnIndex, asc = true) {
  const dirModifier = asc ? 1 : -1;
  const tBody = table.tBodies[0];
  const rows = Array.from(tBody.querySelectorAll("tr"));

  const sortedRows = rows.sort((a, b) => {
    const aColText = a.querySelector(`td:nth-child(${columnIndex + 1})`).textContent.trim();
    const bColText = b.querySelector(`td:nth-child(${columnIndex + 1})`).textContent.trim();

    const aVal = isNaN(aColText) ? aColText : parseFloat(aColText);
    const bVal = isNaN(bColText) ? bColText : parseFloat(bColText);

    return aVal > bVal ? 1 * dirModifier : -1 * dirModifier;
  });

  while (tBody.firstChild) {
    tBody.removeChild(tBody.firstChild);
  }

  tBody.append(...sortedRows);

  table.querySelectorAll("th").forEach((th) =>
    th.classList.remove("th-sort-asc", "th-sort-desc")
  );

  table
    .querySelector(`th:nth-child(${columnIndex + 1})`)
    .classList.toggle("th-sort-asc", asc);

  table
    .querySelector(`th:nth-child(${columnIndex + 1})`)
    .classList.toggle("th-sort-desc", !asc);
}

document.querySelectorAll(".table th").forEach((headerCell) => {
  if (headerCell.hasAttribute("data-no-sort")) return;

  headerCell.addEventListener("click", () => {
    const tableElement = headerCell.closest("table");
    const headerIndex = Array.prototype.indexOf.call(
      headerCell.parentElement.children,
      headerCell
    );
    const currentIsAscending = headerCell.classList.contains("th-sort-asc");

    sortTableByColumn(tableElement, headerIndex, !currentIsAscending);
  });
});
