<script lang="ts">
	import type { CurrentUser } from '$lib/auth/session';

	import AuthenticatedHeader from '$ui/header/authenticated/AuthenticatedHeader.svelte';
	import { resolveHeaderVariant } from '$ui/header/navigation';
	import UnauthenticatedHeader from '$ui/header/unauthenticated/UnauthenticatedHeader.svelte';

	interface Props {
		currentUser?: CurrentUser | null;
		isAuthenticated?: boolean;
		pathname?: string;
	}

	let { currentUser = null, isAuthenticated = false, pathname = '/' }: Props = $props();

	const resolvedVariant = $derived(resolveHeaderVariant(isAuthenticated));
</script>

{#if resolvedVariant === 'unauthenticated'}
	<UnauthenticatedHeader {pathname} />
{:else}
	<AuthenticatedHeader {currentUser} {pathname} />
{/if}
