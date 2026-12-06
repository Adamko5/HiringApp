<script lang="ts">
	import { goto } from '$app/navigation';
	import { resolve } from '$app/paths';
	import { createMutation } from '@tanstack/svelte-query';

	import { signOut } from '$api/auth';
	import {
		deactivateCurrentCandidateProfile,
		type CurrentCandidateProfile
	} from '$api/candidate';
	import { candidateProfilePhotoChangedEvent } from '$lib/profile/candidate/events';

	import { routes } from '$config/routes';
	import Button from '$ui/generic/Button.svelte';
	import ConfirmDialog from '$ui/generic/ConfirmDialog.svelte';
	import { ActionSize, ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import { toast } from '$ui/generic/toast/toast';
	import Stack from '$ui/layout/Stack.svelte';
	import ProfileSettingsDisplay from '$ui/profile/shared/ProfileSettingsDisplay.svelte';
	import WorkspaceProfilePage from '$ui/profile/shared/WorkspaceProfilePage.svelte';

	import CandidateProfileEditor from './CandidateProfileEditor.svelte';
	import { createCandidateProfileModel } from './profile';

	interface Props {
		profile: CurrentCandidateProfile;
	}

	let { profile }: Props = $props();

	let currentProfile = $state<CurrentCandidateProfile | null>(null);
	let isEditing = $state(false);

	let showDeleteDialog = $state(false);

	const deactivate = createMutation(() => ({
		mutationFn: deactivateCurrentCandidateProfile
	}));

	$effect(() => {
		if (currentProfile !== null) {
			return;
		}

		currentProfile = profile;
	});

	const resolvedProfile = $derived(currentProfile ?? profile);
	const model = $derived(createCandidateProfileModel(resolvedProfile));

	const startEditing = () => {
		isEditing = true;
	};

	const handleCancel = () => {
		isEditing = false;
	};

	const handleSaved = (updatedProfile: CurrentCandidateProfile) => {
		currentProfile = updatedProfile;
		toast.success('Candidate profile saved', {
			message: 'Your profile changes are live.',
			dedupeKey: 'candidate-profile:saved'
		});
		isEditing = false;
		window.dispatchEvent(
			new CustomEvent(candidateProfilePhotoChangedEvent, {
				detail: {
					photoFileId: updatedProfile.profile.photoFileId ?? null
				}
			})
		);
	};

	const handleDeleteAccount = async () => {
		try {
			await deactivate.mutateAsync();
			await signOut();
			await goto(`${resolve(routes.signIn)}?deactivated=true&deactivatedRole=candidate`, {
				invalidateAll: true,
				replaceState: true
			});
		} catch (error) {
			toast.fromError(error, 'Unable to deactivate the profile right now. Please try again later.', {
				dedupeKey: 'candidate-profile:deactivate-error'
			});
			showDeleteDialog = false;
		}
	};
</script>

<WorkspaceProfilePage {model}>
	{#snippet settingsActions()}
		{#if !isEditing}
			<Button
				color={UiColor.Brand}
				variant={ActionVariant.Outline}
				size={ActionSize.Medium}
				onclick={startEditing}
			>
				Edit profile
			</Button>
		{:else}
			<span
				class="inline-flex rounded-[var(--app-radius-pill)] border border-brand-primary/18 bg-sky-50/80 px-3 py-1.5 text-sm font-semibold tracking-[0.18em] text-brand-primary uppercase"
			>
				Editing
			</span>
		{/if}
	{/snippet}

	{#snippet settingsContent()}
		<Stack space="md">
			{#if isEditing}
				<CandidateProfileEditor
					profile={resolvedProfile}
					onCancel={handleCancel}
					onSaved={handleSaved}
				/>
			{:else}
				<ProfileSettingsDisplay sections={model.settings.sections} />
			{/if}

			<!-- Danger zone: delete account -->
			<section
				class="rounded-[var(--app-radius-lg)] border border-rose-200 bg-rose-50/50 p-6"
			>
				<div class="grid gap-4">
					<div>
						<p class="text-lg font-semibold tracking-tight text-rose-900">
							Danger zone
						</p>
						<p class="mt-1.5 text-base leading-6 text-rose-700">
							Once you deactivate your candidate profile, it will be hidden from
							employer discovery and matching surfaces. Your auth account stays
							intact in this first slice, but your profile data will no longer be
							accessible through the app.
						</p>
					</div>

					<div class="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
						<div class="min-w-0">
							<p class="text-base font-medium text-rose-800">Deactivate this profile</p>
							<p class="text-sm leading-5 text-rose-600">
								Removes candidate visibility until a future reactivation flow exists.
							</p>
						</div>

						<Button
							color={UiColor.Danger}
							variant={ActionVariant.Outline}
							size={ActionSize.Medium}
							onclick={() => (showDeleteDialog = true)}
						>
							Deactivate profile
						</Button>
					</div>
				</div>
			</section>
		</Stack>
	{/snippet}
</WorkspaceProfilePage>

<ConfirmDialog
	open={showDeleteDialog}
	title="Deactivate candidate profile?"
	description="This will hide your profile from employer discovery and matching surfaces. You will be signed out and redirected to the sign-in page. This action can be reversed by a future reactivation flow."
	confirmLabel="Yes, deactivate my profile"
	loading={deactivate.isPending}
	onConfirm={handleDeleteAccount}
	onCancel={() => {
		showDeleteDialog = false;
	}}
/>
