<script lang="ts">
	import { appConfig } from '$config/app';
	import type { PageData } from './$types';

	import EmployerProfilePage from '$ui/profile/employer/EmployerProfilePage.svelte';

	let { data }: { data: PageData } = $props();
</script>

<svelte:head>
	<title>Employer profile | {appConfig.name}</title>
</svelte:head>

<EmployerProfilePage profile={data.employerProfile} />
