const btnAddCategory = document.getElementById("btn-add_category");
const categoryModal = document.getElementById("category-modal");
const btnClose = document.getElementById("close-btn");

if (btnAddCategory && categoryModal) {
  btnAddCategory.addEventListener("click", () => {
    categoryModal.classList.add("active");
  });
}

if (btnClose && categoryModal) {
  btnClose.addEventListener("click", () => {
    categoryModal.classList.remove("active");
  });
}

if (categoryModal) {
  categoryModal.addEventListener("click", (event) => {
    if (event.target === categoryModal) {
      categoryModal.classList.remove("active");
    }
  });
}
