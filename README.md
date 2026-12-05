


## Questions de compréhension

### Question 1

**VehiculeResponseDTO contient l'id et le statut, alors que
VehiculeRequestDTO ne les contient pas. Pourquoi ?**

Lors de la création d'un véhicule, l'id est généré
automatiquement par la base de données et le statut est
initialisé à DISPONIBLE par l'application. L'utilisateur
n'a donc pas besoin de les saisir. Par contre, ces deux
informations sont utiles lors de la consultation du véhicule.

### Question 2

**Pourquoi la conversion toDto doit-elle s'exécuter dans
la méthode @Transactional du service et pas dans le contrôleur ?**

Certaines données, comme les équipements, sont chargées
uniquement lorsqu'on y accède. En effectuant la conversion
dans le service, la session Hibernate est encore ouverte,
ce qui permet de récupérer ces données et d'éviter une
LazyInitializationException. Le contrôleur se contente
ensuite de renvoyer le DTO.

### Question 3

**Pourquoi place-t-on les contraintes de validation sur
le DTO de requête plutôt que sur l'entité Vehicule ?**

Le DTO de requête permet de vérifier les données envoyées
par l'utilisateur avant de les traiter. Cela permet aussi
de séparer les règles de saisie des contraintes liées à
la base de données et d'adapter la validation selon
l'opération réalisée.
