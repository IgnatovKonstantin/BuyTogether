let selectedEvent = null;
let selectedList = null;
let events = [];
let lists = [];
let revision = 0;

async function runPlanner(action) {
    const id = ++revision;
    get("planner").disabled = true;
    get("plannerError").textContent = "";
    try {
        await action(id);
    } catch (error) {
        if (id === revision) {
            get("plannerError").textContent = error.message;
        }
    } finally {
        if (id === revision) {
            get("planner").disabled = false;
        }
    }
}

function canEdit(entity) {
    return entity && (entity.createdBy === currentUser.id || selectedGroup.ownerId === currentUser.id);
}

function showChoices(key, rows, selected, onChoose) {
    const box = get(key);
    box.replaceChildren();
    for (const row of rows) {
        const button = document.createElement("button");
        button.type = "button";
        button.textContent = row.name;
        if (key === "events") {
            const date = document.createElement("small");
            date.textContent = new Date(row.eventAt).toLocaleString("ru-RU", {dateStyle: "medium",  timeStyle: "short"});
            button.append(date);
        }
        button.setAttribute("aria-pressed",row.id === selected?.id);
        button.onclick = () => onChoose(row);
        box.append(button);
    }
}

function chooseList(list) {
    selectedList = list;
    showChoices("lists", lists, list, chooseList);
    get("editList").hidden = true;
    get("createList").hidden = false;
    get("listActions").hidden = !canEdit(list);
    get("plannerError").textContent = "";
    openItems();
}

async function loadLists(id, preferred) {
    const rows = await api(`/api/events/${selectedEvent.id}/lists`);
    if (id !== revision) return;
    lists = rows;
    const list = lists.find(l => l.id === preferred) ?? lists[0] ?? null;
    chooseList(list);
    get("listBox").hidden = false;
}

async function chooseEvent(id, event) {
    selectedEvent = event;
    selectedList = null;
    get("listBox").hidden = true;
    get("createList").reset();
    get("removeEvent").hidden = !canEdit(event);
    get("eventInfo").textContent = event?.description || "";
    showChoices("events", events, event, row => {runPlanner(n => chooseEvent(n, row));});
    if (event) {
        await loadLists(id);
    }
}

async function loadEvents(id, preferred) {
    const rows = await api(`/api/groups/${selectedGroup.id}/events`);
    if (id !== revision) return;
    events = rows;
    get("eventBox").open = !events.length;
    const event = events.find(e => e.id === preferred) ?? events[0] ?? null;
    await chooseEvent(id, event);
}

function openPlanner() {
    selectedEvent = null;
    selectedList = null;
    get("events").replaceChildren();
    get("eventInfo").textContent = "";
    get("removeEvent").hidden = true;
    get("listBox").hidden = true;
    get("createEvent").reset();
    runPlanner(loadEvents);
}

get("createEvent").onsubmit = e => {
    e.preventDefault();
    runPlanner(async id => {
        const eventAt = new Date(get("eventDate").value);
        if (eventAt <= new Date()) {
            throw new Error("Выберите дату в будущем");
        }
        const result = await api(
            `/api/groups/${selectedGroup.id}/events`,
            "POST",
            {
                name: get("eventName").value.trim(),
                description: get("eventNote").value.trim(),
                eventAt: eventAt.toISOString()
            }
        );
        if (id !== revision) return;
        get("createEvent").reset();
        await loadEvents(id, result.id);
    });
};
get("removeEvent").onclick = () => {
    if (!confirm("Удалить мероприятие со всеми списками и товарами?")) {
        return;
    }
    runPlanner(async id => {
        await api(`/api/events/${selectedEvent.id}`, "DELETE");
        if (id === revision) {
            openPlanner();
        }
    });
};

get("createList").onsubmit = e => {
    e.preventDefault();
    runPlanner(async id => {
        const result = await api(
            `/api/events/${selectedEvent.id}/lists`,
            "POST",
            {
                name: get("listName").value.trim()
            }
        );
        if (id !== revision) return;
        get("createList").reset();
        await loadLists(id, result.id);
    });
};

function changeList(method, body) {
    runPlanner(async id => {
        const url =
            `/api/events/${selectedEvent.id}/lists/${selectedList.id}`;
        const preferred = method === "PUT"
            ? selectedList.id
            : null;
        await api(url, method, body);
        if (id === revision) {
            await loadLists(id, preferred);
        }
    });
}

get("renameList").onclick = () => {
    get("createList").hidden = true;
    get("listActions").hidden = true;
    get("editList").hidden = false;
    get("newListName").value = selectedList.name;
    get("newListName").focus();
    get("newListName").select();
};

get("cancelRename").onclick = () => {
    chooseList(selectedList);
};

get("editList").onsubmit = e => {
    e.preventDefault();
    const name = get("newListName").value.trim();
    if (!name) {
        get("plannerError").textContent = "Введите название списка";
        return;
    }
    changeList("PUT", {name});
};

get("removeList").onclick = () => {
    if (confirm("Удалить список со всеми товарами?")) {
        changeList("DELETE");
    }
};
