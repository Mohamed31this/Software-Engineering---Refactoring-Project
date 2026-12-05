# Zwei Bank — version refactorée (JavaFX)

Refactoring du projet [thederickff/BankApplication](https://github.com/thederickff/BankApplication) :
interface Swing remplacée par **JavaFX**, architecture en couches, principes **SOLID** et
**design patterns** du module de Software Engineering.

## Prérequis
- JDK 17 ou plus
- Maven 3.9+ (JavaFX, H2 et JUnit sont téléchargés automatiquement)

## Lancer
```bash
mvn javafx:run
```
ou, avec le jar exécutable :
```bash
mvn package
java -jar target/BankApplication-2.0.0.jar
```

La base H2 est créée dans `~/.zweibank/` (toutes plateformes). Options :
`-Dbank.db.url=jdbc:h2:mem:demo;DB_CLOSE_DELAY=-1` (base en mémoire), `-Dbank.seed=false` (pas de données de démo).

## Identifiants par défaut
| Rôle | Identifiant | Mot de passe |
|------|-------------|--------------|
| Administrateur | `root` | `admin` |
| Employés de démo | voir l'onglet *Users* | `123456` |
| Clients de démo | numéro de compte (onglet *Customers*) | `123456` |

## Tests
```bash
mvn test
```
53 tests JUnit 5 : tests unitaires des services avec des *stubs* en mémoire, tests paramétrés
(partitions d'équivalence, valeurs limites) et un test d'intégration des repositories JDBC sur H2 en mémoire.

## Structure
```
model/        entités immuables (Builder), enums Role, AccountType, OperationType
database/     AppConfig (Singleton), ConnectionProvider, JdbcTemplate (PreparedStatement), schéma, données de démo
repository/   interfaces (Repository, Searchable, ...) + RepositoryFactory (Abstract Factory) + jdbc/
security/     PasswordHasher (SHA-256), Session
service/      règles métier ; transaction/ (Template Method), event/ (Observer), SecuredUserService (Proxy)
export/       ExportFormat (Strategy) : CSV, HTML
view/         JavaFX : Navigator, HomeView (Template Method), SearchTablePane réutilisable, dialogues
AppContext    racine de composition (injection de dépendances manuelle)
```
