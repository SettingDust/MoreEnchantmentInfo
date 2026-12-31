package settingdust.more_enchantment_info.v26

import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.texture.SpriteLoader
import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.server.packs.resources.PreparableReloadListener
import settingdust.more_enchantment_info.MoreEnchantmentInfo
import settingdust.more_enchantment_info.v26.util.toNativeIdentifier
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executor

object MoreEnchantmentInfoAtlasManager : PreparableReloadListener {
    // Fabric registers listeners before the client's texture manager is ready.
    val atlas: TextureAtlas by lazy {
        AtlasFactory.create(
            Minecraft.getInstance().textureManager,
            MoreEnchantmentInfo.TEXTURE_ATLAS_LOCATION.toNativeIdentifier()
        )
    }

    override fun reload(
        currentReload: PreparableReloadListener.SharedState,
        taskExecutor: Executor,
        preparationBarrier: PreparableReloadListener.PreparationBarrier,
        reloadExecutor: Executor
    ): CompletableFuture<Void> = SpriteLoader.create(atlas)
        .loadAndStitch(
            currentReload.resourceManager(), MoreEnchantmentInfo.SPRITE_TEXTURE_LOCATION.toNativeIdentifier(),
            0, taskExecutor, emptySet()
        )
        .thenCompose { preparations -> preparations.readyForUpload().thenApply { preparations } }
        .thenCompose(preparationBarrier::wait)
        .thenAcceptAsync(atlas::upload, reloadExecutor)
}
