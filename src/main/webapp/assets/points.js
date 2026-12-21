const form = document.getElementById("point-form");
const xOptions = [...form.querySelectorAll('input[name="x"]')];
const yInput = document.getElementById("y");
const radiusInput = document.getElementById("radius");
const radiusButtons = [...form.querySelectorAll(".radius-button")];
const message = document.getElementById("message");
const canvas = document.getElementById("graph");
const ctx = canvas.getContext("2d");
const limit = Number(canvas.dataset.limit);
const center = canvas.width / 2;
const step = center / limit;
let checking = false;

for (const option of xOptions) {
  option.addEventListener("change", () => {
    // в одной проверке используется только одна координата X
    if (option.checked) {
      for (const other of xOptions) {
        if (other !== option) other.checked = false;
      }
    }
  });
}

function updateRadiusButtons() {
  for (const button of radiusButtons) {
    button.setAttribute("aria-pressed", String(button.dataset.radius === radiusInput.value));
  }
}

for (const button of radiusButtons) {
  button.addEventListener("click", () => {
    radiusInput.value = button.dataset.radius;
    message.textContent = "";
    updateRadiusButtons();
    draw();
  });
}

function hasRadius() {
  return ["1", "2", "3", "4", "5"].includes(radiusInput.value);
}

form.addEventListener("submit", (event) => {
  if (checking) {
    event.preventDefault();
    return;
  }

  let error = "";
  const y = yInput.value.trim().replace(",", ".");
  if (xOptions.filter(option => option.checked).length !== 1) {
    error = "Выберите X";
  } else if (yInput.value.length > yInput.maxLength || !/^-?[0-9]+(\.[0-9]+)?$/.test(y)) {
    error = "Введите десятичное число Y";
  // проверяем целую часть, чтобы 2.999... не округлилось до 3
  } else if (Math.abs(Number(y.split(".")[0])) >= 3) {
    error = "Y должен быть строго между -3 и 3";
  } else if (!hasRadius()) {
    error = "Выберите R";
  }

  message.textContent = error;
  if (error) {
    event.preventDefault();
  }
});

function drawArea(r) {
  const size = r * step;
  const half = size / 2;
  ctx.fillStyle = "#bba4ef";

  ctx.beginPath();
  ctx.moveTo(center - half, center);
  ctx.lineTo(center, center - half);
  ctx.lineTo(center, center);
  ctx.closePath();
  ctx.fill();

  ctx.beginPath();
  ctx.moveTo(center, center);
  ctx.arc(center, center, half, -Math.PI / 2, 0);
  ctx.closePath();
  ctx.fill();

  ctx.fillRect(center, center, size, half);
}

function drawAxes(r) {
  ctx.strokeStyle = "#333746";
  ctx.fillStyle = "#333746";
  ctx.lineWidth = 1.3;
  ctx.font = "13px Arial";

  ctx.beginPath();
  ctx.moveTo(7, center);
  ctx.lineTo(canvas.width - 7, center);
  ctx.lineTo(canvas.width - 15, center - 4);
  ctx.moveTo(canvas.width - 7, center);
  ctx.lineTo(canvas.width - 15, center + 4);
  ctx.moveTo(center, canvas.height - 7);
  ctx.lineTo(center, 7);
  ctx.lineTo(center - 4, 15);
  ctx.moveTo(center, 7);
  ctx.lineTo(center + 4, 15);
  ctx.stroke();

  ctx.fillText("x", canvas.width - 18, center - 10);
  ctx.fillText("y", center + 10, 17);

  const ticks = r ? [-r, -r / 2, r / 2, r] : [-5, -3, -1, 1, 3, 5];
  for (const tick of ticks) {
    const px = center + tick * step;
    const py = center - tick * step;
    ctx.beginPath();
    ctx.moveTo(px, center - 4);
    ctx.lineTo(px, center + 4);
    ctx.moveTo(center - 4, py);
    ctx.lineTo(center + 4, py);
    ctx.stroke();
    ctx.textAlign = "center";
    ctx.fillText(String(tick), px, center + 18);
    ctx.textAlign = "left";
    ctx.fillText(String(tick), center + 8, py - 6);
  }

  ctx.fillText("0", center + 7, center + 18);
}

function drawPoints(r) {
  for (const row of document.querySelectorAll("#history tr[data-hit]")) {
    if (Number(row.dataset.r) !== r) continue;
    const x = center + Number(row.dataset.x) * step;
    const y = center - Number(row.dataset.y) * step;
    ctx.beginPath();
    ctx.arc(x, y, 4, 0, Math.PI * 2);
    ctx.fillStyle = row.dataset.hit === "true" ? "#18864b" : "#c93849";
    ctx.fill();
    ctx.strokeStyle = "#fff";
    ctx.lineWidth = 1;
    ctx.stroke();
  }
}

function draw() {
  const r = Number(radiusInput.value);
  ctx.clearRect(0, 0, canvas.width, canvas.height);
  if (hasRadius()) drawArea(r);
  drawAxes(r);
  if (hasRadius()) drawPoints(r);
}

canvas.addEventListener("click", async (event) => {
  if (!hasRadius()) {
    message.textContent = "Невозможно определить координаты: сначала выберите R";
    return;
  }
  if (checking) return;

  // учитываем масштаб canvas на странице и направление оси Y
  const bounds = canvas.getBoundingClientRect();
  const px = (event.clientX - bounds.left) * canvas.width / bounds.width;
  const py = (event.clientY - bounds.top) * canvas.height / bounds.height;
  const x = (px - center) / step;
  const y = (center - py) / step;

  message.textContent = "";
  checking = true;
  document.getElementById("check-button").disabled = true;
  try {
    const body = new URLSearchParams({
      x: x.toFixed(6),
      y: y.toFixed(6),
      r: radiusInput.value
    });
    const response = await fetch(form.dataset.graphUrl, { method: "POST", body });
    if (!response.ok) throw new Error("Сервер отклонил проверку");

    const html = await response.text();
    const page = new DOMParser().parseFromString(html, "text/html");
    const history = page.querySelector("#history");
    if (!history) throw new Error("Сервер не вернул историю");
    document.getElementById("history").replaceWith(history);
    const last = document.getElementById("last-result");
    if (last) last.remove();
    draw();
  } catch (error) {
    message.textContent = "Не удалось проверить точку. Повторите попытку.";
  } finally {
    checking = false;
    document.getElementById("check-button").disabled = false;
  }
});

updateRadiusButtons();
draw();
