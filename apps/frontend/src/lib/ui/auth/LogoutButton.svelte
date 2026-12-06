<script lang="ts">
	import IconDoorExit from '@tabler/icons-svelte/icons/door-exit';
	import { goto } from '$app/navigation';
	import { resolve } from '$app/paths';
	import { createMutation } from '@tanstack/svelte-query';

	import { signOut } from '$api/auth';
	import { isProblemDetail } from '$api/problem';
	import { routes } from '$config/routes';
	import Button from '$ui/generic/Button.svelte';
	import {
		ActionSize,
		ActionVariant,
		ActionWidth,
		type ActionSize as ActionSizeValue,
		type ActionVariant as ActionVariantValue,
		type ActionWidth as ActionWidthValue
	} from '$ui/generic/action';
	import { UiColor, type UiColor as UiColorValue } from '$ui/generic/theme';
	import { toast } from '$ui/generic/toast/toast';

	interface Props {
		label?: string;
		color?: UiColorValue;
		variant?: ActionVariantValue;
		size?: ActionSizeValue;
		width?: ActionWidthValue;
		className?: string;
		containerClassName?: string;
	}

	let {
		label = 'Logout',
		color = UiColor.Danger,
		variant = ActionVariant.Outline,
		size = ActionSize.Medium,
		width = ActionWidth.Auto,
		className = '',
		containerClassName = ''
	}: Props = $props();

	const logout = createMutation(() => ({
		mutationFn: signOut
	}));

	const handleLogout = async () => {
		try {
			await logout.mutateAsync();
			await goto(resolve(routes.signIn), {
				invalidateAll: true,
				replaceState: true
			});
		} catch (error) {
			if (isProblemDetail(error) && error.status === 401) {
				await goto(resolve(routes.signIn), {
					invalidateAll: true,
					replaceState: true
				});
				return;
			}

			toast.fromError(error, 'Unable to log out right now.', {
				dedupeKey: 'auth:logout-error'
			});
		}
	};
</script>

<div class={`flex flex-col items-start gap-2 ${containerClassName}`.trim()}>
	<Button
		onclick={handleLogout}
		disabled={logout.isPending}
		title={label}
		{color}
		{variant}
		{size}
		{width}
		{className}
	>
		<IconDoorExit aria-hidden="true" size={22} stroke={1.9} />
		{#if logout.isPending}Logging out...{:else}{label}{/if}
	</Button>
</div>
