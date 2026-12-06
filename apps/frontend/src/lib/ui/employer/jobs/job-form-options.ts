import type { SelectOption } from '$ui/generic/Select.svelte';

export const jobEmploymentTypeOptions = [
	{ value: 'FULL_TIME', label: 'Full-time' },
	{ value: 'PART_TIME', label: 'Part-time' },
	{ value: 'CONTRACT', label: 'Contract' },
	{ value: 'FREELANCE', label: 'Freelance' },
	{ value: 'INTERN', label: 'Internship' }
] as const satisfies ReadonlyArray<SelectOption>;

export const salaryPeriodOptions = [
	{ value: '', label: 'Not specified' },
	{ value: 'YEARLY', label: 'Yearly' },
	{ value: 'MONTHLY', label: 'Monthly' },
	{ value: 'HOURLY', label: 'Hourly' }
] as const satisfies ReadonlyArray<SelectOption>;

export const jobSkillRequirementLevelOptions = [
	{ value: 'REQUIRED', label: 'Required' },
	{ value: 'PREFERRED', label: 'Preferred' },
	{ value: 'NICE_TO_HAVE', label: 'Nice to have' }
] as const satisfies ReadonlyArray<SelectOption>;
