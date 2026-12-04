const API_URL = "/api/notifications";

const notificationList = document.getElementById("notification-list");
const message = document.getElementById("message");

loadNotifications();

async function loadNotifications() {
    try {
        const response = await fetch(API_URL);

        if (!response.ok) {
            showMessage("Could not load notifications.", true);
            return;
        }

        renderNotifications(await response.json());

    } catch (error) {
        showMessage("Could not load notifications.", true);
    }
}

function renderNotifications(notifications) {
    notificationList.replaceChildren();

    if (!notifications || notifications.length === 0) {
        const empty = document.createElement("p");
        empty.textContent = "No academic notifications yet.";
        notificationList.appendChild(empty);
        return;
    }

    notifications.forEach(notification => {
        notificationList.appendChild(createNotificationCard(notification));
    });
}

function createNotificationCard(notification) {
    const card = document.createElement("article");
    card.className = "student-card";

    const type = document.createElement("strong");
    type.textContent = formatType(notification.type);
    card.appendChild(type);

    const student = document.createElement("p");
    student.textContent = "Student: " + studentLabel(notification);
    card.appendChild(student);

    const description = document.createElement("p");
    description.textContent = notification.description || "";
    card.appendChild(description);

    const details = [];
    if (notification.subjectName) {
        details.push(notification.subjectName);
    }
    if (notification.courseName) {
        details.push(notification.courseName);
    }
    if (notification.grade != null) {
        details.push("Grade: " + notification.grade);
    }

    if (details.length > 0) {
        const meta = document.createElement("p");
        meta.textContent = details.join(" · ");
        card.appendChild(meta);
    }

    const date = document.createElement("p");
    date.textContent = "Date: " + (notification.createdAt || "");
    card.appendChild(date);

    return card;
}

function studentLabel(notification) {
    if (notification.studentName) {
        return notification.studentName;
    }
    if (notification.studentId != null) {
        return "Student " + notification.studentId;
    }
    return "Unknown";
}

function formatType(type) {
    switch (type) {
        case "ENROLLMENT_CREATED":
            return "Enrollment created";
        case "GRADE_REGISTERED":
            return "Grade registered";
        case "GRADE_UPDATED":
            return "Grade updated";
        default:
            return type || "Academic event";
    }
}

function showMessage(text, isError) {
    message.textContent = text;
    message.className = isError ? "error" : "";
}
