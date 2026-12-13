// Validering af "Opret bruger": de to adgangskoder skal være ens,
// før formularen bliver sendt til serveren.

const form = document.querySelector("#register-form");
const password = document.querySelector("#password");
const password2 = document.querySelector("#password2");
const passwordError = document.querySelector("#password-error");

form.addEventListener("submit", (event) => {
    if (password.value !== password2.value) {
        event.preventDefault();
        passwordError.classList.remove("hidden");
    }
});

password2.addEventListener("input", () => {
    passwordError.classList.add("hidden");
});
