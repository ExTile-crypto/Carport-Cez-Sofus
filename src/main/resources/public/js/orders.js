// Søgefeltet på sælgerens ordreoversigt.
// Skjuler de rækker i tabellen, der ikke indeholder søgeteksten.

const searchInput = document.querySelector("#order-search");
const rows = document.querySelectorAll("#orders-table tbody tr");
const orderCount = document.querySelector("#order-count");

searchInput.addEventListener("input", () => {
    const search = searchInput.value.toLowerCase().trim();
    let visibleRows = 0;

    rows.forEach((row) => {
        const matches = row.textContent.toLowerCase().includes(search);

        row.classList.toggle("hidden", !matches);

        if (matches) {
            visibleRows++;
        }
    });

    orderCount.textContent = "Viser " + visibleRows + " ordrer";
});
