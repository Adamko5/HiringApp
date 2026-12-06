<script lang="ts">
	import {
		type CurrentEmployerProfile,
		updateCurrentEmployerProfile
	} from '$api/employer';
	import Button from '$ui/generic/Button.svelte';
	import Select, { SelectSize } from '$ui/generic/Select.svelte';
	import { ActionSize, ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import { toast } from '$ui/generic/toast/toast';
	import ProfileFormField from '$ui/profile/shared/form/ProfileFormField.svelte';
	import ProfileFormSection from '$ui/profile/shared/form/ProfileFormSection.svelte';
	import ProfileToggleField from '$ui/profile/shared/form/ProfileToggleField.svelte';
	import { profileFormControlClassName } from '$ui/profile/shared/form/field';

	import {
		profileVisibilityOptions,
		buildUpdateEmployerProfileRequest,
		createEmptyEmployerProfileFormState,
		createEmployerProfileFormState,
		validateEmployerProfileForm,
		type EmployerProfileFormErrors
	} from './editor';

	interface Props {
		profile: CurrentEmployerProfile;
		onCancel?: () => void;
		onSaved?: (profile: CurrentEmployerProfile) => void;
	}

	let { profile, onCancel, onSaved }: Props = $props();

	let form = $state(createEmptyEmployerProfileFormState());
	let fieldErrors = $state<EmployerProfileFormErrors>({});
	let isSaving = $state(false);
	let hasInitializedForm = $state(false);

	$effect(() => {
		if (hasInitializedForm) {
			return;
		}

		form = createEmployerProfileFormState(profile);
		hasInitializedForm = true;
	});

	const handleSubmit = async (event: SubmitEvent) => {
		event.preventDefault();

		fieldErrors = validateEmployerProfileForm(form);

		if (Object.keys(fieldErrors).length > 0) {
			return;
		}

		isSaving = true;

		try {
			const updatedProfile = await updateCurrentEmployerProfile(
				buildUpdateEmployerProfileRequest(profile, form)
			);

			onSaved?.(updatedProfile);
		} catch (error) {
			toast.fromError(error, 'Unable to save the employer profile right now.', {
				dedupeKey: 'employer-profile:save-error'
			});
		} finally {
			isSaving = false;
		}
	};
</script>

<form class="grid gap-4" onsubmit={handleSubmit}>
	<div class="flex flex-col gap-3 lg:flex-row lg:items-center lg:justify-between">
		<p class="max-w-3xl text-base leading-6 text-app-text-muted">
			Edit the employer-owned profile fields here. Sign-in identity details like account email,
			display name, and roles remain managed by the auth service.
		</p>

		<div class="flex flex-col gap-3 sm:flex-row">
			<Button
				color={UiColor.Neutral}
				variant={ActionVariant.Outline}
				size={ActionSize.Medium}
				type="button"
				disabled={isSaving}
				onclick={onCancel}
			>
				Cancel
			</Button>

			<Button
				color={UiColor.Brand}
				variant={ActionVariant.Solid}
				size={ActionSize.Medium}
				type="submit"
				loading={isSaving}
			>
				{#if isSaving}Saving changes...{:else}Save changes{/if}
			</Button>
		</div>
	</div>

	<ProfileFormSection
		title="Recruiter identity"
		description="These fields shape the visible recruiter details and company presence that candidates see first."
	>
		<div class="grid gap-4 md:grid-cols-2">
			<ProfileFormField
				label="Company name"
				fieldId="employer-company-name"
				error={fieldErrors.companyName}
			>
				<input
					id="employer-company-name"
					bind:value={form.companyName}
					class={profileFormControlClassName}
					maxlength="200"
					placeholder="Acme Corp"
					type="text"
				/>
			</ProfileFormField>

			<ProfileFormField
				label="Recruiter name"
				fieldId="employer-recruiter-name"
				error={fieldErrors.recruiterName}
			>
				<input
					id="employer-recruiter-name"
					bind:value={form.recruiterName}
					class={profileFormControlClassName}
					maxlength="150"
					placeholder="Jane Doe"
					type="text"
				/>
			</ProfileFormField>

			<ProfileFormField
				label="Job title"
				fieldId="employer-job-title"
				description="A hiring role title that helps candidates understand the recruiter's focus."
				error={fieldErrors.jobTitle}
			>
				<input
					id="employer-job-title"
					bind:value={form.jobTitle}
					class={profileFormControlClassName}
					maxlength="160"
					placeholder="Senior Technical Recruiter"
					type="text"
				/>
			</ProfileFormField>

			<ProfileFormField
				label="Department"
				fieldId="employer-department"
				error={fieldErrors.department}
			>
				<input
					id="employer-department"
					bind:value={form.department}
					class={profileFormControlClassName}
					maxlength="120"
					placeholder="Engineering"
					type="text"
				/>
			</ProfileFormField>

			<ProfileFormField
				label="Phone"
				fieldId="employer-phone"
				error={fieldErrors.phone}
			>
				<input
					id="employer-phone"
					bind:value={form.phone}
					class={profileFormControlClassName}
					maxlength="30"
					placeholder="+1 202 555 0146"
					type="tel"
				/>
			</ProfileFormField>

			<ProfileFormField
				label="Location"
				fieldId="employer-location"
				error={fieldErrors.location}
			>
				<input
					id="employer-location"
					bind:value={form.location}
					class={profileFormControlClassName}
					maxlength="120"
					placeholder="Budapest, Hungary"
					type="text"
				/>
			</ProfileFormField>
		</div>
	</ProfileFormSection>

	<ProfileFormSection
		title="Discovery preferences"
		description="Control how visible this employer profile is to candidates, and how they can reach out."
	>
		<div class="grid gap-4">
			<ProfileFormField
				label="Profile visibility"
				fieldId="employer-profile-visibility"
				description="This controls the overall exposure level before the finer-grained toggles below."
			>
				<Select
					id="employer-profile-visibility"
					value={form.profileVisibility}
					options={profileVisibilityOptions}
					size={SelectSize.Large}
					onChange={(value) => (form.profileVisibility = value as typeof form.profileVisibility)}
				/>
			</ProfileFormField>

			<div class="grid gap-4 md:grid-cols-2">
				<ProfileToggleField
					label="Discoverable by candidates"
					description="Allow candidates to find this employer profile in discovery and matching flows."
					checked={form.discoverable}
					disabled={isSaving}
					onChange={(value) => (form.discoverable = value)}
				/>

				<ProfileToggleField
					label="Allow direct messages"
					description="Let candidates contact this employer profile directly when the opportunity is a good fit."
					checked={form.allowDirectMessages}
					disabled={isSaving}
					onChange={(value) => (form.allowDirectMessages = value)}
				/>
			</div>
		</div>
	</ProfileFormSection>

	<ProfileFormSection
		title="Alerts and preferences"
		description="Choose how active the employer account should be in communication and follow-up updates."
	>
		<div class="grid gap-4 md:grid-cols-2">
			<ProfileToggleField
				label="Candidate interest alerts"
				description="Receive alerts when candidates show interest in the company or posted roles."
				checked={form.candidateInterestAlerts}
				disabled={isSaving}
				onChange={(value) => (form.candidateInterestAlerts = value)}
			/>

			<ProfileToggleField
				label="New match alerts"
				description="Receive alerts when new matching candidates are found."
				checked={form.newMatchAlerts}
				disabled={isSaving}
				onChange={(value) => (form.newMatchAlerts = value)}
			/>

			<ProfileToggleField
				label="Weekly digest"
				description="Receive a weekly digest of relevant activity and candidate matches."
				checked={form.weeklyDigestEnabled}
				disabled={isSaving}
				onChange={(value) => (form.weeklyDigestEnabled = value)}
			/>

			<ProfileToggleField
				label="Marketing emails"
				description="Allow broader product and brand communication beyond the core hiring flow."
				checked={form.marketingEmailsEnabled}
				disabled={isSaving}
				onChange={(value) => (form.marketingEmailsEnabled = value)}
			/>
		</div>
	</ProfileFormSection>
</form>
