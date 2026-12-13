const bahanelement = document.querySelector('.ingredient-list');
const btnbahan = document.querySelector('#add-ingredient');
bahanelement.addEventListener("click", (event) => {
  const tombolHapus = event.target.closest(".delete-button");

  if (tombolHapus) {
    tombolHapus.closest(".ingredient-item").remove();
  }
});

btnbahan.addEventListener('click', function () {
    const row = document.createElement("div");
    row.className = 'ingredient-item';

    const inputbaru = document.createElement('input');
    inputbaru.type = 'text';
    inputbaru.name = 'ingredients';
    inputbaru.placeholder = 'Masukkan bahan lainnya';

    const btnhapus = document.createElement('div');
    btnhapus.className = 'delete-button';
    btnhapus.innerHTML = `
    <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-trash preview-icon">
    <path d="M10 11v6"/>
    <path d="M14 11v6"/>
    <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6"/>
    <path d="M3 6h18"/>
    <path d="M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
  </svg>
    `;

    row.appendChild(inputbaru);
    row.appendChild(btnhapus);
    bahanelement.appendChild(row);


});
