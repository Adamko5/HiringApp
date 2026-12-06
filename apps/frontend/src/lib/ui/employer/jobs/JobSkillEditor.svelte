<script lang="ts">
	import { onDestroy } from 'svelte';

	import { searchSkills } from '$api/employer-jobs';
	import Select, { SelectSize } from '$ui/generic/Select.svelte';
	import SkillAutocomplete from '$ui/shared/skills/SkillAutocomplete.svelte';
	import SkillChip from '$ui/shared/skills/SkillChip.svelte';
	import { jobSkillRequirementLevelOptions } from './job-form-options';
	import type { JobSkillEntry, JobSkillRequirementLevel, SkillSuggestion } from './job-skill-editor';

	interface Props {
		skills: JobSkillEntry[];
		onChange: (skills: JobSkillEntry[]) => void;
	}

	let { skills, onChange }: Props = $props();

	let query = $state('');
	let suggestions = $state<SkillSuggestion[]>([]);
	let isSearching = $state(false);
	let searchError = $state<string | null>(null);

	let searchDebounceTimer: ReturnType<typeof setTimeout> | null = null;
	let searchRequestId = 0;

	const clearSearch = () => {
		if (searchDebounceTimer) {
			clearTimeout(searchDebounceTimer);
			searchDebounceTimer = null;
		}
		suggestions = [];
		isSearching = false;
		searchError = null;
	};

	const handleInput = (value: string) => {
		query = value;
		searchRequestId += 1;
		const requestId = searchRequestId;

		if (searchDebounceTimer) {
			clearTimeout(searchDebounceTimer);
		}

		if (value.trim().length < 2) {
			clearSearch();
			return;
		}

		searchDebounceTimer = setTimeout(async () => {
			isSearching = true;
			searchError = null;

			try {
				const results = await searchSkills(value.trim());
				if (requestId !== searchRequestId) return;
				suggestions = results.map((skill) => ({ id: skill.skillId, name: skill.name }));
			} catch {
				if (requestId !== searchRequestId) return;
				suggestions = [];
				searchError = 'Skill search failed. Please try again.';
			} finally {
				if (requestId === searchRequestId) {
					isSearching = false;
				}
			}
		}, 200);
	};

	const handleSelect = (skill: SkillSuggestion) => {
		if (skills.some((selected) => selected.skillId === skill.id)) {
			query = '';
			clearSearch();
			return;
		}

		onChange([
			...skills,
			{
				skillId: skill.id,
				name: skill.name,
				requirementLevel: 'REQUIRED'
			}
		]);
		query = '';
		clearSearch();
	};

	const handleRemove = (skillId: string) => {
		onChange(skills.filter((skill) => skill.skillId !== skillId));
	};

	const handleLevelChange = (skillId: string, requirementLevel: JobSkillRequirementLevel) => {
		onChange(skills.map((skill) => (skill.skillId === skillId ? { ...skill, requirementLevel } : skill)));
	};

	onDestroy(() => {
		searchRequestId += 1;
		if (searchDebounceTimer) {
			clearTimeout(searchDebounceTimer);
		}
	});
</script>

<div class="grid gap-3">
	<SkillAutocomplete
		{query}
		{suggestions}
		{isSearching}
		onInput={handleInput}
		onSelect={handleSelect}
		onBlur={() => {
			if (query.trim().length < 2) clearSearch();
		}}
	/>

	{#if searchError}
		<p class="text-sm text-rose-600">{searchError}</p>
	{/if}

	{#if skills.length > 0}
		<div class="space-y-2">
			{#each skills as skill (skill.skillId)}
				<div class="flex flex-wrap items-center justify-between gap-2 rounded-md border border-app-border-soft bg-white/80 px-3 py-2">
					<SkillChip label={skill.name} onRemove={() => handleRemove(skill.skillId)} />

					<Select
						value={skill.requirementLevel}
						options={jobSkillRequirementLevelOptions}
						size={SelectSize.Small}
						className="w-40"
						onChange={(value) => handleLevelChange(skill.skillId, value as JobSkillRequirementLevel)}
					/>
				</div>
			{/each}
		</div>
	{:else}
		<div class="rounded-md border border-dashed border-app-border-strong bg-white/70 px-4 py-3">
			<p class="text-sm font-medium text-app-text">No skills selected yet</p>
			<p class="mt-1 text-sm text-app-text-muted">Add required skills first; they are used for publish readiness and matching.</p>
		</div>
	{/if}
</div>
