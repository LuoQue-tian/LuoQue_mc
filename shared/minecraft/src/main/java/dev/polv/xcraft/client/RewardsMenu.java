package dev.polv.xcraft.client;

import dev.polv.xcraft.Xcraft;
import dev.polv.xcraft.config.*;
import dev.polv.xcraft.local.LocalAccess;
import java.util.*;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/** Mob and XP pages write server-owned settings, without commands or permission changes. */
public final class RewardsMenu extends MenuScreen {
    private record Entry(String id, String name) {}
    private final boolean experience;
    private final List<Entry> entries = new ArrayList<>();
    private final List<Button> cells = new ArrayList<>(), actions = new ArrayList<>();
    private final Map<Multiplier, EditBox> globals = new EnumMap<>(Multiplier.class);
    private final Map<Multiplier, Integer> values = new EnumMap<>(Multiplier.class);
    private Map<String, Integer> rules = Map.of();
    private MinecraftServer server;
    private UUID owner;
    private boolean ready, busy, onlyConfigured;
    private Entry selected;
    private EditBox search, value;
    private Button save, reset, previous, next;
    private int left, full, listWidth, panelX, page, pages = 1, count;
    private Component message = text("loading");
    private int messageColor = 0xffe0c080;

    public RewardsMenu(boolean experience) { super(text("title")); this.experience = experience; }
    private static Component text(String key, Object... args) { return Component.translatable("xcraft.ui." + key, args); }

    @Override protected void init() {
        if (!WindowHintScreen.fits(width, height)) { openMenu(new WindowHintScreen()); return; }
        if (server == null) {
            server = minecraft.getSingleplayerServer();
            if (minecraft.player != null) owner = minecraft.player.getUUID();
        }
        full = Math.min(580, width - 24); left = (width - full) / 2;
        listWidth = full * 3 / 5; panelX = left + listWidth + 12;
        actions.clear(); globals.clear(); cells.clear();
        for (Button b : MenuTabs.create(width, experience ? 2 : 1, this::openMenu)) addRenderableWidget(b);
        Multiplier[] choices = experience ? new Multiplier[]{Multiplier.XP}
            : new Multiplier[]{Multiplier.MOBS, Multiplier.HOSTILE, Multiplier.PASSIVE};
        int cardWidth = (full - (choices.length - 1) * 8) / choices.length;
        for (int i = 0; i < choices.length; i++) {
            Multiplier m = choices[i]; int x = left + i * (cardWidth + 8);
            EditBox field = addRenderableWidget(new EditBox(font, x, 84, Math.min(90, cardWidth - 8), 20, text("setting." + m.commandName)));
            field.setMaxLength(3);
            field.setValue(String.valueOf(values.getOrDefault(m, m.min)));
            field.setTooltip(Tooltip.create(text(m.min == 0 ? "inherit_hint" : "invalid_range")));
            globals.put(m, field);
            Button button = addRenderableWidget(Button.builder(text("save"), b -> submitGlobal(m))
                .bounds(x, 108, Math.min(90, cardWidth - 8), 20).build());
            actions.add(button);
        }
        if (!experience) {
            if (entries.isEmpty()) {
                for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
                    String id = BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
                    if (id.startsWith("minecraft:") && type.getCategory() != MobCategory.MISC)
                        entries.add(new Entry(id, type.getDescription().getString()));
                }
                entries.sort(Comparator.comparing(Entry::id));
            }
            search = addRenderableWidget(new EditBox(font, left, 139, listWidth - 4, 20, text("search_mobs")));
            search.setHint(text("search_mobs")); search.setMaxLength(128);
            search.setResponder(q -> { page = 0; refresh(); });
            addRenderableWidget(Button.builder(text("configured_only"), b -> {
                onlyConfigured = !onlyConfigured;
                b.setMessage(text(onlyConfigured ? "all_entries" : "configured_only")); page = 0; refresh();
            }).bounds(panelX, 139, full - listWidth - 12, 20).build());
            int panelWidth = full - listWidth - 12;
            value = addRenderableWidget(new EditBox(font, panelX, 190, panelWidth, 20, text("multiplier")));
            value.setMaxLength(3);
            save = addRenderableWidget(Button.builder(text("save"), b -> submitMob(false))
                .bounds(panelX, 214, panelWidth, 20).build());
            reset = addRenderableWidget(Button.builder(text("inherit"), b -> submitMob(true))
                .bounds(panelX, 238, panelWidth, 20).build());
            previous = addRenderableWidget(Button.builder(text("previous"), b -> { page--; refresh(); })
                .bounds(left, height - 50, 65, 20).build());
            next = addRenderableWidget(Button.builder(text("next"), b -> { page++; refresh(); })
                .bounds(left + 69, height - 50, 65, 20).build());
        }
        addRenderableWidget(Button.builder(text("back"), b -> onClose())
            .bounds(left + full - 90, height - 50, 90, 20).build());
        refresh();
        if (!ready) load();
    }
    private void feedback(String key, boolean error) { message = text(key); messageColor = error ? 0xffff8888 : 0xff99e3ac; }
    private void respond(Runnable action) {
        minecraft.execute(() -> { if (currentScreen() == this && minecraft.getSingleplayerServer() == server) action.run(); });
    }
    private void load() {
        if (server == null || owner == null) { feedback("local_only", true); return; }
        server.execute(() -> {
            if (!LocalAccess.allowed(server, owner)) { respond(() -> feedback("owner_only", true)); return; }
            Map<Multiplier, Integer> snapshot = new EnumMap<>(Multiplier.class);
            for (Multiplier m : Multiplier.values()) snapshot.put(m, XcraftConfig.get(m));
            Map<String, Integer> mobRules = XcraftConfig.overrides(Overrides.MOB);
            respond(() -> {
                values.putAll(snapshot); rules = mobRules; ready = true;
                globals.forEach((m, field) -> field.setValue(String.valueOf(values.get(m))));
                feedback("rewards_ready", false); refresh();
            });
        });
    }
    private Integer parse(EditBox field, int min) {
        try {
            int n = Integer.parseInt(field.getValue().trim());
            if (n >= min && n <= 64) return n;
        } catch (NumberFormatException ignored) {}
        feedback(min == 0 ? "invalid_inherit_range" : "invalid_range", true);
        return null;
    }
    private void submitGlobal(Multiplier m) {
        if (!ready || busy) return;
        Integer n = parse(globals.get(m), m.min);
        if (n != null) write(() -> XcraftConfig.set(m, n));
    }
    private void submitMob(boolean inherit) {
        if (!ready || busy || selected == null) return;
        Integer n = inherit ? 0 : parse(value, 1);
        if (n != null) {
            String id = selected.id;
            write(() -> XcraftConfig.setOverride(Overrides.MOB, id, n));
        }
    }
    private void write(Runnable update) {
        busy = true; feedback("saving", false); refresh();
        server.execute(() -> {
            if (!LocalAccess.allowed(server, owner)) {
                respond(() -> { busy = false; feedback("session_changed", true); refresh(); }); return;
            }
            try {
                update.run();
                Map<String, Integer> snapshot = XcraftConfig.overrides(Overrides.MOB);
                Map<Multiplier, Integer> global = new EnumMap<>(Multiplier.class);
                for (Multiplier m : Multiplier.values()) global.put(m, XcraftConfig.get(m));
                Xcraft.LOGGER.info("Local rewards menu saved settings without changing vanilla permissions");
                respond(() -> {
                    values.putAll(global); rules = snapshot; busy = false;
                    feedback("settings_saved", false); refresh();
                });
            } catch (RuntimeException e) {
                Xcraft.LOGGER.error("Could not save rewards settings", e);
                respond(() -> { busy = false; feedback("save_failed", true); refresh(); });
            }
        });
    }
    private void refresh() {
        actions.forEach(b -> b.active = ready && !busy);
        if (experience || search == null) return;
        cells.forEach(this::removeWidget); cells.clear();
        String query = search.getValue().trim().toLowerCase(Locale.ROOT);
        List<Entry> matches = entries.stream().filter(e -> e.id.contains(query) || e.name.toLowerCase(Locale.ROOT).contains(query))
            .filter(e -> !onlyConfigured || rules.containsKey(e.id)).toList();
        if (selected == null || !matches.contains(selected)) selected = matches.isEmpty() ? null : matches.get(0);
        count = matches.size();
        int capacity = Math.max(1, (height - 232) / 24);
        pages = Math.max(1, (count + capacity - 1) / capacity); page = Math.max(0, Math.min(page, pages - 1));
        for (int i = page * capacity; i < Math.min(count, (page + 1) * capacity); i++) {
            Entry entry = matches.get(i);
            String suffix = rules.containsKey(entry.id) ? " x" + rules.get(entry.id) : "";
            Button b = addRenderableWidget(Button.builder(Component.literal(entry.name + suffix), button -> {
                selected = entry; value.setValue(String.valueOf(rules.getOrDefault(entry.id, 1)));
            }).bounds(left, 164 + (i - page * capacity) * 24, listWidth - 4, 22).build());
            b.setTooltip(Tooltip.create(Component.literal(entry.id)));
            cells.add(b);
        }
        if (value != null && !value.isFocused()) value.setValue(String.valueOf(selected == null ? 1 : rules.getOrDefault(selected.id, 1)));
        save.active = reset.active = ready && !busy && selected != null;
        previous.active = page > 0; next.active = page + 1 < pages;
    }
    @Override public void drawBackground(MenuGraphics g, int x, int y, float delta) { g.fill(0, 0, width, height, 0x99000000); }
    @Override public void draw(MenuGraphics g, int x, int y, float delta) {
        g.fill(left - 10, 12, left + full + 10, height - 12, 0xdd101923);
        g.drawCenteredString(font, title, width / 2, 22, 0xffe5f2ff);
        super.draw(g, x, y, delta);
        Multiplier[] choices = experience ? new Multiplier[]{Multiplier.XP}
            : new Multiplier[]{Multiplier.MOBS, Multiplier.HOSTILE, Multiplier.PASSIVE};
        int cardWidth = (full - (choices.length - 1) * 8) / choices.length;
        for (int i = 0; i < choices.length; i++)
            g.drawString(font, text("setting." + choices[i].commandName), left + i * (cardWidth + 8), 70, 0xffe5f2ff);
        if (experience) {
            int yy = 147;
            for (var line : font.split(text("xp_hint"), full - 12)) { g.drawString(font, line, left, yy, 0xffb8cadd); yy += 13; }
        } else {
            if (selected != null) {
                g.drawString(font, font.plainSubstrByWidth(selected.name, full - listWidth - 12), panelX, 168, 0xffffffff);
                g.drawString(font, text(rules.containsKey(selected.id) ? "mob_explicit" : "mob_inherited"), panelX, 180, 0xff9bafc3);
            }
            g.drawString(font, text("page", page + 1, pages, count), left, height - 64, 0xff9bafc3);
            g.drawString(font, font.plainSubstrByWidth(text("priority_hint").getString(), full), left, height - 15, 0xff9bafc3);
        }
        g.drawString(font, font.plainSubstrByWidth(message.getString(), full), left, height - 26, messageColor);
    }
}
