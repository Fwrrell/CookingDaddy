const recipesData = [
  {
    id: 1,
    title: "Lorem #1",
    description:
      "Lorem ipsum, dolor sit amet consectetur adipisicing elit. Temporibus quidem ipsam natus voluptatibus dolor voluptatem culpa facilis, quam ullam, nesciunt, labore ratione expedita hic. Quae ut error neque labore inventore saepe debitis blanditiis quia quibusdam doloribus provident et voluptate, dolorem deserunt enim a! Tempora ipsam reprehenderit doloremque eos. Similique, libero!",
    categories: ["vegetarian", "breakfast"],
    duration: "xxx",
    upvotes: 24,
    downvotes: 1,
  },
  {
    id: 2,
    title: "Lorem #2",
    description:
      "Lorem ipsum, dolor sit amet consectetur adipisicing elit. Temporibus quidem ipsam natus voluptatibus dolor voluptatem culpa facilis, quam ullam, nesciunt, labore ratione expedita hic. Quae ut error neque labore inventore saepe debitis blanditiis quia quibusdam doloribus provident et voluptate, dolorem deserunt enim a! Tempora ipsam reprehenderit doloremque eos. Similique, libero!",
    categories: ["vegetarian", "breakfast"],
    duration: "xxx",
    upvotes: 24,
    downvotes: 1,
    popular: true
  },
  {
    id: 3,
    title: "Lorem #3",
    description:
      "Lorem ipsum, dolor sit amet consectetur adipisicing elit. Temporibus quidem ipsam natus voluptatibus dolor voluptatem culpa facilis, quam ullam, nesciunt, labore ratione expedita hic. Quae ut error neque labore inventore saepe debitis blanditiis quia quibusdam doloribus provident et voluptate, dolorem deserunt enim a! Tempora ipsam reprehenderit doloremque eos. Similique, libero!",
    categories: ["vegetarian", "breakfast"],
    duration: "xxx",
    upvotes: 24,
    downvotes: 1,
  },
  {
    id: 4,
    title: "Lorem #4",
    description:
      "Lorem ipsum, dolor sit amet consectetur adipisicing elit. Temporibus quidem ipsam natus voluptatibus dolor voluptatem culpa facilis, quam ullam, nesciunt, labore ratione expedita hic. Quae ut error neque labore inventore saepe debitis blanditiis quia quibusdam doloribus provident et voluptate, dolorem deserunt enim a! Tempora ipsam reprehenderit doloremque eos. Similique, libero!",
    categories: ["vegetarian", "breakfast"],
    duration: "xxx",
    upvotes: 24,
    downvotes: 1,
  },
  {
    id: 5,
    title: "Lorem #5",
    description:
      "Lorem ipsum, dolor sit amet consectetur adipisicing elit. Temporibus quidem ipsam natus voluptatibus dolor voluptatem culpa facilis, quam ullam, nesciunt, labore ratione expedita hic. Quae ut error neque labore inventore saepe debitis blanditiis quia quibusdam doloribus provident et voluptate, dolorem deserunt enim a! Tempora ipsam reprehenderit doloremque eos. Similique, libero!",
    categories: ["vegetarian", "breakfast"],
    duration: "xxx",
    upvotes: 24,
    downvotes: 1,
  },
  {
    id: 6,
    title: "Lorem #6",
    description:
      "Lorem ipsum, dolor sit amet consectetur adipisicing elit. Temporibus quidem ipsam natus voluptatibus dolor voluptatem culpa facilis, quam ullam, nesciunt, labore ratione expedita hic. Quae ut error neque labore inventore saepe debitis blanditiis quia quibusdam doloribus provident et voluptate, dolorem deserunt enim a! Tempora ipsam reprehenderit doloremque eos. Similique, libero!",
    categories: ["vegetarian", "breakfast"],
    duration: "xxx",
    upvotes: 24,
    downvotes: 1,
  },
  {
    id: 7,
    title: "Lorem #7",
    description:
      "Lorem ipsum, dolor sit amet consectetur adipisicing elit. Temporibus quidem ipsam natus voluptatibus dolor voluptatem culpa facilis, quam ullam, nesciunt, labore ratione expedita hic. Quae ut error neque labore inventore saepe debitis blanditiis quia quibusdam doloribus provident et voluptate, dolorem deserunt enim a! Tempora ipsam reprehenderit doloremque eos. Similique, libero!",
    categories: ["vegetarian", "breakfast"],
    duration: "xxx",
    upvotes: 24,
    downvotes: 1,
  },
  {
    id: 8,
    title: "Lorem #8",
    description:
      "Lorem ipsum, dolor sit amet consectetur adipisicing elit. Temporibus quidem ipsam natus voluptatibus dolor voluptatem culpa facilis, quam ullam, nesciunt, labore ratione expedita hic. Quae ut error neque labore inventore saepe debitis blanditiis quia quibusdam doloribus provident et voluptate, dolorem deserunt enim a! Tempora ipsam reprehenderit doloremque eos. Similique, libero!",
    categories: ["vegetarian", "breakfast"],
    duration: "xxx",
    upvotes: 24,
    downvotes: 1,
  },
  {
    id: 9,
    title: "Lorem #9",
    description:
      "Lorem ipsum, dolor sit amet consectetur adipisicing elit. Temporibus quidem ipsam natus voluptatibus dolor voluptatem culpa facilis, quam ullam, nesciunt, labore ratione expedita hic. Quae ut error neque labore inventore saepe debitis blanditiis quia quibusdam doloribus provident et voluptate, dolorem deserunt enim a! Tempora ipsam reprehenderit doloremque eos. Similique, libero!",
    categories: ["vegetarian", "breakfast"],
    duration: "xxx",
    upvotes: 24,
    downvotes: 1,
  },
];

const ITEMS_PER_PAGE = 6;
let currentPage = 1;

const filterForm = document.getElementById("filter-form");
const searchInput = document.getElementById("search-input");
const categoryCheckboxes = document.querySelectorAll('input[name="category"]');
const selectedCountBadge = document.getElementById("selected-count");
const resetFilterBtn = document.getElementById("reset-filter");

const highlightSections = document.getElementById("highlight-sections");
const gridTitle = document.getElementById("grid-title");
const resultCount = document.getElementById("result-content");
const recipeGrid = document.querySelector(".recipe-grid");
const emptyState = document.getElementById("empty-state");
const paginationEl = document.getElementById("pagination");

function getActiveFilters() {
  const keyword = searchInput.value.trim().toLowerCase();
  const categories = Array.from(categoryCheckboxes)
    .filter((cb) => cb.checked)
    .map((cb) => cb.value);

  return { keyword, categories };
}

function getFilteredRecipes() {
  const { keyword, categories } = getActiveFilters();

  return recipesData.filter((recipe) => {
    const matchesKeyword =
      keyword === "" ||
      recipe.title.toLowerCase().includes(keyword) ||
      recipe.description.toLowerCase().includes(keyword);

    const matchesCategories = categories.every((cat) =>
      recipe.categories.includes(cat),
    );

    return matchesKeyword && matchesCategories;
  });
}

function renderPagination(totalItems) {
  const totalPages = Math.ceil(totalItems / ITEMS_PER_PAGE);

  if (totalPages <= 1) {
    paginationEl.innerHTML = "";
    return;
  }

  let html = `
      <button type="button" class="page-btn" data-page="${currentPage - 1}" ${
        currentPage === 1 ? "disabled" : ""
      }>
        Prev
      </button>
    `;

  for (let page = 1; page <= totalPages; page++) {
    html += `
        <button type="button" class="page-btn ${
          page === currentPage ? "active" : ""
        }" data-page="${page}">
          ${page}
        </button>
      `;
  }

  html += `
      <button type="button" class="page-btn" data-page="${currentPage + 1}" ${
        currentPage === totalPages ? "disabled" : ""
      }>
        Next
      </button>
    `;

  paginationEl.innerHTML = html;
}

function renderExplore() {
  const { keyword, categories } = getActiveFilters();
  const isFiltering = keyword !== "" || categories.length > 0;

  selectedCountBadge.textContent = categories.length;
  selectedCountBadge.hidden = categories.length === 0;
  resetFilterBtn.hidden = !isFiltering;

  highlightSections.hidden = isFiltering;

  const filtered = getFilteredRecipes();
  const totalItems = filtered.length;
  const totalPages = Math.max(1, Math.ceil(totalItems / ITEMS_PER_PAGE));

  if (currentPage > totalPages) {
    currentPage = totalPages;
  }

  const start = (currentPage - 1) * ITEMS_PER_PAGE;
  const paginatedItems = filtered.slice(start, start + ITEMS_PER_PAGE);

  resultCount.textContent = `${totalItems} recipe${totalItems === 1 ? "" : "s"}`;

  if (paginatedItems.length === 0) {
    recipeGrid.innerHTML = "";
    emptyState.hidden = false;
    paginationEl.innerHTML = "";
    return;
  }

  emptyState.hidden = true;
  renderPagination(totalItems);
}

function handleFilterChange() {
  currentPage = 1;
  renderExplore();
}

filterForm.addEventListener("submit", (e) => {
  e.preventDefault();
  handleFilterChange();
});

searchInput.addEventListener("input", handleFilterChange);

categoryCheckboxes.forEach((cb) => {
  cb.addEventListener("change", handleFilterChange);
});

resetFilterBtn.addEventListener("click", () => {
  filterForm.reset();
  handleFilterChange();
});

paginationEl.addEventListener("click", (e) => {
  const btn = e.target.closest(".page-btn");
  if (!btn || btn.disabled) return;

  currentPage = Number(btn.dataset.page);
  renderExplore();

  document
    .getElementById("all-recipes-grid")
    .scrollIntoView({ behavior: "smooth", block: "start" });
});

renderExplore();
