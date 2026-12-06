import type {
	CurrentEmployerProfile,
	UpdateCurrentEmployerProfileRequest
} from '$api/employer';

export type EmployerProfileFormState = {
	companyName: string;
	recruiterName: string;
	jobTitle: string;
	department: string;
	phone: string;
	location: string;
	profileVisibility: CurrentEmployerProfile['profile']['settings']['profileVisibility'];
	discoverable: boolean;
	allowDirectMessages: boolean;
	candidateInterestAlerts: boolean;
	newMatchAlerts: boolean;
	weeklyDigestEnabled: boolean;
	marketingEmailsEnabled: boolean;
};

export type EmployerProfileFormErrors = Partial<Record<keyof EmployerProfileFormState, string>>;

type EmployerProfileOption<TValue extends string> = {
	value: TValue;
	label: string;
	description: string;
};

export const profileVisibilityOptions: ReadonlyArray<
	EmployerProfileOption<EmployerProfileFormState['profileVisibility']>
> = [
	{
		value: 'PUBLIC',
		label: 'Public',
		description: 'The employer profile can appear broadly in candidate discovery.'
	},
	{
		value: 'TEAM_ONLY',
		label: 'Team only',
		description: 'The profile is visible only within the employer team workspace.'
	},
	{
		value: 'PRIVATE',
		label: 'Private',
		description: 'The profile stays private and hidden from candidate discovery surfaces.'
	}
] as const;

const normalizeOptionalText = (value: string) => {
	const trimmed = value.trim();

	return trimmed.length > 0 ? trimmed : undefined;
};

export const createEmployerProfileFormState = (
	profile: CurrentEmployerProfile
): EmployerProfileFormState => ({
	companyName: profile.profile.companyName,
	recruiterName: profile.profile.recruiterName,
	jobTitle: profile.profile.jobTitle ?? '',
	department: profile.profile.department ?? '',
	phone: profile.profile.phone ?? '',
	location: profile.profile.location ?? '',
	profileVisibility: profile.profile.settings.profileVisibility,
	discoverable: profile.profile.settings.discoverable,
	allowDirectMessages: profile.profile.settings.allowDirectMessages,
	candidateInterestAlerts: profile.profile.settings.candidateInterestAlerts,
	newMatchAlerts: profile.profile.settings.newMatchAlerts,
	weeklyDigestEnabled: profile.profile.settings.weeklyDigestEnabled,
	marketingEmailsEnabled: profile.profile.settings.marketingEmailsEnabled
});

export const createEmptyEmployerProfileFormState = (): EmployerProfileFormState => ({
	companyName: '',
	recruiterName: '',
	jobTitle: '',
	department: '',
	phone: '',
	location: '',
	profileVisibility: 'PUBLIC',
	discoverable: true,
	allowDirectMessages: true,
	candidateInterestAlerts: true,
	newMatchAlerts: true,
	weeklyDigestEnabled: false,
	marketingEmailsEnabled: false
});

export const validateEmployerProfileForm = (
	form: EmployerProfileFormState
): EmployerProfileFormErrors => {
	const errors: EmployerProfileFormErrors = {};

	if (!form.companyName.trim()) {
		errors.companyName = 'Company name is required.';
	} else if (form.companyName.trim().length > 200) {
		errors.companyName = 'Company name must stay within 200 characters.';
	}

	if (!form.recruiterName.trim()) {
		errors.recruiterName = 'Recruiter name is required.';
	} else if (form.recruiterName.trim().length > 150) {
		errors.recruiterName = 'Recruiter name must stay within 150 characters.';
	}

	if (form.jobTitle.trim().length > 160) {
		errors.jobTitle = 'Job title must stay within 160 characters.';
	}

	if (form.department.trim().length > 120) {
		errors.department = 'Department must stay within 120 characters.';
	}

	if (form.phone.trim().length > 30) {
		errors.phone = 'Phone must stay within 30 characters.';
	}

	if (form.location.trim().length > 120) {
		errors.location = 'Location must stay within 120 characters.';
	}

	return errors;
};

export const buildUpdateEmployerProfileRequest = (
	profile: CurrentEmployerProfile,
	form: EmployerProfileFormState
): UpdateCurrentEmployerProfileRequest => ({
	companyName: form.companyName.trim(),
	recruiterName: form.recruiterName.trim(),
	jobTitle: normalizeOptionalText(form.jobTitle),
	department: normalizeOptionalText(form.department),
	phone: normalizeOptionalText(form.phone),
	location: normalizeOptionalText(form.location),
	settings: {
		profileVisibility: form.profileVisibility,
		discoverable: form.discoverable,
		allowDirectMessages: form.allowDirectMessages,
		candidateInterestAlerts: form.candidateInterestAlerts,
		newMatchAlerts: form.newMatchAlerts,
		weeklyDigestEnabled: form.weeklyDigestEnabled,
		marketingEmailsEnabled: form.marketingEmailsEnabled
	}
});
