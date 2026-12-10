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
})();
