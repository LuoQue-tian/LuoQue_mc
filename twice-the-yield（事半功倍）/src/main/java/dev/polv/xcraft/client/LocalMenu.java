package dev.polv.xcraft.client;

import dev.polv.xcraft.Xcraft;
import dev.polv.xcraft.config.Overrides;
import dev.polv.xcraft.config.XcraftConfig;
import dev.polv.xcraft.local.LocalAccess;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

/** Localized source-block rules with vanilla creative-tab categories. */
public final class LocalMenu extends Screen {
    private record Entry(String id, String label, ItemStack icon) {}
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
        if (server == null) {
            server = minecraft.getSingleplayerServer();
            if (minecraft.player != null) owner = minecraft.player.getUUID();
        }
        if (entries.isEmpty()) {
            for (Block block : BuiltInRegistries.BLOCK) {
                String id = BuiltInRegistries.BLOCK.getKey(block).toString();
                if (!id.startsWith("minecraft:") || block.asItem() == Items.AIR) continue;
                entries.add(new Entry(id, block.getName().getString(), new ItemStack(block.asItem())));
            }
            entries.sort(Comparator.comparing(Entry::id));
            selected = entries.stream().filter(e -> e.id.equals("minecraft:nether_quartz_ore")).findFirst().orElse(null);
        }
        int boxWidth = Math.min(580, width - 24);
        left = (width - boxWidth) / 2;
        top = 92;
        gridWidth = Math.max(104, (boxWidth * 3 / 5) / 26 * 26);
        columns = gridWidth / 26;
        rows = Math.max(1, (height - 180) / 26);
        panelX = left + gridWidth + 14;
        int panelWidth = Math.max(100, width - left - panelX);
        int panelTop = 92;
        if (categories == null && minecraft.level != null) categories = new VanillaCategories(minecraft.level);
        categoryButtons.clear();
        int categoryWidth = (boxWidth - 20) / 6;
        for (VanillaCategories.Category choice : VanillaCategories.Category.values()) {
            Button button = addRenderableWidget(Button.builder(text("category." + choice.key), b -> {
                category = choice; page = 0; refreshGrid();
            }).bounds(left + choice.ordinal() * (categoryWidth + 4), 65, categoryWidth, 20).build());
            button.setTooltip(Tooltip.create(text("category_hint")));
            categoryButtons.put(choice, button);
        }
        String query = search == null ? "" : search.getValue();
        search = addRenderableWidget(new EditBox(font, left, 40, gridWidth - 4, 20, text("search")));
        search.setMaxLength(128);
        search.setHint(text("search_hint"));
        search.setValue(query);
        search.setResponder(text -> { page = 0; refreshGrid(); });
        value = addRenderableWidget(new EditBox(font, panelX, panelTop + 45, panelWidth, 20, text("multiplier")));
        value.setMaxLength(4);
        save = addRenderableWidget(Button.builder(text("save"), b -> submit(false))
            .bounds(panelX, panelTop + 69, (panelWidth - 4) / 2, 20).build());
        reset = addRenderableWidget(Button.builder(text("restore"), b -> submit(true))
            .bounds(panelX + (panelWidth - 4) / 2 + 4, panelTop + 69, panelWidth - (panelWidth - 4) / 2 - 4, 20).build());
        int bottom = height - 50;
        int navigationWidth = Math.min(66, Math.max(32, gridWidth / 4));
        previous = addRenderableWidget(Button.builder(text("previous"), b -> { page--; refreshGrid(); })
            .bounds(left, bottom, navigationWidth, 20).build());
        next = addRenderableWidget(Button.builder(text("next"), b -> { page++; refreshGrid(); })
            .bounds(left + navigationWidth + 4, bottom, navigationWidth, 20).build());
        configured = addRenderableWidget(Button.builder(text(onlyConfigured ? "all_entries" : "configured_only"), b -> {
            onlyConfigured = !onlyConfigured;
            b.setMessage(text(onlyConfigured ? "all_entries" : "configured_only"));
            page = 0; refreshGrid();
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
            if (minecraft.screen == this && minecraft.getSingleplayerServer() == server) action.run();
        });
    }

    private void submit(boolean restore) {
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
                if (!BuiltInRegistries.BLOCK.containsKey(Identifier.parse(id))) throw new IllegalArgumentException("Unknown block");
                XcraftConfig.setOverride(Overrides.BLOCK, id, multiplier);
                Map<String, Integer> snapshot = XcraftConfig.overrides(Overrides.BLOCK);
                Xcraft.LOGGER.info("Local menu saved block {} x{} without changing vanilla permissions", id, multiplier);
                respond(() -> { overrides = snapshot; busy = false; feedback("saved", false, id, multiplier); updateValue(); refreshGrid(); });
            } catch (RuntimeException e) {
                Xcraft.LOGGER.error("Local menu could not save block rule", e);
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
        List<Entry> filtered = entries.stream().filter(e -> categories == null || categories.contains(category, e.icon.getItem())).filter(e -> e.id.contains(query) || e.label.toLowerCase(Locale.ROOT).contains(query))
            .filter(e -> !onlyConfigured || overrides.containsKey(e.id)).toList();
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
            Button button = addRenderableWidget(Button.builder(Component.empty(), b -> { selected = entry; updateValue(); })
                .bounds(x, y, 24, 24).build());
            button.setTooltip(Tooltip.create(Component.literal(entry.label + "\n" + entry.id + "\n" +
                (overrides.containsKey(entry.id) ? text("configured_value", overrides.get(entry.id)).getString() : text("unset").getString()))));
            cells.add(new Cell(entry, x, y, button));
        }
        previous.active = page > 0;
        next.active = page + 1 < pages;
        save.active = reset.active = ready && !busy && selected != null;
    }

    @Override public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x99000000);
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(left - 10, 12, width - left + 10, height - 12, 0xdd101923);
        g.drawCenteredString(font, title, width / 2, 22, 0xffe5f2ff);
        super.render(g, mouseX, mouseY, delta);
        for (Cell c : cells) {
            if (selected != null && c.entry.id.equals(selected.id)) g.fill(c.x, c.y, c.x + 24, c.y + 2, 0xffffd46b);
            else if (overrides.containsKey(c.entry.id)) g.fill(c.x, c.y, c.x + 24, c.y + 2, 0xff75d99b);
            g.renderItem(c.entry.icon, c.x + 4, c.y + 4);
        }
        if (selected != null) {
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
