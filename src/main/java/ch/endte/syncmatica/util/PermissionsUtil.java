package ch.endte.syncmatica.util;

import java.util.function.Predicate;
import javax.annotation.Nonnull;
import org.jetbrains.annotations.NotNull;

import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.PermissionSetSupplier;
import net.minecraft.world.entity.Entity;
import net.fabricmc.fabric.api.permission.v1.PermissionContextOwner;
import net.fabricmc.fabric.impl.permission.FabricPermissionCommandCheck;

public class PermissionsUtil
{
	public static final String REGEX_ALLOWED = "[^a-z0-9:_./\\-]+";        // Identifier Safe

	// To be used while Permissions API is broken
	public static <T extends PermissionSetSupplier>PermissionProviderCheck<T> owner()
	{
		return Commands.hasPermission(CommandPermissionLevels.LEVEL_OWNERS);
	}

	public static <T extends PermissionSetSupplier> PermissionProviderCheck<T> admin()
	{
		return Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS);
	}

	// Temporary vanilla fallback until fabric-permissions-api adds 26.4 PermissionProviderCheck support
//	public static <T extends PermissionSetSupplier> PermissionProviderCheck<T> require(@NotNull String node, int level)
//	{
//		PermissionLevel pl = PermissionLevel.byId(MathUtils.clamp(level, 0, PermissionLevel.OWNERS.id()));
//		return Commands.hasPermission(new PermissionCheck.Require(new Permission.HasCommandLevel(pl)));
//	}

	public static <T extends PermissionContextOwner> Predicate<T> check(@NotNull String node, int level)
	{
		PermissionLevel pl = PermissionLevel.byId(Math.clamp(level, 0, PermissionLevel.OWNERS.id()));
		return check(node, pl);
	}

	public static <T extends PermissionContextOwner> Predicate<T> check(@NotNull String node, PermissionLevel pl)
	{
		// See 'PermissionPredicates'
		var fallbackPermission = new Permission.HasCommandLevel(pl);
		Identifier id = Identifier.parse(sanitizeNode(node));

		return new FabricPermissionCommandCheck<>(x ->
				                                          x.checkPermission(id, pl),
		                                          x ->
				                                          x instanceof PermissionSetSupplier supplier && supplier.permissions().hasPermission(fallbackPermission)
		);
	}

	public static boolean check(@Nonnull Entity src, @Nonnull String node, @Nonnull PermissionLevel pl)
	{
		Identifier id = Identifier.tryParse(sanitizeNode(node));

		if (id != null)
		{
			return src.checkPermission(id, pl);
		}

		return false;
	}

	public static String sanitizeNode(@NotNull final String node)
	{
		return node.toLowerCase().replaceAll(REGEX_ALLOWED, "");
	}
}
