const wrapper = document.querySelector(".carousel-wrapper");
const cards = document.querySelectorAll(".carousel-card");
const dotsContainer = document.getElementById("carouselDots");

let currentIndex = 0;
let autoSlideTimer = null;
const SLIDE_INTERVAL = 4000;
const dots = [];

function updateCarousel() {
  const total = cards.length;
  if (total === 0) return;

  const prevIndex = (currentIndex - 1 + total) % total;
  const nextIndex = (currentIndex + 1) % total;

  cards.forEach((card, index) => {
    card.classList.remove("prev", "active", "next");

    if (index === currentIndex) {
      card.classList.add("active");
    } else if (index === prevIndex) {
      card.classList.add("prev");
    } else if (index === nextIndex) {
      card.classList.add("next");
    }
  });

  dots.forEach((dot, index) => {
    dot.classList.toggle("active", index === currentIndex);
  });
}

function nextSlide() {
  currentIndex = (currentIndex + 1) % cards.length;
  updateCarousel();
}

function prevSlide() {
  currentIndex = (currentIndex - 1 + cards.length) % cards.length;
  updateCarousel();
}

function goToSlide(index) {
  currentIndex = index;
  updateCarousel();
  resetAutoSlide();
}

function startAutoSlide() {
  stopAutoSlide();
  if (cards.length > 1) {
    autoSlideTimer = setInterval(nextSlide, SLIDE_INTERVAL);
  }
}

function stopAutoSlide() {
  if (autoSlideTimer) {
    clearInterval(autoSlideTimer);
    autoSlideTimer = null;
  }
}

function resetAutoSlide() {
  stopAutoSlide();
  startAutoSlide();
}

if (wrapper && cards.length > 0) {
  cards.forEach((_, index) => {
    const dot = document.createElement("button");
    dot.type = "button";
    dot.className = "carousel-dot";
    dot.addEventListener("click", () => goToSlide(index));
    dotsContainer.appendChild(dot);
    dots.push(dot);
  });

  cards.forEach((card) => {
    card.addEventListener("click", (e) => {
      if (card.classList.contains("prev")) {
        e.preventDefault();
        prevSlide();
        resetAutoSlide();
      } else if (card.classList.contains("next")) {
        e.preventDefault();
        nextSlide();
        resetAutoSlide();
      }
    });
  });

  wrapper.addEventListener("mouseenter", stopAutoSlide);
  wrapper.addEventListener("mouseleave", startAutoSlide);

  updateCarousel();
  startAutoSlide();
}
