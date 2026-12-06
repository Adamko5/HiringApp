<script lang="ts">
	import type { ProfileOverviewCard } from './types';

	interface Props {
		card: ProfileOverviewCard;
	}

	let { card }: Props = $props();
</script>

<div class="rounded-[var(--app-radius-md)] border border-white/80 bg-white/78 p-4 shadow-soft">
	<p class="text-sm font-semibold tracking-[0.18em] text-brand-primary-soft uppercase">
		{card.eyebrow}
	</p>
	<p class="mt-2 text-lg font-medium tracking-tight text-app-text">{card.title}</p>
	<p class="mt-2 text-base leading-6 text-app-text-muted">{card.description}</p>
</div>
