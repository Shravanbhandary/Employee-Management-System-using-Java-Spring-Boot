const API = "/api/v1/employees";
const form = document.getElementById("employeeForm");
const table = document.getElementById("employeeTable");
const alertBox = document.getElementById("alertBox");
const today = new Date().toISOString().slice(0, 10);
document.getElementById("doj").max = today;

function showAlert(message, type = "success") {
    alertBox.textContent = message;
    alertBox.className = `alert alert-${type}`;
    window.scrollTo({ top: 0, behavior: "smooth" });
}
function clearAlert() { alertBox.className = "alert d-none"; }

async function request(url, options = {}) {
    const response = await fetch(url, {
        ...options,
        headers: { "Content-Type": "application/json", ...(options.headers || {}) }
    });
    if (!response.ok) {
        let message = `Request failed (${response.status})`;
        try {
            const body = await response.json();
            message = body.message || message;
        } catch (_) {}
        throw new Error(message);
    }
    if (response.status === 204) return null;
    return response.json();
}
function escapeHtml(value) {
    return String(value ?? "").replace(/[&<>"']/g, char => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
    }[char]));
}
function renderEmployees(employees) {
    if (!employees.length) {
        table.innerHTML = '<tr><td colspan="6" class="text-center text-muted">No employee records found.</td></tr>';
        return;
    }
    table.innerHTML = employees.map(emp => `
        <tr>
            <td>${emp.empNo}</td><td>${escapeHtml(emp.empName)}</td>
            <td>${escapeHtml(emp.doj)}</td><td>${escapeHtml(emp.gender)}</td>
            <td>${Number(emp.bsalary).toFixed(2)}</td>
            <td>
                <button class="btn btn-sm btn-warning me-1" onclick="editEmployee(${emp.empNo})">Edit</button>
                <button class="btn btn-sm btn-danger" onclick="deleteEmployee(${emp.empNo})">Delete</button>
            </td>
        </tr>`).join("");
}
async function loadEmployees(url = API) {
    clearAlert();
    try { renderEmployees(await request(url)); }
    catch (error) { showAlert(error.message, "danger"); }
}
function resetForm() {
    form.reset();
    document.getElementById("empNo").value = "";
    document.getElementById("formHeading").textContent = "Add Employee";
    document.getElementById("saveButton").textContent = "Save employee";
    document.getElementById("cancelEdit").hidden = true;
}
form.addEventListener("submit", async event => {
    event.preventDefault();
    const id = document.getElementById("empNo").value;
    const payload = {
        empName: document.getElementById("empName").value.trim(),
        doj: document.getElementById("doj").value,
        gender: document.getElementById("gender").value,
        bsalary: Number(document.getElementById("bsalary").value)
    };
    if (!payload.empName || !payload.doj || !payload.gender || payload.bsalary <= 0) {
        showAlert("Enter valid values in all fields. Salary must be greater than zero.", "warning");
        return;
    }
    try {
        await request(id ? `${API}/${id}` : API, {
            method: id ? "PUT" : "POST", body: JSON.stringify(payload)
        });
        showAlert(id ? "Employee updated successfully." : "Employee added successfully.");
        resetForm();
        await loadEmployees();
    } catch (error) { showAlert(error.message, "danger"); }
});
async function editEmployee(id) {
    try {
        const emp = await request(`${API}/${id}`);
        document.getElementById("empNo").value = emp.empNo;
        document.getElementById("empName").value = emp.empName;
        document.getElementById("doj").value = emp.doj;
        document.getElementById("gender").value = emp.gender;
        document.getElementById("bsalary").value = emp.bsalary;
        document.getElementById("formHeading").textContent = `Edit Employee #${id}`;
        document.getElementById("saveButton").textContent = "Update employee";
        document.getElementById("cancelEdit").hidden = false;
        window.scrollTo({ top: 0, behavior: "smooth" });
    } catch (error) { showAlert(error.message, "danger"); }
}
async function deleteEmployee(id) {
    if (!window.confirm(`Delete employee #${id}?`)) return;
    try {
        await request(`${API}/${id}`, { method: "DELETE" });
        showAlert("Employee deleted successfully.");
        await loadEmployees();
    } catch (error) { showAlert(error.message, "danger"); }
}
document.getElementById("cancelEdit").addEventListener("click", resetForm);
document.getElementById("refreshButton").addEventListener("click", () => loadEmployees());
document.getElementById("allButton").addEventListener("click", () => loadEmployees());
document.getElementById("prefixButton").addEventListener("click", () => {
    const letter = document.getElementById("prefixInput").value.trim();
    if (!letter) return showAlert("Enter a starting letter.", "warning");
    loadEmployees(`${API}/reports/prefix?letter=${encodeURIComponent(letter)}`);
});
document.getElementById("experienceButton").addEventListener("click", () => {
    const years = document.getElementById("yearsInput").value;
    if (years === "" || Number(years) < 0) return showAlert("Enter zero or more years.", "warning");
    loadEmployees(`${API}/reports/experience?years=${encodeURIComponent(years)}`);
});
document.getElementById("salaryButton").addEventListener("click", () => {
    const salary = document.getElementById("salaryInput").value;
    if (salary === "" || Number(salary) <= 0) return showAlert("Enter a minimum salary greater than zero.", "warning");
    loadEmployees(`${API}/reports/salary?minSalary=${encodeURIComponent(salary)}`);
});
loadEmployees();
