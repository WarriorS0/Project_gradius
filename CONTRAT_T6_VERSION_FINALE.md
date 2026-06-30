# CONTRAT

* Équipe : 6
* Contact : Antoni.Maitre@etu.univ-grenoble-alpes.fr 
* Jeu : Gradius
* version relue et précisée par M.Périn

# 1. Point technique à expliquer durant la démo

* [x] réalisation du dragon à l'aide d'entités multiples


# 2. Contrat lié au moteur de jeu

## Partie Modèle

### Géométrie
*  [x] __monde torique__
  + Explications: Torus en X et en Y
  + **Démo : Entité qui passe de haut en bas, et de gauche à droite**

*  [x] __défilement / scrolling__
  + Explications: 
    - Le vaisseau du joueur a une vitesse constante vers la droite, et le viewport a la même vitesse constante. 
    - si le vaisseau bouge dans le viewport (grâce aux contrôles du joueur), le viewport lui conserve la même vitesse tout le temps.
  + **Démo :** 
    - [ ]  Dézoom sur la map pour afficher au-delà du viewport
    - [x] affichage des vecteurs vitesses des entités/obstacles et du vaisseau
 
*  [ ] __taille de la map modifiable ?__

*  [x] __bords du monde__ 
  + Explications:  Le joueur est bloqué 
    - en haut et en bas dans le viewport via des obstacles visibles (des dunes de sable ou des murs en roche)
    - et sur les cotés via des obstacles invisibles
  + **Démo : Dézoom au-delà du viewport pour montrer que le vaisseau est bloqué**


### Génération de la map

*  [ ] __fixe__ :

*  [x] __par configuration__ :
  + Explications: 
    - Ensemble d'obstacles (entités) créés au préalable, de même dimension, 
    - choisis aléatoirement
    - placés au fur et à mesure avant le passage du viewport et supprimés après le passage du viewport.
  + **Démo : Dézoom pour voir l'apparition/disparition des obstacles quand le viewport se déplace.**

*  [x] __aléatoire__
  + **Démo : comment démontrer que c'est aléatoire?**

*  [ ] __aléatoire avec mémorisation__


### Actions

*  [ ] __annulation d'une action__

*  [ ] __résolution de conflit lorsque deux entités veulent atteindre la même case__

* [x] __collisions entre entités__
  - Explications: gérées par le moteur
  - **Démo : montrer différents types de collisions**

### Affichage et animation 

*  [x]  __barre de santé / points de vie de chaque personnage__
  + Explications: [Nombre de cœur pour le vaisseau du joueur, qui diminue à chaque collision avec des projectiles ou des obstacles. Une fois touché, le vaisseau se met à clignoter et est invincible sur un temps définit, une fois ce temps écoulé,le vaisseau revient dans un état normal. Une fois tous les cœurs consommés, le vaisseau explose et la partie est finie.]
  + Démo : [Démo de la période d'invincibilité + cœurs affichés sur l'écran]

*  [ ] __animation lors de la création / apparition__

*  [x] __animation lors de la destruction / disparition__
  + Explications: 
    - animation de destruction du vaisseau 
    - animation d'explosion des ennemies
  + **Démo : animation de destruction du vaisseau**

*  [ ] __animation en fonction de l'état du Bot (Waiting, Resting, ...)__

*  [x] __animations / affichage spécifiques__
  + Explications: 
    - Particules de sable pour le dragon, animation des armes, animation des tirs, des explosions.
  + **Démo** : Démonstration du spawn du dragon et du tir avec les armes [#MP : pas assez précis]
      - **animation sous forme de particules de sable lors de l'apparition du dragon**
      - **animation du tir avec les armes**


#### Adaptabilité = changement pendant le jeu
*  [x] changement de Stunt 
  + Explications: 
    - Changement d'arme
    - changement de façon de faire une action
  + **Démo : changement d'armes et de type de tir**  

*  [x] changement d'avatar 
  + Démo : cf. démo précédente 

*  [x] changement dynamique de bot/FSM 
  + Explications: changement de comportement  
  + **Démo**
    - À faible vie, le dragon cesse d'errer dans le tore pour attaquer le joueur (mode enragé)
    - Affichage du **mode** du bot qui passe d'un mode normal au mode enragé
      
## Partie Vue

* [ ] view port centré sur le joueur
* [x] zoom / dezoom (annoncé dans certaines démos)
* [x] scrolling
    - Explications: _le viewport avance à vitesse constante_


## Mode debug

*  [x] affichage de l'action au dessus du personnage
*  [x] affichage des bounding box    

### performances

* [x] affichage du temps entre deux _tick_ (min, max, moyenne)
* [x] affichage du temps entre deux _paint_ (min, max, moyenne)
* [x] affichage du nombre de _FPS_ (min, max, moyenne)

* [x] gestion de la charge 
  - Explication: _création d'un bot spawner avec l'automate (1)--EGG-> (1) qui génère sans fin de nouvelles entités. Ce qui permet de voir à partir de combien d'entités le moteur tombe à < 24 fps._
  - **Démo: spawner sans limite + affichage du nombre de FPS**  


## Partie `Controller` = joueur

### Joueur : Action unique _versus_ actions multiples simultanées 

* [ ] action unique
  - Explications: une action ne peut avoir lieu que lorsque la précédente est terminée
  - Démo:

* [ ] mémorisation des actions demandées
  - Explication: 
    - on mémorise les actions tapées au clavier
    - elles peuvent être jouées dans l'ordre ou bien constituer des «combo»
    - elles se périment au cours du temps
  - Démo:

* [x] actions multiples indépendantes pour le joueur
  - Explications:
    - déplacement et tir
  - **Démo: déplacement et tir simultanés**

* [ ] gestion des actions multiples compatibles/incompatibles
  - Explications: _Par exemple, double saut ou bien pendant un saut le joueur peut se diriger à droite ou à gauche_
  - Réalisation technique:
  - Démo:


## Partie Bot

* __Démo: modification du comportement des entités__ 
  - [ ] Bot en Java, en changeant de classe Bot 
  - [ ] Bot en FSM Java, en changeant de FSM Java
  - [x] Bot en GAL avec parser, en changeant le fichier `.gal` 

* [ ] __Entités composites__
  - Explications: _Par exemple, le boss est constitué de plusieurs entités_
  - Réalisation technique:
    - une entité `master` qui décide de l'action des entités `slaves`
    - que se passe t'il si l'entité `master` est détruite ?
  - Démo:

### Bot : Action unique _versus_ actions multiples simultanées 

* [x] une action à la fois pour les bots 
  - Explications: _déplacement ou tir_
  - Démo: _comportement en boucle de déplacement puis tir_

* [ ] actions multiples indépendantes pour les bots
  - Explications: _déplacement et tir_
  - Réalisation technique:
  - Démo: _déplacement et tir simultanés_


# 3. Contrat spécifique au jeu choisi

### le dragon

* [x] __Entités composites__
  - Objectifs :
    Implémentation d'un dragon composé de plusieurs parties, qui se déplace sur la map, et qui s'enrage lorsqu'il perd + de la moitié de ses PV, et change de comportement pour viser le joueur (+ boost de vitesse).
  - Réalisation technique:
    - une entité `master` qui décide de l'action des entités `slaves`
    - [#MP: que se passe t'il si l'entité `master` est détruite ?]
    - Le dragon est composé [de plusieurs entités] : d'une tête, de segments de corps, et d'une queue. 
    - La tête est l'entité dont le bot prend les décisions de mouvement pour tout le corps 
    - chaque segment suit le segment devant lui. 
    - Pour cela, on conservera un historique des positions/orientations de la tête pour les transmettre aux parties du corps
    - un léger délai sera appliqué pour les rotations et les déplacements pour permettre des mouvements fluide.
  - **Démo**
      - mouvement du dragon en mode debug pour avoir
      - l'affichage des hitbox des entités le composant


* [x] Le dragon sera la seule entité pouvant traverser le tore en Y.

* [x] automates des entités du dragon
  - Réalisation technique : On aura un automate pour la tête avec les états suivants :
	    - Mouvement
	    - Mourir
	    - Prendre des dégats [#MP: je ne crois pas que ce soit un état de l'automate]
    - un automate pour les parties du corps :
	    - Mouvement
	    - Mourir
  + **Démo**
    - montrez les automates et changer l'automate des segments pour montrer qu'ils changent alors de comportement
    - ou bien inverser les automates tête et queue     

### Implémentation de 3 armes pour le vaisseau du joueur : [#MP: seulement deux décrites]

[x] balles "classiques" : vont tout droit par rafales de 3
[x] Laser : tirs circulaires qui s'agrandissent progressivement

### Ennemis 

* [?] vaisseaux classiques, qui arrivent par vagues, avec des comportements différents. (ex: mouvement différents). Les types de vagues sont créés au préalable, puis choisies aléatoirement. 

* [?] Factory de vaisseaux : posé au sol et créé des vaisseaux ennemis

* [?] Boss final : Grosse entité composite (composée de plusieurs entités) avec beaucoup de PV, dont certaines parties génèrent des vaisseaux ou effectuent des tirs de zones.

### BONUS [#MP: j'en ai conservé que quelques uns]

* [x] Boost de vitesse : temporaire.
  -  (peut être drop par un ennemi à sa mort.) 

* [x] Power up triple shot : temporaire
* [?] vaisseaux classiques, qui arrivent par vagues, avec des comportements différents. (ex: mouvement différents). Les types de vagues sont créés au préalable, puis choisies aléatoirement. 

* [?] Factory de vaisseaux : posé au sol et créé des vaisseaux ennemis

* [?] Boss final : Grosse entité composite (composée de plusieurs entités) avec beaucoup de PV, dont certaines parties génèrent des vaisseaux ou effectuent des tirs de zones.
* [ ] Power up shield : temporaire, tank un dégat, disparaît si dégat subis [#MP: pas clair]

* [x] Système d'esquive permettant d'éviter les collisions avec les projectiles pendant un court instant (+ léger déplacement).
  - Cooldown de 3-5 secondes. [#MP: à préciser]
  - **Démo**
    - déplacement automatique du player pour éviter les collisions
    - comment prouver qu'il ne s'agit pas d'action du joueur au clavier ?  


* [ ] Système de points gagnés en tuant des ennemis

* [ ] Nouvelle arme : missiles : vont tout droit, un par un, et font plus de dégats que les balles classiques.
