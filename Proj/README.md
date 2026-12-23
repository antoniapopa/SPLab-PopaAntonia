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
- PostgreSQL + Spring Data JPA pentru baza de date, pe alta masina (in cloud); local se poate folosi si H2
- JUnit 5, Mockito si MockMvc pentru teste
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

## Baza de date pe alta masina

Baza de date este PostgreSQL si sta pe alta masina, nu pe laptopul pe care ruleaza aplicatia.
Datele de conectare nu sunt in cod (ca sa nu ajunga parola pe GitHub), ci in variabile de mediu:

- `DB_URL` - adresa bazei de date, ex: `jdbc:postgresql://<server>/<baza>?sslmode=require`
- `DB_USER` - utilizatorul
- `DB_PASSWORD` - parola

Daca `DB_URL` nu este setata, aplicatia foloseste baza locala H2 (folderul `data/`), ca inainte.

## Cum rulez

In IntelliJ: Run -> Edit Configurations -> `MenuBuilderApplication` -> Environment variables:
`DB_URL=...;DB_USER=...;DB_PASSWORD=...`, apoi Run.

Sau din terminal, din folderul `Proj`:

```
$env:DB_URL="jdbc:postgresql://<server>/<baza>?sslmode=require"
$env:DB_USER="<utilizator>"
$env:DB_PASSWORD="<parola>"
.\gradlew.bat bootRun
```

Dupa pornire:
- http://localhost:8080 - interfata web
- http://localhost:8080/menus - API-ul

La prima pornire se adauga automat un meniu de exemplu ("Meniul casei").

## Teste

```
.\gradlew.bat test
```

Testele folosesc o baza H2 in memorie (profilul `test`), ca sa nu modifice datele reale.

- **Teste unitare** (fara Spring si fara baza de date):
  - `CompositeStructureTest` - ce copii accepta fiecare nivel din arbore
  - `DishItemFactoryTest` - crearea detaliilor si validarea valorilor (pret gresit, tip necunoscut, text gol)
  - `SummaryVisitorTest` - calculele din summary
  - `AddCommandsTest` - comenzile de adaugare, cu repository-uri inlocuite de mock-uri (Mockito)
- **Teste de validare** (`MenuApiValidationTest`): pornesc toata aplicatia si trimit cereri HTTP catre API cu date corecte (raspuns 201/200) si gresite (400 pentru date invalide, 404 pentru id-uri care nu exista).
- **Teste de non-regresie** (`NonRegressionTest`): verifica meniul de exemplu (arborele si summary-ul) si formatul JSON. Le-am scris inainte de mutarea bazei de date si trebuie sa treaca la fel si dupa.
- **Test pentru baza de date de pe alta masina** (`RemoteDatabaseTest`): ruleaza doar cand `DB_URL` este setata si verifica faptul ca aplicatia este conectata la PostgreSQL-ul de pe cealalta masina.

## Git

Fiecare functionalitate a fost facuta pe un branch separat si apoi unita in main:
`menu-model`, `menu-add`, `menu-view`, `menu-summary`, `menu-web-ui`, `menu-tests`, `menu-remote-db`.
