# Notes d'architecture - Employee Directory

## Vue d'ensemble

L'application suit une architecture en couches classique, en 4 niveaux :

```
Client (navigateur / curl)
        |
        v
  Controller / RestController   <-- recoit la requete HTTP, valide, ne connait que les DTOs
        |
        v
      Service                   <-- logique metier, transactions, mapping entite <-> DTO
        |
        v
    Repository                  <-- Spring Data JPA, ne connait que les entites
        |
        v
      Base de donnees (MariaDB)
```

Chaque couche ne connait que celle du dessous. Les controllers ne voient jamais une entite JPA ;
les repositories ne voient jamais un DTO. Deux familles de controllers coexistent au meme niveau :
les `@RestController` (`/api/**`, JSON) et les `@Controller` (`/employees/**`, pages Thymeleaf) -
ils partagent le meme Service, donc la meme logique metier et les memes regles.

## Decisions principales

### Spring Data Repository plutot qu'un DAO manuel
**Choisi** : `EmployeeRepository extends JpaRepository<Employee, Integer>`, avec des methodes
derivees (`findAllByOrderBy...`) et des requetes JPQL explicites (`@Query`) quand le nom de
methode deviendrait illisible.
**Pourquoi** : Spring Data genere l'implementation (CRUD, tri, pagination) ; moins de code a
maintenir qu'un DAO ecrit a la main, pour un comportement standard.
**Alternative rejetee** : garder le DAO manuel (JDBC direct). Plus de controle mais beaucoup de
code repetitif pour un gain nul ici.

### DTOs (`EmployeeRequest`/`EmployeeResponse`) plutot que d'exposer les entites
**Choisi** : des classes simples, independantes des entites JPA, pour tout ce qui entre/sort des
controllers.
**Pourquoi** : une entite JPA porte des details techniques (proxies LAZY, annotations JPA) qui
ne doivent pas fuiter dans l'API ; separer le contrat de l'API du schema de la base permet de
faire evoluer l'un sans casser l'autre.
**Alternative rejetee** : serialiser directement les entites en JSON. Plus simple a ecrire au
depart, mais serialiser un proxy LAZY hors transaction leve une exception, et toute colonne
ajoutee a la table apparaitrait automatiquement dans l'API.

### Service transactionnel qui fait aussi le mapping
**Choisi** : `@Transactional` sur le Service (lecture seule par defaut, ecriture explicite par
methode) ; le mapping entite -> DTO (`EmployeeMapper`) est appele depuis le Service, dans la
transaction.
**Pourquoi** : c'est la seule couche qui a a la fois acces aux repositories et la responsabilite
de construire la reponse ; avec `open-in-view=false` (voir ci-dessous), c'est aussi la seule
facon de lire une association LAZY sans erreur.
**Alternative rejetee** : mapper dans le Controller. Obligerait a garder la transaction ouverte
jusqu'au Controller, ce qui revient a reintroduire les problemes d'Open Session In View.

### `spring.jpa.open-in-view=false`
**Choisi** : desactive l'Open Session In View (actif par defaut dans Spring Boot).
**Pourquoi** : avec l'OSIV actif, une session Hibernate reste ouverte pendant tout le rendu de
la vue, ce qui permet d'acceder a une association LAZY n'importe ou (meme dans un template) -
pratique en apparence, mais cela cache des requetes N+1 (voir README) et peut provoquer des
requetes SQL invisibles bien apres la fin de la logique metier.
**Alternative rejetee** : laisser l'OSIV actif (comportement par defaut). Plus permissif mais
moins explicite sur qui declenche quelle requete.

### Exceptions centralisees (`@RestControllerAdvice` / `@ControllerAdvice`)
**Choisi** : `EmployeeNotFoundException` levee par le Service, interceptee par
`RestExceptionHandler` (scope `org.example.course.rest`, renvoie `ApiError` en JSON) pour l'API,
et par `WebExceptionHandler` (scope `org.example.course.controller`, renvoie la page
`error/404.html`) pour les pages web.
**Pourquoi** : un seul endroit decide du format d'erreur pour chaque famille de controllers,
au lieu de repeter des blocs try/catch dans chaque methode.
**Alternative rejetee** : gerer l'exception localement dans chaque controller. Plus de code
duplique et un risque d'oublier un cas.

### BCrypt pour les mots de passe
**Choisi** : `JdbcUserDetailsManager` sur les tables standard `users`/`authorities` ; les mots
de passe sont stockes avec le prefixe `{bcrypt}`, hash reel genere par `BCryptPasswordEncoder`.
**Pourquoi** : BCrypt est concu pour le hachage de mots de passe (salage automatique, cout
reglable) ; le prefixe `{bcrypt}` est reconnu automatiquement par le `DelegatingPasswordEncoder`
par defaut de Spring Security, sans bean a declarer.
**Alternative rejetee** : stocker les mots de passe en clair ou avec un hash generique (MD5/SHA).
Jamais acceptable pour des mots de passe, meme de demonstration.

### Deux `SecurityFilterChain` ordonnees
**Choisi** : une chaine `@Order(1)` dediee a `/api/**` (HTTP Basic, sans etat), une chaine
`@Order(2)` pour le reste du site (formulaire de connexion, session, CSRF actif).
**Pourquoi** : l'API et les pages web ont des besoins differents (authentification par requete
vs session utilisateur) ; `securityMatcher(...)` permet de leur appliquer des regles distinctes
sans dupliquer la configuration.
**Alternative rejetee** : une seule chaine pour tout. Aurait force un compromis unique (par
exemple CSRF actif sur une API sans etat, ou session partagee par un client REST).
**Piege rencontre** : les pages d'erreur par defaut de Spring Security (401/403) passent par un
forward interne vers `/error`, qui doit etre explicitement autorise (`permitAll()`) dans la
chaine 2, sinon elle intercepte ce forward et le remplace par une redirection vers `/login`.

### CSRF desactive sur l'API, actif sur les pages web
**Choisi** : `csrf().disable()` uniquement sur la chaine `/api/**` ; CSRF reste actif sur les
pages web.
**Pourquoi** : la protection CSRF protege contre des requetes forgees envoyees via le cookie de
session d'un navigateur ; une API `STATELESS` en HTTP Basic n'a pas de session ni de cookie, donc
rien a proteger de cette facon - desactiver CSRF ici n'ouvre aucune faille. Les pages web, elles,
s'appuient sur une session et un formulaire : CSRF y reste donc necessaire.
**Alternative rejetee** : CSRF actif partout. Aurait complique inutilement les clients REST
(gestion d'un jeton CSRF sans session pour le porter).

### Associations LAZY partout + `LEFT JOIN FETCH` pour les listes
**Choisi** : toutes les associations (`department`, `profile`, `skills`) sont `FetchType.LAZY` ;
les listes (`findAll`, `search`) utilisent des requetes `LEFT JOIN FETCH` explicites.
**Pourquoi** : LAZY par defaut evite de charger des donnees non necessaires (par exemple
`findById` seul n'a pas besoin de forcer skills si l'appelant ne les lit pas) ; `JOIN FETCH` est
utilise uniquement ou on sait, a l'avance, qu'on affichera toutes les associations (la liste).
**Alternative rejetee** : `FetchType.EAGER` par defaut. Plus simple a premiere vue, mais charge
systematiquement toutes les associations meme quand elles ne servent pas, et complique le
controle fin des requetes.

## Questions d'entretien probables

1. **Pourquoi ne pas exposer les entites JPA directement dans l'API ?**
   Parce qu'une entite porte des details techniques (proxies LAZY, annotations) qui ne doivent
   pas fuiter dans le contrat de l'API, et parce que cela couplerait le schema de la base a
   l'API publique.

2. **Quelle est la difference entre 401 et 403 ?**
   401 (Unauthorized) signifie "vous n'etes pas authentifie, ou mal authentifie" ; 403 (Forbidden)
   signifie "vous etes authentifie, mais vous n'avez pas le role necessaire pour cette action".

3. **C'est quoi le probleme N+1 ?**
   Charger une liste d'entites (1 requete), puis declencher une requete supplementaire par entite
   pour chacune de ses associations LAZY (N requetes) : 1+N requetes au lieu d'une seule.

4. **Pourquoi CSRF est-il desactive sur l'API mais pas sur les pages web ?**
   CSRF protege contre des requetes forgees portees par le cookie de session d'un navigateur.
   L'API est `STATELESS` (HTTP Basic, pas de cookie de session) : il n'y a rien a proteger de
   cette facon. Les pages web utilisent une session, donc CSRF y reste utile.

5. **Pourquoi `open-in-view=false` ?**
   Pour forcer tout acces aux associations LAZY a se faire dans la transaction du Service, et
   eviter qu'une session Hibernate reste ouverte (et declenche des requetes caches) pendant tout
   le rendu de la vue.

6. **Pourquoi deux `SecurityFilterChain` et pas une seule ?**
   Parce que l'API et les pages web ont des besoins d'authentification differents (par requete,
   sans session, vs session utilisateur avec formulaire de connexion) ; `securityMatcher` permet
   d'appliquer des regles distinctes a chacune sans les melanger.

7. **Pourquoi BCrypt et pas un hash simple comme MD5 ?**
   BCrypt est concu pour les mots de passe : il sale automatiquement chaque hash et son cout de
   calcul est reglable, ce qui le rend resistant aux attaques par force brute. MD5/SHA sont
   rapides a calculer, donc faciles a attaquer en masse.

8. **Pourquoi `@ManyToOne`/`@OneToMany` sans cascade de suppression entre Employee et Department ?**
   Pour eviter que la suppression d'un departement supprime accidentellement tous ses employes :
   ce sont deux cycles de vie independants.

9. **Pourquoi `@OneToOne` avec la cle etrangere portee par `Employee` (et pas par `EmployeeProfile`) ?**
   Pour que le chargement LAZY du profil fonctionne reellement : si la cle etrangere etait portee
   par l'autre cote, Hibernate devrait interroger la table `employee_profile` pour savoir si un
   profil existe, meme quand on ne demande pas le profil.

10. **Pourquoi `equals`/`hashCode` sur `Skill` se basent sur le nom et pas sur l'id ?**
    Parce que `name` est la cle naturelle de la competence (unique en base) : elle identifie la
    competence de maniere stable, y compris pour un objet pas encore persiste (sans id). Se baser
    sur l'id aurait pose probleme dans un `Set` avant la premiere sauvegarde.
