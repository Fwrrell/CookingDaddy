const createToast = (id, type, text) => {
	const el = document.createElement("div");
	el.id = id;
	el.classList.add("toast");
	el.classList.add(`toast-${type}`);

	const p = document.createElement("p");
	p.innerText = text;

	el.appendChild(p);

	document.body.appendChild(el);
}

const showToast = (id) => {
	const el = document.getElementById(id);
	el.classList.add("show");
	setTimeout(
		() => {
			el.classList.remove("show");
			el.remove();
		},
		6500
	)
}
