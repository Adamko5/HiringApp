<script lang="ts">
	import { profileRoutes } from '$config/routes';

	import HeaderProfileButtonBase from '../shared/HeaderProfileButtonBase.svelte';
	import { deriveProfileInitial } from '../shared/profile-button';

	interface Props {
		email: string;
	}

	let { email }: Props = $props();

	const initial = $derived(deriveProfileInitial(email, 'E'));
</script>

<HeaderProfileButtonBase
	href={profileRoutes.employer}
	{initial}
	{email}
	label="Open employer profile"
	avatarClassName="bg-brand-primary text-app-text-inverse"
/>
