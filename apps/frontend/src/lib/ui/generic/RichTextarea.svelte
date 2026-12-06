<script lang="ts">
	import IconBold from '@tabler/icons-svelte/icons/bold';
	import IconItalic from '@tabler/icons-svelte/icons/italic';
	import IconList from '@tabler/icons-svelte/icons/list';
	import IconListNumbers from '@tabler/icons-svelte/icons/list-numbers';

	import IconButton from '$ui/generic/IconButton.svelte';
	import RichTextareaDisplay from './RichTextareaDisplay.svelte';

	interface Props {
		value: string;
		onChange: (value: string) => void;
		id?: string;
		maxLength?: number;
		placeholder?: string;
		error?: string;
		toolbarHint?: string;
		emptyPreviewText?: string;
		minHeightClass?: string;
		showToolbar?: boolean;
		showPreview?: boolean;
		showCharacterCount?: boolean;
		disabled?: boolean;
	}

	let {
		value,
		onChange,
		id,
		maxLength = 3000,
		placeholder = 'Write here...',
		error = '',
		toolbarHint = 'Use concise emphasis and lists.',
		emptyPreviewText = 'Nothing to preview yet.',
		minHeightClass = 'min-h-48',
		showToolbar = true,
		showPreview = true,
		showCharacterCount = true,
		disabled = false
	}: Props = $props();

	let textareaEl: HTMLTextAreaElement | undefined = $state();
	let activeTab = $state<'write' | 'preview'>('write');

	const charCount = $derived(value.length);
	const remaining = $derived(maxLength - charCount);
	const isNearLimit = $derived(remaining < 100);
	const isAtLimit = $derived(remaining < 20);
	const progressPercent = $derived(Math.min((charCount / maxLength) * 100, 100));

	const progressRingColor = $derived(
		isAtLimit ? '#e11d48' : isNearLimit ? '#d97706' : 'var(--color-brand-accent)'
	);
	const progressRingStyle = $derived(
		`background: conic-gradient(${progressRingColor} ${progressPercent}%, var(--color-app-border-strong) 0);`
	);
	const autoResize = () => {
		if (!textareaEl) return;

		textareaEl.style.height = 'auto';
		textareaEl.style.height = `${textareaEl.scrollHeight}px`;
	};

	const handleInput = (event: Event) => {
		const target = event.target as HTMLTextAreaElement;
		if (target.value.length <= maxLength) {
			onChange(target.value);
		} else {
			onChange(target.value.slice(0, maxLength));
		}
		autoResize();
	};

	const insertFormatting = (before: string, after: string) => {
		if (disabled) return;
		if (!textareaEl) return;

		const start = textareaEl.selectionStart;
		const end = textareaEl.selectionEnd;
		const selected = value.substring(start, end);
		const newText = value.substring(0, start) + before + selected + after + value.substring(end);

		onChange(newText.slice(0, maxLength));

		requestAnimationFrame(() => {
			textareaEl?.focus();
			textareaEl?.setSelectionRange(
				start + before.length,
				start + before.length + selected.length
			);
			autoResize();
		});
	};

	const formatToolbar = [
		{ label: 'Bold', icon: IconBold, action: () => insertFormatting('**', '**') },
		{ label: 'Italic', icon: IconItalic, action: () => insertFormatting('*', '*') },
		{ label: 'Bullet list', icon: IconList, action: () => insertFormatting('\n- ', '') },
		{ label: 'Numbered list', icon: IconListNumbers, action: () => insertFormatting('\n1. ', '') }
	] as const;

	$effect(() => {
		if (textareaEl) autoResize();
	});
</script>

<div class="grid gap-2">
	<div class="flex items-center justify-between gap-3">
		{#if showPreview}
			<div class="flex items-center gap-1 rounded-lg border border-app-border-strong bg-white p-0.5">
				<button
					type="button"
					onclick={() => (activeTab = 'write')}
					class="rounded-md px-3 py-1.5 text-sm font-medium transition-colors {activeTab === 'write'
						? 'bg-brand-accent/10 text-brand-accent'
						: 'text-app-text-muted hover:text-app-text'}"
				>
					Write
				</button>
				<button
					type="button"
					onclick={() => (activeTab = 'preview')}
					class="rounded-md px-3 py-1.5 text-sm font-medium transition-colors {activeTab === 'preview'
						? 'bg-brand-accent/10 text-brand-accent'
						: 'text-app-text-muted hover:text-app-text'}"
				>
					Preview
				</button>
			</div>
		{:else}
			<div></div>
		{/if}

		{#if showCharacterCount}
			<div class="flex items-center gap-2">
				<span
					aria-hidden="true"
					class="inline-flex size-8 rounded-full p-[2.5px] transition-colors"
					style={progressRingStyle}
				>
					<span class="size-full rounded-full bg-white"></span>
				</span>
				<span
					class="tabular-nums text-base font-medium {isAtLimit
						? 'text-rose-600'
						: isNearLimit
							? 'text-amber-600'
							: 'text-app-text-muted'}"
				>
					{charCount}/{maxLength}
				</span>
			</div>
		{/if}
	</div>

	{#if activeTab === 'write'}
		<div>
			{#if showToolbar}
				<div
					class="flex items-center gap-0.5 rounded-t-[var(--app-radius-md)] border border-b-0 border-app-border-strong bg-white/92 px-2 py-1.5"
				>
					{#each formatToolbar as tool}
						{@const Icon = tool.icon}
						<IconButton
							label={tool.label}
							size="sm"
							onclick={tool.action}
							disabled={disabled}
						>
							<Icon aria-hidden="true" stroke={2.2} />
						</IconButton>
					{/each}

					<div class="mx-1 h-5 w-px bg-app-border-strong"></div>
					<span class="text-sm text-app-text-muted/60">{toolbarHint}</span>
				</div>
			{/if}

			<textarea
				{id}
				bind:this={textareaEl}
				value={value}
				oninput={handleInput}
				{placeholder}
				maxlength={maxLength}
				{disabled}
				class="{minHeightClass} w-full border border-app-border-strong bg-white/92 px-4 py-3 text-base leading-6 text-app-text shadow-soft transition placeholder:text-app-text-muted/60 focus:border-brand-accent focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand-accent/20 disabled:cursor-not-allowed disabled:bg-slate-50 disabled:text-app-text-muted disabled:opacity-70 {showToolbar ? 'rounded-b-[var(--app-radius-md)]' : 'rounded-[var(--app-radius-md)]'}"
				style="resize: none; overflow: hidden;"
			></textarea>
		</div>
	{:else}
		<div
			class="{minHeightClass} w-full rounded-[var(--app-radius-md)] border border-app-border-strong bg-white/92 px-4 py-3 shadow-soft"
		>
			<RichTextareaDisplay value={value} emptyText={emptyPreviewText} />
		</div>
	{/if}

	{#if error}
		<p class="text-sm font-medium text-rose-700">{error}</p>
	{/if}
</div>
