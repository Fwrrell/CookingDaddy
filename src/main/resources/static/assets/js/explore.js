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

const addRecipeModal = document.getElementById("add-recipe-modal");
const openAddRecipeBtn = document.getElementById("open-add-recipe");
const closeAddRecipeBtn = document.getElementById("close-add-recipe");
const cancelAddRecipeBtn = document.getElementById("cancel-add-recipe");
const ingredientList = document.getElementById("ingredient-list");
const addIngredientBtn = document.getElementById("add-ingredient");
const stepsList = document.getElementById("steps-list");
const addStepBtn = document.getElementById("add-step");

function createRemoveButton(onRemove) {
	const btn = document.createElement("button");
	btn.type = "button";
	btn.className = "remove-row-btn pointer";
	btn.textContent = "×";
	btn.addEventListener("click", onRemove);
	return btn;
}

function updateStepNumbers() {
	stepsList.querySelectorAll(".step-number").forEach((el, index) => {
		el.textContent = String(index + 1);
	});
}

if (addRecipeModal && openAddRecipeBtn) {
	openAddRecipeBtn.addEventListener("click", () => {
		addRecipeModal.showModal();
	});

	[closeAddRecipeBtn, cancelAddRecipeBtn].forEach((btn) => {
		btn?.addEventListener("click", () => addRecipeModal.close());
	});

	addRecipeModal.addEventListener("click", (event) => {
		if (event.target === addRecipeModal) {
			addRecipeModal.close();
		}
	});

	addIngredientBtn?.addEventListener("click", () => {
		const row = document.createElement("div");
		row.className = "dynamic-row";

		const input = document.createElement("input");
		input.type = "text";
		input.name = "ingredients";
		input.placeholder = "Tambah bahan lainnya...";

		row.append(
			input,
			createRemoveButton(() => row.remove()),
		);
		ingredientList.appendChild(row);
		input.focus();
	});

	addStepBtn?.addEventListener("click", () => {
		const row = document.createElement("div");
		row.className = "dynamic-row";

		const num = document.createElement("span");
		num.className = "step-number";

		const input = document.createElement("input");
		input.type = "text";
		input.name = "steps";
		input.placeholder = "Langkah berikutnya...";

		row.append(
			num,
			input,
			createRemoveButton(() => {
				row.remove();
				updateStepNumbers();
			}),
		);
		stepsList.appendChild(row);
		updateStepNumbers();
		input.focus();
	});
}
