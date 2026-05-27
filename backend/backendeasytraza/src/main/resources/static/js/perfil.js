// 🎨 Genera un color único a partir del nombre (fallback estilo Google)
function stringToColor(str) {
  let hash = 0;
  for (let i = 0; i < str.length; i++) {
    hash = str.charCodeAt(i) + ((hash << 5) - hash);
  }
  const hue = Math.abs(hash) % 360;
  return `hsl(${hue}, 70%, 50%)`;
}

// 🟤 Avatar dinámico (solo si no hay foto real)
const username = document.getElementById("usernameValue")?.value;
const fallback = document.getElementById("avatarFallback");

if (fallback && username) {
  fallback.style.backgroundColor = stringToColor(username);
  fallback.textContent = username.charAt(0).toUpperCase();
}

// 📸 Vista previa instantánea al subir foto
const fotoInput = document.getElementById("fotoInput");
const avatarReal = document.getElementById("avatarReal");

if (fotoInput) {
  fotoInput.addEventListener("change", () => {
    const file = fotoInput.files?.[0];
    if (!file) return;

    const reader = new FileReader();

    reader.onload = (e) => {
      const imgSrc = e.target.result;

      if (avatarReal) {
        // Si ya existe la imagen real, solo actualizamos
        avatarReal.src = imgSrc;
      } else if (fallback) {
        // Si no existe, creamos la imagen real y sustituimos el fallback
        const img = document.createElement("img");
        img.src = imgSrc;
        img.className = "perfil-avatar-real";
        img.id = "avatarReal";

        fallback.replaceWith(img);
      }
    };

    reader.readAsDataURL(file);
  });
}
