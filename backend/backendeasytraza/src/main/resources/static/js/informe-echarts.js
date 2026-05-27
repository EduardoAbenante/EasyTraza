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

  // Evitar enviar mes buit
  if (!mes) {
    const avui = new Date();
    mes = `${avui.getFullYear()}-${String(avui.getMonth() + 1).padStart(2, "0")}`;
  }

  const url =
    `/informes/mensual?mes=${mes}` +
    (producteId ? `&producteId=${producteId}` : "");

  fetch(url)
    .then((r) => r.json())
    .then((dades) => {
      document.getElementById("totalMes").textContent = dades.totalMes;
      dibuixarGrafica(dades);
    })
    .catch((err) => console.error(msgErrorCarregar, err));
}

function dibuixarGrafica(dades) {
  const dom = document.getElementById("grafica");

  if (!chart) {
    chart = echarts.init(dom);
  }

  const options = {
    tooltip: {
      trigger: "axis",
    },

    xAxis: {
      type: "category",
      data: dades.dies,
      axisLabel: { color: "#4a2f1b" },
      name: msgEixX,
      nameLocation: "middle",
      nameGap: 30,
      nameTextStyle: {
        color: "#4a2f1b",
        fontWeight: "bold",
      },
    },

    yAxis: {
      type: "value",
      axisLabel: { color: "#4a2f1b" },
      name: msgEixY,
      nameLocation: "middle",
      nameGap: 45,
      nameTextStyle: {
        color: "#4a2f1b",
        fontWeight: "bold",
      },
    },

    series: [
      {
        name: dades.nomProducte,
        type: "line",
        smooth: false,
        data: dades.quantitats,
        lineStyle: {
          color: "#6b4423",
          width: 3,
        },
        itemStyle: {
          color: "#8c5a2b",
        },
        areaStyle: {
          color: "rgba(139, 92, 43, 0.15)",
        },
      },
    ],

    grid: {
      left: "5%",
      right: "5%",
      bottom: "8%",
      containLabel: true,
    },
  };

  chart.setOption(options);
}

window.addEventListener("resize", () => {
  if (chart) chart.resize();
});
