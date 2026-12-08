# Employee Directory

Application Spring Boot "fil rouge" : gestion d'un annuaire d'employes (API REST + pages web),
utilisee comme support pedagogique pour apprendre Spring Boot/Spring Security/Hibernate pas a pas.

## Prerequis

- Java 17 ou plus recent.
- MariaDB (version 12) demarree et accessible.
- Le Maven Wrapper fourni (`mvnw` / `mvnw.cmd`) : pas besoin d'installer Maven.
- Une base `employee_directory` deja creee, avec la table `employee` existante (non geree par
  ce depot : c'etait le point de depart du projet).

## Variable d'environnement

Le mot de passe de connexion a la base ne doit jamais etre ecrit en dur. Il est lu via :

```
DB_PASSWORD
```

Sous PowerShell, avant de lancer l'application :

```powershell
$env:DB_PASSWORD = "votre_mot_de_passe"
```

Si la variable n'est pas definie, `application.properties` retombe sur une valeur par defaut
(`change_me`) qui ne fonctionnera probablement pas sur votre poste.

Les autres parametres de connexion (`spring.datasource.url`, `spring.datasource.username`) sont
dans `src/main/resources/application.properties` et peuvent etre adaptes a votre environnement
local (port MariaDB, nom d'utilisateur, etc.).

## Scripts SQL a executer (dans l'ordre)

`spring.jpa.hibernate.ddl-auto=validate` : Hibernate ne cree et ne modifie jamais le schema.
C'est a vous d'executer ces scripts, dans l'ordre, sur la base `employee_directory`, avant de
lancer l'application :

1. `sql/01_create_security_tables.sql` - tables `users` / `authorities` attendues par Spring
   Security (`JdbcUserDetailsManager`).
2. `sql/02_insert_demo_users.sql` - comptes de demonstration (voir plus bas).
3. `sql/03_create_jpa_mapping_tables.sql` - tables `department`, `skill`, `employee_skill`,
   `employee_profile`, et ajout des colonnes `employee.department_id` / `employee.profile_id`.
4. `sql/04_insert_reference_data.sql` - quelques departements et competences de reference.

Exemple avec le client `mariadb` :

```powershell
mariadb -u spring_user -p -h 127.0.0.1 -P 3303 employee_directory < sql/01_create_security_tables.sql
mariadb -u spring_user -p -h 127.0.0.1 -P 3303 employee_directory < sql/02_insert_demo_users.sql
mariadb -u spring_user -p -h 127.0.0.1 -P 3303 employee_directory < sql/03_create_jpa_mapping_tables.sql
mariadb -u spring_user -p -h 127.0.0.1 -P 3303 employee_directory < sql/04_insert_reference_data.sql
```

Adaptez l'hote/le port a votre installation.

## Lancer l'application

```powershell
.\mvnw clean verify
.\mvnw spring-boot:run
```

L'application demarre sur <http://localhost:8080>.

## URLs utiles

| URL | Description |
|---|---|
| `http://localhost:8080/` | Redirige vers `/employees` |
| `http://localhost:8080/employees` | Liste des employes (pages web) |
| `http://localhost:8080/employees/new` | Formulaire de creation |
| `http://localhost:8080/login` | Page de connexion |
| `http://localhost:8080/api/employees` | API REST des employes |
| `http://localhost:8080/api/departments` | API REST des departements |
| `http://localhost:8080/api/skills` | API REST des competences |

Voir aussi `docs/api-contract.md` pour le detail des endpoints REST.

## Comptes de demonstration

**Demo uniquement, ne jamais reutiliser ces identifiants/mots de passe hors de ce projet.**

| Utilisateur | Mot de passe | Roles |
|---|---|---|
| `john` | `test123` | EMPLOYEE |
| `mary` | `test123` | EMPLOYEE, MANAGER |
| `susan` | `test123` | EMPLOYEE, MANAGER, ADMIN |

## Endpoints et roles requis

### API REST (`/api/**`, HTTP Basic, sans etat, CSRF desactive)

| Methode | URL | Role requis |
|---|---|---|
| GET | `/api/employees`, `/api/employees/{id}` | EMPLOYEE |
| POST | `/api/employees` | MANAGER |
| PUT | `/api/employees/{id}` | MANAGER |
| DELETE | `/api/employees/{id}` | ADMIN |
| GET | `/api/departments` | EMPLOYEE |
| GET | `/api/skills` | EMPLOYEE |

### Pages web (`/employees/**`, formulaire de connexion, session + CSRF)

| Methode | URL | Role requis |
|---|---|---|
| GET | `/employees`, `/employees/{id}/edit` | EMPLOYEE |
| GET/POST | `/employees/new`, `/employees` (creation) | MANAGER |
| POST | `/employees/{id}` (modification) | MANAGER |
| POST | `/employees/{id}/delete` | ADMIN |
| GET/POST | `/login` | public |

Les boutons Ajouter / Modifier / Supprimer n'apparaissent dans les pages que pour les roles
autorises (`sec:authorize`), mais ce n'est qu'un confort visuel : la verification reelle est
toujours faite par Spring Security sur le serveur.

## Le probleme N+1 (section 9)

**Probleme** : `EmployeeServiceImpl.findAll()` (et `search()`) chargent d'abord la liste des
employes, puis chaque association (`department`, `profile`, `skills`) etant en `LAZY`, Hibernate
emet une requete SQL supplementaire a chaque acces a une association, pour chaque employe affiche
par `employees/list.html`. Avec `spring.jpa.show-sql=true`, on voit concretement dans la console
1 requete pour charger les employes, puis N requetes de plus par association accedee : c'est le
probleme dit "N+1 selects".

**Cause** : le fetch `LAZY` est la bonne pratique par defaut (evite de charger des donnees non
necessaires), mais combine a un acces en boucle dans la vue, il multiplie les allers-retours vers
la base au lieu d'un chargement groupe.

**Solution** : `EmployeeRepository.findAllWithAssociations()` et `.searchWithAssociations(...)`
utilisent `LEFT JOIN FETCH` sur `department`, `profile` et `skills`, avec `DISTINCT` pour eviter
les doublons que la jointure sur la collection `skills` introduirait. `EmployeeServiceImpl`
appelle desormais ces methodes : une seule requete SQL (verifiable avec `show-sql`) suffit a
charger la liste complete, associations incluses.

**Limites** : cette solution ne convient que lorsque toutes les associations sont utiles a
l'affichage (ce qui est le cas de `employees/list.html`). Si on n'affichait pas les competences,
le `JOIN FETCH` sur `skills` chargerait des donnees inutiles pour rien. Un `JOIN FETCH` sur
plusieurs collections en meme temps (ici une seule, `skills`) peut aussi lever une
`MultipleBagFetchException` si on en ajoutait une seconde avec des `List` : utiliser des `Set`
comme c'est le cas ici evite ce probleme.
