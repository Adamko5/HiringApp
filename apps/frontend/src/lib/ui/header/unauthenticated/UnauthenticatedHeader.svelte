<script lang="ts">
	import {
		isCurrentInternalHref,
		normalizeHeaderPathname,
		toHeaderHref
	} from '$ui/header/shared/links';
	import { unauthenticatedHeaderModel } from '$ui/header/unauthenticated/navigation';
	import { t } from '$i18n/messages';
	import LanguageSwitcher from '$i18n/LanguageSwitcher.svelte';
	import AppLogo from '$ui/AppLogo.svelte';
	import Button from '$ui/generic/Button.svelte';
	import ButtonLink from '$ui/generic/ButtonLink.svelte';
	import { ActionSize, ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import Stack from '$ui/layout/Stack.svelte';

	interface Props {
		pathname?: string;
	}

	const model = unauthenticatedHeaderModel;

	let { pathname = '/' }: Props = $props();

	let menuOpen = $state(false);

	const currentPathname = $derived(normalizeHeaderPathname(pathname));
	const visiblePrimaryAction = $derived(
		isCurrentInternalHref(model.primaryAction.href, currentPathname)
			? null
			: model.primaryAction
	);
	const visibleSecondaryAction = $derived(
		model.secondaryAction &&
			!isCurrentInternalHref(model.secondaryAction.href, currentPathname)
			? model.secondaryAction
			: null
	);

	const closeMenu = () => {
		menuOpen = false;
	};
</script>

<header class="border-y border-app-border-soft bg-white/76 shadow-soft backdrop-blur-xl">
	<div class="app-layout-content">
		<div class="flex items-center justify-between gap-4 py-6">
			<div class="min-w-0">
				<AppLogo />
			</div>

			<div class="flex shrink-0 items-center gap-2 sm:gap-3">
				<nav class="hidden items-center gap-1 lg:flex">
					{#each model.navigation as item (item.href)}
						<a
							href={toHeaderHref(item.href)}
							class="inline-flex rounded-[var(--app-radius-pill)] px-3 py-2 text-base font-medium text-app-text-muted transition hover:bg-app-canvas-strong hover:text-app-text"
						>
							{t(item.label)}
						</a>
					{/each}
				</nav>

				<LanguageSwitcher />

				{#if visibleSecondaryAction}
					<ButtonLink
						href={toHeaderHref(visibleSecondaryAction.href)}
						color={UiColor.Neutral}
						variant={ActionVariant.Outline}
					>
						{t(visibleSecondaryAction.label)}
					</ButtonLink>
				{/if}

				{#if visiblePrimaryAction}
					<ButtonLink
						href={toHeaderHref(visiblePrimaryAction.href)}
						color={UiColor.Brand}
						variant={ActionVariant.Solid}
					>
						{t(visiblePrimaryAction.label)}
					</ButtonLink>
				{/if}

				{#if model.showMenuToggle}
					<Button
						aria-controls="site-header-menu"
						aria-expanded={menuOpen}
						aria-label={menuOpen ? t('nav.closeMenu') : t('nav.openMenu')}
						color={UiColor.Neutral}
						variant={ActionVariant.Outline}
						size={ActionSize.Icon}
						type="button"
						className="text-app-text hover:bg-app-canvas-strong lg:hidden"
						onclick={() => {
							menuOpen = !menuOpen;
						}}
					>
						<span class="sr-only">{menuOpen ? t('nav.closeMenu') : t('nav.openMenu')}</span>
						<span class="flex flex-col gap-1.5" aria-hidden="true">
							<span
								class={`h-0.5 w-5 rounded-full bg-current transition ${menuOpen ? 'translate-y-2 rotate-45' : ''}`}
							></span>
							<span
								class={`h-0.5 w-5 rounded-full bg-current transition ${menuOpen ? 'opacity-0' : ''}`}
							></span>
							<span
								class={`h-0.5 w-5 rounded-full bg-current transition ${menuOpen ? '-translate-y-2 -rotate-45' : ''}`}
							></span>
						</span>
					</Button>
				{/if}
			</div>
		</div>

		{#if menuOpen}
			<div id="site-header-menu" class="border-t border-app-border-soft py-4 lg:hidden">
				<Stack as="nav" space="sm">
					{#each model.navigation as item (item.href)}
						<a
							href={toHeaderHref(item.href)}
							class="block rounded-[var(--app-radius-md)] border border-app-border-soft bg-white/72 px-4 py-3 transition hover:bg-app-canvas-strong"
							onclick={closeMenu}
						>
							<div class="text-base font-medium text-app-text">{t(item.label)}</div>
							<div class="mt-1 text-sm leading-5 text-app-text-muted">
								{t(item.description)}
							</div>
						</a>
					{/each}
				</Stack>
			</div>
		{/if}
	</div>
</header>
