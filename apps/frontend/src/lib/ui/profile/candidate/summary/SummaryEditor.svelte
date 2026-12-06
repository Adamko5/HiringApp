<script lang="ts">
	import RichTextarea from '$ui/generic/RichTextarea.svelte';

	interface Props {
		value: string;
		maxLength?: number;
		placeholder?: string;
		error?: string;
		onChange: (value: string) => void;
	}

	let {
		value,
		maxLength = 3000,
		placeholder = 'Write a professional summary that tells employers who you are, what you do best, and what you are looking for next.',
		error = '',
		onChange
	}: Props = $props();
</script>

<RichTextarea
	{value}
	{maxLength}
	{placeholder}
	{error}
	toolbarHint="Shape the summary with concise emphasis and lists."
	onChange={onChange}
/>
