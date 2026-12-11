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

  document.addEventListener("keydown", (event) => {
    if (event.key === "Escape" && dropdown.classList.contains("open")) {
      setOpen(false);
      trigger.focus();
    }
  });
}
