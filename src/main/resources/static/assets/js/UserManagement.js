const btnAddUser = document.getElementById("btn-add_user");
const popupInputUser = document.querySelector(".overlay");
const btnClose = document.getElementById("close-btn");

btnAddUser.addEventListener("click", () => {
    popupInputUser.classList.add("active");
});

btnClose.addEventListener("click", () => {
    popupInputUser.classList.remove("active")
})

