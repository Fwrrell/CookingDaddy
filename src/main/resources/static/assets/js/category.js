const categoryPicker = document.getElementById("categoryPicker");
const categoryToggle = document.getElementById("categoryToggle");
const categoryOptions = document.getElementById("categoryOptions");
const selectedCategories = document.getElementById("selectedCategories");
const selectedValues = new Set();

function closeDropdown() {
    categoryPicker.classList.remove("active");
    categoryToggle.setAttribute("aria-expanded", "false");
}

function selectCategory(id, selected) {
    if (selected) {
        selectedValues.add(id);
    } else {
        selectedValues.delete(id);
    }

    const option = document.getElementById("category-" + id);
    const tag = document.getElementById("category-tag-" + id);
    option.setAttribute("aria-disabled", String(selected)); // penanda dipilih untuk css
    if (selected == true) {
        tag.hidden = false; // hidden akan dihilangkan jika false 
        tag.querySelector("input").disabled = false;// disabled akan dihilangkanjika false dan input akan dikirim ke backend
    } else {
        tag.hidden = true;
        tag.querySelector("input").disabled = true;
    }

    if (selectedValues.size === 0) {//jika jumlah kategori dipilih 0
        selectedCategories.hidden = true;  //sembunyikan container kategori
    } else {
        selectedCategories.hidden = false;//tampilkan wadah kategori
    }
}

categoryToggle.addEventListener("click", () => {
    const isOpen = categoryPicker.classList.toggle("active"); // mengaktifkan dropdown
    categoryToggle.setAttribute("aria-expanded", String(isOpen)); //untuk pengaturan css 
});

categoryOptions.addEventListener("click", (event) => {
    const id = event.target.dataset.value; // memilih salah satu options
    if (id && !selectedValues.has(id)) selectCategory(id, true);
});

selectedCategories.addEventListener("click", (event) => { // remove kategori
    const button = event.target.closest("[data-remove]"); // pilih document melalui selector terdekat

    if (!button) return;

    const id = button.dataset.remove; // mengambil id dari yg sudah dipilih 

    selectCategory(id, false); // jalankan fungsi untuk menghapus
    categoryToggle.focus(); // kembali ke tombol pilih kategori
});

document.addEventListener("click", (event) => { // jika diluat container dropdown otomatis ditutup si dropdownnya
    if (!categoryPicker.contains(event.target)) closeDropdown();
});

