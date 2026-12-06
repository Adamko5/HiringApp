<script lang="ts">
	import IconEye from '@tabler/icons-svelte/icons/eye';
	import IconEyeOff from '@tabler/icons-svelte/icons/eye-off';

	import {
		type CurrentCandidateProfile,
		updateCurrentCandidateProfile
	} from '$api/candidate';
	import Button from '$ui/generic/Button.svelte';
	import Select, { SelectSize } from '$ui/generic/Select.svelte';
	import { ActionSize, ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import { toast } from '$ui/generic/toast/toast';
	import ProfileFormField from '$ui/profile/shared/form/ProfileFormField.svelte';
	import ProfileFormSection from '$ui/profile/shared/form/ProfileFormSection.svelte';
	import ProfileToggleField from '$ui/profile/shared/form/ProfileToggleField.svelte';
	import {
		profileFormControlClassName,
		profileFormTextAreaClassName
	} from '$ui/profile/shared/form/field';
	import SkillEditor from './skills/SkillEditor.svelte';
	import SummaryEditor from './summary/SummaryEditor.svelte';
	import CvUpload from './uploads/CvUpload.svelte';
	import PhotoUpload from './uploads/PhotoUpload.svelte';
	import PreviousRoleListEditor from './work-history/PreviousRoleListEditor.svelte';
	import CandidateProfilePreview from './preview/CandidateProfilePreview.svelte';
	import ProfileStrengthMeter from './strength/ProfileStrengthMeter.svelte';

	import {
		availabilityStatusOptions,
		buildUpdateCandidateProfileRequest,
		createEmptyCandidateProfileFormState,
		createCandidateProfileFormState,
		profileVisibilityOptions,
		validateCandidateProfileForm,
		type CandidateProfileFormErrors
	} from './editor';

	interface Props {
		profile: CurrentCandidateProfile;
		onCancel?: () => void;
		onSaved?: (profile: CurrentCandidateProfile) => void;
	}

	let { profile, onCancel, onSaved }: Props = $props();

	let form = $state(createEmptyCandidateProfileFormState());
	let fieldErrors = $state<CandidateProfileFormErrors>({});
	let isSaving = $state(false);
	let hasInitializedForm = $state(false);
	let roleValidationErrors = $state<Record<number, boolean>>({});
	let showPreview = $state(true);

	$effect(() => {
		if (hasInitializedForm) {
			return;
		}

		form = createCandidateProfileFormState(profile);
		hasInitializedForm = true;
	});

	const handleSubmit = async (event: SubmitEvent) => {
		event.preventDefault();

		fieldErrors = validateCandidateProfileForm(form);

		const hasRoleErrors = Object.values(roleValidationErrors).some(Boolean);

		if (Object.keys(fieldErrors).length > 0 || hasRoleErrors) {
			return;
		}

		isSaving = true;

		try {
			const updatedProfile = await updateCurrentCandidateProfile(
				buildUpdateCandidateProfileRequest(profile, form)
			);

			onSaved?.(updatedProfile);
		} catch (error) {
			toast.fromError(error, 'Unable to save the candidate profile right now.', {
				dedupeKey: 'candidate-profile:save-error'
			});
		} finally {
			isSaving = false;
		}
	};

	const handleCancel = () => {
		form = createCandidateProfileFormState(profile);
		onCancel?.();
	};
</script>

<form class="grid gap-4" onsubmit={handleSubmit}>
	<div class="flex flex-col gap-3 lg:flex-row lg:items-center lg:justify-between">
		<p class="max-w-3xl text-lg leading-6 text-app-text-muted">
			Keep the profile sharp, complete, and easy for employers to scan.
		</p>

		<div class="flex flex-col gap-3 sm:flex-row">
			<Button
				color={UiColor.Neutral}
				variant={ActionVariant.Outline}
				size={ActionSize.Medium}
				type="button"
				disabled={isSaving}
				onclick={handleCancel}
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

	<div
		class="grid gap-3 rounded-[var(--app-radius-md)] border border-app-border-strong bg-white/92 px-4 py-3 md:grid-cols-[minmax(0,1fr)_auto] md:items-center"
	>
		<ProfileStrengthMeter {form} embedded />

		<div class="flex items-center justify-between gap-3 md:justify-end">
			<div class="flex items-center gap-2 text-app-text-muted">
				{#if showPreview}
					<IconEye aria-hidden="true" class="size-6" stroke={1.9} />
				{:else}
					<IconEyeOff aria-hidden="true" class="size-6" stroke={1.9} />
				{/if}
				<span class="text-base font-medium text-app-text">Preview</span>
			</div>

			<button
				type="button"
				onclick={() => (showPreview = !showPreview)}
				class="relative inline-flex h-6 w-10 shrink-0 cursor-pointer items-center rounded-full transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand-accent/20 {showPreview ? 'bg-brand-accent' : 'bg-app-border-strong'}"
				role="switch"
				aria-checked={showPreview}
				aria-label="Toggle live preview"
			>
				<span
					class="inline-block size-5 rounded-full bg-white shadow-soft transition-transform {showPreview ? 'translate-x-5' : 'translate-x-1'}"
				></span>
			</button>
		</div>
	</div>

	<div
		class="grid gap-4 {showPreview ? 'xl:grid-cols-[1fr_400px]' : ''}"
	>
		<div class="min-w-0 grid gap-6">
			<ProfileFormSection
				title="Photo and CV"
				description="Attach the profile photo and CV document that employers can use when reviewing the candidate."
			>
				<div class="grid gap-4 lg:grid-cols-2">
					<PhotoUpload
						fileId={form.photoFileId}
						disabled={isSaving}
						onChange={(fileId) => (form.photoFileId = fileId)}
					/>

					<CvUpload
						fileId={form.cvFileId}
						disabled={isSaving}
						onChange={(fileId) => (form.cvFileId = fileId)}
					/>
				</div>
			</ProfileFormSection>

			<ProfileFormSection
				title="Public profile basics"
				description="These fields shape the visible candidate summary, role focus, and availability context employers see first."
	>
		<div class="grid gap-4 md:grid-cols-2">
			<ProfileFormField
				label="Full name"
				fieldId="candidate-full-name"
				error={fieldErrors.fullName}
			>
				<input
					id="candidate-full-name"
					bind:value={form.fullName}
					class={profileFormControlClassName}
					maxlength="150"
					placeholder="Jane Doe"
					type="text"
				/>
			</ProfileFormField>

			<ProfileFormField
				label="Headline"
				fieldId="candidate-headline"
				description="A short professional line that helps employers understand the candidate quickly."
				error={fieldErrors.headline}
			>
				<input
					id="candidate-headline"
					bind:value={form.headline}
					class={profileFormControlClassName}
					maxlength="160"
					placeholder="Senior full-stack engineer focused on TypeScript and Kotlin"
					type="text"
				/>
			</ProfileFormField>

			<ProfileFormField
				label="Primary role title"
				fieldId="candidate-primary-role"
				error={fieldErrors.primaryRoleTitle}
			>
				<input
					id="candidate-primary-role"
					bind:value={form.primaryRoleTitle}
					class={profileFormControlClassName}
					maxlength="120"
					placeholder="Full-stack Engineer"
					type="text"
				/>
			</ProfileFormField>

			<ProfileFormField
				label="Availability status"
				fieldId="candidate-availability"
				description="Choose how actively the candidate should appear to potential employers."
			>
				<Select
					id="candidate-availability"
					value={form.availabilityStatus}
					options={availabilityStatusOptions}
					size={SelectSize.Large}
					onChange={(value) => (form.availabilityStatus = value as typeof form.availabilityStatus)}
				/>
			</ProfileFormField>

			<ProfileFormField
				label="City"
				fieldId="candidate-city"
				error={fieldErrors.city}
			>
				<input
					id="candidate-city"
					bind:value={form.city}
					class={profileFormControlClassName}
					maxlength="120"
					placeholder="Budapest"
					type="text"
				/>
			</ProfileFormField>

			<ProfileFormField
				label="Country code"
				fieldId="candidate-country-code"
				description="Use a short ISO-style code such as HU, DE, or US."
				error={fieldErrors.countryCode}
			>
				<input
					id="candidate-country-code"
					bind:value={form.countryCode}
					class={`${profileFormControlClassName} uppercase`.trim()}
					maxlength="2"
					placeholder="HU"
					type="text"
				/>
			</ProfileFormField>

			<ProfileFormField
				label="Years of experience"
				fieldId="candidate-years-of-experience"
				error={fieldErrors.yearsOfExperience}
			>
				<input
					id="candidate-years-of-experience"
					bind:value={form.yearsOfExperience}
					class={profileFormControlClassName}
					inputmode="numeric"
					min="0"
					placeholder="7"
					type="number"
				/>
			</ProfileFormField>

			<div class="hidden md:block"></div>

			<div class="md:col-span-2">
				<ProfileFormField
					label="Professional summary"
					fieldId="candidate-summary"
					description="Use this space for experience, strengths, and the kind of work the candidate wants next."
				>
					<SummaryEditor
						value={form.summary}
						onChange={(value) => (form.summary = value)}
					/>
				</ProfileFormField>
			</div>
		</div>
	</ProfileFormSection>

	<ProfileFormSection
		title="Skills"
		description="Search and select skills from the shared catalog to describe the candidate's professional expertise."
	>
		<SkillEditor
			skills={form.skills}
			onChange={(skills) => (form.skills = skills)}
		/>
	</ProfileFormSection>

	<ProfileFormSection
		title="Work history"
		description="Record previous roles the candidate has held, with per-role descriptions, dates, and relevant skills."
	>
	<PreviousRoleListEditor
		list={{ roles: form.previousRoles }}
		onChange={({ roles }) => (form.previousRoles = roles)}
		onValidation={(errors: Record<number, boolean>) => (roleValidationErrors = errors)}
	/>
	</ProfileFormSection>

	<ProfileFormSection
		title="Visibility and privacy"
		description="Control how widely the profile appears in discovery, and how much identity protection it keeps while searching."
	>
		<div class="grid gap-4">
			<ProfileFormField
				label="Profile visibility"
				fieldId="candidate-profile-visibility"
				description="This controls the overall exposure level before the finer-grained toggles below."
			>
				<Select
					id="candidate-profile-visibility"
					value={form.profileVisibility}
					options={profileVisibilityOptions}
					size={SelectSize.Large}
					onChange={(value) => (form.profileVisibility = value as typeof form.profileVisibility)}
				/>
			</ProfileFormField>

			<div class="grid gap-4 md:grid-cols-2">
				<ProfileToggleField
					label="Anonymous mode"
					description="Let the candidate explore stronger opportunities without exposing their identity by default."
					checked={form.anonymous}
					disabled={isSaving}
					onChange={(value) => (form.anonymous = value)}
				/>

				<ProfileToggleField
					label="Discoverable in search"
					description="Allow employers to find this candidate profile in discovery and matching flows."
					checked={form.discoverable}
					disabled={isSaving}
					onChange={(value) => (form.discoverable = value)}
				/>

				<ProfileToggleField
					label="Allow direct messages"
					description="Let employers contact this candidate profile directly when the opportunity is a good fit."
					checked={form.allowDirectMessages}
					disabled={isSaving}
					onChange={(value) => (form.allowDirectMessages = value)}
				/>
			</div>
		</div>
	</ProfileFormSection>

	<ProfileFormSection
		title="Preferences and alerts"
		description="Choose how active the candidate account should be in communication and follow-up updates."
	>
		<div class="grid gap-4 md:grid-cols-2">
			<ProfileToggleField
				label="Job alerts"
				description="Receive new opportunity alerts when relevant roles appear."
				checked={form.jobAlertsEnabled}
				disabled={isSaving}
				onChange={(value) => (form.jobAlertsEnabled = value)}
			/>

			<ProfileToggleField
				label="Weekly summary"
				description="Receive a candidate-focused weekly recap of relevant activity and opportunities."
				checked={form.weeklySummaryEnabled}
				disabled={isSaving}
				onChange={(value) => (form.weeklySummaryEnabled = value)}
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

		</div>

		<!-- Preview column -->
		{#if showPreview}
			<div class="min-w-0">
				<div class="sticky top-6 grid gap-4">
					<div
						class="rounded-[var(--app-radius-md)] border border-brand-primary/15 bg-brand-accent/4 px-3 py-2"
					>
						<p class="text-base leading-5 text-brand-secondary">
							This is a live preview of how the profile looks as you edit. It updates in
							real time and reflects only what is currently entered in the form.
						</p>
					</div>
					<CandidateProfilePreview {form} />
				</div>
			</div>
		{/if}
	</div>
</form>
