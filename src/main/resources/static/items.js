const units = {
    PIECE: "шт.",
    KG: "кг",
    GRAM: "г",
    LITER: "л",
    MILLILITER: "мл",
    PACK: "уп.",
    BOTTLE: "бут.",
    METER: "м",
    OTHER: "другое"
};

for (const [value, label] of Object.entries(units)) {
    get("itemUnit").add(new Option(label, value));
}

let itemPage = null;

function openItems() {
    get("itemBox").hidden = !selectedList;
    itemPage = null;

    if (!selectedList) return;
    itemPage = {
        list: selectedList,
        url: `/api/lists/${selectedList.id}/items`,
        members: [],
        editing: null
    };
    get("itemBox").disabled = false;
    get("itemError").textContent = "";
    get("itemLoadError").textContent = "";
    get("items").textContent = "Загрузка…";
    resetItemForm();
    updateItems();
}

function isCurrentPage(page) {
    return page === itemPage && page.list === selectedList;
}

async function updateItems() {
    const page = itemPage;
    if (!page || !isCurrentPage(page) ||
        page.request || page.saving) {
        return;
    }
    const request = Symbol();
    page.request = request;
    try {
        const [items, members] = await Promise.all([
            api(page.url),
            api(`/api/groups/${selectedGroup.id}/members`)
        ]);
        if (!isCurrentPage(page) ||
            request !== page.request) {
            return;
        }
        get("itemLoadError").textContent = "";
        const snapshot = JSON.stringify([items, members]);
        if (snapshot === page.snapshot) return;
        page.snapshot = snapshot;
        page.members = members;
        get("items").replaceChildren();
        if (!items.length) {
            get("items").textContent = "Товаров пока нет";
        }
        for (const item of items) {
            showItem(item);
        }
    } catch (error) {
        if (isCurrentPage(page) &&
            request === page.request) {
            get("itemLoadError").textContent = error.message;
            if (!page.snapshot) {
                get("items").textContent = "";
            }
        }
    } finally {
        if (request === page.request) {
            page.request = null;
        }
    }
}

function resetItemForm() {
    itemPage.editing = null;
    get("itemForm").reset();
    get("saveItem").textContent = "Добавить";
    get("cancelItem").hidden = true;
}

function editItem(item) {
    itemPage.editing = item;
    get("itemName").value = item.name;
    get("itemQuantity").value = item.quantity;
    get("itemUnit").value = item.unit;
    get("itemComment").value = item.comment || "";
    get("saveItem").textContent = "Сохранить";
    get("cancelItem").hidden = false;
    get("itemName").focus();
}

get("cancelItem").onclick = resetItemForm;
async function saveItem(path, method, body = null, clearForm = false) {
    const page = itemPage;
    if (!page || !isCurrentPage(page) || page.saving) {
        return;
    }
    page.request = null;
    page.saving = true;
    get("itemBox").disabled = true;
    get("itemError").textContent = "";
    try {
        await api(page.url + path, method, body);
        if (isCurrentPage(page) && clearForm) {
            resetItemForm();
        }
    } catch (error) {
        if (isCurrentPage(page)) {
            get("itemError").textContent = error.message;
        }
    } finally {
        page.saving = false;
        if (isCurrentPage(page)) {
            get("itemBox").disabled = false;
            page.snapshot = null;
            updateItems();
        }
    }
}

get("itemForm").onsubmit = e => {
    e.preventDefault();
    const item = itemPage.editing;
    const body = {
        name: get("itemName").value.trim(),
        quantity: Number(get("itemQuantity").value),
        unit: get("itemUnit").value,
        comment: get("itemComment").value.trim()
    };

    if (item) {
        body.version = item.version;
        saveItem(`/${item.id}`, "PUT", body, true);
    } else {
        saveItem("", "POST", body, true);
    }
};

function showItem(item) {
    const row = document.createElement("div");
    row.className = "item";
    const info = document.createElement("div");
    const title = document.createElement("strong");
    title.textContent = `${item.name} - ${item.quantity.toLocaleString("ru-RU")} ${units[item.unit]}`;
    const status = document.createElement("div");
    status.className = item.status;
    const user = itemPage.members.find(m => m.id === item.assigneeId);
    const who = user?.displayName || "Бывший участник";
    const mine = item.assigneeId === currentUser.id;
    const owner = selectedGroup.ownerId === currentUser.id;

    if (item.status === "FREE") {
        status.textContent = "Свободно";
    }
    if (item.status === "IN_PROGRESS") {
        status.textContent = mine
            ? "Вы покупаете"
            : "Покупает " + who;
    }
    if (item.status === "BOUGHT") {
        status.textContent = mine
            ? "Вы купили"
            : `Куплено (${who})`;
    }
    info.append(title, status);
    if (item.comment) {
        const note = document.createElement("small");
        note.textContent = item.comment;
        info.append(note);
    }
    const actions = document.createElement("div");
    actions.className = "item-actions";
    row.append(info, actions);
    get("items").append(row);
    if (item.status === "BOUGHT") return;
    function button(label, action, css = "link") {
        const btn = document.createElement("button");
        btn.type = "button";
        btn.textContent = label;
        btn.className = css;
        btn.onclick = action;
        actions.append(btn);
    }
    function change(action) {
        saveItem(`/${item.id}/${action}?version=${item.version}`,"PUT");
    }
    if (item.status === "FREE") {
        button("Взять", () => change("take"), "take");
    } else if (mine) {
        button("Куплено", () => change("bought"), "buy");
        button("Отказаться", () => change("decline"));
    } else if (owner) {
        button("Снять назначение", () => change("unassign"));
    }
    if (owner) {
        const select = document.createElement("select");
        select.setAttribute("aria-label","Назначить покупателя для " + item.name);
        select.add(new Option("Назначить...", ""));
        for (const member of itemPage.members) {
            if (member.id === item.assigneeId) {
                continue;
            }
            if (member.id === currentUser.id &&
                item.status === "FREE") {
                continue;
            }
            const name = member.id === currentUser.id ? "На себя" : member.displayName;
            select.add(new Option(name, member.id));
        }
        select.onchange = () => {
            if (select.value) {
                saveItem(`/${item.id}/assign`, "PUT", {
                    assigneeId: Number(select.value),
                    version: item.version
                });
            }
        };
        if (select.length > 1) {
            actions.append(select);
        }
    }
    if (canEdit(item)) {
        button("Изменить", () => editItem(item));
        button("Удалить", () => {
            if (confirm(`Удалить «${item.name}»?`)) {
                saveItem(
                    `/${item.id}?version=${item.version}`,
                    "DELETE",
                    null,
                    itemPage.editing?.id === item.id
                );
            }
        }, "link danger");
    }
}

setInterval(() => {
    if (!document.hidden) {
        updateItems();
    }
}, 5000);
