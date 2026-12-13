(function() {
	const dropdown = document.querySelector(".dropdown");
	if (dropdown) {
		const trigger = dropdown.querySelector(".dropdown-trigger");

		const setOpen = (open) => {
			dropdown.classList.toggle("open", open);
			trigger.setAttribute("aria-expanded", String(open));
		};

		trigger.addEventListener("click", () => {
			setOpen(!dropdown.classList.contains("open"));
		});

		document.addEventListener("click", (event) => {
			if (!dropdown.contains(event.target)) {
				setOpen(false);
			}
		});
	}
})();
