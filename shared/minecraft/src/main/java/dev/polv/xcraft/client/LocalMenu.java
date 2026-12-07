package dev.polv.xcraft.client;

import dev.polv.xcraft.Xcraft;
import dev.polv.xcraft.config.Overrides;
import dev.polv.xcraft.config.XcraftConfig;
import dev.polv.xcraft.local.LocalAccess;
import java.util.ArrayList;
import java.util.Set;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import dev.polv.xcraft.config.BlockSearch;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import dev.polv.xcraft.GameBridge;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

/** Localized source-block rules with vanilla creative-tab categories. */
public final class LocalMenu extends MenuScreen {
    private record Entry(String id, String label, ItemStack icon, Set<String> tags) {}
    private record Pending(Map<String, Integer> updates, boolean restore) {}
    private final Set<String> batch = new LinkedHashSet<>();
    private List<Entry> matches = List.of();
    private Pending pending;
    private XcraftConfig.RuleEdit undoEdit;
    private Button selectAll, clearSelection, undoButton;
    private record Cell(Entry entry, int x, int y, Button button) {}
    private final List<Entry> entries = new ArrayList<>();
    private final List<Cell> cells = new ArrayList<>();
    private Map<String, Integer> overrides = Map.of();
    private final Map<VanillaCategories.Category, Button> categoryButtons = new java.util.EnumMap<>(VanillaCategories.Category.class);
    private VanillaCategories categories;
    private VanillaCategories.Category category = VanillaCategories.Category.ALL;
    private int pageCount = 1, matchCount;
    private MinecraftServer server;
    private UUID owner;
    private EditBox search, value;
    private Button save, reset, previous, next, configured;
    private Entry selected;
    private int left, top, gridWidth, panelX, columns, rows, page;
    private boolean ready, busy, onlyConfigured;
    private Component message = text("loading");
    private int messageColor = 0xffe0c080;

    public LocalMenu() { super(text("title")); }

    @Override protected void init() {
        if (!WindowHintScreen.fits(width, height)) { openMenu(new WindowHintScreen()); return; }
        if (server == null) {
            server = minecraft.getSingleplayerServer();
            if (minecraft.player != null) owner = minecraft.player.getUUID();
        }
        if (entries.isEmpty()) {
            for (Block block : BuiltInRegistries.BLOCK) {
                String id = BuiltInRegistries.BLOCK.getKey(block).toString();
                if (!id.startsWith("minecraft:") || block.asItem() == Items.AIR) continue;
                entries.add(new Entry(id, block.getName().getString(), new ItemStack(block.asItem()), GameBridge.blockTags(block)));
            }
            entries.sort(Comparator.comparing(Entry::id));
            selected = entries.stream().filter(e -> e.id.equals("minecraft:nether_quartz_ore")).findFirst().orElse(null);
        }
        int boxWidth = Math.min(580, width - 24);
        left = (width - boxWidth) / 2;
        top = 121;
        gridWidth = Math.max(104, (boxWidth * 3 / 5) / 26 * 26);
        columns = gridWidth / 26;
        rows = Math.max(1, (height - 209) / 26);
        panelX = left + gridWidth + 14;
        int panelWidth = Math.max(100, width - left - panelX);
        int panelTop = 121;
        if (categories == null && minecraft.level != null) categories = new VanillaCategories(minecraft.level);
        for (Button tab : MenuTabs.create(width, 0, this::openMenu)) addRenderableWidget(tab);
        categoryButtons.clear();
        int categoryWidth = (boxWidth - 20) / 6;
        for (VanillaCategories.Category choice : VanillaCategories.Category.values()) {
            Button button = addRenderableWidget(Button.builder(text("category." + choice.key), b -> {
                category = choice; page = 0; clearBatch(); refreshGrid();
            }).bounds(left + choice.ordinal() * (categoryWidth + 4), 94, categoryWidth, 20).build());
            button.setTooltip(Tooltip.create(text("category_hint")));
            categoryButtons.put(choice, button);
        }
        String query = search == null ? "" : search.getValue();
        search = addRenderableWidget(new EditBox(font, left, 69, gridWidth - 4, 20, text("search")));
        search.setMaxLength(128);
        search.setHint(text("search_hint"));
        search.setValue(query);
        search.setResponder(text -> { page = 0; clearBatch(); refreshGrid(); });
        addRenderableWidget(Button.builder(text("ores"), b -> { category = VanillaCategories.Category.ALL; onlyConfigured = false; configured.setMessage(text("configured_only")); clearBatch(); search.setValue("#ores"); page = 0; refreshGrid(); }).bounds(panelX, 69, panelWidth, 20).build());
        value = addRenderableWidget(new EditBox(font, panelX, panelTop + 45, panelWidth, 20, text("multiplier")));
        value.setMaxLength(4);
        value.setResponder(v -> { pending = null; updateActions(); });
        save = addRenderableWidget(Button.builder(text("save"), b -> submit(false))
            .bounds(panelX, panelTop + 69, (panelWidth - 4) / 2, 20).build());
        reset = addRenderableWidget(Button.builder(text("restore"), b -> submit(true))
            .bounds(panelX + (panelWidth - 4) / 2 + 4, panelTop + 69, panelWidth - (panelWidth - 4) / 2 - 4, 20).build());
        selectAll = addRenderableWidget(Button.builder(text("select_all"), b -> {
            batch.clear(); matches.forEach(e -> batch.add(e.id)); pending = null;
            feedback("selected_count", false, batch.size()); refreshGrid();
        }).bounds(panelX, 214, (panelWidth - 4) / 2, 20).build());
        selectAll.setTooltip(Tooltip.create(text("select_all_hint")));
        clearSelection = addRenderableWidget(Button.builder(text("clear_selection"), b -> { clearBatch(); refreshGrid(); })
            .bounds(panelX + (panelWidth - 4) / 2 + 4, 214, panelWidth - (panelWidth - 4) / 2 - 4, 20).build());
        undoButton = addRenderableWidget(Button.builder(text("undo_batch"), b -> undoBatch())
            .bounds(panelX, 238, panelWidth, 20).build());
        undoButton.setTooltip(Tooltip.create(text("undo_hint")));
        int bottom = height - 50;
        int navigationWidth = Math.min(66, Math.max(32, gridWidth / 4));
        previous = addRenderableWidget(Button.builder(text("previous"), b -> { page--; refreshGrid(); })
            .bounds(left, bottom, navigationWidth, 20).build());
        next = addRenderableWidget(Button.builder(text("next"), b -> { page++; refreshGrid(); })
            .bounds(left + navigationWidth + 4, bottom, navigationWidth, 20).build());
        configured = addRenderableWidget(Button.builder(text(onlyConfigured ? "all_entries" : "configured_only"), b -> {
            onlyConfigured = !onlyConfigured;
            b.setMessage(text(onlyConfigured ? "all_entries" : "configured_only"));
            page = 0; clearBatch(); refreshGrid();
        }).bounds(left + 2 * (navigationWidth + 4), bottom, gridWidth - 2 * (navigationWidth + 4) - 4, 20).build());
        addRenderableWidget(Button.builder(text("back"), b -> onClose())
            .bounds(panelX, bottom, panelWidth, 20).build());
        updateValue();
        refreshGrid();
        if (!ready) load();
    }

    private void load() {
        if (server == null || owner == null) { feedback("local_only", true); return; }
        server.execute(() -> {
            if (!LocalAccess.allowed(server, owner)) { respond(() -> feedback("owner_only", true)); return; }
            Map<String, Integer> snapshot = XcraftConfig.overrides(Overrides.BLOCK);
            respond(() -> { overrides = snapshot; ready = true; feedback("ready", false); updateValue(); refreshGrid(); });
        });
    }

    private void respond(Runnable action) {
        minecraft.execute(() -> {
            if (currentScreen() == this && minecraft.getSingleplayerServer() == server) action.run();
        });
    }

    private void submit(boolean restore) {
        if (!batch.isEmpty()) { submitBatch(restore); return; }
        if (!ready || busy || selected == null) return;
        int multiplier;
        try { multiplier = restore ? 1 : Integer.parseInt(value.getValue().trim()); }
        catch (NumberFormatException e) { feedback("invalid_integer", true); return; }
        if (multiplier < 1 || multiplier > 64) { feedback("invalid_range", true); return; }
        busy = true;
        refreshGrid();
        String id = selected.id;
        feedback("saving", false);
        server.execute(() -> {
            if (!LocalAccess.allowed(server, owner)) { respond(() -> { busy = false; feedback("session_changed", true); refreshGrid(); }); return; }
            try {
                if (!GameBridge.hasBlock(id)) throw new IllegalArgumentException("Unknown block");
                XcraftConfig.setOverride(Overrides.BLOCK, id, restore ? 0 : multiplier);
                Map<String, Integer> snapshot = XcraftConfig.overrides(Overrides.BLOCK);
                Xcraft.LOGGER.info("Local menu saved block {} x{} without changing vanilla permissions", id, multiplier);
                respond(() -> { overrides = snapshot; busy = false; feedback("saved", false, id, multiplier); updateValue(); refreshGrid(); });
            } catch (RuntimeException e) {
                Xcraft.LOGGER.error("Local menu could not save block rule", e);
                respond(() -> { busy = false; feedback("save_failed", true); refreshGrid(); });
            }
        });
    }

    private void clearBatch() { batch.clear(); pending = null; }
    private void updateActions() {
        if (save == null || reset == null) return;
        save.active = reset.active = ready && !busy && (selected != null || !batch.isEmpty());
        save.setMessage(text(batch.isEmpty() ? "save" : pending != null && !pending.restore ? "confirm_batch" : "batch_save"));
        reset.setMessage(text(batch.isEmpty() ? "restore" : pending != null && pending.restore ? "confirm_batch" : "batch_restore"));
        if (selectAll != null) selectAll.active = ready && !busy && !matches.isEmpty();
        if (clearSelection != null) clearSelection.active = !busy && !batch.isEmpty();
        if (undoButton != null) undoButton.active = ready && !busy && undoEdit != null;
    }
    private void submitBatch(boolean restore) {
        if (!ready || busy || batch.isEmpty()) return;
        int n;
        try { n = restore ? 0 : Integer.parseInt(value.getValue().trim()); }
        catch (NumberFormatException e) { feedback("invalid_integer", true); return; }
        if (!restore && (n < 1 || n > 64)) { feedback("invalid_range", true); return; }
        Map<String, Integer> updates = new LinkedHashMap<>(); batch.forEach(id -> updates.put(id, n));
        Pending intent = new Pending(Map.copyOf(updates), restore);
        if (!intent.equals(pending)) {
            pending = intent; feedback(restore ? "batch_confirm_restore" : "batch_confirm_save", false, updates.size(), n);
            updateActions(); return;
        }
        busy = true; pending = null; refreshGrid(); feedback("saving", false);
        server.execute(() -> {
            if (!LocalAccess.allowed(server, owner)) { respond(() -> { busy = false; feedback("session_changed", true); refreshGrid(); }); return; }
            try {
                if (updates.keySet().stream().anyMatch(id -> !GameBridge.hasBlock(id))) throw new IllegalArgumentException("Unknown block");
                XcraftConfig.RuleEdit edit = XcraftConfig.setOverrides(Overrides.BLOCK, updates);
                Map<String, Integer> snapshot = XcraftConfig.overrides(Overrides.BLOCK);
                Xcraft.LOGGER.info("Local menu batch saved {} block rules (restore={}) without commands", updates.size(), restore);
                respond(() -> { undoEdit = edit; overrides = snapshot; busy = false; clearBatch(); feedback("batch_saved", false, updates.size()); updateValue(); refreshGrid(); });
            } catch (RuntimeException e) {
                Xcraft.LOGGER.error("Could not save block batch", e);
                respond(() -> { busy = false; feedback("save_failed", true); refreshGrid(); });
            }
        });
    }
    private void undoBatch() {
        if (!ready || busy || undoEdit == null) return;
        XcraftConfig.RuleEdit edit = undoEdit;
        busy = true; pending = null; refreshGrid();
        server.execute(() -> {
            if (!LocalAccess.allowed(server, owner)) { respond(() -> { busy = false; feedback("session_changed", true); refreshGrid(); }); return; }
            try {
                XcraftConfig.undo(edit); Map<String, Integer> snapshot = XcraftConfig.overrides(Overrides.BLOCK);
                Xcraft.LOGGER.info("Local menu batch undo restored {} block rules", edit.before().size());
                respond(() -> { overrides = snapshot; undoEdit = null; busy = false; clearBatch(); feedback("batch_undone", false); updateValue(); refreshGrid(); });
            } catch (XcraftConfig.UndoConflictException e) {
                respond(() -> { undoEdit = null; busy = false; feedback("undo_conflict", true); refreshGrid(); });
            } catch (RuntimeException e) {
                Xcraft.LOGGER.error("Could not undo block batch", e);
                respond(() -> { busy = false; feedback("save_failed", true); refreshGrid(); });
            }
        });
    }

    private static Component text(String key, Object... args) { return Component.translatable("xcraft.ui." + key, args); }
    private void feedback(String key, boolean error, Object... args) { message = text(key, args); messageColor = error ? 0xffff8888 : 0xff99e3ac; }
    private void updateValue() { if (value != null) value.setValue(selected == null ? "1" : String.valueOf(overrides.getOrDefault(selected.id, 1))); }

    private void refreshGrid() {
        for (Cell cell : cells) removeWidget(cell.button);
        cells.clear();
        String query = search == null ? "" : search.getValue().trim().toLowerCase(Locale.ROOT);
        List<Entry> filtered = entries.stream().filter(e -> categories == null || categories.contains(category, e.icon.getItem())).filter(e -> BlockSearch.matches(e.id, e.label, e.tags, query))
            .filter(e -> !onlyConfigured || overrides.containsKey(e.id)).toList();
        matches = filtered;
        matchCount = filtered.size();
        if (selected != null && !filtered.contains(selected)) {
            selected = filtered.isEmpty() ? null : filtered.get(0);
            updateValue();
        } else if (selected == null && !filtered.isEmpty()) { selected = filtered.get(0); updateValue(); }
        int capacity = columns * rows;
        int pages = Math.max(1, (filtered.size() + capacity - 1) / capacity);
        pageCount = pages;
        categoryButtons.forEach((choice, button) -> button.active = choice != category);
        page = Math.max(0, Math.min(page, pages - 1));
        for (int i = page * capacity; i < Math.min(filtered.size(), (page + 1) * capacity); i++) {
            Entry entry = filtered.get(i);
            int n = i - page * capacity, x = left + n % columns * 26, y = top + n / columns * 26;
            Button button = addRenderableWidget(Button.builder(Component.empty(), b -> { boolean batching = !batch.isEmpty(); if (batching) { if (!batch.remove(entry.id)) batch.add(entry.id); pending = null; } selected = entry; if (!batching || batch.isEmpty()) updateValue(); refreshGrid(); })
                .bounds(x, y, 24, 24).build());
            button.setTooltip(Tooltip.create(Component.literal(entry.label + "\n" + entry.id + "\n" +
                (overrides.containsKey(entry.id) ? text("configured_value", overrides.get(entry.id)).getString() : text("unset").getString()))));
            cells.add(new Cell(entry, x, y, button));
        }
        previous.active = page > 0;
        next.active = page + 1 < pages;
        updateActions();
    }

    @Override public void drawBackground(MenuGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x99000000);
    }

    @Override public void draw(MenuGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(left - 10, 12, width - left + 10, height - 12, 0xdd101923);
        g.drawCenteredString(font, title, width / 2, 22, 0xffe5f2ff);
        super.draw(g, mouseX, mouseY, delta);
        for (Cell c : cells) {
            if (batch.contains(c.entry.id)) g.fill(c.x, c.y, c.x + 24, c.y + 24, 0x7777bbff);
            if (batch.contains(c.entry.id) || selected != null && c.entry.id.equals(selected.id)) g.fill(c.x, c.y, c.x + 24, c.y + 2, 0xffffd46b);
            else if (overrides.containsKey(c.entry.id)) g.fill(c.x, c.y, c.x + 24, c.y + 2, 0xff75d99b);
            g.renderItem(c.entry.icon, c.x + 4, c.y + 4);
        }
        if (!batch.isEmpty()) {
            g.drawString(font, text("selected_count", batch.size()), panelX, top + 6, 0xff99ccff);
            g.drawString(font, font.plainSubstrByWidth(text("batch_scope").getString(), width - left - panelX), panelX, top + 21, 0xff9bafc3);
        } else if (selected != null) {
            g.renderItem(selected.icon, panelX, top + 2);
            g.drawString(font, font.plainSubstrByWidth(selected.label, width - left - panelX - 24), panelX + 24, top + 6, 0xffffffff);
            String id = selected.id.replace("minecraft:", "");
            g.drawString(font, font.plainSubstrByWidth(id, width - left - panelX), panelX, top + 21, 0xff9bafc3);
        }
        g.drawString(font, text("multiplier_label"), panelX, top + 34, 0xffe5f2ff);
        g.drawString(font, text("page", page + 1, pageCount, matchCount), left, height - 64, 0xff9bafc3);
        if (matchCount == 0) g.drawString(font, text("empty"), left + 4, top + 8, 0xff9bafc3);
        g.drawString(font, font.plainSubstrByWidth(message.getString(), width - left * 2), left, height - 26, messageColor);
        g.drawString(font, font.plainSubstrByWidth(text("scope").getString(), width - 2 * left), left, height - 15, 0xff9bafc3);
        
    }
}
