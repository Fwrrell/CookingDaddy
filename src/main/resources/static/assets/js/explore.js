const filterForm = document.getElementById("filter-form");
const searchInput = document.getElementById("search-input");
const categoryCheckboxes = document.querySelectorAll(
  'input[name="categoryFilters"]',
);
const selectedCountBadge = document.getElementById("selected-count");
const resetFilterBtn = document.getElementById("reset-filter");

function updateFilterUI() {
  const checkedCount = Array.from(categoryCheckboxes).filter(
    (cb) => cb.checked,
  ).length;
  const hasKeyword = searchInput.value.trim() !== "";

  selectedCountBadge.textContent = checkedCount;
  selectedCountBadge.hidden = checkedCount === 0;
  resetFilterBtn.hidden = !(hasKeyword || checkedCount > 0);
}

function hasServerFilters() {
  const params = new URLSearchParams(window.location.search);
  return (
    (params.get("titleFilter") ?? "").trim() !== "" ||
    params.getAll("categoryFilters").length > 0
  );
}

searchInput.addEventListener("input", updateFilterUI);

categoryCheckboxes.forEach((cb) => {
  cb.addEventListener("change", updateFilterUI);
});

resetFilterBtn.addEventListener("click", () => {
  searchInput.value = "";
  categoryCheckboxes.forEach((cb) => {
    cb.checked = false;
  });
  updateFilterUI();

  if (hasServerFilters()) {
    window.location.href = filterForm.getAttribute("action") || "/explore";
  }
});

updateFilterUI();

const dropdown = document.querySelector(".dropdown");

if (dropdown) {
  const trigger = dropdown.querySelector(".dropdown-trigger");
  const label = dropdown.querySelector(".dropdown-label");
  const items = dropdown.querySelectorAll(".dropdown-item");

  const setOpen = (open) => {
    dropdown.classList.toggle("open", open);
    trigger.setAttribute("aria-expanded", String(open));
  };

  trigger.addEventListener("click", () => {
    setOpen(!dropdown.classList.contains("open"));
  });

  items.forEach((item) => {
    item.addEventListener("click", () => {
      items.forEach((option) => {
        const selected = option === item;
        option.classList.toggle("active", selected);
        option.setAttribute("aria-selected", String(selected));
      });

      label.textContent = item.textContent.trim();
      setOpen(false);
      trigger.focus();
    });
  });

  document.addEventListener("click", (event) => {
    if (!dropdown.contains(event.target)) {
      setOpen(false);
    }
  });
}
