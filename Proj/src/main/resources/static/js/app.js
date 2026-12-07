// ---------- apeluri catre API ----------

async function api(method, url, body) {
    const options = {method, headers: {}};
    if (body !== undefined) {
        options.headers["Content-Type"] = "application/json";
        options.body = JSON.stringify(body);
    }
    const response = await fetch(url, options);
    if (!response.ok) {
        let message = "Eroare " + response.status;
        try {
            const error = await response.json();
            if (error.message) {
                message = error.message;
            }
        } catch (e) {
            // raspunsul nu e JSON
        }
        throw new Error(message);
    }
    return response.json();
}

// ---------- functii mici pentru construit HTML ----------

// creeaza un element; textul e pus cu textContent, deci nu se interpreteaza ca HTML
function el(tag, attrs, ...children) {
    const element = document.createElement(tag);
    for (const [key, value] of Object.entries(attrs || {})) {
        if (key === "class") {
            element.className = value;
        } else if (key.startsWith("on")) {
            element.addEventListener(key.substring(2), value);
        } else {
            element.setAttribute(key, value);
        }
    }
    for (const child of children) {
        if (child === null || child === undefined) {
            continue;
        }
        element.append(child instanceof Node ? child : document.createTextNode(String(child)));
    }
    return element;
}

function showMessage(text, isError) {
    const box = document.getElementById("message");
    box.textContent = text;
    box.className = "message " + (isError ? "error" : "ok");
    clearTimeout(showMessage.timer);
    showMessage.timer = setTimeout(() => box.classList.add("hidden"), 4000);
}

function formatPrice(value) {
    return value === null || value === undefined ? "-" : value.toFixed(2) + " lei";
}

// ---------- Proxy pentru poze ----------
// Poza reala se descarca doar cand utilizatorul apasa pe buton.
// Pana atunci proxy-ul afiseaza doar un buton in locul pozei.

class RealPhoto {
    constructor(url, alt) {
        this.image = new Image();
        this.image.alt = alt;
        this.image.onerror = () => {
            this.image.onerror = null;
            this.image.src = "img/plate.svg";
        };
        this.image.src = url; // aici se incarca efectiv poza
    }

    render(container) {
        container.replaceChildren(this.image);
    }
}

class PhotoProxy {
    constructor(url, alt) {
        this.url = url;
        this.alt = alt;
        this.realPhoto = null;
    }

    render(container) {
        if (this.realPhoto) {
            this.realPhoto.render(container);
            return;
        }
        const button = el("button", {
            class: "secondary",
            type: "button",
            onclick: () => {
                this.realPhoto = new RealPhoto(this.url, this.alt);
                this.realPhoto.render(container);
            }
        }, "Arata poza");
        container.replaceChildren(button);
    }
}

// pastrez proxy-urile intre reincarcari, ca o poza deja vazuta sa nu se mai ascunda
const photoProxies = new Map();

function getPhotoProxy(item, dishName) {
    if (!photoProxies.has(item.id)) {
        photoProxies.set(item.id, new PhotoProxy(item.url, dishName));
    }
    return photoProxies.get(item.id);
}

// ---------- starea paginii ----------

let selectedMenuId = null;

// valoarea unui camp dintr-un formular
function field(form, name) {
    return form.elements.namedItem(name).value;
}

async function loadMenus() {
    const menus = await api("GET", "/menus");
    const list = document.getElementById("menuList");
    list.replaceChildren();

    if (menus.length === 0) {
        list.append(el("li", {class: "empty"}, "Nu exista meniuri"));
    }
    for (const menu of menus) {
        list.append(el("li", {"data-id": menu.id, onclick: () => selectMenu(menu.id)}, menu.name));
    }

    if (selectedMenuId === null && menus.length > 0) {
        selectedMenuId = menus[0].id;
    }
    if (selectedMenuId !== null) {
        await selectMenu(selectedMenuId);
    }
}

async function selectMenu(menuId) {
    selectedMenuId = menuId;
    document.querySelectorAll("#menuList li").forEach(li =>
        li.classList.toggle("active", li.dataset.id === String(menuId)));
    await refresh();
}

async function refresh() {
    await Promise.all([renderMenu(), renderSummary()]);
}

// ---------- <view> ----------

async function renderMenu() {
    const view = document.getElementById("menuView");
    if (selectedMenuId === null) {
        return;
    }
    const menu = await api("GET", "/menus/" + selectedMenuId);

    const categoryForm = el("form", {class: "form inline"},
        el("input", {name: "name", placeholder: "Categorie noua (ex: Ciorbe)", required: ""}),
        el("button", {type: "submit"}, "Adauga categorie"));
    categoryForm.addEventListener("submit", async event => {
        event.preventDefault();
        await submit(() => api("POST", "/menus/" + menu.id + "/categories",
            {name: field(categoryForm, "name")}), "Categoria a fost adaugata");
    });

    view.replaceChildren(
        el("h2", {class: "menu-title"}, menu.name),
        el("div", {class: "category"}, categoryForm));

    if (menu.categories.length === 0) {
        view.append(el("p", {class: "empty"}, "Meniul nu are inca nicio categorie."));
    }
    for (const category of menu.categories) {
        view.append(renderCategory(category));
    }
}

function renderCategory(category) {
    const card = el("section", {class: "category"}, el("h3", {}, category.name));

    if (category.dishes.length === 0) {
        card.append(el("p", {class: "empty"}, "Niciun preparat in aceasta categorie."));
    }
    for (const dish of category.dishes) {
        card.append(renderDish(dish));
    }

    // formular pentru preparat nou
    const form = el("form", {class: "form hidden"},
        el("input", {name: "name", placeholder: "Nume preparat", required: ""}),
        el("textarea", {name: "description", placeholder: "Descriere", rows: "2"}),
        el("input", {name: "photoUrl", placeholder: "Link poza (optional)"}),
        el("input", {name: "allergens", placeholder: "Alergeni, separati prin virgula (ex: gluten, oua)"}),
        el("input", {name: "price", type: "number", step: "0.01", min: "0", placeholder: "Pret (lei)", required: ""}),
        el("button", {type: "submit"}, "Salveaza preparatul"));

    form.addEventListener("submit", async event => {
        event.preventDefault();
        const body = {
            name: field(form, "name"),
            description: field(form, "description"),
            photoUrl: field(form, "photoUrl"),
            allergens: field(form, "allergens").split(",").map(a => a.trim()).filter(a => a.length > 0),
            price: parseFloat(field(form, "price"))
        };
        await submit(() => api("POST", "/categories/" + category.id + "/dishes", body), "Preparatul a fost adaugat");
    });

    const toggle = el("button", {
        class: "secondary",
        type: "button",
        onclick: () => form.classList.toggle("hidden")
    }, "+ Preparat nou");

    card.append(el("div", {class: "toggle-area"}, toggle, form));
    return card;
}

function renderDish(dish) {
    const descriptions = dish.items.filter(i => i.type === "description");
    const photos = dish.items.filter(i => i.type === "photo");
    const allergens = dish.items.filter(i => i.type === "allergen");
    const prices = dish.items.filter(i => i.type === "price");
    const price = prices.length > 0 ? prices[prices.length - 1].amount : null;

    const photoSlot = el("div", {class: "photo-slot"});
    if (photos.length > 0) {
        getPhotoProxy(photos[0], dish.name).render(photoSlot);
    } else {
        photoSlot.append("fara poza");
    }

    const info = el("div", {},
        el("div", {class: "dish-header"}, el("span", {}, dish.name), el("span", {class: "price"}, formatPrice(price))));

    for (const d of descriptions) {
        info.append(el("p", {class: "description"}, d.text));
    }
    if (allergens.length > 0) {
        const chips = el("div", {});
        allergens.forEach(a => chips.append(el("span", {class: "chip"}, "⚠ " + a.allergen)));
        info.append(chips);
    }

    // formular pentru un detaliu nou (descriere / poza / alergen / pret)
    const form = el("form", {class: "form inline hidden"},
        el("select", {name: "type"},
            el("option", {value: "allergen"}, "Alergen"),
            el("option", {value: "description"}, "Descriere"),
            el("option", {value: "photo"}, "Poza (link)"),
            el("option", {value: "price"}, "Pret nou")),
        el("input", {name: "value", placeholder: "Valoare", required: ""}),
        el("button", {type: "submit"}, "Adauga"));

    form.addEventListener("submit", async event => {
        event.preventDefault();
        await submit(() => api("POST", "/dishes/" + dish.id + "/items",
            {type: field(form, "type"), value: field(form, "value")}), "Detaliul a fost adaugat");
    });

    const toggle = el("button", {
        class: "secondary",
        type: "button",
        onclick: () => form.classList.toggle("hidden")
    }, "+ Detaliu");

    info.append(el("div", {class: "toggle-area"}, toggle, " ", form));
    return el("div", {class: "dish"}, photoSlot, info);
}

// ---------- <summary> ----------

async function renderSummary() {
    const view = document.getElementById("summaryView");
    if (selectedMenuId === null) {
        return;
    }
    const s = await api("GET", "/menus/" + selectedMenuId + "/summary");

    const stat = (label, value) => el("div", {class: "stat"}, el("span", {}, label), el("b", {}, value));

    const perCategory = el("div", {});
    for (const [name, count] of Object.entries(s.dishesPerCategory)) {
        perCategory.append(stat(name, count));
    }
    if (Object.keys(s.dishesPerCategory).length === 0) {
        perCategory.append(el("p", {class: "empty"}, "-"));
    }

    const allergens = el("div", {});
    if (s.allergens.length === 0) {
        allergens.append(el("p", {class: "empty"}, "Niciun alergen"));
    }
    s.allergens.forEach(a => allergens.append(el("span", {class: "chip"}, a)));

    view.replaceChildren(
        stat("Categorii", s.categoryCount),
        stat("Preparate", s.dishCount),
        stat("Preparate fara alergeni", s.dishesWithoutAllergens),
        stat("Preparate cu poza", s.photoCount),
        el("h4", {}, "Preparate pe categorii"),
        perCategory,
        el("h4", {}, "Preturi"),
        stat("Cel mai ieftin", s.cheapestDish ? s.cheapestDish + " (" + formatPrice(s.minPrice) + ")" : "-"),
        stat("Cel mai scump", s.mostExpensiveDish ? s.mostExpensiveDish + " (" + formatPrice(s.maxPrice) + ")" : "-"),
        stat("Pret mediu", formatPrice(s.averagePrice)),
        el("h4", {}, "Alergeni in meniu"),
        allergens);
}

// ---------- <add> ----------

async function submit(action, okMessage) {
    try {
        await action();
        showMessage(okMessage, false);
        await refresh();
    } catch (error) {
        showMessage(error.message, true);
    }
}

document.getElementById("newMenuForm").addEventListener("submit", async event => {
    event.preventDefault();
    const form = event.target;
    try {
        const menu = await api("POST", "/menus", {name: field(form, "name")});
        form.reset();
        showMessage("Meniul a fost creat", false);
        selectedMenuId = menu.id;
        await loadMenus();
    } catch (error) {
        showMessage(error.message, true);
    }
});

loadMenus().catch(error => showMessage(error.message, true));
