let chart;

document.addEventListener("DOMContentLoaded", () => {
    const mesSelect = document.getElementById("selectMes");
    const producteSelect = document.getElementById("selectProducte");

    mesSelect.addEventListener("change", carregarDades);
    producteSelect.addEventListener("change", carregarDades);

    carregarDades(); // inicial
});

function carregarDades() {
    let mes = document.getElementById("selectMes").value;
    const producteId = document.getElementById("selectProducte").value;

    // Evitar enviar mes=""
    if (!mes) {
        const avui = new Date();
        mes = `${avui.getFullYear()}-${String(avui.getMonth() + 1).padStart(2, '0')}`;
    }

    const url = `/informes/mensual?mes=${mes}` + (producteId ? `&producteId=${producteId}` : "");

    fetch(url)
        .then(r => r.json())
        .then(dades => {
            document.getElementById("totalMes").textContent = dades.totalMes;
            dibuixarGrafica(dades);
        })
        .catch(err => console.error(msgErrorCarregar, err));
}

function dibuixarGrafica(dades) {
    const ctx = document.getElementById("grafica").getContext("2d");

    if (chart) chart.destroy();

    chart = new Chart(ctx, {
        type: "line",
        data: {
            labels: dades.dies,
            datasets: [{
                label: dades.nomProducte,
                data: dades.quantitats,
                borderColor: "#6b4423",
                backgroundColor: "rgba(139, 92, 43, 0.25)",
                tension: 0.3,
                borderWidth: 3,
                pointBackgroundColor: "#8c5a2b",
                pointRadius: 4
            }]
        },
        options: {
            responsive: true,
            plugins: {
                legend: {
                    labels: {
                        color: "#4a2f1b",
                        font: { weight: "bold" }
                    }
                }
            },
            scales: {
                x: {
                    title: {
                        display: true,
                        text: msgEixX,
                        color: "#4a2f1b",
                        font: { weight: "bold" }
                    },
                    ticks: { color: "#4a2f1b" }
                },
                y: {
                    beginAtZero: true,
                    title: {
                        display: true,
                        text: msgEixY,
                        color: "#4a2f1b",
                        font: { weight: "bold" }
                    },
                    ticks: { color: "#4a2f1b" }
                }
            }
        }
    });
}
