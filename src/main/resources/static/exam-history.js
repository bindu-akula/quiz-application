
document.addEventListener("DOMContentLoaded", async function () {

    const historyContainer = document.getElementById("examHistoryContainer");

    // Get the logged-in student's details from session storage
    const student = JSON.parse(sessionStorage.getItem("currentStudent"));

    if (!student) {
        historyContainer.textContent = "Please log in again to view your exam history.";
        return;
    }

    try {
        const response = await fetch(
            `/exam-attempts/student/${student.id}/history`
        );

        if (!response.ok) {
            throw new Error("Unable to load exam history.");
        }

        const history = await response.json();

        historyContainer.innerHTML = "";

        if (history.length === 0) {
            historyContainer.textContent = "You have not attended any exams yet.";
            return;
        }

        const table = document.createElement("table");
        table.className = "exam-history-table";

        table.innerHTML = `
            <thead>
                <tr>
                    <th>Attempt ID</th>
                    <th>Subject</th>
                    <th>Score</th>
                    <th>Percentage</th>
                    <th>Result</th>
                    <th>Status</th>
                    <th>Submitted At</th>
                </tr>
            </thead>
            <tbody></tbody>
        `;

        const tbody = table.querySelector("tbody");

        history.forEach(record => {
            const row = document.createElement("tr");

            const resultClass = record.result === "PASS" ? "pass-result" : "fail-result";

            row.innerHTML = `
                <td>${record.attemptId ?? "-"}</td>
                <td>${record.subjectName ?? "-"}</td>
                <td>${record.score ?? 0}/${record.totalQuestions ?? 0}</td>
                <td>${Number(record.percentage ?? 0).toFixed(1)}%</td>
                <td><span class="${resultClass}">${record.result ?? "-"}</span></td>
                <td>${record.status ?? "-"}</td>
                <td>${record.submittedAt ?? "-"}</td>
            `;

            tbody.appendChild(row);
        });

        historyContainer.appendChild(table);

    } catch (error) {
        console.error("Exam history error:", error);
        historyContainer.textContent = error.message;
    }

});

// Back to Student Dashboard
document.getElementById("backToDashboardBtn").addEventListener("click", function () {
    window.location.href = "/welcome.html";
});
