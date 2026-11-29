# Projet d’application de gestion des réservations personnalisable

> **Statut : idée de projet à préciser, non encore développée.** Orientation retenue : commencer par une application Android hors ligne, pour un responsable par installation, avec données locales et sauvegarde. Une synchronisation en ligne pourra être étudiée plus tard.

## 1. Présentation du projet

Créer une application Android de gestion des réservations que chaque professionnel pourra installer et personnaliser pour son activité. Dans la première version envisagée, **un responsable utilise l’application sur un téléphone**, et les données restent sur cet appareil.

Chaque professionnel pourra organiser son activité en catégories, par exemple :

- Chambres et hébergements ;
- Transport ;
- Bateaux et excursions ;
- Menus et repas ;
- Location de matériel ;
- Soins, activités ou autres services.

Ces catégories sont des exemples : l’objectif est que chaque établissement puisse choisir celles qui lui sont utiles et, à terme, en créer de nouvelles.

Dans chaque catégorie, le professionnel pourra ajouter ses propres éléments, définir leurs tarifs et, lorsque c’est nécessaire, leurs disponibilités. Il pourra gérer ses réservations dans un calendrier ou un registre et, à terme, associer plusieurs services à une même réservation.

### Exemple concret

Un établissement situé près d’un lac pourrait organiser son espace ainsi :

| Catégorie | Exemple d’élément | Prix indicatif | Type de réservation |
|---|---|---:|---|
| Chambres | Bungalow familial | 150 000 Ar / nuit | Arrivée et départ |
| Transport | Transfert depuis l’aéroport | 100 000 Ar / trajet | Date et heure |
| Bateau | Excursion sur le lac | 50 000 Ar / personne | Créneau et nombre de participants |
| Menu | Petit-déjeuner | 15 000 Ar / personne | Quantité, éventuellement date et heure |
| Autres services | Location de vélo | 20 000 Ar / jour | Date et durée |

**Ces prix sont donnés uniquement à titre d’exemple.** Chaque professionnel choisira ses propres catégories, services et tarifs.

---

## 2. Objectif principal

Permettre à chaque professionnel de gérer différentes réservations et prestations dans une seule application, **sans voir ni modifier les données des autres établissements**.

L’application doit être :

- **Simple** : compréhensible par une personne qui n’est pas technicienne ;
- **Personnalisable** : catégories, services, prix et disponibilités adaptés à chaque activité ;
- **Hors ligne** : les fonctions principales restent utilisables sans connexion Internet ;
- **Sécurisée et sauvegardable** : les données locales et les copies de sauvegarde doivent être protégées ;
- **Évolutive** : de nouvelles fonctions peuvent être ajoutées sans perdre les données existantes ;
- **Utilisable sur téléphone** : Android en priorité, avec une interface adaptée aux écrans mobiles.

---

## 3. À qui s’adresse l’application ?

Le secteur n’est pas encore arrêté. L’application pourrait intéresser, selon les fonctions développées :

- Des hôtels, maisons d’hôtes et bungalows ;
- Des organisateurs d’excursions ou de sorties en bateau ;
- Des entreprises de transport ;
- Des restaurants ou prestataires de repas ;
- Des loueurs de matériel ;
- D’autres professionnels qui gèrent des créneaux, des ressources ou des prestations.

Un même professionnel peut proposer **plusieurs types de services à la fois**. Les catégories ne correspondent donc pas forcément à des entreprises différentes : elles organisent les services **à l’intérieur d’un même espace**.

### Point à préciser plus tard

La première version pourrait s’adresser aux professionnels pour qu’ils enregistrent eux-mêmes leurs réservations. La possibilité pour des clients de réserver directement en ligne reste une fonctionnalité à décider séparément ; ce n’est pas une obligation pour commencer.

---

## 4. Organisation générale

### 4.1 Une application installée chez chaque professionnel

Pour commencer, chaque professionnel installe l’application sur **son propre téléphone Android** et configure son espace : catégories, services, prix et réservations. Les données de deux professionnels sur deux téléphones distincts ne sont pas stockées dans une base commune en ligne.

```text
Téléphone du professionnel A        Téléphone du professionnel B
├── Catégories A                   ├── Catégories B
├── Services et prix A             ├── Services et prix B
└── Réservations A                 └── Réservations B
```

Cette séparation dépend de la sécurité des appareils et des sauvegardes : si un téléphone est partagé ou si un fichier d’export est divulgué, une autre personne peut potentiellement voir les données. L’application ne doit pas promettre une protection absolue.

**Périmètre initial :** un établissement et un responsable par installation. La gestion de plusieurs établissements sur un même téléphone reste une option à décider et n’est pas supposée incluse.

### 4.2 Comptes, protection et accès

La première version locale n’a pas forcément besoin de créer un compte en ligne. Elle peut s’appuyer sur le verrouillage du téléphone et, si cette fonction est développée, proposer un verrouillage supplémentaire par code ou biométrie.

Un simple écran demandant un code ne chiffre pas automatiquement les données : le mécanisme de protection doit être conçu et testé. Les comptes individuels, les invitations d’employés et les rôles deviendraient nécessaires si plusieurs personnes accèdent au même établissement en ligne.

---

## 5. Fonctions envisagées

### 5.1 Configuration de l’établissement

Après installation, le responsable pourrait :

1. Créer son espace directement sur le téléphone, sans inscription en ligne obligatoire ;
2. Saisir le nom de son activité ;
3. Choisir sa devise et son fuseau horaire ;
4. Créer ou sélectionner les catégories dont il a besoin ;
5. Ajouter ses premiers services, ressources et tarifs ;
6. Configurer puis tester une sauvegarde vers un autre emplacement.

Un compte ou une adresse e-mail ne serait nécessaire que si une fonction en ligne choisie plus tard l’exige.

### 5.2 Catégories personnalisables

Chaque établissement pourrait :

- Créer une catégorie avec un nom, par exemple « Bateau » ;
- Renommer une catégorie ;
- Choisir son ordre d’affichage ;
- La désactiver ou l’archiver si elle n’est plus utilisée ;
- Ajouter plusieurs services dans une catégorie.

**Exemple :** catégorie « Bateau » contenant « Transfert », « Excursion au coucher du soleil » et « Location privée ».

Il faudra définir les règles de suppression : une catégorie ou un service déjà utilisé dans des réservations devrait généralement être **archivé plutôt que supprimé**, afin de conserver l’historique.

### 5.3 Services, produits et ressources

Un élément pourrait comporter, selon les besoins :

- Un nom et une description ;
- Sa catégorie ;
- Un prix et une devise ;
- Une unité de tarification : par nuit, trajet, personne, heure, jour, unité ou forfait ;
- Un statut actif ou inactif ;
- Des disponibilités et, si nécessaire, une capacité ;
- Des notes ou des options.

Il est important de distinguer le **service commercialisé** de la **ressource physique**, lorsque c’est nécessaire :

- « Excursion en bateau » est un service ;
- « Bateau n° 1 » est une ressource qui peut avoir une capacité ;
- « Chambre familiale » peut être une catégorie de chambres, tandis que « Chambre 101 » est une chambre précise.

Ce détail permet d’éviter de proposer la même ressource à deux clients lorsque cela n’est pas possible.

### 5.4 Réservations

Une réservation pourrait contenir :

- Le nom du client et, si utile, ses coordonnées ;
- L’établissement auquel elle appartient ;
- La date de création et un numéro de référence ;
- Un ou plusieurs services réservés ;
- Les dates, heures, quantités ou personnes selon le service ;
- Le montant total ;
- Un acompte, un solde et un statut de paiement ;
- Un statut de réservation et des notes.

Les informations sensibles demandées doivent rester limitées à ce qui est réellement utile. Les coordonnées client doivent être protégées.

### 5.5 Plusieurs services dans une réservation

À terme, une seule réservation pourrait regrouper plusieurs prestations. Par exemple :

```text
Réservation de Mme Rabe
├── Bungalow : 2 nuits × 150 000 Ar = 300 000 Ar
├── Transport : 1 trajet × 100 000 Ar = 100 000 Ar
└── Petit-déjeuner : 2 personnes × 15 000 Ar = 30 000 Ar

Total : 430 000 Ar
Acompte : 200 000 Ar
Solde : 230 000 Ar
```

Les calculs exacts, les éventuelles taxes et les unités devront être précisés avant développement. Si le tarif d’un service change après la réservation, l’historique devrait normalement conserver **le prix appliqué au moment de la réservation**.

### 5.6 Calendrier et registre

Vues possibles :

- Calendrier par jour, semaine ou mois ;
- Liste des réservations à venir ;
- Recherche par client, référence ou service ;
- Filtre par catégorie, service ou statut ;
- Arrivées et départs pour l’hébergement ;
- Créneaux pour les bateaux, transports ou activités.

Toutes les catégories n’ont pas forcément le même type de calendrier. Une chambre se réserve souvent par nuit, alors qu’un transfert se réserve à une heure et qu’un menu peut être une quantité ajoutée à une réservation. L’interface devra prendre ces différences en compte.

### 5.7 Disponibilité et conflits

Le système doit éviter de réserver au-delà de la disponibilité réelle :

- **Chambre unique** : pas de chevauchement pour une même chambre ;
- **Bateau avec plusieurs places** : ne pas dépasser la capacité disponible ;
- **Transport** : tenir compte du véhicule ou du créneau si le professionnel souhaite gérer cette contrainte ;
- **Service sans capacité limitée** : ne pas bloquer artificiellement une réservation si aucune limite n’a été définie ;
- **Menu** : éventuellement gérer une quantité maximale, si le professionnel active cette option.

Pour l’hébergement, une règle habituelle est de compter les nuits **de l’arrivée incluse au départ exclu**. Par exemple, une chambre libérée le 12 peut être réservée de nouveau à partir du 12. Les horaires et autres règles éventuelles restent à définir.

**Point technique essentiel :** vérifier les conflits dans la base locale au moment de l’enregistrement, avec une opération atomique adaptée. Sur un seul téléphone, cela protège les écritures locales concurrentes ; cela ne protège pas contre les réservations enregistrées séparément sur un autre appareil. Si une synchronisation est ajoutée, il faudra aussi vérifier les conflits côté serveur.

### 5.8 Tableau de bord

Indicateurs possibles, selon le type d’activité :

- Nombre de réservations ;
- Arrivées et départs ;
- Taux d’occupation des chambres ;
- Prestations réservées pour la journée ;
- Montants prévus, acomptes reçus et soldes restants.

Chaque indicateur devra expliquer clairement **ce qu’il calcule et sur quelle période**. Par exemple, un montant réservé n’est pas forcément un montant encaissé.

### 5.9 Sauvegarde, restauration et transfert

La sauvegarde est une fonction essentielle de la première version : les données locales peuvent disparaître si le téléphone est perdu, cassé, réinitialisé ou si les données de l’application sont effacées. Une désinstallation peut également supprimer la base locale.

Fonctions à prévoir et à tester :

- Bouton **« Exporter une sauvegarde »** contenant les catégories, services, ressources, tarifs et réservations nécessaires ;
- Choix par l’utilisateur d’un emplacement de sauvegarde, puis copie vers un **autre support** : ordinateur, clé externe compatible ou stockage en ligne choisi par lui ;
- Bouton **« Restaurer une sauvegarde »**, notamment sur un nouveau téléphone ;
- Sauvegardes chiffrées, avec un mot de passe de sauvegarde distinct, si cette protection est développée et testée ; ne jamais prétendre qu’un fichier est chiffré avant sa mise en œuvre ;
- Avertissement clair : si le mot de passe d’une sauvegarde réellement chiffrée est perdu et qu’aucune récupération n’a été conçue, elle peut devenir impossible à restaurer ;
- Vérification de l’intégrité et de la version du fichier avant restauration ; indication claire que la restauration **remplace** les données existantes si tel est le comportement retenu, avec confirmation et proposition d’une sauvegarde préalable ;
- Tests réguliers de restauration sur un autre appareil et contrôle de compatibilité après les mises à jour.

L’export manuel n’est pas une sauvegarde automatique : l’utilisateur doit penser à le faire et à vérifier sa copie. Un export CSV lisible peut être utile, mais ne doit pas être confondu avec une sauvegarde complète restaurable.

---

## 6. Règles de sécurité indispensables

Les réservations peuvent contenir des noms, téléphones, adresses e-mail et informations financières. Leur protection est nécessaire même sans serveur.

### 6.1 Protection locale

- Utiliser le stockage privé de l’application et le verrouillage du téléphone ;
- Étudier un verrouillage supplémentaire par code ou biométrie ; un simple écran de code ne remplace pas le chiffrement ;
- Prévoir le chiffrement des données locales si nécessaire, avec une gestion sûre des clés adaptée à Android ;
- Ne pas afficher ou exporter plus de données personnelles que nécessaire ;
- Éviter de conserver des secrets en clair dans le code de l’application ;
- Prévenir que les données d’un téléphone accessible à d’autres personnes ou compromis ne sont pas automatiquement protégées.

### 6.2 Protection des sauvegardes

- Éviter d’envoyer des données clients dans des groupes ou à des personnes non autorisées ;
- Concevoir des sauvegardes chiffrées et une gestion de mot de passe utilisable lors d’une restauration sur **un autre appareil** ;
- Conserver les sauvegardes dans un endroit distinct et sécurisé ;
- Tester la restauration et expliquer les conséquences de la perte du mot de passe.

Une clé liée seulement à l’ancien téléphone ne suffit pas à restaurer sur un nouveau téléphone : les détails de chiffrement et de récupération doivent être conçus soigneusement.

### 6.3 Historique et conservation

Conserver le prix appliqué à une réservation, confirmer les suppressions importantes et définir une durée raisonnable de conservation. Un historique détaillé des modifications pourra être ajouté selon les besoins.

### 6.4 Si une version en ligne est ajoutée

La version multi-appareils exigera des comptes individuels, des autorisations par établissement et des contrôles effectués par le serveur pour **chaque** accès. Le serveur devra empêcher l’accès aux données d’un autre établissement, même si une requête est modifiée. Utiliser HTTPS et prévoir la révocation des sessions. Un code unique partagé pour tous les professionnels ne serait pas adapté.

### 6.5 Confidentialité et conformité

Examiner les obligations applicables selon les pays concernés : information des personnes, durée de conservation, suppression, accès et incidents. Une revue adaptée pourra être nécessaire avant une exploitation commerciale.

---

## 7. Fonctionnement hors ligne et synchronisation future

### Première version : un téléphone, une base locale

Après installation, le responsable utilise les fonctions principales sans Internet : catégories, tarifs, calendrier et réservations sont enregistrés localement. Aucun serveur n’est requis pour ces opérations.

Il n’y a **pas de synchronisation automatique** entre appareils. Deux téléphones qui ont chacun une copie de la même base ne voient pas les modifications de l’autre et peuvent créer des réservations contradictoires.

### Transférer ses données vers un nouveau téléphone

Le transfert envisagé passe par l’export d’une sauvegarde, son déplacement sécurisé, puis sa restauration. Cela crée une copie à un instant donné ; ce n’est pas une synchronisation. Avant de continuer sur le nouveau téléphone, le responsable doit cesser d’utiliser l’ancienne copie pour éviter des divergences.

### Évolution possible : partage en ligne

Une option future pourrait permettre à plusieurs employés d’un même établissement de partager les données. Elle nécessiterait Internet, un serveur, des comptes, des droits, une isolation entre établissements, un budget et des contrôles de conflits côté serveur.

On pourrait commencer par une actualisation périodique, ou étudier une connexion temps réel. La fusion de modifications saisies hors ligne sur plusieurs appareils est un problème distinct et complexe : elle ne devra pas être promise sans conception et tests spécifiques.

---

## 8. Application Android et autres supports

### Première cible : application Android hors ligne

L’application Android installable contient son interface et utilise une base de données locale sur le téléphone. Il ne s’agit pas simplement d’un raccourci vers le site Vandà Beach : ce site dépend actuellement de Cloudflare et d’Internet pour ses données partagées.

Il faudra choisir la technologie de développement, créer et signer l’application, tester les mises à jour et les migrations de données, ainsi que différents modèles de téléphones. L’installation de l’application et ses mises à jour peuvent nécessiter Internet ; ses fonctions locales doivent ensuite marcher hors ligne.

Une publication sur Google Play nécessite un compte développeur et le respect des règles et éventuels frais applicables. Une distribution hors Play Store est également possible sous réserve des règles de sécurité et des contraintes d’installation Android.

### Plus tard : iPhone, ordinateur ou version en ligne

Une version iPhone, web ou ordinateur peut être étudiée ensuite ; les données locales Android n’y seront pas automatiquement disponibles. Une compatibilité de sauvegarde ou une synchronisation exigerait un développement spécifique.

---

## 9. Piste d’architecture technique

Cette section est une proposition à valider, non une application déjà développée.

### Architecture de départ : locale

```text
Téléphone Android du responsable
├── Interface de l’application
├── Règles de validation et de disponibilité
├── Base locale privée (par exemple SQLite)
│   ├── Établissement et catégories
│   ├── Services, ressources et tarifs
│   └── Réservations et lignes de réservation
└── Export et restauration d’une sauvegarde
        └── Copie sécurisée sur un autre support, choisie par l’utilisateur
```

L’application doit effectuer les contrôles et écritures importantes de façon fiable dans la base locale, puis prévoir des migrations de schéma qui conservent les données lors des mises à jour. SQLite ou une bibliothèque construite au-dessus sont des pistes à évaluer, pas des choix imposés.

### Architecture ultérieure : option en ligne

Cloudflare Workers et D1, ou un autre fournisseur, pourraient être étudiés pour ajouter plus tard des comptes et une base partagée. Il faudrait alors choisir entre données de plusieurs établissements dans une base commune avec contrôle strict par établissement, ou stockage séparé, selon les coûts, quotas et besoins de sécurité.

Une version connectée exigera la validation des autorisations et des conflits côté serveur ; une base locale ou un contrôle d’interface ne suffit pas. Les sauvegardes et la restauration resteront nécessaires.

### Différence avec Vandà Beach

Le site Vandà Beach actuel est un site en ligne pour un établissement. Il peut inspirer l’interface, mais son code et sa base Cloudflare ne deviennent pas automatiquement une application Android hors ligne. Ne pas modifier ou supprimer ses données existantes sans sauvegarde et procédure de migration.

---

## 10. Modèle de données indicatif

Le modèle exact dépendra des choix techniques, mais les éléments suivants donnent une base de réflexion.

| Élément | Rôle |
|---|---|
| Responsable local | La personne qui utilise l’installation ; un compte en ligne n’est pas obligatoire au départ |
| Établissement | L’espace privé d’une entreprise |
| Appartenance et rôle | Fonction future si plusieurs comptes partagent un établissement en ligne |
| Catégorie | Un groupe personnalisé, comme « Chambres » ou « Bateau » |
| Service | Une prestation ou un élément réservable, avec ses règles et son tarif |
| Ressource | Une chambre, un bateau, un véhicule ou une autre capacité physique si nécessaire |
| Réservation | Le dossier principal d’une réservation |
| Ligne de réservation | Un service, une quantité, des dates et un prix associés à une réservation |
| Paiement | Un acompte ou autre règlement, si cette fonction est ajoutée |
| Historique d’action | Une trace de certaines modifications, si cette fonction est ajoutée |

Chaque donnée métier doit être associée au bon établissement, directement ou par une relation vérifiée. Le détail des tables, index et contraintes doit être conçu et testé par rapport aux règles réelles de réservation.

---

## 11. Proposition de première version

1. Application Android utilisable **hors ligne**, pour un responsable et un établissement par installation ;
2. Configuration locale du nom, de la devise et du fuseau horaire ;
3. Catégories personnalisées ;
4. Ajout et modification de services, ressources et tarifs ;
5. Réservations avec dates et coordonnées essentielles ;
6. Calendrier et liste de réservations ;
7. Vérification atomique des conflits **sur l’appareil** pour un premier type de ressource ;
8. Conservation du tarif appliqué à chaque réservation ;
9. Export et restauration d’une sauvegarde complète, protégée et testée sur un autre téléphone ;
10. Interface indiquant clairement où les données sont stockées et comment les sauvegarder.

Le périmètre exact des services et la méthode de chiffrement des sauvegardes doivent être définis avant le développement ; ces fonctions ne sont pas encore réalisées.

### Ce qui peut attendre

- Comptes en ligne, employés, partage multi-appareils et synchronisation ;
- Paiement en ligne ou place de marché publique ;
- Publication sur une boutique d’applications ;
- SMS, WhatsApp, facturation avancée ou comptabilité ;
- Règles complexes de capacité, stocks et tarification ;
- Applications iPhone et ordinateur.

---

## 12. Étapes proposées pour réaliser le projet

### Étape 1 — Définir le besoin

Choisir les premiers types de services à tester, leurs prix et règles de disponibilité. Confirmer le périmètre « un responsable, un appareil, un établissement » et les données personnelles réellement nécessaires.

### Étape 2 — Dessiner les écrans

Préparer des maquettes : configuration initiale, accueil, calendrier, catégories et services, réservation, export et restauration.

### Étape 3 — Développer la version Android locale

Construire l’interface, la base locale, la validation des réservations, les protections et la sauvegarde. Prévoir les migrations de données dès les premières mises à jour.

### Étape 4 — Tester hors ligne et restaurer

Tester sur plusieurs téléphones, sans Internet, avec des données fictives. Exporter, déplacer et restaurer une sauvegarde sur un second appareil. Tester les erreurs, l’interruption d’une restauration et les mises à jour.

### Étape 5 — Faire tester à quelques professionnels

Observer l’utilisation réelle avec des données de test et corriger les problèmes avant toute utilisation critique ou collecte de vraies données clients.

### Étape 6 — Évoluer si nécessaire

Étudier les comptes, la synchronisation, l’accès multi-employés et d’autres plateformes seulement lorsque le besoin et le financement sont clairs.

---

## 13. Tests importants avant utilisation réelle

### Fonctionnement local

- [ ] L’application s’ouvre et les opérations principales fonctionnent sans réseau après installation.
- [ ] Catégories, tarifs et réservations sont conservés après fermeture et redémarrage du téléphone.
- [ ] Une mise à jour de l’application conserve les données et applique correctement les migrations.
- [ ] Un téléphone différent ne reçoit aucune donnée automatiquement.

### Réservations

- [ ] Deux réservations incompatibles d’une même chambre sont refusées sur l’appareil.
- [ ] Deux chambres différentes peuvent être réservées aux mêmes dates.
- [ ] La règle d’arrivée et de départ choisie fonctionne correctement.
- [ ] Le prix historique d’une réservation ne change pas silencieusement.
- [ ] Les limites de capacité activées sont respectées.

### Sauvegarde et restauration

- [ ] L’export contient toutes les données nécessaires et peut être copié hors du téléphone.
- [ ] La restauration fonctionne sur un autre appareil compatible, sans accès à l’ancien appareil.
- [ ] Les fichiers corrompus, les mauvais mots de passe et les versions incompatibles sont gérés clairement.
- [ ] Si la restauration remplace les données, un avertissement et une confirmation sont affichés.
- [ ] Une interruption de restauration ne laisse pas une base incohérente.
- [ ] Le chiffrement et la gestion des clés sont vérifiés s’ils sont proposés.

### Sécurité et expérience

- [ ] Les écrans sont lisibles sur plusieurs tailles et versions Android.
- [ ] Les données privées et sauvegardes sont protégées selon les mécanismes réellement implémentés.
- [ ] Les suppressions importantes sont confirmées ou récupérables selon les règles choisies.
- [ ] L’application informe l’utilisateur qu’aucune synchronisation automatique n’est active.

### Si une option en ligne est créée plus tard

- [ ] Chaque demande vérifie l’identité, le rôle et l’établissement côté serveur.
- [ ] Un établissement ne peut accéder aux données d’un autre, même par une requête modifiée.
- [ ] Les réservations simultanées de plusieurs appareils sont contrôlées atomiquement côté serveur.
- [ ] Les conflits, les quotas et les coupures réseau sont gérés et affichés clairement.

---

## 14. Coûts et limites à anticiper

### Version locale

Les opérations locales n’utilisent pas les quotas ni l’hébergement d’un serveur Cloudflare. Le nombre de professionnels qui installent l’application ne provoque donc pas, à lui seul, des requêtes sur une base centrale.

Cela ne signifie pas que tout le projet est gratuit : il faut prévoir le développement, les tests, les mises à jour, l’assistance et éventuellement les frais de publication ou de distribution. Les utilisateurs ont besoin d’un téléphone compatible et de suffisamment d’espace de stockage. Un service de sauvegarde en ligne choisi par l’utilisateur peut avoir ses propres coûts.

### Version en ligne éventuelle

Une synchronisation ou des comptes centralisés entraîneraient des frais potentiels de serveur, base de données, stockage, sauvegardes, e-mails et surveillance. Les quotas et tarifs doivent être vérifiés lors du lancement : une offre gratuite peut aider à prototyper, mais ne garantit pas la gratuité à grande échelle.

---

## 15. Questions à décider plus tard

### Produit

1. Quels professionnels testeront la première version ?
2. Les clients pourront-ils réserver eux-mêmes ou seulement contacter le professionnel ?
3. Quelles catégories et unités de prix sont indispensables au départ ?
4. Un service peut-il utiliser plusieurs ressources en même temps ?
5. La réservation de plusieurs services ensemble est-elle nécessaire dès la première version ?
6. Quelles informations client sont réellement nécessaires ?
7. Faut-il gérer les stocks, les capacités ou les quantités disponibles ?

### Accès et sécurité

8. Si des comptes en ligne sont ajoutés, comment seront-ils créés et récupérés ?
9. Si plusieurs employés sont autorisés, quels rôles seront nécessaires ?
10. Combien de temps conserver les données et comment les supprimer ?
11. Qui peut consulter les journaux et exporter les données ?

### Technique et exploitation

12. Quelle technologie Android et quelle base locale choisir ?
13. Comment chiffrer et restaurer une sauvegarde sur un nouveau téléphone ?
14. Un espace unique par installation suffit-il au départ ?
15. Faut-il ultérieurement une synchronisation ou plusieurs utilisateurs ?
16. Comment gérer les migrations, l’assistance et les coûts éventuels ?
17. Quand et sous quelle forme distribuer l’application Android ?

### Modèle commercial éventuel

18. L’application sera-t-elle gratuite, payante ou proposée avec plusieurs offres ?
19. Qui fournira l’assistance et la maintenance ?
20. Quelle politique de résiliation et d’export des données proposer aux professionnels ?

---

## 16. Résumé

L’objectif est une application Android où chaque professionnel organise ses services en catégories personnalisables : chambres, transports, bateaux, menus et autres prestations.

La première version envisagée fonctionnerait **hors ligne sur un seul téléphone**, pour un responsable, avec stockage local et sauvegarde restaurable. Elle ne synchroniserait pas automatiquement les appareils et ne nécessiterait pas de serveur pour les opérations locales.

Les priorités sont :

1. Personnalisation des catégories, services et tarifs ;
2. Réservations fiables et contrôles de conflits sur l’appareil ;
3. Protection des données et sauvegarde testée sur un autre support ;
4. Application simple, avec migration des données lors des mises à jour ;
5. Éventuelle synchronisation en ligne plus tard, avec comptes, permissions, sécurité et budget adaptés.

Le projet reste à concevoir et développer. Le site Vandà Beach actuel reste distinct et continue de fonctionner en ligne.
