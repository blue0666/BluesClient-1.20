package com.blue.bluesclient.feat.entityglow.fix;

import com.blue.bluesclient.BluesClient;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;

@Mod.EventBusSubscriber(modid = "bluesclient", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class LycanitesOutlineShader {
    private static ShaderProgram program;

    private LycanitesOutlineShader() {}

    public interface Command {
        void bluesclient$markOutline();
    }

    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) {
        if (!ModList.get().isLoaded("lycanitesmobs")) return;
        try {
            // Lycanites 的 VBO 前两个属性是 Position、UV0，没有原版描边要求的顶点颜色。
            event.registerShader(new ShaderProgram(event.getResourceProvider(),
                    Identifier.of("bluesclient", "lycanites_outline"), VertexFormats.POSITION_TEXTURE),
                    shader -> program = shader);
        } catch (IOException e) {
            program = null;
            BluesClient.LOGGER.warn("Could not load the Lycanites outline shader", e);
        }
    }

    public static ShaderProgram getOrDefault(ShaderProgram fallback) {
        return program != null ? program : fallback;
    }
}
