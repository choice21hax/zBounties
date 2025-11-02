package site.choice21.zbounties.features.settings.integrations.external_api;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import site.choice21.zbounties.data.Bounty;
import site.choice21.zbounties.Leaderboard;
import site.choice21.zbounties.zBounties;
import site.choice21.zbounties.data.Setter;
import site.choice21.zbounties.ui.gui.GUI;
import site.choice21.zbounties.utils.DataManager;
import site.choice21.zbounties.utils.LoggedPlayers;
import site.choice21.zbounties.features.challenges.ChallengeManager;
import site.choice21.zbounties.features.settings.display.WantedTags;
import site.choice21.zbounties.features.settings.auto_bounties.TimedBounties;
import site.choice21.zbounties.utils.BountyManager;
import site.choice21.zbounties.features.LanguageOptions;
import site.choice21.zbounties.features.settings.money.NumberFormatting;
import site.choice21.zbounties.data.Whitelist;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class BountyExpansion extends PlaceholderExpansion {

    @Override
    public @NotNull String getAuthor() {
        return "Not_Jaden";
    }

    @Override
    public @NotNull String getIdentifier() {
        return "zBounties";
    }

    @Override
    public @NotNull String getVersion() {
        return zBounties.getInstance().getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true; // This is required or else PlaceholderAPI will unregister the Expansion on reload
    }

    /**
     * Add "_formatted" to the end to add the currency prefix and suffix
     * Add "_full" to the end of leaderboard to add what the stat is about
     * Add "_value" to the end of leaderboard to get the raw value
     * Add "_name" to the end of top placeholder to get the name of the player in that position
     * <p>%zBounties_bounty%</p>
     * <p>%zBounties_total%</p>
     * <p>%zBounties_(all/kills/claimed/deaths/set/immunity/current)%</p>
     * <p>%zBounties_top_[x]_(all/kills/claimed/deaths/set/immunity/current)%</p>
     * <p>%zBounties_wanted%</p> Wanted tag
     * <p>%zBounties_notification%</p> Bounty broadcast -> EXTENDED, SHORT, or DISABLED
     * <p>%zBounties_mode%</p> Whitelist/Blacklist
     * <p>%zBounties_timed_bounty%</p>
     * <p>%zBounties_challenge_[x/time]%</p>
     * <p>%zBounties_current_page%</p>
     * <p>%zBounties_total_pages%</p>
     * @Depricated <p>%zBounties_bounties_claimed%</p>
     * <p>%zBounties_bounties_set%</p>
     * <p>%zBounties_bounties_received%</p>
     * <p>%zBounties_immunity_spent%</p>
     * <p>%zBounties_all_time_bounty%</p>
     * <p>%zBounties_currency_gained%</p>
     */

    @Override
    public String onRequest(OfflinePlayer player, String params){
        UUID uuid = player.getUniqueId();
        if (params.equalsIgnoreCase("current_page")) {
            if (GUI.playerInfo.containsKey(player.getUniqueId())) {
                return GUI.playerInfo.get(player.getUniqueId()).page() + "";
            }
            return "";
        }
        if (params.equalsIgnoreCase("total_pages")) {
            if (GUI.playerInfo.containsKey(player.getUniqueId())) {
                return GUI.playerInfo.get(player.getUniqueId()).maxPage() + "";
            }
            return "";
        }
        if (params.equalsIgnoreCase("timed_bounty")) {
            if (BountyManager.hasBounty(uuid) && TimedBounties.isMaxed(Objects.requireNonNull(BountyManager.getBounty(uuid)).getTotalDisplayBounty()))
                // maxed out, cant get any higher
                return "";
            long next = TimedBounties.getUntilNextBounty(player.getUniqueId());
            if (next == -1)
                return "";
            return LocalTime.formatTime(next, LocalTime.TimeFormat.RELATIVE);
        }
        if (params.equalsIgnoreCase("wanted")) {
            Bounty bounty = BountyManager.getBounty(uuid);
            if (bounty == null)
                return "";
            return WantedTags.getWantedDisplayText(player);
        }
        if (params.startsWith("bounty")){
            Bounty bounty = BountyManager.getBounty(uuid);
            if (bounty != null){
                if (params.endsWith("_formatted"))
                    return LanguageOptions.color(NumberFormatting.getCurrencyPrefix() + NumberFormatting.formatNumber(bounty.getTotalDisplayBounty()) + NumberFormatting.getCurrencySuffix());
                return NumberFormatting.getValue(bounty.getTotalDisplayBounty());
            }
            return "0";
        }
        if (params.startsWith("challenge")) {
            if (params.length() < 11)
                return ChallengeManager.getTimeLeft();
            params = params.substring(10);
            if (params.equalsIgnoreCase("time"))
                return ChallengeManager.getTimeLeft();
            try {
                int index = (int) NumberFormatting.tryParse(params);
                return ChallengeManager.getChallengeTitle(player, index);
            } catch (NumberFormatException e) {
                return "Placeholder Error";
            }
        }
        if (params.startsWith("total")) {
             if (params.startsWith("total_unique")) {
                 // zBounties_total_unique
                List<Bounty> bounties = BountyManager.getAllBounties(-1);
                Set<UUID> counted = new HashSet<>();
                for (Bounty bounty : bounties) {
                    for (Setter setter : bounty.getSetters()) {
                        counted.add(setter.getUuid());
                    }
                }
                return NumberFormatting.formatNumber(counted.size());
            } else {
                 // zBounties_total
                int bounties = BountyManager.getAllBounties(-1).size();
                return NumberFormatting.formatNumber(bounties);
            }
        }

        if (params.equalsIgnoreCase("bounties_claimed")){
            return String.valueOf(Leaderboard.KILLS.getStat(uuid));
        }

        if (params.equalsIgnoreCase("bounties_set")){
            return String.valueOf(Leaderboard.SET.getStat(uuid));
        }

        if (params.equalsIgnoreCase("bounties_received")){
            return String.valueOf(Leaderboard.DEATHS.getStat(uuid));
        }

        if (params.equalsIgnoreCase("immunity_spent")){
            return String.valueOf(Leaderboard.IMMUNITY.getStat(uuid));
        }

        if (params.equalsIgnoreCase("all_time_bounty")){
            return String.valueOf(Leaderboard.ALL.getStat(uuid));
        }

        if (params.equalsIgnoreCase("currency_gained")){
            return String.valueOf(Leaderboard.CLAIMED.getStat(uuid));
        }

        if (params.equalsIgnoreCase("notification")) {
            return DataManager.getPlayerData(player.getUniqueId()).getBroadcastSettings() + "";
        }

        if (params.equalsIgnoreCase("mode")) {
            Whitelist whitelist = DataManager.getPlayerData(player.getUniqueId()).getWhitelist();
            return whitelist.isBlacklist() ? "Blacklist" : "Whitelist";
        }

        int ending = 0;
        if (params.endsWith("_full")) {
            ending = 1;
            params = params.substring(0,params.lastIndexOf("_"));
        }
        if (params.endsWith("_formatted")) {
            ending = 2;
            params = params.substring(0,params.lastIndexOf("_"));
        }
        if (params.endsWith("_value")) {
            ending = 3;
            params = params.substring(0,params.lastIndexOf("_"));
        }
        if (params.endsWith("_name")) {
            ending = 4;
            params = params.substring(0,params.lastIndexOf("_"));
        }
        if (params.endsWith("_rank")) {
            ending = 5;
            params = params.substring(0,params.lastIndexOf("_"));
        }
        if (params.startsWith("top_")) {
            params = params.substring(4);
            int rank;
            try {
                if (params.contains("_"))
                    rank = Integer.parseInt(params.substring(0,params.indexOf("_")));
                else
                    rank = Integer.parseInt(params);
            } catch (NumberFormatException ignored) {
                rank = 0;
            }
            if (rank < 1)
                rank = 1;
            Leaderboard leaderboard;
            if (!params.contains("_")) {
                leaderboard = Leaderboard.CURRENT;
            } else {
                params = params.substring(params.indexOf("_") + 1);
                try {
                    leaderboard = Leaderboard.valueOf(params.toUpperCase());
                } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
                    return null;
                }
            }
            Map<UUID, Double> stat = leaderboard.getTop(rank - 1, 1);
            if (stat.isEmpty())
                return "...";
            boolean useCurrency = leaderboard == Leaderboard.IMMUNITY || leaderboard == Leaderboard.CLAIMED || leaderboard == Leaderboard.ALL || leaderboard == Leaderboard.CURRENT;
            Map.Entry<UUID, Double> entry = stat.entrySet().iterator().next();
            double amount = entry.getValue();
            UUID uuid1 = entry.getKey();
            String name = LoggedPlayers.getPlayerName(uuid1);
            OfflinePlayer p = Bukkit.getOfflinePlayer(uuid1);
            if (ending == 1)
                return LanguageOptions.parse(leaderboard.getStatMsg(true).replace("{amount}", (leaderboard.getFormattedStat(uuid1))), p);
            if (ending == 2)
                return LanguageOptions.parse(leaderboard.getFormattedStat(uuid1),p);
            if (ending == 3)
                return NumberFormatting.getValue(leaderboard.getStat(uuid1));
            if (ending == 4) {
                return name;
            }
            return Leaderboard.parseBountyTopString(rank, name, amount, useCurrency, p);
        }

        String value = params.contains("_") ? params.substring(0, params.indexOf("_")) : params;

        try {
            Leaderboard leaderboard = Leaderboard.valueOf(value.toUpperCase());
            if (ending == 1)
                return LanguageOptions.parse(leaderboard.getStatMsg(true).replace("{amount}", (leaderboard.getFormattedStat(player.getUniqueId()))), player);
            if (ending == 2)
                return LanguageOptions.parse(leaderboard.getFormattedStat(player.getUniqueId()),player);
            if (ending == 3)
                return NumberFormatting.getValue(leaderboard.getStat(player.getUniqueId()));
            if (ending == 5) {
                return NumberFormatting.formatNumber(leaderboard.getRank(player.getUniqueId()));
            }
            return NumberFormatting.formatNumber(leaderboard.getStat(player.getUniqueId()));
        } catch (IllegalArgumentException ignored){
            // not a valid leaderboard
        }

        return null;
    }
}

