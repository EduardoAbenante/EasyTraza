function openCreateModal() {
    document.getElementById("modalTitle").innerText = msgCrear;
    document.getElementById("clientForm").action = "/clients/create";

    document.getElementById("clientId").value = "";
    document.getElementById("nom").value = "";
    document.getElementById("cognom").value = "";
    document.getElementById("email").value = "";
    document.getElementById("nif").value = "";
    document.getElementById("telefon").value = "";
    document.getElementById("observacions").value = "";
}

function openEditFromButton(btn) {
    const id = btn.dataset.id;
    const nom = btn.dataset.nom;
    const cognom = btn.dataset.cognom;
    const email = btn.dataset.email;
    const nif = btn.dataset.nif;
    const telefon = btn.dataset.telefon;
    const observacions = btn.dataset.observacions;

    openEditModal(id, nom, cognom, email, nif, telefon, observacions);
}

function openEditModal(id, nom, cognom, email, nif, telefon, observacions) {
    document.getElementById("modalTitle").innerText = msgEditar;
    document.getElementById("clientForm").action = "/clients/update";

    document.getElementById("clientId").value = id;

    document.getElementById("nom").value = nom || "";
    document.getElementById("cognom").value = cognom || "";
    document.getElementById("email").value = email || "";
    document.getElementById("nif").value = nif || "";
    document.getElementById("telefon").value = telefon || "";
    document.getElementById("observacions").value = observacions || "";
}

function openDeleteModal(btn) {
    const id = btn.dataset.id;
    document.getElementById("confirmDeleteBtn").href = "/clients/delete/" + id;
}

document.addEventListener("DOMContentLoaded", () => {
    const modal = document.getElementById("clientModal");

    modal.addEventListener("hidden.bs.modal", () => {
        resetClientModal();
    });
});

function resetClientModal() {
    document.getElementById("modalTitle").innerText = msgClient;

    document.getElementById("clientForm").action = "";

    const idField = document.getElementById("clientId");

    if (document.getElementById("clientForm").action.includes("create")) {
        idField.value = "";
    }

    document.getElementById("nom").value = "";
    document.getElementById("cognom").value = "";
    document.getElementById("email").value = "";
    document.getElementById("nif").value = "";
    document.getElementById("telefon").value = "";
    document.getElementById("observacions").value = "";

    const errorBox = document.querySelector(".alert-danger");
    if (errorBox) errorBox.remove();
}

document.addEventListener("DOMContentLoaded", () => {
    const form = document.getElementById("clientForm");

    form.addEventListener("submit", (e) => {

        const nif = document.getElementById("nif").value;
        const email = document.getElementById("email").value;
        const telefon = document.getElementById("telefon").value;

        const nifRegex = /^[0-9]{8}[A-Za-z]$/;
        const telefonRegex = /^[0-9]{9}$/;

        if (!nifRegex.test(nif)) {
            alert(msgNifInvalid);
            e.preventDefault();
            return;
        }

        if (!email.includes("@")) {
            alert(msgEmailInvalid);
            e.preventDefault();
            return;
        }

        if (telefon && !telefonRegex.test(telefon)) {
            alert(msgTelefonInvalid);
            e.preventDefault();
            return;
        }
    });
});

function sortTableByColumn(table, columnIndex, asc = true) {
    const dirModifier = asc ? 1 : -1;
    const tBody = table.tBodies[0];
    const rows = Array.from(tBody.querySelectorAll("tr"));

    const sortedRows = rows.sort((a, b) => {
        const aColText = a.querySelector(`td:nth-child(${columnIndex + 1})`).textContent.trim();
        const bColText = b.querySelector(`td:nth-child(${columnIndex + 1})`).textContent.trim();

        return aColText > bColText ? (1 * dirModifier) : (-1 * dirModifier);
    });

    while (tBody.firstChild) {
        tBody.removeChild(tBody.firstChild);
    }

    tBody.append(...sortedRows);

    table.querySelectorAll("th").forEach(th => th.classList.remove("th-sort-asc", "th-sort-desc"));
    table.querySelector(`th:nth-child(${columnIndex + 1})`).classList.toggle("th-sort-asc", asc);
    table.querySelector(`th:nth-child(${columnIndex + 1})`).classList.toggle("th-sort-desc", !asc);
}

document.querySelectorAll(".table th").forEach(headerCell => {

    if (headerCell.hasAttribute("data-no-sort")) return;

    headerCell.addEventListener("click", () => {
        const tableElement = headerCell.closest("table");
        const headerIndex = Array.prototype.indexOf.call(headerCell.parentElement.children, headerCell);
        const currentIsAscending = headerCell.classList.contains("th-sort-asc");

        sortTableByColumn(tableElement, headerIndex, !currentIsAscending);
    });
});
