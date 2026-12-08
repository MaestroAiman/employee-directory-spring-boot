# Contrat de l'API REST - Employee Directory

Base URL : `/api`

## Employes

| Methode | URL                  | Role requis | Succes      | Erreurs possibles |
|---------|----------------------|-------------|-------------|--------------------|
| GET     | `/api/employees`     | EMPLOYEE    | 200 OK      | 401, 403, 500 |
| GET     | `/api/employees/{id}`| EMPLOYEE    | 200 OK      | 401, 403, 404, 500 |
| POST    | `/api/employees`     | MANAGER     | 201 Created | 400, 401, 403, 500 |
| PUT     | `/api/employees/{id}`| MANAGER     | 200 OK      | 400, 401, 403, 404, 500 |
| DELETE  | `/api/employees/{id}`| ADMIN       | 204 No Content | 401, 403, 404, 500 |

Toute autre route sous `/api/**` est refusee par defaut (403).

### Corps de requete (`EmployeeRequest`)

```json
{ "firstName": "Leila", "lastName": "Idrissi", "email": "leila.idrissi@example.com" }
```

Voir les exemples [`docs/examples/new-employee.json`](examples/new-employee.json) et
[`docs/examples/updated-employee.json`](examples/updated-employee.json).

### Corps de reponse (`EmployeeResponse`)

```json
{ "id": 1, "firstName": "Leila", "lastName": "Idrissi", "email": "leila.idrissi@example.com" }
```

## Authentification

HTTP Basic (en-tete `Authorization: Basic ...`). Comptes de demonstration : voir le README
(section "Comptes de demonstration"). L'API est sans etat (`STATELESS`, pas de cookie de session) ;
CSRF est desactive sur `/api/**` pour cette raison.

## Format des erreurs (`ApiError`)

Toutes les erreurs de l'API REST ont la meme forme :

```json
{
  "status": 404,
  "message": "Employee not found - 42",
  "timestamp": "2026-12-08T10:15:30"
}
```

| Status | Cause | Corps |
|--------|-------|-------|
| 400    | Corps de requete JSON illisible ou mal forme, ou validation echouee | `ApiError` |
| 401    | Authentification manquante ou invalide | format par defaut de Spring Boot (`/error`) |
| 403    | Authentifie, mais role insuffisant pour cette operation | format par defaut de Spring Boot (`/error`) |
| 404    | Employe introuvable pour l'id donne | `ApiError` |
| 500    | Erreur interne inattendue (message neutre ; la cause reelle est loguee cote serveur) | `ApiError` |

401 et 403 sont rejetes par Spring Security avant d'atteindre un controller (donc avant
`RestExceptionHandler`) : leur corps est celui, generique, du `/error` par defaut de Spring Boot
(`{"timestamp", "status", "error", "path"}`), pas `ApiError`.

### Validation (`EmployeeRequest`)

`firstName` et `lastName` : obligatoires, 45 caracteres maximum. `email` : obligatoire, format email,
100 caracteres maximum. Une erreur de validation renvoie 400 avec le detail par champ :

```json
{
  "status": 400,
  "message": "Validation echouee",
  "timestamp": "2026-12-08T10:15:30",
  "errors": { "firstName": "Le prenom est obligatoire", "email": "L'email doit etre valide" }
}
```
