document.addEventListener("DOMContentLoaded", function () {

    const loader = document.createElement("div");
    loader.id = "bloodLoader";

    loader.innerHTML = `
        <svg class="blood-drop" viewBox="0 0 100 120">
            <path class="drop-outline"
                d="M50 5
                C40 25 12 55 12 77
                C12 99 29 115 50 115
                C71 115 88 99 88 77
                C88 55 60 25 50 5 Z"/>
        </svg>

        <div class="loader-text">
            Saving Lives... Please Wait ❤️
        </div>
    `;

    document.body.appendChild(loader);

    window.showBloodLoader = function () {
        loader.classList.add("active");
    };

    window.hideBloodLoader = function () {
        loader.classList.remove("active");
    };

});