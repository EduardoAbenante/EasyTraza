function getProductesOptions() {
  const productes = window.productes || [];

  return productes
    .map(
      (p) =>
        `<option value="${p.id}">
            ${p.nomProducte}
        </option>`
    )
    .join("");
}

function openCreateModal() {
  document.getElementById("albaraForm").reset();
  document.getElementById("liniesContainer").innerHTML = "";
  addLinia();
}

function openDeleteModal(btn) {
  const id = btn.dataset.id;
  document.getElementById("confirmDeleteBtn").href =
    "/albarans-client/delete/" + id;
}

document.addEventListener("DOMContentLoaded", () => {
  document
    .getElementById("albaraForm")
    .addEventListener("submit", function (e) {
      const linies = document.querySelectorAll(".linia-item");

      if (linies.length === 0) {
        e.preventDefault();
        alert(msgMinLinies);
        return;
      }

      for (const linia of linies) {
        const quantitat = parseInt(
          linia.querySelector("input[name='quantitat']").value
        );

        if (isNaN(quantitat) || quantitat <= 0) {
          e.preventDefault();
          alert(msgQuantitatPositiva);
          return;
        }
      }
    });
});

function openEditModal(btn) {
  const id = btn.dataset.id;
  const clientId = btn.dataset.client;
  const data = btn.dataset.data;
  const linies = btn.dataset.linies ? JSON.parse(btn.dataset.linies) : [];

  document.getElementById("modalTitle").innerText = msgEditar;
  document.getElementById("albaraForm").action = "/albarans-client/update";

  let input = document.getElementById("albaraId");

  if (!input) {
    input = document.createElement("input");
    input.type = "hidden";
    input.name = "id";
    input.id = "albaraId";
    document.getElementById("albaraForm").appendChild(input);
  }

  input.value = id;

  document.querySelector("select[name='clientId']").value = clientId;
  document.querySelector("input[name='dataProduccio']").value = data;

  const container = document.getElementById("liniesContainer");
  container.innerHTML = "";

  linies.forEach((l) => {
    addLinia();

    const items = document.querySelectorAll(".linia-item");
    const current = items[items.length - 1];

    current.querySelector("select[name='producteId']").value = l.producteId;
    current.querySelector("input[name='quantitat']").value = l.quantitat;
  });
}

function resetModal() {
  const error = document.querySelector(".alert-danger");
  if (error) error.remove();

  document.getElementById("modalTitle").innerText = msgNou;
  document.getElementById("albaraForm").action = "/albarans-client/create";
  document.getElementById("albaraForm").reset();
  document.getElementById("liniesContainer").innerHTML = "";

  const hidden = document.getElementById("albaraId");
  if (hidden) hidden.remove();

  addLinia();
}

function openCloseModal(btn) {
  const id = btn.dataset.id;
  const form = document.getElementById("closeAlbaraForm");
  form.action = "/albarans-client/close/" + id;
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
      headerCell
    );
    const currentIsAscending = headerCell.classList.contains("th-sort-asc");

    sortTableByColumn(tableElement, headerIndex, !currentIsAscending);
  });
});
