package kr.asmbl.block_custom_rules.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import kr.asmbl.block_custom_rules.config.Render;
import kr.asmbl.block_custom_rules.render.BcrQuads;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 손 · 바닥 · 창 속 아이템 — 블록 아이템이면 그 블록 기본 상태의 규칙 층으로 사각면 그리기 종류를 바꾼다(1.21.8 은 `getRenderType(ItemStack)` 이 같은 표를 읽었다).
 * 26.4 아이템은 사각면마다 `itemRenderType` 을 들고 다녀, 모델이 사각면 묶음을 넘기는 자리에서 사본 묶음으로 바꾼다(캐시 — BcrQuads).
 */
@Mixin(CuboidItemModelWrapper.class)
public abstract class ItemModelMixin {
	@WrapOperation(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState$LayerRenderState;setQuads(Lnet/minecraft/client/resources/model/geometry/ItemQuads;)V"))
	private void bcr$itemLayer(ItemStackRenderState.LayerRenderState layer, ItemQuads quads, Operation<Void> original, @Local(argsOnly = true) ItemStack stack) {
		if (stack.getItem() instanceof BlockItem bi) {
			Render mode = BcrQuads.mode(bi.getBlock().defaultBlockState());
			if (mode != null) {
				quads = BcrQuads.items(quads, mode);
			}
		}
		original.call(layer, quads);
	}
}
