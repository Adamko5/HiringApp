<script lang="ts">
	import { employerNavigationItems } from './navigation';
	import EmployerHeaderProfileButton from './EmployerHeaderProfileButton.svelte';
	import { page } from '$app/stores';

	interface Props {
		email: string;
	}

	let { email }: Props = $props();

	const currentRoute = $derived($page.url.pathname);
	const isActive = (href: string) => currentRoute === href || currentRoute.startsWith(href + '/');
</script>

<nav class="mx-auto flex h-full max-w-7xl items-center justify-between px-4 sm:px-6">
	<div class="flex items-center gap-6">
		<a href="/employer" class="text-sm font-semibold tracking-tight text-app-text hover:text-brand-primary">
			HiringApp
		</a>
		<div class="hidden items-center gap-1 sm:flex">
			{#each employerNavigationItems as item (item.href)}
				<a
					href={item.href}
					class="rounded-md px-3 py-2 text-sm font-medium transition {isActive(item.href) ? 'bg-brand-primary/10 text-brand-primary' : 'text-app-text-muted hover:bg-app-canvas-strong hover:text-app-text'}"
				>
					{item.label}
				</a>
			{/each}
		</div>
	</div>
	<div class="flex items-center gap-3">
		<EmployerHeaderProfileButton {email} />
	</div>
</nav>
