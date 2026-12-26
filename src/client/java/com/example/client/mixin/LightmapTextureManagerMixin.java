package com.example.client.mixin;

import com.example.client.ExampleModClient;
import com.example.client.module.modules.render.FullbrightModule;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.render.LightmapTextureManager;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LightmapTextureManager.class)
public class LightmapTextureManagerMixin {
	@Shadow
	@Final
	private MinecraftClient client;

	@Redirect(
			method = "update",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/option/SimpleOption;getValue()Ljava/lang/Object;")
	)
	private Object overrideGamma(SimpleOption<?> option) {
		if (option == this.client.options.getGamma() && ExampleModClient.getModuleManager() != null) {
			FullbrightModule fullbright = ExampleModClient.getModuleManager().getModule(FullbrightModule.class);
			if (fullbright != null && fullbright.isEnabled()) {
				return fullbright.getBrightness();
			}
		}
		return option.getValue();
	}
}
