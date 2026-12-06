<script lang="ts">
	import ProfileSettingsSection from './ProfileSettingsSection.svelte';
	import type { ProfileSettingsSection as ProfileSettingsSectionModel } from './types';

	interface Props {
		sections: ReadonlyArray<ProfileSettingsSectionModel>;
	}

	let { sections }: Props = $props();
</script>

<div class="grid gap-4">
	{#each sections as section, index (section.title)}
		<ProfileSettingsSection {section} initiallyExpanded={index === 0} />
	{/each}
</div>
