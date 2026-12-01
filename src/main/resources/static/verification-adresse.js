(() => {
    const lien = document.getElementById("verifier-adresse");
    const aide = document.getElementById("adresse-aide");
    const champs = ["adresse", "codePostal", "ville"].map(id => document.getElementById(id));
    if (!lien || !aide || champs.some(champ => !champ)) return;

    function actualiser() {
        const valeurs = champs.map(champ => champ.value.trim());
        if (valeurs.some(valeur => !valeur)) {
            lien.removeAttribute("href");
            lien.setAttribute("aria-disabled", "true");
            aide.textContent = "Renseignez l'adresse, le code postal et la ville pour vérifier l'adresse sur la carte.";
            return;
        }
        const url = new URL("https://www.google.com/maps/search/");
        url.searchParams.set("api", "1");
        url.searchParams.set("query", valeurs.join(" "));
        if (url.href.length > 2048) {
            lien.removeAttribute("href");
            lien.setAttribute("aria-disabled", "true");
            aide.textContent = "L'adresse saisie est trop longue pour ce lien cartographique.";
            return;
        }
        lien.href = url.href;
        lien.removeAttribute("aria-disabled");
        aide.textContent = "Au clic, l'adresse sera recherchée sur Google Maps. Vérifiez le résultat : ce lien ne certifie pas l'adresse et ne l'enregistre pas.";
    }

    champs.forEach(champ => {
        champ.addEventListener("input", actualiser);
        champ.addEventListener("change", actualiser);
    });
    lien.addEventListener("click", evenement => {
        actualiser();
        if (lien.getAttribute("aria-disabled") === "true") evenement.preventDefault();
    });
    actualiser();
})();
