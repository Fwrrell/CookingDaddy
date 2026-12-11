const daftarLangkah = document.querySelector(".steps-list");
const tombolTambahLangkah = document.querySelector("#add-step");

daftarLangkah.addEventListener("click", (event) => {
  const tombolHapus = event.target.closest(".delete-button");

  if (tombolHapus) {
    tombolHapus.closest(".step-item").remove();
    updateNomorLangkah();
  }
});

function updateNomorLangkah() {
  const nomorLangkah = daftarLangkah.querySelectorAll(".step-number");
  nomorLangkah.forEach((nomor, index) => {
    nomor.textContent = index + 1;
  });
}

tombolTambahLangkah.addEventListener("click", function () {
  const row = document.createElement("div");
  row.className = "step-item";

  const nomor = document.createElement("span");
  nomor.className = "step-number";
  nomor.textContent = daftarLangkah.querySelectorAll(".step-item").length + 1;

  const input = document.createElement("input");
  input.type = "text";
  input.name = "steps";
  input.placeholder = "Masukkan langkah berikutnya";

  const tombolHapus = document.createElement("div");
  tombolHapus.className = "delete-button";
  tombolHapus.innerHTML = `
    <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-trash preview-icon">
    <path d="M10 11v6"/>
    <path d="M14 11v6"/>
    <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6"/>
    <path d="M3 6h18"/>
    <path d="M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
  </svg>
  `;

  row.appendChild(nomor);
  row.appendChild(input);
  row.appendChild(tombolHapus);
  daftarLangkah.appendChild(row);

});
