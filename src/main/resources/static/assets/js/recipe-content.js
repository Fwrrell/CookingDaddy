document.addEventListener("DOMContentLoaded",function(){
const desc=document.querySelector('#recipeDesc');
const btn=document.querySelector('#toggleBtn');
// Cek apakah konten terpotong (tinggi asli > tinggi yang tampil)
if(desc.scrollHeight >desc.clientHeight){
    btn.classList.remove('d-none');
}

});

 function toggleReadMore() {
        const desc = document.getElementById("recipeDesc");
        const btn = document.getElementById("toggleBtn");

        if (desc.classList.contains("line-clamp-3")) {
            desc.classList.remove("line-clamp-3");
            btn.textContent = "Show less";
        } else {
            desc.classList.add("line-clamp-3");
            btn.textContent = "Read more";
        }
    }