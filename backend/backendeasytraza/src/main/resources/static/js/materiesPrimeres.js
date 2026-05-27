function openCreateModal() {
  document.getElementById("modalTitle").innerText = msgCrearMateria;
  document.getElementById("materiaPrimerForm").action = "/materies/create";

  document.getElementById("materiaPrimerId").value = "";
  document.getElementById("nomMateriaPrimer").value = "";
}

function openEditFromButton(btn) {
  const id = btn.dataset.id;
  const nom = btn.dataset.nom;

  openEditModal(id, nom);
}

function openEditModal(id, nom) {
  document.getElementById("modalTitle").innerText = msgEditarMateria;
  document.getElementById("materiaPrimerForm").action = "/materies/update";

  document.getElementById("materiaPrimerId").value = id;
  document.getElementById("nomMateriaPrimer").value = nom;
}

function openDeleteModal(btn) {
  const id = btn.dataset.id;
  document.getElementById("confirmDeleteBtn").href = "/materies/delete/" + id;
}

document.addEventListener("DOMContentLoaded", () => {
  const modal = document.getElementById("materiaPrimerModal");

  modal.addEventListener("hidden.bs.modal", () => {
    resetMateriaPrimerModal();
  });
});

function resetMateriaPrimerModal() {
  document.getElementById("modalTitle").innerText = msgMateriaTitol;
  document.getElementById("materiaPrimerForm").action = "";

  document.getElementById("materiaPrimerId").value = "";
  document.getElementById("nomMateriaPrimer").value = "";

  document.getElementById("nomMateriaPrimer").required = true;

  const errorBox = document.querySelector("#materiaPrimerModal .alert-danger");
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
