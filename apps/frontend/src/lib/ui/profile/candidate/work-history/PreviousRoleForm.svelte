<script lang="ts">
	import SkillEditor from '../skills/SkillEditor.svelte';
	import RichTextarea from '$ui/generic/RichTextarea.svelte';
	import Select, { SelectSize } from '$ui/generic/Select.svelte';
	import ProfileFormField from '$ui/profile/shared/form/ProfileFormField.svelte';
	import {
		profileFormControlClassName
	} from '$ui/profile/shared/form/field';

	import {
		employmentTypeOptions,
		type PreviousRoleFormData,
		type PreviousRoleFormErrors
	} from './previous-role-editor';

	interface Props {
		role: PreviousRoleFormData;
		errors: PreviousRoleFormErrors;
		onChange: (role: PreviousRoleFormData) => void;
	}

	let { role, errors, onChange }: Props = $props();

	const updateField = <K extends keyof PreviousRoleFormData>(
		field: K,
		value: PreviousRoleFormData[K]
	) => {
		onChange({ ...role, [field]: value });
	};

	const handleSkillsChange = (skills: typeof role.skills) => {
		onChange({ ...role, skills });
	};
</script>

<div class="grid gap-4 md:grid-cols-2">
	<ProfileFormField
		label="Company name"
		fieldId={`role-company-${role.sortOrder}`}
		error={errors.companyName}
	>
		<input
			id={`role-company-${role.sortOrder}`}
			value={role.companyName}
			class={profileFormControlClassName}
			maxlength="200"
			placeholder="Acme Corp"
			type="text"
			oninput={(e) => updateField('companyName', (e.target as HTMLInputElement).value)}
		/>
	</ProfileFormField>

	<ProfileFormField
		label="Job title"
		fieldId={`role-title-${role.sortOrder}`}
		error={errors.jobTitle}
	>
		<input
			id={`role-title-${role.sortOrder}`}
			value={role.jobTitle}
			class={profileFormControlClassName}
			maxlength="200"
			placeholder="Senior Software Engineer"
			type="text"
			oninput={(e) => updateField('jobTitle', (e.target as HTMLInputElement).value)}
		/>
	</ProfileFormField>

	<ProfileFormField
		label="Employment type"
		fieldId={`role-type-${role.sortOrder}`}
	>
		<Select
			id={`role-type-${role.sortOrder}`}
			value={role.employmentType}
			options={employmentTypeOptions}
			size={SelectSize.Large}
			onChange={(value) => updateField('employmentType', value as typeof role.employmentType)}
		/>
	</ProfileFormField>

	<div></div>

	<ProfileFormField
		label="Start date"
		fieldId={`role-start-${role.sortOrder}`}
		error={errors.startDate}
	>
		<input
			id={`role-start-${role.sortOrder}`}
			value={role.startDate}
			class={profileFormControlClassName}
			type="date"
			oninput={(e) => updateField('startDate', (e.target as HTMLInputElement).value)}
		/>
	</ProfileFormField>

	<ProfileFormField
		label="End date"
		fieldId={`role-end-${role.sortOrder}`}
		description="Leave empty if this is the current role."
		error={errors.endDate}
	>
		<input
			id={`role-end-${role.sortOrder}`}
			value={role.endDate}
			class={profileFormControlClassName}
			type="date"
			oninput={(e) => updateField('endDate', (e.target as HTMLInputElement).value)}
		/>
	</ProfileFormField>

	<div class="md:col-span-2">
		<ProfileFormField
			label="Description"
			fieldId={`role-desc-${role.sortOrder}`}
			description="Describe responsibilities, achievements, and technologies used."
			error={errors.description}
		>
			<RichTextarea
				id={`role-desc-${role.sortOrder}`}
				value={role.description}
				maxLength={2000}
				placeholder="Led the development of..."
				toolbarHint="Capture impact, scope, and technologies."
				minHeightClass="min-h-32"
				onChange={(value) => updateField('description', value)}
			/>
		</ProfileFormField>
	</div>

	<div class="md:col-span-2">
		<div class="grid gap-2">
			<p class="text-lg font-semibold tracking-tight text-app-text">Skills used in this role</p>
			<p class="text-base leading-5 text-app-text-muted">
				Search and select skills that were relevant for this position.
			</p>
			<SkillEditor
				skills={role.skills}
				onChange={handleSkillsChange}
			/>
		</div>
	</div>
</div>
