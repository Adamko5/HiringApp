<script module lang="ts">
	export type SelectOption = {
		value: string;
		label: string;
		description?: string;
		disabled?: boolean;
	};

	export const SelectSize = {
		Small: 'small',
		Medium: 'medium',
		Large: 'large'
	} as const;

	export type SelectSize = (typeof SelectSize)[keyof typeof SelectSize];
</script>

<script lang="ts">
	import IconCheck from '@tabler/icons-svelte/icons/check';
	import IconChevronDown from '@tabler/icons-svelte/icons/chevron-down';
	import { onMount } from 'svelte';
import { fly } from 'svelte/transition';

	interface Props {
		id?: string;
		value: string;
		options: ReadonlyArray<SelectOption>;
		placeholder?: string;
		disabled?: boolean;
		size?: SelectSize;
		className?: string;
		onChange: (value: string) => void;
	}

	let {
		id,
		value,
		options,
		placeholder = 'Select an option',
		disabled = false,
		size = SelectSize.Medium,
		className = '',
		onChange
	}: Props = $props();

	let rootElement: HTMLDivElement | undefined = $state();
	let buttonElement: HTMLButtonElement | undefined = $state();
	let isOpen = $state(false);
	let highlightedIndex = $state(-1);

	const listboxId = $derived(id ? `${id}-listbox` : undefined);
	const enabledOptions = $derived(options.filter((option) => !option.disabled));
	const selectedOption = $derived(options.find((option) => option.value === value));
	const selectedIndex = $derived(options.findIndex((option) => option.value === value));
	const buttonSizeClassName = $derived(
		({
			small: 'min-h-9 px-2.5 py-1.5 text-sm',
			medium: 'min-h-11 px-3 py-2.5 text-sm',
			large: 'min-h-13 px-4 py-3 text-lg'
		})[size]
	);
	const optionSizeClassName = $derived(
		({
			small: 'px-2.5 py-1.5 text-sm',
			medium: 'px-3 py-2.5 text-sm',
			large: 'px-4 py-3 text-base'
		})[size]
	);

	const open = () => {
		if (disabled || options.length === 0) return;
		isOpen = true;
		highlightedIndex = selectedIndex >= 0 ? selectedIndex : options.findIndex((option) => !option.disabled);
	};

	const close = () => {
		isOpen = false;
		highlightedIndex = -1;
	};

	const toggle = () => {
		if (isOpen) {
			close();
		} else {
			open();
		}
	};

	const selectOption = (option: SelectOption) => {
		if (option.disabled) return;
		onChange(option.value);
		close();
		buttonElement?.focus();
	};

	const moveHighlight = (direction: 1 | -1) => {
		if (enabledOptions.length === 0) return;

		const currentEnabledIndex = enabledOptions.findIndex(
			(option) => option.value === options[highlightedIndex]?.value
		);
		const nextEnabledIndex =
			currentEnabledIndex === -1
				? direction === 1
					? 0
					: enabledOptions.length - 1
				: (currentEnabledIndex + direction + enabledOptions.length) % enabledOptions.length;

		const nextOption = enabledOptions[nextEnabledIndex];
		highlightedIndex = options.findIndex((option) => option.value === nextOption.value);
	};

	const handleKeyDown = (event: KeyboardEvent) => {
		switch (event.key) {
			case 'ArrowDown':
				event.preventDefault();
				if (!isOpen) open();
				else moveHighlight(1);
				break;
			case 'ArrowUp':
				event.preventDefault();
				if (!isOpen) open();
				else moveHighlight(-1);
				break;
			case 'Enter':
			case ' ':
				event.preventDefault();
				if (!isOpen) {
					open();
					return;
				}
				if (highlightedIndex >= 0) {
					selectOption(options[highlightedIndex]);
				}
				break;
			case 'Escape':
				if (isOpen) {
					event.preventDefault();
					close();
				}
				break;
		}
	};

	onMount(() => {
		const handlePointerDown = (event: PointerEvent) => {
			if (!rootElement?.contains(event.target as Node)) {
				close();
			}
		};

		document.addEventListener('pointerdown', handlePointerDown);

		return () => {
			document.removeEventListener('pointerdown', handlePointerDown);
		};
	});
</script>

<div bind:this={rootElement} class="relative {isOpen ? 'z-[1000]' : ''} {className}">
	<button
		bind:this={buttonElement}
		{id}
		type="button"
		class="flex w-full items-center justify-between gap-3 rounded-[var(--app-radius-md)] border border-app-border-soft bg-white/92 text-left text-app-text shadow-soft transition hover:border-brand-primary/30 focus:border-brand-accent focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand-accent/20 disabled:cursor-not-allowed disabled:opacity-60 {buttonSizeClassName}"
		aria-haspopup="listbox"
		aria-expanded={isOpen}
		aria-controls={listboxId}
		{disabled}
		onclick={toggle}
		onkeydown={handleKeyDown}
	>
		<span class="min-w-0">
			<span class="block truncate {selectedOption ? '' : 'text-app-text-muted/80'}">
				{selectedOption?.label ?? placeholder}
			</span>
			{#if selectedOption?.description}
				<span class="mt-0.5 block truncate text-xs leading-4 text-app-text-muted">
					{selectedOption.description}
				</span>
			{/if}
		</span>

		<IconChevronDown
			aria-hidden="true"
			class="size-5 shrink-0 text-app-text-muted transition-transform {isOpen ? 'rotate-180' : ''}"
			stroke={2}
		/>
	</button>

	{#if isOpen}
		<ul
			id={listboxId}
			role="listbox"
			class="absolute right-0 left-0 z-[1001] mt-1 max-h-64 overflow-y-auto rounded-[var(--app-radius-md)] border border-app-border-strong bg-white py-1 shadow-panel"
			transition:fly={{ y: -4, duration: 120 }}
		>
			{#each options as option, index (option.value)}
				<li
					role="option"
					aria-selected={option.value === value}
					class="mx-1 rounded-[var(--app-radius-sm)]"
				>
					<button
						type="button"
						disabled={option.disabled}
						class="flex w-full items-center justify-between gap-3 rounded-[var(--app-radius-sm)] text-left transition disabled:cursor-not-allowed disabled:opacity-50 {optionSizeClassName} {index === highlightedIndex ? 'bg-sky-50 text-brand-primary' : 'text-app-text hover:bg-sky-50'}"
						onmouseenter={() => (highlightedIndex = index)}
						onclick={() => selectOption(option)}
					>
						<span class="min-w-0">
							<span class="block truncate font-medium">{option.label}</span>
							{#if option.description}
								<span class="mt-0.5 block text-xs leading-4 text-app-text-muted">
									{option.description}
								</span>
							{/if}
						</span>

						{#if option.value === value}
							<IconCheck aria-hidden="true" class="size-4 shrink-0 text-brand-primary" stroke={2.4} />
						{/if}
					</button>
				</li>
			{/each}
		</ul>
	{/if}
</div>
