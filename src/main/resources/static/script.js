document.addEventListener("DOMContentLoaded", () => {
    const fileInput = document.querySelector('input[type="file"]');
    const form = document.querySelector("form");
    const submitBtn = form.querySelector('button[type="submit"]');

    // 1. Show selected PDF filename
    const fileStatus = document.createElement("p");
    fileStatus.style.cssText = "color: #6246ea; font-weight: 600; margin-top: 8px; font-size: 14px;";
    fileInput.insertAdjacentElement("afterend", fileStatus);

    fileInput.addEventListener("change", () => {
        if (fileInput.files.length > 0) {
            const file = fileInput.files[0];
            const sizeKB = (file.size / 1024).toFixed(1);
            fileStatus.textContent = `Selected: ${file.name} (${sizeKB} KB)`;
        } else {
            fileStatus.textContent = "";
        }
    });

    // 2. Create a hidden Results Card below the form
    const resultBox = document.createElement("div");
    resultBox.id = "results-card";
    resultBox.style.cssText = `
        display: none;
        margin-top: 28px;
        padding: 24px;
        background: #f8f7ff;
        border: 1px solid #ddd6fe;
        border-radius: 12px;
        text-align: left;
    `;
    form.insertAdjacentElement("afterend", resultBox);

    // 3. Handle form submit with a simulated AI preview
    form.addEventListener("submit", (e) => {
        e.preventDefault(); // Stops page reload while testing frontend

        submitBtn.disabled = true;
        submitBtn.textContent = "Analyzing Resume with AI...";

        setTimeout(() => {
            submitBtn.disabled = false;
            submitBtn.textContent = "Analyze Resume";

            resultBox.style.display = "block";
            resultBox.innerHTML = `
                <h3 style="color: #6246ea; margin-bottom: 10px;">ATS Match Score: 78%</h3>
                <p style="margin-bottom: 10px;"><strong>Missing Keywords:</strong> Spring Boot, REST APIs, Docker, SQL</p>
                <p><strong>AI Suggestion:</strong> Add measurable metrics (e.g., "Improved API response time by 30%") to your project bullet points.</p>
            `;
            resultBox.scrollIntoView({ behavior: "smooth" });
        }, 1200);
    });
});