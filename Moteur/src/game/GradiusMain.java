package game;

import java.awt.Dimension;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.logging.Logger;

import engine.controller.Controller;
import engine.controller.KeyManager;
import engine.controller.MouseManager;
import engine.gal.GALBot;
import engine.gal.arguments.Category;
import engine.gal.aut.AST2Aut;
import engine.gal.aut.Automaton;
import engine.graphics.BackgroundView;
import engine.graphics.FpsManager;
import engine.graphics.View;
import engine.graphics.avatars.AnimationAvatar;
import engine.graphics.hud.Anchor;
import engine.graphics.hud.AnchoredLabel;
import engine.graphics.hud.FollowerLabel;
import engine.graphics.hud.HealthBar;
import engine.graphics.hud.Hud;
import engine.graphics.hud.Label;
import engine.graphics.hud.PixelCoordinate;
import engine.geometry.ISU;
import engine.logs.LoggerManager;
import engine.move.Model;
import engine.move.Ticker;
import engine.move.Ticker.TickerListener;
import gal.ast.AST;
import gal.parser.Parser;
import game.gradius.entity.Cannon;
import game.gradius.entity.CannonSlot;
import game.gradius.entity.Dragon;
import game.gradius.entity.Enemy;
import game.gradius.entity.Ship;
import game.gradius.graphics.CannonAvatar;
import game.gradius.graphics.EnemyAvatar;
import game.gradius.graphics.ShipAvatar;
import game.gradius.graphics.TerrainGenerator;
import game.gradius.spawn.ProjectileSpawner;
import game.gradius.stunt.EnemyStunt;
import game.gradius.stunt.ShipStunt;
import oop.graphics.Canvas;
import oop.graphics.Graphics;
import oop.graphics.Graphics.Colors;
import oop.graphics.VirtualKeyCodes;
import oop.tasks.Runnable;
import oop.tasks.Runtime;
import oop.tasks.Task;

/**
 * Point d'entrée principal du jeu Gradius.
 *
 * <p>Fonctionnalités :
 * <ul>
 *   <li>Ship jouable avec cannons, dash et tir</li>
 *   <li>Spawn aléatoire d'ennemis devant le ship</li>
 *   <li>Chance de spawn d'un Dragon émergeant du terrain inférieur</li>
 *   <li>Viewport en mode rail (scrolling automatique) + confine du ship</li>
 *   <li>Labels de debug (TAB, V) et pause (P)</li>
 * </ul>
 *
 * <p>Contrôles :
 * <pre>
 *   Flèches       — déplacer le ship
 *   ESPACE        — tirer
 *   D             — dash
 *   TAB           — afficher/masquer les infos de debug
 *   V             — basculer le debug du viewport
 *   P             — pause
 * </pre>
 */
public class GradiusMain implements Runnable {

    // ── Fenêtre ──────────────────────────────────────────────────────────────
    public static final int WIDTH  = 1920;
    public static final int HEIGHT = 1080;
    private static final int FPS           = 30;
    private static final boolean FPS_LOGGING = true;

    // ── Monde ────────────────────────────────────────────────────────────────
    /** Largeur du monde en cellules (tore horizontal). */
    private static final int WORLD_W_CELLS = 256;
    /** Hauteur du monde en cellules. */
    private static final int WORLD_H_CELLS = 32;

    // ── Spawn ennemis ────────────────────────────────────────────────────────
    /** Nombre d'ennemis à faire apparaître au démarrage. */
    private static final int  ENEMY_COUNT           = 8;
    /** Distance minimale devant le ship (en cellules) pour le spawn. */
    private static final int  ENEMY_SPAWN_MIN_AHEAD = 20;
    /** Distance maximale devant le ship (en cellules) pour le spawn. */
    private static final int  ENEMY_SPAWN_MAX_AHEAD = 90;
    /**
     * Zone verticale de spawn des ennemis, exprimée en fraction de la hauteur
     * du monde. 0.15 → les ennemis évitent les 15 % du haut et du bas
     * (là où se trouve le terrain).
     */
    private static final double ENEMY_SPAWN_MARGIN_Y = 0.20;

    // ── Spawn Dragon ─────────────────────────────────────────────────────────
    /**
     * Probabilité (0–1) de faire spawner un Dragon au démarrage.
     * Mettre à 1.0 pour le garantir, 0.0 pour le désactiver.
     */
    private static final double DRAGON_SPAWN_CHANCE = 0.65;
    /** Nombre de segments du corps du Dragon. */
    private static final int    DRAGON_SEGMENTS     = 6;
    /**
     * Distance devant le ship (en cellules) à laquelle le Dragon est placé,
     * assez loin pour laisser le temps au joueur de réagir.
     */
    private static final int    DRAGON_SPAWN_AHEAD  = 60;

    // ── Profiling paint ──────────────────────────────────────────────────────
    private static final boolean PAINT_PROFILING = true;
    private static final int     NB_PAINT_SAMPLES = 96;
    private static final DecimalFormat DF_TIME  = new DecimalFormat("####00");
    private static final DecimalFormat DF_INDEX = new DecimalFormat("00");

    private static final Logger logger = LoggerManager.getLogger(GradiusMain.class.getName());

    // ── État debug ────────────────────────────────────────────────────────────
    private boolean showDebugValues = false;

    // ── Profiling ─────────────────────────────────────────────────────────────
    private final int[] paintSamples = new int[NB_PAINT_SAMPLES];
    private int paintIdx = 0;
    private int paintTime, minPaint, avgPaint, maxPaint;

    // =========================================================================
    // main
    // =========================================================================

    public static void main(String[] args) throws Exception {
        Runtime.boot(new Dimension(WIDTH, HEIGHT), new GradiusMain());
        Runtime.shutdown();
    }

    // =========================================================================
    // run
    // =========================================================================

    @Override
    public void run() throws Exception {
        logger.info("=== GradiusMain : démarrage ===");

        Task   task   = Runtime.task();
        Canvas canvas = (Canvas) task.find("canvas");

        // ── Monde ────────────────────────────────────────────────────────────
        Game  game  = new Game(WORLD_W_CELLS, WORLD_H_CELLS);
        Model model = game.model;

        // ── Interactions de catégories ────────────────────────────────────────
        Category.setInteraction(Category.Team,       Category.Team,       false);
        Category.setInteraction(Category.Team,       Category.Obstacle,   true);
        Category.setInteraction(Category.Obstacle,   Category.Team,       true);
        Category.setInteraction(Category.Team,       Category.Adversary,  true);
        Category.setInteraction(Category.Adversary,  Category.Team,       true);
        Category.setInteraction(Category.Team,       Category.Power,      true);
        Category.setInteraction(Category.Power,      Category.Team,       true);
        Category.setInteraction(Category.Projectile, Category.Obstacle,   true);
        Category.setInteraction(Category.Obstacle,   Category.Projectile, true);
        Category.setInteraction(Category.Projectile, Category.Adversary,  true);
        Category.setInteraction(Category.Adversary,  Category.Projectile, true);

        // ── Ship ──────────────────────────────────────────────────────────────
        Ship ship = new Ship();
        ship.place(game.grid.new Position(5, game.grid.height() / 2));

        Cannon topCannon    = new Cannon(CannonSlot.TOP);
        Cannon bottomCannon = new Cannon(CannonSlot.BOTTOM);
        ship.attachCannon(topCannon);
        ship.attachCannon(bottomCannon);

        model.add(ship);
        model.add(topCannon);
        model.add(bottomCannon);

        GALBot   shipBot   = new GALBot(ship);
        ship.bot(shipBot);
        ShipStunt shipStunt = new ShipStunt(model, ship, List.of(topCannon, bottomCannon));
        shipStunt.setMaxLinearSpeed(60.0);
        shipStunt.setMaxAngularSpeed(0.0);
        shipStunt.setBaseLinearSpeed(10.0, 0.0);   // scrolling automatique vers la droite

        Automaton shipAutomaton = loadAutomaton("src/game/gradius/gal/ship.gal", "Ship");
        shipBot.set(shipAutomaton);

        // ── Spawn ennemis aléatoires ──────────────────────────────────────────
        Random rng = new Random();
        List<Enemy> enemies = spawnEnemies(model, game, rng);

        // ── Spawn Dragon (probabiliste) ───────────────────────────────────────
        Dragon dragon = null;
        List<FollowerLabel> dragonDebugLabels = new ArrayList<>();

        if (rng.nextDouble() < DRAGON_SPAWN_CHANCE) {
            dragon = spawnDragon(model, game, ship);
        }

        // ── Terrain ───────────────────────────────────────────────────────────
        TerrainGenerator terrain = new TerrainGenerator(model, game.view);
        terrain.generate();

        // ── Projectiles ───────────────────────────────────────────────────────
        ProjectileSpawner projectileSpawner = new ProjectileSpawner(model, game.view);
        shipStunt.setProjectileSpawner(projectileSpawner);

        // ── Vue ───────────────────────────────────────────────────────────────
        View view = game.view;
        view.add(new ShipAvatar(ship));
        view.add(new CannonAvatar(topCannon));
        view.add(new CannonAvatar(bottomCannon));

        for (Enemy e : enemies) {
            view.add(new EnemyAvatar(e));
        }

        if (dragon != null) {
            // Les avatars du dragon sont créés par Dragon() lui-même via DragonHeadAvatar
            // et DragonBodyAvatar — rien à ajouter ici.
        }

        BackgroundView bgView = new BackgroundView(
                "src/game/gradius/graphics/map_gradius.png", 317, 204, 200, 200);
        view.setBackground(bgView::paint);

        // ── HUD ───────────────────────────────────────────────────────────────
        FpsManager fpsC = new FpsManager(task, FPS, FPS_LOGGING);
        Hud hud = new Hud();

        // Barre de vie du ship
        HealthBar health = new HealthBar(
                ship, Anchor.BOTTOM_RIGHT, new PixelCoordinate(-50, -50),
                16, Colors.white, Colors.blue);
        health.setVisibility(true);
        hud.add(health);

        // Labels debug du ship
        FollowerLabel flShipBehavior = new FollowerLabel(
                () -> ship.debugInfoBehavior(), ship,
                new PixelCoordinate(0, -25), Colors.white);
        flShipBehavior.setVisibility(false);
        hud.add(flShipBehavior);

        FollowerLabel flShipMoves = new FollowerLabel(
                () -> ship.debugInfoMove(), ship,
                new PixelCoordinate(0, 20), Colors.white);
        flShipMoves.setVisibility(false);
        hud.add(flShipMoves);

        // Labels debug du dragon (optionnels)
        // Variable finale nécessaire pour la capture dans les lambdas
        final Dragon finalDragon = dragon;
        FollowerLabel flDragonBehavior = null;
        FollowerLabel flDragonMoves    = null;
        if (finalDragon != null) {
            flDragonBehavior = new FollowerLabel(
                    () -> finalDragon.getHead().debugInfoBehavior(), finalDragon.getHead(),
                    new PixelCoordinate(0, -25), Colors.white);
            flDragonBehavior.setVisibility(false);
            hud.add(flDragonBehavior);

            flDragonMoves = new FollowerLabel(
                    () -> finalDragon.getHead().debugInfoMove(), finalDragon.getHead(),
                    new PixelCoordinate(0, 20), Colors.white);
            flDragonMoves.setVisibility(false);
            hud.add(flDragonMoves);

            dragonDebugLabels.add(flDragonBehavior);
            dragonDebugLabels.add(flDragonMoves);
        }

        // Label d'aide permanent
        Label labelHelp = new Label(
                () -> "TAB: debug | V: viewport | P: pause",
                new PixelCoordinate(6, 12), Colors.white, false);
        hud.add(labelHelp);

        // Labels de debug (masqués par défaut)
        Label labelFPS = new Label(
                () -> String.format(" FPS %s { min: %s; avg: %s; max: %s (last %ds) }",
                        fpsC.getFormattedFps(), fpsC.getFormattedMinFps(),
                        fpsC.getFormattedAvgFps(), fpsC.getFormattedMaxFps(),
                        fpsC.NB_LAST_FPS_SAVED),
                new PixelCoordinate(12, 24), Colors.white, false);
        labelFPS.setVisibility(false);
        hud.add(labelFPS);

        Label labelPaint = new Label(
                () -> String.format(" PaintTime: %sms { min: %s; avg: %s; max: %s (last %d) }",
                        DF_TIME.format(paintTime), DF_TIME.format(minPaint),
                        DF_TIME.format(avgPaint), DF_TIME.format(maxPaint),
                        NB_PAINT_SAMPLES),
                new PixelCoordinate(12, 36), Colors.white, false);
        labelPaint.setVisibility(false);
        hud.add(labelPaint);

        Label labelTick = new Label(
                () -> String.format(" TickTime: %sms { min: %s; avg: %s; max: %s (last %d) }",
                        model.getFormattedTickTime(), model.getFormattedMinTickTime(),
                        model.getFormattedAvgTickTime(), model.getFormattedMaxTickTime(),
                        model.NB_LAST_TICK_TIME_SAVED),
                new PixelCoordinate(12, 48), Colors.white, false);
        labelTick.setVisibility(false);
        hud.add(labelTick);

        // Label de pause centré
        AnchoredLabel labelPause = new AnchoredLabel(
                () -> "|| GAME IS PAUSED !", Anchor.CENTER,
                new PixelCoordinate(0, 0), Colors.white, true);
        labelPause.setVisibility(false);
        hud.add(labelPause);

        view.setHUD(hud);

        // ── Canvas / rendu ────────────────────────────────────────────────────
        canvas.set(new Canvas.PaintListener() {
            @Override public void visible(Canvas canvas) { fpsC.start(canvas); }

            @Override
            public void paint(Canvas canvas, Graphics g) {
                long t0 = System.currentTimeMillis();

                g.setColor(Colors.black);
                g.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
                view.paint(canvas, g);
                fpsC.countFrame();

                if (PAINT_PROFILING) recordPaintTime(t0, System.currentTimeMillis());
            }

            @Override public void revoked(Canvas canvas) { System.exit(0); }
        });

        // ── Toggle debug ──────────────────────────────────────────────────────
        final FollowerLabel finalDragonBehavior = flDragonBehavior;
        final FollowerLabel finalDragonMoves    = flDragonMoves;

        Runnable toggleDebug = () -> {
            showDebugValues = !showDebugValues;
            labelFPS.setVisibility(showDebugValues);
            labelPaint.setVisibility(showDebugValues);
            labelTick.setVisibility(showDebugValues);
            flShipBehavior.setVisibility(showDebugValues);
            flShipMoves.setVisibility(showDebugValues);
            if (finalDragonBehavior != null) finalDragonBehavior.setVisibility(showDebugValues);
            if (finalDragonMoves    != null) finalDragonMoves.setVisibility(showDebugValues);
            AnimationAvatar.debugCollision = showDebugValues;
        };

        // ── Clavier ───────────────────────────────────────────────────────────
        KeyManager km = new KeyManager();
        km.bind(VirtualKeyCodes.VK_TAB, toggleDebug);
        km.bind(VirtualKeyCodes.VK_V,   () -> view.toggleDebugViewPort());
        km.addDelegate(new Controller(shipStunt));
        canvas.set(km);

        // ── Souris (clic milieu = toggle debug + viewport) ────────────────────
        MouseManager mm = new MouseManager();
        mm.bind(MouseManager.BNO_MIDDLE_BUTTON_MOUSE, () -> {
            try {
                toggleDebug.run();
                view.setDebugViewPort(showDebugValues);
            } catch (Exception ex) {
                logger.severe(ex.getMessage());
            }
        });
        canvas.set(mm);

        // ── Ticker + pause ────────────────────────────────────────────────────
        Ticker ticker = new Ticker(model);
        ticker.start();
        km.bind(VirtualKeyCodes.VK_P, () -> ticker.toggleRunning());

        ticker.addListener(new TickerListener() {
            @Override public void starting() { labelPause.setVisibility(false); }
            @Override public void stopping() { labelPause.setVisibility(true);  }
        });
    }

    // =========================================================================
    // Helpers de spawn
    // =========================================================================

    /**
     * Crée {@link #ENEMY_COUNT} ennemis répartis aléatoirement devant le ship,
     * dans la zone centrale du monde (hors terrain).
     */
    private List<Enemy> spawnEnemies(Model model, Game game, Random rng) {
        List<Enemy> result = new ArrayList<>();

        int shipX = 5;   // position X initiale du ship (en cellules)
        int minY  = (int) Math.ceil (WORLD_H_CELLS * ENEMY_SPAWN_MARGIN_Y);
        int maxY  = (int) Math.floor(WORLD_H_CELLS * (1.0 - ENEMY_SPAWN_MARGIN_Y));

        for (int i = 0; i < ENEMY_COUNT; i++) {
            Enemy enemy = new Enemy();

            int ex = (shipX + ENEMY_SPAWN_MIN_AHEAD
                    + rng.nextInt(ENEMY_SPAWN_MAX_AHEAD - ENEMY_SPAWN_MIN_AHEAD))
                    % WORLD_W_CELLS;
            int ey = minY + rng.nextInt(maxY - minY + 1);

            enemy.place(game.grid.new Position(ex, ey));

            // model.add() doit précéder le Stunt : BasicStunt appelle
            // model.setStunt() dans son constructeur et vérifie que l'entité est connue.
            model.add(enemy);

            // Vitesse vers la gauche (vers le ship) avec légère variation verticale
            double vx = -(10.0 + rng.nextDouble() * 10.0);
            double vy =   (rng.nextDouble() - 0.5) * 8.0;
            EnemyStunt stunt = new EnemyStunt(model, enemy);
            stunt.setLinearSpeed(game.isu.new Vector(vx, vy));
            result.add(enemy);
        }

        return result;
    }

    /**
     * Crée un Dragon et le place juste derrière le terrain inférieur, hors écran,
     * orienté vers le haut pour qu'il donne l'impression d'émerger du sol.
     *
     * <p>Le dragon est placé {@link #DRAGON_SPAWN_AHEAD} cellules devant le ship
     * en X, et à {@code worldH} (bord inférieur, totalement caché par le terrain)
     * en Y. Son orientation est N (270°) pour qu'il monte vers le centre du monde.
     */
    private Dragon spawnDragon(Model model, Game game, Ship ship) {
        Dragon dragon = new Dragon(DRAGON_SEGMENTS);

        int spawnX = (5 + DRAGON_SPAWN_AHEAD) % WORLD_W_CELLS;

        // Y = bord inférieur du monde → caché derrière le terrain du bas
        // Le terrain BIG fait ~38 cm de haut, le monde fait ~118 cm.
        // On place le dragon exactement sur le bord : il émergera naturellement.
        double spawnY_cm = game.height_cm;

        dragon.place(game.isu.new Coord(
                spawnX * game.cmPerCell,
                spawnY_cm));

        // Orienté vers le haut (N = 270° dans le repère du moteur)
        dragon.forceOrientation(270);

        logger.info(String.format("Dragon spawné en X=%d, Y=%.1f cm (bord bas)", spawnX, spawnY_cm));
        return dragon;
    }

    // =========================================================================
    // Helpers techniques
    // =========================================================================

    private Automaton loadAutomaton(String path, String name) {
        try {
            AST ast = Parser.from_file(path);
            AST2Aut converter = new AST2Aut(ast);
            for (Automaton a : converter.getAutomata()) {
                if (a.name().equals(name)) return a;
            }
            throw new IllegalArgumentException("Automate introuvable : " + name);
        } catch (Exception e) {
            throw new RuntimeException("Impossible de charger " + path, e);
        }
    }

    private void recordPaintTime(long t0, long t1) {
        paintTime = (int) (t1 - t0);
        paintSamples[paintIdx++ % NB_PAINT_SAMPLES] = paintTime;

        int sum = 0;
        minPaint = Integer.MAX_VALUE;
        maxPaint = 0;
        for (int v : paintSamples) {
            sum += v;
            if (v > 0 && v < minPaint) minPaint = v;
            if (v > maxPaint)          maxPaint = v;
        }
        avgPaint = sum / NB_PAINT_SAMPLES;
    }
}