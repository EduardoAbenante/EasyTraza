function openCreateModal() {
    document.getElementById("modalTitle").innerText = msgCrearProveidor;
    document.getElementById("proveidorForm").action = "/proveidors/create";

    document.getElementById("proveidorId").value = "";
    document.getElementById("nomProveidor").value = "";
    document.getElementById("cif").value = "";
    document.getElementById("cif").readOnly = false;
    document.getElementById("adreca").value = "";
    document.getElementById("anotacions").value = "";
}

function openEditFromButton(btn) {
    const id = btn.dataset.id;
    const nom = btn.dataset.nom;
    const cif = btn.dataset.cif;
    const adreca = btn.dataset.adreca;
    const anotacions = btn.dataset.anotacions;

    openEditModal(id, nom, cif, adreca, anotacions);
}

function openEditModal(id, nom, cif, adreca, anotacions) {
    document.getElementById("modalTitle").innerText = msgEditarProveidor;
    document.getElementById("proveidorForm").action = "/proveidors/update";

    document.getElementById("proveidorId").value = id;
    document.getElementById("nomProveidor").value = nom;
    document.getElementById("cif").value = cif;
    document.getElementById("cif").readOnly = true;
    document.getElementById("adreca").value = adreca || "";
    document.getElementById("anotacions").value =
        (anotacions === "null" || anotacions == null) ? "" : anotacions;
}

function openDeleteModal(btn) {
    const id = btn.dataset.id;
    document.getElementById("confirmDeleteBtn").href = "/proveidors/delete/" + id;
}

function resetProveidorModal() {
    document.getElementById("modalTitle").innerText = msgProveidorTitol;
    document.getElementById("proveidorForm").action = "";

    document.getElementById("proveidorId").value = "";
    document.getElementById("nomProveidor").value = "";
    document.getElementById("cif").value = "";
    document.getElementById("cif").readOnly = false;
    document.getElementById("adreca").value = "";
    document.getElementById("anotacions").value = "";

    const errorBox = document.querySelector("#proveidorModal .alert-danger");
    if (errorBox) errorBox.remove();
}

document.addEventListener("DOMContentLoaded", () => {
    const modalEl = document.getElementById("proveidorModal");

    modalEl.addEventListener("hidden.bs.modal", () => {
        resetProveidorModal();
    });
});

function sortTableByColumn(table, columnIndex, asc = true) {
    const dirModifier = asc ? 1 : -1;
    const tBody = table.tBodies[0];
    const rows = Array.from(tBody.querySelectorAll("tr"));

    const sortedRows = rows.sort((a, b) => {
        const aColText = a.querySelector(`td:nth-child(${columnIndex + 1})`).textContent.trim();
        const bColText = b.querySelector(`td:nth-child(${columnIndex + 1})`).textContent.trim();
        return aColText > bColText ? 1 * dirModifier : -1 * dirModifier;
    });

    while (tBody.firstChild) tBody.removeChild(tBody.firstChild);
    tBody.append(...sortedRows);

    table.querySelectorAll("th").forEach(th =>
        th.classList.remove("th-sort-asc", "th-sort-desc")
    );

    const header = table.querySelector(`th:nth-child(${columnIndex + 1})`);
    header.classList.toggle("th-sort-asc", asc);
    header.classList.toggle("th-sort-desc", !asc);
}

document.querySelectorAll(".table th").forEach(headerCell => {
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
