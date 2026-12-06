<script lang="ts">
	import { base } from '$app/paths';

	interface Props {
		avatarClassName: string;
		email: string;
		href: string;
		imageUrl?: string | null;
		initial: string;
		label: string;
	}

	let { avatarClassName, email, href, imageUrl = null, initial, label }: Props = $props();

	const resolvedHref = $derived(href.startsWith('/') ? `${base}${href}` : href);
	const title = $derived(`${label}: ${email}`);
</script>

<a
	href={resolvedHref}
	aria-label={title}
	{title}
>
	<span
		class={`inline-flex h-11 w-11 items-center justify-center overflow-hidden rounded-full text-base font-semibold ${avatarClassName}`}
	>
		{#if imageUrl}
			<img src={imageUrl} alt="" class="size-full object-cover" />
		{:else}
			{initial}
		{/if}
	</span>
</a>
