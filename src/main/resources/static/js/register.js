// Vérifie le formulaire d'inscription pendant que l'internaute écrit.
// Le serveur revérifie tout à l'envoi : ce script est là pour le confort, pas pour la sécurité.

const form = document.querySelector('#register-form');
const button = form.querySelector('button[type=submit]');
const names = ['email', 'firstname', 'lastname', 'login', 'password', 'confirmPassword', 'langue'];

// La même règle que StrongPasswordValidator.java
const STRONG_PASSWORD = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&._-])[A-Za-z\d@$!%*?&._-]{8,}$/;

// Dernière réponse du serveur pour le login et l'email
const checked = {
    login: { value: null, available: false },
    email: { value: null, available: false }
};
const timers = {};

const input = name => form.elements[name];

// Erreurs que le navigateur peut trouver tout seul ('' = pas d'erreur)
function localError(name) {
    const value = input(name).value;
    if (value.trim() === '') return 'Ce champ est obligatoire';
    if (name === 'email' && !input(name).validity.valid) return "L'email doit être valide";
    if (name === 'login' && (value.length < 4 || value.length > 20)) {
        return 'Le login doit contenir entre 4 et 20 caractères';
    }
    if (name === 'password' && !STRONG_PASSWORD.test(value)) return 'Le mot de passe ne respecte pas la règle';
    if (name === 'confirmPassword' && value !== input('password').value) {
        return 'Les mots de passe ne correspondent pas';
    }
    return '';
}

// Ajoute l'erreur « déjà utilisé », connue seulement du serveur
function error(name) {
    const local = localError(name);
    if (local) return local;
    const check = checked[name];
    if (check && check.value === input(name).value && !check.available) {
        return name === 'login' ? 'Ce login est déjà utilisé' : 'Cet email est déjà utilisé';
    }
    return '';
}

function showError(name) {
    const message = error(name);
    const field = input(name).parentElement;
    field.querySelectorAll('.error:not([data-error])').forEach(old => old.remove());  // ancienne erreur du serveur
    field.querySelector('[data-error]').textContent = message;
    input(name).classList.toggle('is-invalid', message !== '');
}

// Le bouton s'active quand tout est bon et que le serveur a répondu
function updateButton() {
    const allValid = names.every(name => error(name) === '');
    const allChecked = Object.keys(checked).every(name => checked[name].value === input(name).value);
    button.disabled = !(allValid && allChecked);
}

// Demande au serveur si le login ou l'email est libre
async function checkAvailability(name, show) {
    const value = input(name).value;
    let available = true;   // si le serveur ne répond pas, il revérifiera à l'envoi
    try {
        const response = await fetch(form.action + '/check', {
            method: 'POST',
            body: new URLSearchParams({ [name]: value, _csrf: input('_csrf').value })
        });
        available = (await response.json()).available;
    } catch (e) {
        console.warn('Vérification impossible', e);
    }
    if (value !== input(name).value) return;   // le texte a changé entre-temps
    checked[name] = { value, available };
    if (show) showError(name);
    updateButton();
}

function onInput(name) {
    showError(name);
    if (name === 'password' && input('confirmPassword').value !== '') showError('confirmPassword');
    if (checked[name]) {
        clearTimeout(timers[name]);
        // On attend 400 ms sans frappe avant d'interroger le serveur
        if (localError(name) === '') timers[name] = setTimeout(() => checkAvailability(name, true), 400);
    }
    updateButton();
}

names.forEach(name => input(name).addEventListener('input', () => onInput(name)));

// Au chargement : champs déjà remplis après une erreur
Object.keys(checked).forEach(name => {
    if (localError(name) === '') checkAvailability(name, false);
});
updateButton();