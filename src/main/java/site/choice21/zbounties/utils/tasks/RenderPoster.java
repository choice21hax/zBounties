package site.choice21.zbounties.utils.tasks;

import site.choice21.zbounties.zBounties;
import site.choice21.zbounties.features.settings.display.map.BountyPosterProvider;
import site.choice21.zbounties.ui.SkinManager;
import org.bukkit.Bukkit;

public class RenderPoster extends CancelableTask{

    private final String name;
    private final BountyPosterProvider renderer;

    public RenderPoster(String name, BountyPosterProvider renderer) {
        super();
        this.name = name;
        this.renderer = renderer;
    }

    @Override
    public void run() {
        if (Bukkit.getOnlinePlayers().isEmpty())
            return;
        this.cancel();
        AsyncRender asyncRender = new AsyncRender();
        asyncRender.setTaskImplementation(zBounties.getServerImplementation().async().runAtFixedRate(asyncRender, 10, 4));
    }

    private class AsyncRender extends CancelableTask {

        private int maxRequests = 50;
        public AsyncRender() {
            super();
        }

        @Override
        public void run() {
            // check if max requests hit
            if (maxRequests <= 0) {
                this.cancel();
                zBounties.debugMessage("Timed out waiting to generate a bounty poster for \"" + name + "\". Provider: " + renderer.getClass(), true);
                renderer.generateBackground(name);
                return;
            }
            maxRequests--;
            if (renderer.isMissingElements())
                return;
            if (!renderer.isPlayerFacePresent())
                renderer.setPlayerFace(SkinManager.getPlayerFace(renderer.getPlayer().getUniqueId()), name);
            renderer.generateBackground(name);
            this.cancel();
        }
    }
}


