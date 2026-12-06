<script lang="ts">
	import { page } from '$app/state';
	import { languageInfo, SUPPORTED_LANGUAGES, type Language } from '$i18n/languages';
	import { t } from '$i18n/messages';

	let open = $state(false);
	let container: HTMLDivElement;

	const currentLang = $derived(page.data.lang as Language);

	function switchLang(lang: Language) {
		if (lang === currentLang) return;
		document.cookie = `lang=${encodeURIComponent(lang)};path=/;max-age=31536000;SameSite=Lax`;
		window.location.reload();
	}

	function closeWhenFocusLeaves(event: FocusEvent) {
		const nextTarget = event.relatedTarget;
		if (!(nextTarget instanceof Node) || !container.contains(nextTarget)) {
			open = false;
		}
	}
</script>

<div class="relative" bind:this={container} onfocusout={closeWhenFocusLeaves}>
	<button
		type="button"
		class="inline-flex items-center gap-2 rounded-[var(--app-radius-pill)] border border-app-border-soft bg-white/60 px-3 py-1.5 text-sm font-medium text-app-text-muted transition hover:bg-app-canvas-strong hover:text-app-text"
		onclick={() => (open = !open)}
		aria-haspopup="true"
		aria-expanded={open}
		aria-label={t('lang.switchTo')}
	>
		<span
			class="grid size-5 place-items-center rounded-full bg-white text-sm shadow-[inset_0_0_0_1px_rgb(203_213_225/0.75)]"
			aria-hidden="true"
		>
			{languageInfo[currentLang].flag}
		</span>
		<span class="text-xs leading-4 font-semibold uppercase">{currentLang}</span>
	</button>

	{#if open}
		<div
			class="absolute right-0 z-50 mt-1 w-36 overflow-hidden rounded-[var(--app-radius-md)] border border-app-border-soft bg-white shadow-panel"
			role="menu"
		>
			{#each SUPPORTED_LANGUAGES as lang (lang)}
				<button
					type="button"
					class="flex w-full items-center gap-2.5 px-4 py-2.5 text-left text-sm transition hover:bg-app-canvas-strong {lang === currentLang ? 'font-semibold text-app-text' : 'font-medium text-app-text-muted'}"
					role="menuitem"
					onclick={() => switchLang(lang)}
				>
					<span
						class="grid size-5 place-items-center rounded-full bg-white text-sm shadow-[inset_0_0_0_1px_rgb(203_213_225/0.75)]"
						aria-label={languageInfo[lang].flagLabel}
						role="img"
					>
						{languageInfo[lang].flag}
					</span>
					<span>{t(`lang.${lang}`) || languageInfo[lang].displayName}</span>
				</button>
			{/each}
		</div>
	{/if}
</div>
