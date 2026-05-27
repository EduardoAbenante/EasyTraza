function openCreateModal() {
    document.getElementById("modalTitle").innerText = msgCrearUsuari;
    document.getElementById("userForm").action = "/usuaris/create";

    document.getElementById("userId").value = "";
    document.getElementById("nomUsuari").value = "";
    document.getElementById("esAdmin").checked = false;

    document.getElementById("email").value = "";
    document.getElementById("password").value = "";

    document.getElementById("password").required = true;
}

function openEditFromButton(btn) {
    const id = btn.dataset.id;
    const nom = btn.dataset.nom;
    const email = btn.dataset.email;
    const admin = btn.dataset.admin === "true";

    openEditModal(id, nom, admin, email);
}

function openEditModal(id, nom, esAdmin, email) {
    document.getElementById("modalTitle").innerText = msgEditarUsuari;
    document.getElementById("userForm").action = "/usuaris/update";

    document.getElementById("userId").value = id;
    document.getElementById("nomUsuari").value = nom;
    document.getElementById("esAdmin").checked = esAdmin;

    document.getElementById("email").value = email || "";

    const passwordInput = document.getElementById("password");
    passwordInput.required = false;
    passwordInput.value = "";
    passwordInput.placeholder = msgPasswordPlaceholderEditar;
}

function openDeleteModal(btn) {
    const id = btn.dataset.id;
    document.getElementById("confirmDeleteBtn").href = "/usuaris/delete/" + id;
}

document.addEventListener("DOMContentLoaded", () => {
    const passwordInput = document.getElementById("password");
    const togglePassword = document.getElementById("togglePassword");

    togglePassword.addEventListener("click", () => {
        passwordInput.type = passwordInput.type === "password" ? "text" : "password";
    });
});

document.addEventListener("DOMContentLoaded", () => {
    const modal = document.getElementById("userModal");

    modal.addEventListener("hidden.bs.modal", () => {
        resetUserModal();
    });
});

function resetUserModal() {
    document.getElementById("modalTitle").innerText = msgUsuariTitol;
    document.getElementById("userForm").action = "";

    document.getElementById("userId").value = "";
    document.getElementById("nomUsuari").value = "";
    document.getElementById("esAdmin").checked = false;
    document.getElementById("email").value = "";
    document.getElementById("password").value = "";

    const passwordInput = document.getElementById("password");
    passwordInput.required = true;
    passwordInput.placeholder = msgPasswordPlaceholderCrear;

    const errorBox = document.querySelector(".alert-danger");
    if (errorBox) errorBox.remove();
}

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
