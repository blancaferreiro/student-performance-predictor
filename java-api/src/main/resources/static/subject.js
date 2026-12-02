
const API_URL = "/api/subjects";

const form = document.getElementById("subject-form");
const nameInput = document.getElementById("subject-name");
const difficultyInput = document.getElementById("subject-difficulty");
const subjectList = document.getElementById("subject-list");
const message = document.getElementById("message");

const formTitle = document.getElementById("form-title");
const saveButton = document.getElementById("save-button");
const cancelButton = document.getElementById("cancel-button");

const DIFFICULTY_LABELS = {
    EASY: "Fácil",
    MEDIUM: "Media",
    HARD: "Difícil"
};

let editingSubjectId = null;

form.addEventListener("submit", saveSubject);
cancelButton.addEventListener("click", cancelEdit);

loadSubjects();

// GET: obtener todas las asignaturas
async function loadSubjects() {
    try {
        const response = await fetch(API_URL);

        if (!response.ok) {
            showMessage("Could not load subjects.", true);
            return;
        }

        const subjects = await response.json();

        console.log("Asignaturas recibidas:", subjects);

        renderSubjects(subjects);

    } catch (error) {
        console.error("Error loading subjects:", error);
        showMessage("Could not load subjects.", true);
    }
}

// POST: crear asignatura
// PUT: actualizar asignatura
async function saveSubject(event) {
    event.preventDefault();

    const subject = {
        name: nameInput.value.trim(),
        difficulty: difficultyInput.value
    };

    if (!subject.name || !subject.difficulty) {
        showMessage("Name and difficulty are required.", true);
        return;
    }

    const isEditing = editingSubjectId !== null;

    const url = isEditing
        ? `${API_URL}/${editingSubjectId}`
        : API_URL;

    const method = isEditing ? "PUT" : "POST";

    console.log("Método:", method);
    console.log("URL:", url);
    console.log("Datos enviados:", subject);

    try {
        const response = await fetch(url, {
            method: method,
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(subject)
        });

        console.log("Estado de respuesta:", response.status);

        if (!response.ok) {
            await showApiError(response);
            return;
        }

        resetForm();

        showMessage(
            isEditing ? "Subject updated." : "Subject saved.",
            false
        );

        await loadSubjects();

    } catch (error) {
        console.error("Error saving subject:", error);
        showMessage("Could not save the subject.", true);
    }
}

// Mostrar las asignaturas
function renderSubjects(subjects) {
    subjectList.replaceChildren();

    if (subjects.length === 0) {
        const empty = document.createElement("p");
        empty.textContent = "No subjects yet.";
        subjectList.appendChild(empty);
        return;
    }

    for (const subject of subjects) {
        const card = document.createElement("article");
        card.className = "student-card";

        const name = document.createElement("h3");
        name.textContent = subject.name;

        const difficulty = document.createElement("p");
        difficulty.textContent =
            "Difficulty: " +
            (DIFFICULTY_LABELS[subject.difficulty] || subject.difficulty);

        const actions = document.createElement("div");
        actions.className = "form-actions";

        const editButton = document.createElement("button");
        editButton.type = "button";
        editButton.textContent = "Edit";

        editButton.addEventListener("click", () => {
            editSubject(subject);
        });

        const deleteButton = document.createElement("button");
        deleteButton.type = "button";
        deleteButton.textContent = "Delete";

        deleteButton.style.backgroundColor = "#ffffff";
        deleteButton.style.color = "#c0392b";
        deleteButton.style.border = "1px solid #e0b4b4";

        deleteButton.addEventListener("click", () => {
            deleteSubject(subject.id);
        });

        actions.appendChild(editButton);
        actions.appendChild(deleteButton);

        card.appendChild(name);
        card.appendChild(difficulty);
        card.appendChild(actions);

        subjectList.appendChild(card);
    }
}

// Preparar el formulario para editar
function editSubject(subject) {
    editingSubjectId = subject.id;

    console.log("ID de la asignatura:", subject.id);
    console.log("Asignatura completa:", subject);

    nameInput.value = subject.name;
    difficultyInput.value = subject.difficulty;

    formTitle.textContent = "Edit subject";
    saveButton.textContent = "Update subject";
    cancelButton.hidden = false;

    window.scrollTo({
        top: 0,
        behavior: "smooth"
    });

    nameInput.focus();

    showMessage("Editing subject: " + subject.name, false);
}

// DELETE: eliminar asignatura
async function deleteSubject(id) {
    const confirmed = confirm(
        "Are you sure you want to delete this subject?"
    );

    if (!confirmed) {
        return;
    }

    try {
        const response = await fetch(`${API_URL}/${id}`, {
            method: "DELETE"
        });

        if (!response.ok) {
            await showApiError(response);
            return;
        }

        if (editingSubjectId === id) {
            resetForm();
        }

        showMessage("Subject deleted.", false);

        await loadSubjects();

    } catch (error) {
        console.error("Error deleting subject:", error);
        showMessage("Could not delete the subject.", true);
    }
}

// Cancelar edición
function cancelEdit() {
    resetForm();
    showMessage("Editing cancelled.", false);
}

// Restaurar formulario
function resetForm() {
    editingSubjectId = null;

    form.reset();

    formTitle.textContent = "Add subject";
    saveButton.textContent = "Save subject";
    cancelButton.hidden = true;
}

// Mostrar errores de la API
async function showApiError(response) {
    try {
        const data = await response.json();

        console.error("Error de API:", response.status, data);

        showMessage(
            data.error || "Server error (" + response.status + ").",
            true
        );

    } catch (error) {
        showMessage("Server error (" + response.status + ").", true);
    }
}

// Mostrar mensajes
function showMessage(text, isError) {
    message.textContent = text;
    message.classList.toggle("error", isError);
}
