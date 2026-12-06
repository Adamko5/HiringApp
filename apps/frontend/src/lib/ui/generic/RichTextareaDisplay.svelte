<script lang="ts">
	import { renderRichTextareaHtml } from './rich-text';

	interface Props {
		value: string | null | undefined;
		emptyText?: string;
		className?: string;
		emptyClassName?: string;
	}

	let {
		value,
		emptyText = 'Nothing added yet.',
		className = '',
		emptyClassName = 'text-base italic text-app-text-muted/60'
	}: Props = $props();

	const normalizedValue = $derived(value?.trim() ?? '');
	const html = $derived(renderRichTextareaHtml(normalizedValue));
</script>

{#if normalizedValue}
	<div class={className}>
		{@html html}
	</div>
{:else}
	<p class={emptyClassName}>{emptyText}</p>
{/if}
