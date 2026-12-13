// Forhåndsvisning på "Design din carport".
// Bruger vælger mål -> state ændres -> render() opdaterer tegning og tal.

// Størrelsen på SVG-tegningen (viewBox) og den plads carporten må fylde
const SVG_WIDTH = 420;
const SVG_HEIGHT = 310;
const MAX_DRAWING_WIDTH = 280;
const MAX_DRAWING_HEIGHT = 210;

const widthSelect = document.querySelector("#width");
const lengthSelect = document.querySelector("#length");

const roof = document.querySelector("#roof-preview");
const lengthLine = document.querySelector("#length-line");
const widthLine = document.querySelector("#width-line");
const lengthLabel = document.querySelector("#length-label");
const widthLabel = document.querySelector("#width-label");

// State: de mål der er valgt lige nu (i cm)
let width = Number(widthSelect.value);
let length = Number(lengthSelect.value);

function render() {
    // Skalér carporten, så den altid passer ind i tegningen
    const scale = Math.min(MAX_DRAWING_WIDTH / length, MAX_DRAWING_HEIGHT / width);
    const drawingWidth = length * scale;
    const drawingHeight = width * scale;
    const x = (SVG_WIDTH - drawingWidth) / 2;
    const y = (SVG_HEIGHT - drawingHeight) / 2;

    roof.setAttribute("x", x);
    roof.setAttribute("y", y);
    roof.setAttribute("width", drawingWidth);
    roof.setAttribute("height", drawingHeight);

    lengthLine.setAttribute("x1", x);
    lengthLine.setAttribute("x2", x + drawingWidth);
    lengthLine.setAttribute("y1", y - 12);
    lengthLine.setAttribute("y2", y - 12);

    widthLine.setAttribute("x1", x - 12);
    widthLine.setAttribute("x2", x - 12);
    widthLine.setAttribute("y1", y);
    widthLine.setAttribute("y2", y + drawingHeight);

    lengthLabel.setAttribute("y", y - 22);
    lengthLabel.textContent = length + " cm";

    const labelX = x - 24;
    widthLabel.setAttribute("x", labelX);
    widthLabel.setAttribute("transform", `rotate(-90 ${labelX} 155)`);
    widthLabel.textContent = width + " cm";

    document.querySelector("#selected-width").textContent = width + " cm";
    document.querySelector("#selected-length").textContent = length + " cm";
    document.querySelector("#area").textContent =
        (width * length / 10000).toLocaleString("da-DK") + " m²";
}

widthSelect.addEventListener("change", () => {
    width = Number(widthSelect.value);
    render();
});

lengthSelect.addEventListener("change", () => {
    length = Number(lengthSelect.value);
    render();
});

render();
