<script lang="ts">
	import type { CandidateSkill } from '$api/candidate';
	import { onDestroy } from 'svelte';

	import SkillAutocomplete from '$ui/shared/skills/SkillAutocomplete.svelte';
	import SkillChip from '$ui/shared/skills/SkillChip.svelte';
	import {
		cleanupSkillSearch,
		createSkillEditorState,
		searchSkillsAction,
		addSkill,
		removeSkill,
		type SkillEditorState
	} from './skill-editor';

	interface Props {
		skills: CandidateSkill[];
		onChange: (skills: CandidateSkill[]) => void;
	}

	let { skills, onChange }: Props = $props();

	let state = $state<SkillEditorState>(createSkillEditorState([]));

	$effect(() => {
		state = createSkillEditorState(skills);
	});

	const handleInput = (query: string) => {
		state.query = query;
		searchSkillsAction(
			query,
			(suggestions) => (state.suggestions = suggestions),
			(isSearching) => (state.isSearching = isSearching),
			(error) => (state.searchError = error)
		);
	};

	const handleSelect = (skill: CandidateSkill) => {
		const newState = addSkill(state, skill);
		state = newState;
		onChange(newState.selectedSkills);
	};

	const handleRemove = (skillId: string) => {
		const newState = removeSkill(state, skillId);
		state = newState;
		onChange(newState.selectedSkills);
	};

	onDestroy(() => {
		cleanupSkillSearch();
	});
</script>

<div class="grid gap-3">
	{#if state.selectedSkills.length > 0}
		<div class="flex flex-wrap gap-1.5">
			{#each state.selectedSkills as skill (skill.id)}
				<SkillChip label={skill.name} onRemove={() => handleRemove(skill.id)} />
			{/each}
		</div>
	{:else}
		<div class="rounded-[var(--app-radius-md)] border border-dashed border-app-border-strong bg-white/70 px-4 py-3">
			<p class="text-base font-medium text-app-text">No skills selected yet</p>
			<p class="mt-1 text-base leading-5 text-app-text-muted">
				Add the strongest searchable signals first: core languages, frameworks, platforms, and domains.
			</p>
		</div>
	{/if}

	<SkillAutocomplete
		query={state.query}
		suggestions={state.suggestions}
		isSearching={state.isSearching}
		onInput={handleInput}
		onSelect={handleSelect}
	/>

	{#if state.searchError}
		<p class="text-base text-rose-600">{state.searchError}</p>
	{/if}

	<p class="text-base text-app-text-muted">Start with 5-8 skills that best match the roles you want.</p>
</div>
