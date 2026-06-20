(function () {
    const cards = Array.from(document.querySelectorAll(".quiz-card"));
    const prevBtn = document.getElementById("prevBtn");
    const nextBtn = document.getElementById("nextBtn");
    const progressText = document.getElementById("progressText");
    const timer = document.getElementById("timer");
    const form = document.getElementById("quizForm");
    let currentIndex = 0;
    let submitted = false;

    function showCard(index) {
        currentIndex = Math.max(0, Math.min(index, cards.length - 1));
        cards.forEach((card, cardIndex) => {
            card.classList.toggle("active", cardIndex === currentIndex);
        });
        prevBtn.disabled = currentIndex === 0;
        nextBtn.disabled = currentIndex === cards.length - 1;
        progressText.textContent = `Question ${currentIndex + 1} of ${cards.length}`;
    }

    function formatTime(totalSeconds) {
        const minutes = Math.floor(totalSeconds / 60).toString().padStart(2, "0");
        const seconds = (totalSeconds % 60).toString().padStart(2, "0");
        return `${minutes}:${seconds}`;
    }

    function startTimer() {
        let remaining = Number(timer.dataset.seconds || "60");
        timer.textContent = formatTime(remaining);

        const intervalId = window.setInterval(() => {
            remaining -= 1;
            timer.textContent = formatTime(Math.max(0, remaining));
            if (remaining <= 30) {
                timer.classList.add("danger");
            }
            if (remaining <= 0) {
                window.clearInterval(intervalId);
                if (!submitted) {
                    submitted = true;
                    form.submit();
                }
            }
        }, 1000);
    }

    if (cards.length > 0) {
        prevBtn.addEventListener("click", () => showCard(currentIndex - 1));
        nextBtn.addEventListener("click", () => showCard(currentIndex + 1));
        form.addEventListener("submit", () => {
            submitted = true;
        });
        showCard(0);
        startTimer();
    }
})();
