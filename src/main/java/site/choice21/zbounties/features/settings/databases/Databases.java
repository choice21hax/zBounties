package site.choice21.zbounties.features.settings.databases;

import site.choice21.zbounties.utils.DataManager;
import site.choice21.zbounties.features.settings.ResourceConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.Objects;

public class Databases extends ResourceConfiguration {
    @Override
    protected void loadConfiguration(YamlConfiguration config) {
        DataManager.loadDatabaseConfig(Objects.requireNonNull(config), plugin);
    }

    @Override
    protected String[] getModifiableSections() {
        return new String[]{""};
    } // means all sections

    @Override
    protected String getPath() {
        return "settings/databases.yml";
    }
}


