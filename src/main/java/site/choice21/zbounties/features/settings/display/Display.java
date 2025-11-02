package site.choice21.zbounties.features.settings.display;

import site.choice21.zbounties.features.settings.ResourceConfiguration;
import site.choice21.zbounties.features.settings.display.map.BountyBoard;
import site.choice21.zbounties.features.settings.display.map.BountyMap;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.Objects;

public class Display extends ResourceConfiguration {
    @Override
    protected void loadConfiguration(YamlConfiguration config) {
        WantedTags.loadConfiguration(Objects.requireNonNull(config.getConfigurationSection("wanted-tag")), plugin);
        BountyMap.loadConfiguration(Objects.requireNonNull(config.getConfigurationSection("bounty-posters")));
        BountyBoard.loadConfiguration(Objects.requireNonNull(config.getConfigurationSection("bounty-board")));
        BountyTracker.loadConfiguration(Objects.requireNonNull(config.getConfigurationSection("bounty-tracker")));
        BountyHunt.loadConfiguration(Objects.requireNonNull(config.getConfigurationSection("bounty-hunt")));
    }

    @Override
    protected String[] getModifiableSections() {
        return new String[]{"wanted-tag.level"};
    }

    @Override
    protected String getPath() {
        return "settings/display.yml";
    }
}


