<script lang="ts">
	import IconLoader2 from '@tabler/icons-svelte/icons/loader-2';

	import { profileFormControlClassName } from '$ui/profile/shared/form/field';

	interface SkillSuggestion {
		id: string;
		name: string;
	}

	interface Props {
		query: string;
		suggestions: SkillSuggestion[];
		isSearching: boolean;
		onInput: (value: string) => void;
		onSelect: (skill: SkillSuggestion) => void;
		onBlur?: () => void;
	}

	let { query, suggestions, isSearching, onInput, onSelect, onBlur }: Props = $props();

	let inputElement: HTMLInputElement | undefined = $state();
	let isFocused = $state(false);
	const listboxId = 'skill-autocomplete-listbox';

	const showDropdown = $derived(isFocused && (query.length >= 2 || isSearching));

	const handleKeyDown = (event: KeyboardEvent) => {
		if (event.key === 'Escape') {
			isFocused = false;
			inputElement?.blur();
		}
	};

	const handleSelect = (skill: SkillSuggestion) => {
		onSelect(skill);
		isFocused = false;
		inputElement?.focus();
	};
</script>

<div
	class="relative"
	role="combobox"
	aria-expanded={showDropdown}
	aria-controls={listboxId}
	aria-haspopup="listbox"
>
	<input
		bind:this={inputElement}
		type="text"
		value={query}
		placeholder="Search skills..."
		autocomplete="off"
		class={profileFormControlClassName}
		oninput={(e) => onInput((e.target as HTMLInputElement).value)}
		onfocus={() => (isFocused = true)}
		onblur={() => {
			setTimeout(() => {
				isFocused = false;
				onBlur?.();
			}, 200);
		}}
		onkeydown={handleKeyDown}
	/>

	{#if showDropdown}
		<ul
			role="listbox"
			id={listboxId}
			class="absolute top-full right-0 left-0 z-40 mt-1 max-h-48 overflow-y-auto rounded-[var(--app-radius-md)] border border-app-border-strong bg-white shadow-soft"
		>
			{#if isSearching}
				<li class="flex items-center justify-center px-4 py-3 text-base text-app-text-muted">
					<IconLoader2
						aria-hidden="true"
						class="mr-2 size-6 animate-spin text-app-text-muted"
						stroke={2}
					/>
					Searching...
				</li>
			{:else if suggestions.length === 0}
				<li class="px-4 py-3 text-base text-app-text-muted">No skills found.</li>
			{:else}
				{#each suggestions as skill (skill.id)}
					<li
						role="option"
						aria-selected={false}
						class="cursor-pointer px-4 py-2.5 text-base text-app-text transition-colors hover:bg-sky-50"
						onmousedown={() => handleSelect(skill)}
					>
						{skill.name}
					</li>
				{/each}
			{/if}
		</ul>
	{/if}
</div>
