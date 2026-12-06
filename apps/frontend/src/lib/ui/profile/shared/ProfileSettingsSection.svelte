<script lang="ts">
	import Dropdown from '$ui/generic/Dropdown.svelte';
	import RichTextareaDisplay from '$ui/generic/RichTextareaDisplay.svelte';
	import { UiColor } from '$ui/generic/theme';

	import type { ProfileSettingsSection } from './types';

	interface Props {
		section: ProfileSettingsSection;
		initiallyExpanded?: boolean;
	}

	let { section, initiallyExpanded = false }: Props = $props();
</script>

<Dropdown
	title={section.title}
	description={section.summary}
	color={UiColor.Brand}
	{initiallyExpanded}
>
	<div class="grid gap-3 sm:grid-cols-2">
		{#each section.items as item (item.label)}
			<div
				class="rounded-[var(--app-radius-md)] border border-app-border-soft bg-white/82 p-4 shadow-soft"
			>
				<p class="text-sm font-semibold tracking-[0.18em] text-brand-primary-soft uppercase">
					{item.label}
				</p>
				{#if item.richDescription}
					<div class="mt-2 text-app-text-muted">
						<RichTextareaDisplay value={item.description} />
					</div>
				{:else}
					<p class="mt-2 text-base leading-6 text-app-text-muted">{item.description}</p>
				{/if}
			</div>
		{/each}
	</div>
</Dropdown>
