package dev.local.sbbowlfix;

import net.minecraftforge.fml.IExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkConstants;

/**
 * Server-only backport of Sophisticated Core's 1.20.1 feeding-upgrade fix (upstream commit 7461e2e):
 * eat a single item so bowls/bottles are returned as the result and go back into the backpack.
 */
@Mod("sbbowlfix")
public class SbBowlFix {
	public SbBowlFix() {
		// Server-only: clients without this mod can still join.
		ModLoadingContext.get().registerExtensionPoint(IExtensionPoint.DisplayTest.class,
				() -> new IExtensionPoint.DisplayTest(() -> NetworkConstants.IGNORESERVERONLY, (remote, isServer) -> true));
	}
}
