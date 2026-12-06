<script lang="ts">
	import { profileRoutes } from '$config/routes';
	import { readCurrentCandidateProfile } from '$api/candidate';
	import { candidateProfilePhotoChangedEvent } from '$lib/profile/candidate/events';
	import { downloadCandidateFile } from '$ui/profile/candidate/uploads/upload';

	import HeaderProfileButtonBase from '../shared/HeaderProfileButtonBase.svelte';
	import { deriveProfileInitial } from '../shared/profile-button';

	interface Props {
		email: string;
	}

	let { email }: Props = $props();

	let imageUrl = $state<string | null>(null);
	let loadedPhotoFileId = $state<string | null>(null);

	const initial = $derived(deriveProfileInitial(email, 'C'));

	const revokeImageUrl = () => {
		if (imageUrl) {
			URL.revokeObjectURL(imageUrl);
			imageUrl = null;
		}
	};

	const setPhotoFileId = async (photoFileId: string | null) => {
		if (!photoFileId) {
			loadedPhotoFileId = null;
			revokeImageUrl();
			return;
		}

		if (loadedPhotoFileId === photoFileId) {
			return;
		}

		try {
			const blob = await downloadCandidateFile(photoFileId);

			if (loadedPhotoFileId === photoFileId) {
				return;
			}

			revokeImageUrl();
			imageUrl = URL.createObjectURL(blob);
			loadedPhotoFileId = photoFileId;
		} catch {
			loadedPhotoFileId = photoFileId;
			revokeImageUrl();
		}
	};

	const refreshPhotoFromProfile = async () => {
		const profile = await readCurrentCandidateProfile();
		await setPhotoFileId(profile?.profile.photoFileId ?? null);
	};

	$effect(() => {
		void refreshPhotoFromProfile();

		const handlePhotoChanged = (event: Event) => {
			const detail = (event as CustomEvent<{ photoFileId?: string | null }>).detail;
			void setPhotoFileId(detail?.photoFileId ?? null);
		};

		window.addEventListener(candidateProfilePhotoChangedEvent, handlePhotoChanged);

		return () => {
			window.removeEventListener(candidateProfilePhotoChangedEvent, handlePhotoChanged);
			revokeImageUrl();
		};
	});
</script>

<HeaderProfileButtonBase
	href={profileRoutes.candidate}
	{imageUrl}
	{initial}
	{email}
	label="Open candidate profile"
	avatarClassName="bg-sky-100 text-sky-900"
/>
