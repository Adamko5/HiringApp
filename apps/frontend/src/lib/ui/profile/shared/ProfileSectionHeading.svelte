<script lang="ts">
	interface Props {
		eyebrow: string;
		title: string;
		description: string;
	}

	let { eyebrow, title, description }: Props = $props();
</script>

<div class="max-w-3xl">
	<p
		class="inline-flex rounded-[var(--app-radius-pill)] border border-brand-primary/14 bg-sky-50 px-3 py-1 text-sm font-semibold tracking-[0.18em] text-brand-primary uppercase"
	>
		{eyebrow}
	</p>
	<p class="mt-4 text-3xl font-semibold tracking-tight text-app-text sm:text-[2rem]">{title}</p>
	<p class="mt-3 text-base leading-7 text-app-text-muted sm:text-lg">{description}</p>
</div>
