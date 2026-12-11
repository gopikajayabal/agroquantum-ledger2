// AgroQuantum Ledger - shared front-end behaviour

document.addEventListener('DOMContentLoaded', function () {
    var toggle = document.getElementById('darkModeToggle');
    var body = document.body;

    if (localStorage.getItem('agro-dark-mode') === 'true') {
        body.classList.add('dark-mode');
    }

    if (toggle) {
        toggle.addEventListener('click', function () {
            body.classList.toggle('dark-mode');
            localStorage.setItem('agro-dark-mode', body.classList.contains('dark-mode'));
        });
    }
});

/** Validates the chain via the API and shows a toast/alert with the result. */
function validateBlockchain() {
    fetch('/api/blockchain/validate')
        .then(function (res) { return res.json(); })
        .then(function (data) {
            alert((data.valid ? '✅ ' : '⚠️ ') + data.message);
        })
        .catch(function () {
            alert('Could not reach the blockchain validation service.');
        });
}
