(function() {
	const passwordInput = document.getElementById("password-input");
	const eyeSVG = document.getElementById("eye");
	const eyeOffSVG = document.getElementById("eye-off");
	const passwordVisibilityBtn = document.getElementById("toggle-password");

	eyeSVG.classList.remove("hidden");
	eyeOffSVG.classList.add("hidden");

	passwordVisibilityBtn.addEventListener("click", () => {
		if (passwordInput.type === "password") {
			passwordInput.type = "text"
			eyeSVG.classList.add("hidden");
			eyeOffSVG.classList.remove("hidden");
		} else {
			passwordInput.type = "password"
			eyeSVG.classList.remove("hidden");
			eyeOffSVG.classList.add("hidden");
		}
	});

	// const modalCloseBtn = document.getElementsByClassName("btn-close")[0];
	// const modalEl = document.getElementsByClassName("modal-wrapper")[0];
	// modalCloseBtn.addEventListener("click", () => {
	// 	modalEl.classList.add("hidden");
	// });
})();
