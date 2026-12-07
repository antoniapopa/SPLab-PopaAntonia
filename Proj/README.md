# Restaurant Menu Builder

Proiect individual - Sabloane de proiectare
Popa Antonia Maria Raffaela

Aplicatie in care se poate construi si administra meniul unui restaurant. Meniul are o structura de arbore: meniul e radacina, sub el sunt categoriile (aperitive, ciorbe, feluri principale, desert...), in fiecare categorie sunt preparatele, iar fiecare preparat are detaliile lui:

```
Menu
 └── Category
      └── Dish
           ├── Description      - descrierea preparatului
           ├── DishPhoto        - poza preparatului
           ├── AllergenWarning  - un alergen (gluten, lactoza, oua...)
           └── Price            - pretul in lei
```

## Tehnologii

- Spring Boot (REST API)
- H2 + Spring Data JPA pentru baza de date (fisierul bazei de date se salveaza in folderul `data/`)
- pagina web simpla in HTML, CSS si JavaScript (`src/main/resources/static`)

## Functionalitati

**Add**
- `POST /menus` - meniu nou, ex: `{"name": "Meniul casei"}`
- `POST /menus/{id}/categories` - categorie noua, ex: `{"name": "Desert"}`
- `POST /categories/{id}/dishes` - preparat nou, ex:
  `{"name": "Papanasi", "description": "cu smantana si afine", "photoUrl": "/img/plate.svg", "allergens": ["gluten", "oua"], "price": 28}`
- `POST /dishes/{id}/items` - inca un detaliu la un preparat, ex: `{"type": "allergen", "value": "nuci"}`
  (type poate fi `description`, `photo`, `allergen` sau `price`)

**View**
- `GET /menus` - toate meniurile
- `GET /menus/{id}` - tot arborele unui meniu
- `GET /categories/{id}` - o categorie cu preparatele ei
- `GET /dishes/{id}` - un preparat cu detaliile lui

**Summary**
- `GET /menus/{id}/summary` - cate categorii si preparate are meniul, cate preparate sunt in fiecare categorie, cel mai ieftin si cel mai scump preparat, pretul mediu, lista alergenilor din meniu, cate preparate nu au alergeni si cate au poza

## Design patterns folosite

- **Composite** - `MenuComponent` e interfata comuna; `Menu`, `Category` si `Dish` au copii, iar detaliile (`Description`, `DishPhoto`, `AllergenWarning`, `Price`) sunt frunze. Fiecare nivel accepta doar copiii potriviti (de ex. intr-un meniu nu se poate pune direct un preparat).
- **Visitor** - `SummaryVisitor` parcurge tot arborele si calculeaza summary-ul, fara sa modific clasele din model.
- **Command** - fiecare operatie e o comanda (`CreateMenuCommand`, `AddDishCommand`, `GetMenuSummaryCommand`...), iar `CommandExecutor` le executa intr-o tranzactie. Controllerele doar creeaza comenzile.
- **Factory** - `DishItemFactory` creeaza detaliul potrivit dupa tipul primit (`description`, `photo`, `allergen`, `price`).
- **Proxy** - in interfata web pozele nu se incarca de la inceput: `PhotoProxy` afiseaza un buton, iar poza reala (`RealPhoto`) se descarca doar cand e apasat butonul.

## Cum rulez

In IntelliJ: Open -> `Proj/build.gradle` -> Open as Project, apoi Run pe `MenuBuilderApplication`.

Sau din terminal, din folderul `Proj`:

```
.\gradlew.bat bootRun
```

Dupa pornire:
- http://localhost:8080 - interfata web
- http://localhost:8080/menus - API-ul
- http://localhost:8080/h2-console - baza de date (JDBC URL: `jdbc:h2:file:./data/menudb`, user `sa`, fara parola)

La prima pornire se adauga automat un meniu de exemplu ("Meniul casei").

## Git

Fiecare functionalitate a fost facuta pe un branch separat si apoi unita in main:
`menu-model`, `menu-add`, `menu-view`, `menu-summary`, `menu-web-ui`.
