<script lang="ts">
	import { appConfig } from '$config/app';
	import type { PageData } from './$types';

	import CandidateProfilePage from '$ui/profile/candidate/CandidateProfilePage.svelte';

	let { data }: { data: PageData } = $props();
</script>

<svelte:head>
	<title>Candidate profile | {appConfig.name}</title>
</svelte:head>

<CandidateProfilePage profile={data.candidateProfile} />
