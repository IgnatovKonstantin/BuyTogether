let currentUser = null;
let selectedGroup = null;

function get(id) {
    return document.getElementById(id);
}

function showError(error) {
    get("message").textContent = error.message;
}

async function api(url, method = "GET", body = null) {
    const headers = {};
    if (method !== "GET") {
        const csrfResponse = await fetch("/api/auth/csrf");
        if (!csrfResponse.ok) {
            throw new Error("Не удалось получить CSRF-токен");
        }
        const csrf = await csrfResponse.json();
        headers[csrf.headerName] = csrf.token;
    }

    if (body !== null) {
        headers["Content-Type"] = "application/json";
    }
    const response = await fetch(url, {
        method: method,
        headers: headers,
        body: body === null ? null : JSON.stringify(body)
    });

    if (response.redirected) {
        window.location.href = "/login.html";
        throw new Error("Необходимо войти в аккаунт");
    }

    if (response.status === 204) {
        return null;
    }
    const data = await response.json().catch(() => null);
    if (!response.ok) {
        throw new Error(data?.message || "Ошибка выполнения операции");
    }

    return data;
}

if (get("registerForm")) {
    get("registerForm").addEventListener("submit", async function (event) {
        event.preventDefault();
        try {
            await api("/api/auth/register", "POST", {
                email: get("email").value,
                password: get("password").value,
                displayName: get("displayName").value
            });
            window.location.href = "/login.html";
        } catch (error) {
            showError(error);
        }
    });
}

async function loadCurrentUser() {
    currentUser = await api("/api/auth/me");
    get("currentUser").textContent = currentUser.displayName;
}

async function loadGroups() {
    const groups = await api("/api/groups");
    const container = get("groups");
    container.replaceChildren();
    if (groups.length === 0) {
        container.textContent = "Вы пока не состоите в группах";
        return;
    }
    for (const group of groups) {
        const button = document.createElement("button");
        button.className = "group-button";
        button.textContent = group.name;
        if (selectedGroup?.id === group.id) {
            button.classList.add("active");
        }
        button.addEventListener("click", async function () {
            try {
                await selectGroup(group);
            } catch (error) {
                showError(error);
            }
        });
        container.appendChild(button);
    }
}

async function selectGroup(group) {
    selectedGroup = group;
    get("selectedGroupName").textContent = group.name;
    get("selectedGroupDescription").textContent = group.description || "";
    get("selectedInviteCode").textContent = group.inviteCode;
    get("groupInfo").hidden = false;
    get("message").textContent = "";
    openPlanner();
    await loadGroups();
    await loadMembers();
}

async function loadMembers() {
    const group = selectedGroup;
    const url = `/api/groups/${group.id}`;
    const box = get("members");
    box.replaceChildren();
    const members = await api(url + "/members");
    if (selectedGroup !== group) return;
    const owner = group.ownerId === currentUser.id;
    const panel = document.createElement("fieldset");
    const error = document.createElement("p");
    error.className = "message";
    box.replaceChildren(panel, error);
    function action(parent, label, question, method, path, after) {
        const button = document.createElement("button");
        button.type = "button";
        button.className = method === "DELETE" ? "link danger"  : "link";
        button.textContent = label;
        parent.append(button);
        button.onclick = async () => {
            if (selectedGroup !== group || !confirm(question)) {
                return;
            }
            panel.disabled = true;
            error.textContent = "";
            try {
                await api(url + path, method);
                if (selectedGroup === group) {
                    await after();
                } else {
                    await loadGroups();
                }
            } catch (e) {
                if (selectedGroup === group) {
                    box.append(error);
                    error.textContent = e.message;
                }
            } finally {
                panel.disabled = false;
            }
        };
    }

    for (const member of members) {
        const row = document.createElement("div");
        row.className = "member";
        const name = document.createElement("span");
        name.textContent = member.displayName;
        if (member.id === group.ownerId) {
            name.textContent += " — владелец";
        }
        if (member.id === currentUser.id) {
            name.textContent += " (вы)";
        }
        row.append(name);
        panel.append(row);
        if (!owner || member.id === currentUser.id) {
            continue;
        }
        action(
            row,
            "Передать права",
            `Сделать участника ${member.displayName} владельцем группы «${group.name}»? Вы останетесь участником.`,
            "PUT",
            `/owner/${member.id}`,
            () => {
                group.ownerId = member.id;
                return selectGroup(group);
            }
        );
        action(
            row,
            "Исключить",
            `Исключить участника ${member.displayName} из группы «${group.name}»?`,
            "DELETE",
            `/members/${member.id}`,
            async () => {
                await loadMembers();
                await updateItems();
            }
        );
    }

    if (owner) {
        action(
            panel,
            "Удалить группу",
            `Удалить группу «${group.name}» для всех участников вместе со всеми мероприятиями, списками и товарами? Это действие нельзя отменить.`,
            "DELETE",
            "",
            () => location.reload()
        );
    } else {
        action(
            panel,
            "Покинуть группу",
            `Выйти из группы «${group.name}»?`,
            "DELETE",
            "/members/me",
            () => location.reload()
        );
    }
}

if (get("createGroupForm")) {
    get("createGroupForm").addEventListener("submit", async function (event) {
        event.preventDefault();
        try {
            const group = await api("/api/groups", "POST", {
                name: get("groupName").value,
                description: get("groupDescription").value
            });
            get("createGroupForm").reset();
            await selectGroup(group);
        } catch (error) {
            showError(error);
        }
    });
}

if (get("joinGroupForm")) {
    get("joinGroupForm").addEventListener("submit", async function (event) {
        event.preventDefault();
        try {
            const group = await api("/api/groups/join", "POST", {
                inviteCode: get("inviteCode").value
            });
            get("joinGroupForm").reset();
            await selectGroup(group);
        } catch (error) {
            showError(error);
        }
    });
}

async function init() {
    try {
        await loadCurrentUser();
        await loadGroups();
    } catch (error) {
        showError(error);
    }
}

if (get("groups")) {
    init();
}

async function prepareAuthForm() {
    try {
        const csrf = await api("/api/auth/csrf");
        if (get("loginForm")) {
            get("csrfToken").name = csrf.parameterName;
            get("csrfToken").value = csrf.token;
            get("loginButton").disabled = false;
            const params = new URLSearchParams(window.location.search);
            if (params.has("error")) {
                showError(new Error("Неверная почта или пароль"));
            }
        }
        if (get("logoutForm")) {
            get("logoutCsrf").name = csrf.parameterName;
            get("logoutCsrf").value = csrf.token;
            get("logoutForm").querySelector("button").disabled = false;
        }
    } catch (error) {
        showError(error);
    }
}

if (get("loginForm") || get("logoutForm")) {
    prepareAuthForm();
}
