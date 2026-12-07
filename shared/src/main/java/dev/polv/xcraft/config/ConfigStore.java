package dev.polv.xcraft.config;

import java.util.List;

/** Persistent settings shared by the local menus and drop rules. */
public interface ConfigStore {
	int get(Multiplier multiplier);

	void set(Multiplier multiplier, int value);

	/** The {@code "id=multiplier"} entries of a list, as stored. */
	List<String> getList(Overrides list);

	void setList(Overrides list, List<String> entries);

	void load();

	void save();
}
