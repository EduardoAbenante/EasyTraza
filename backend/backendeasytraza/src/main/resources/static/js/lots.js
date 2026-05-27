function openObrirModal(btn) {
  const id = btn.dataset.id;
  const materia = btn.dataset.materia;

  const form = document.getElementById("obrirLotForm");
  form.action = "/lots/obrir/" + id;

  const list = document.getElementById("materiesList");
  const warningBox = document.getElementById("lotWarning");

  // reset UI
  list.innerHTML = "";

  warningBox.classList.add("d-none");
  warningBox.innerHTML = "";

  // materia base
  list.innerHTML = `
    <li class="list-group-item">${materia}</li>
  `;

  fetch("/lots/preview-obre/" + id)
    .then((res) => {
        if (!res.ok) throw new Error("Error fetching preview");
        return res.json();
    })
    .then((data) => {
      if (data.hiHaLotAnterior) {
        warningBox.classList.remove("d-none");
        const textSpan = document.getElementById("lotWarningText");
        if (textSpan) {
            textSpan.innerHTML = `
              <strong>${msgAtencio}</strong><br>
              ${msgLotObertMateixaMateria}<br><br>
              <strong>${msgLotTancara}</strong> ${data.lotAnteriorIdLot}
            `;
        }
      }
    })
    .catch(err => console.error("Preview fetch error:", err));
}

function openTancarModal(btn) {
  const id = btn.dataset.id;

  const form = document.getElementById("tancarLotForm");
  form.action = "/lots/tancar/" + id;
}

/* Reset genérico */
function resetModals() {
  const materiaList = document.getElementById("materiesList");
  if (materiaList) materiaList.innerHTML = "";

  const obrirForm = document.getElementById("obrirLotForm");
  if (obrirForm) obrirForm.action = "";

  const tancarForm = document.getElementById("tancarLotForm");
  if (tancarForm) tancarForm.action = "";

  const warningBox = document.getElementById("lotWarning");
  if (warningBox) {
    warningBox.classList.add("d-none");
    const textSpan = document.getElementById("lotWarningText");
    if (textSpan) textSpan.innerHTML = "";
  }
}

document.addEventListener("DOMContentLoaded", () => {
  const modals = document.querySelectorAll(".modal");

  modals.forEach((modal) => {
    modal.addEventListener("hidden.bs.modal", () => {
      resetModals();
    });
  });
});

function openTrazabilitatModal(button) {
  const lotId = button.getAttribute("data-id");

  fetch(`/tracabilitat/lot/${lotId}`)
    .then((response) => response.text())
    .then((html) => {
      const modalContent = document.getElementById("trazaModalContent");
      modalContent.innerHTML = html;

      const table = modalContent.querySelector("table");
      const filterInput = modalContent.querySelector("#filterInput");

      if (table) {
        table.querySelectorAll("th").forEach((headerCell) => {
          if (headerCell.hasAttribute("data-no-sort")) return;

          headerCell.addEventListener("click", () => {
            const headerIndex = Array.prototype.indexOf.call(
              headerCell.parentElement.children,
              headerCell,
            );
            const currentIsAscending =
              headerCell.classList.contains("th-sort-asc");

            sortTableByColumn(table, headerIndex, !currentIsAscending);
          });
        });
      }

      if (filterInput && table) {
        filterInput.addEventListener("input", () => {
          filterTable(table, filterInput.value);
        });
      }
    })
    .catch((err) => {
      console.error("Error carregant traçabilitat:", err);
    });
}

function sortTableByColumn(table, columnIndex, asc = true) {
  const dirModifier = asc ? 1 : -1;
  const tBody = table.tBodies[0];
  const rows = Array.from(tBody.querySelectorAll("tr"));

  const sortedRows = rows.sort((a, b) => {
    const aColText = a
      .querySelector(`td:nth-child(${columnIndex + 1})`)
      .textContent.trim();
    const bColText = b
      .querySelector(`td:nth-child(${columnIndex + 1})`)
      .textContent.trim();

    const aVal = isNaN(aColText) ? aColText : parseFloat(aColText);
    const bVal = isNaN(bColText) ? bColText : parseFloat(bColText);

    return aVal > bVal ? 1 * dirModifier : -1 * dirModifier;
  });

  while (tBody.firstChild) {
    tBody.removeChild(tBody.firstChild);
  }

  tBody.append(...sortedRows);

  table
    .querySelectorAll("th")
    .forEach((th) => th.classList.remove("th-sort-asc", "th-sort-desc"));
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
      headerCell,
    );
    const currentIsAscending = headerCell.classList.contains("th-sort-asc");

    sortTableByColumn(tableElement, headerIndex, !currentIsAscending);
  });
});

function filterTable(table, filterValue) {
  const tBody = table.tBodies[0];
  const rows = Array.from(tBody.querySelectorAll("tr"));
  const filter = filterValue.toLowerCase();

  rows.forEach((row) => {
    const cells = Array.from(row.querySelectorAll("td:not([data-no-filter])"));
    const match = cells.some((td) =>
      td.textContent.toLowerCase().includes(filter),
    );
    row.style.display = match ? "" : "none";
  });
}

document.addEventListener("DOMContentLoaded", () => {
  const filterInput = document.getElementById("filterInput");

  if (filterInput) {
    filterInput.addEventListener("input", () => {
      const table = filterInput.closest(".modal").querySelector("table");
      filterTable(table, filterInput.value);
    });
  }
});

document.addEventListener("DOMContentLoaded", () => {
  const tracabilitatModal = document.getElementById("tracabilitatModal");

  if (tracabilitatModal) {
    tracabilitatModal.addEventListener("shown.bs.modal", () => {
      const filterInput = tracabilitatModal.querySelector("#filterInput");
      const table = tracabilitatModal.querySelector("table");

      if (filterInput && table) {
        filterInput.addEventListener("input", () => {
          filterTable(table, filterInput.value);
        });
      }
    });
  }
});
