import type {
	CurrentCandidateProfile,
	UpdateCurrentCandidateProfileRequest,
	CandidateSkill
} from '$api/candidate';

export type { PreviousRolesListState } from './work-history/previous-role-editor';
import {
	createPreviousRoleFormData,
	type PreviousRoleFormData
} from './work-history/previous-role-editor';

export type CandidateProfileFormState = {
	fullName: string;
	headline: string;
	summary: string;
	city: string;
	countryCode: string;
	primaryRoleTitle: string;
	yearsOfExperience: string;
	photoFileId: string | null;
	cvFileId: string | null;
	availabilityStatus: CurrentCandidateProfile['profile']['availabilityStatus'];
	anonymous: boolean;
	profileVisibility: CurrentCandidateProfile['profile']['settings']['profileVisibility'];
	discoverable: boolean;
	allowDirectMessages: boolean;
	jobAlertsEnabled: boolean;
	weeklySummaryEnabled: boolean;
	marketingEmailsEnabled: boolean;
	skills: CandidateSkill[];
	previousRoles: PreviousRoleFormData[];
};

export type CandidateProfileFormErrors = Partial<Record<keyof CandidateProfileFormState, string>>;

type CandidateProfileOption<TValue extends string> = {
	value: TValue;
	label: string;
	description: string;
};

export const availabilityStatusOptions: ReadonlyArray<
	CandidateProfileOption<CandidateProfileFormState['availabilityStatus']>
> = [
	{
		value: 'ACTIVELY_LOOKING',
		label: 'Actively looking',
		description: 'The candidate is ready for a new role and wants strong employer visibility.'
	},
	{
		value: 'OPEN_TO_OFFERS',
		label: 'Open to offers',
		description: 'The candidate is not urgently searching, but is open to strong opportunities.'
	},
	{
		value: 'NOT_LOOKING',
		label: 'Not looking',
		description: 'The candidate profile stays present, but current outreach should stay minimal.'
	}
] as const;

export const profileVisibilityOptions: ReadonlyArray<
	CandidateProfileOption<CandidateProfileFormState['profileVisibility']>
> = [
	{
		value: 'PUBLIC',
		label: 'Public',
		description: 'The profile can appear broadly in employer discovery.'
	},
	{
		value: 'LIMITED',
		label: 'Limited',
		description: 'The profile is visible in a more controlled way, which works well with anonymous mode.'
	},
	{
		value: 'PRIVATE',
		label: 'Private',
		description: 'The profile stays private and hidden from normal discovery surfaces.'
	}
] as const;

const normalizeOptionalText = (value: string) => {
	const trimmed = value.trim();

	return trimmed.length > 0 ? trimmed : undefined;
};

const parseYearsOfExperience = (value: string) => {
	const trimmed = value.trim();

	if (!trimmed) {
		return undefined;
	}

	return Number.parseInt(trimmed, 10);
};

export const createCandidateProfileFormState = (
	profile: CurrentCandidateProfile
): CandidateProfileFormState => ({
	fullName: profile.profile.fullName,
	headline: profile.profile.headline ?? '',
	summary: profile.profile.summary ?? '',
	city: profile.profile.city ?? '',
	countryCode: profile.profile.countryCode ?? '',
	primaryRoleTitle: profile.profile.primaryRoleTitle ?? '',
	yearsOfExperience:
		profile.profile.yearsOfExperience != null ? String(profile.profile.yearsOfExperience) : '',
	photoFileId: profile.profile.photoFileId ?? null,
	cvFileId: profile.profile.cvFileId ?? null,
	availabilityStatus: profile.profile.availabilityStatus,
	anonymous: profile.profile.settings.anonymous,
	profileVisibility: profile.profile.settings.profileVisibility,
	discoverable: profile.profile.settings.discoverable,
	allowDirectMessages: profile.profile.settings.allowDirectMessages,
	jobAlertsEnabled: profile.profile.settings.jobAlertsEnabled,
	weeklySummaryEnabled: profile.profile.settings.weeklySummaryEnabled,
	marketingEmailsEnabled: profile.profile.settings.marketingEmailsEnabled,
	skills: [...profile.profile.skills],
	previousRoles: profile.profile.previousRoles.map(createPreviousRoleFormData)
});

export const createEmptyCandidateProfileFormState = (): CandidateProfileFormState => ({
	fullName: '',
	headline: '',
	summary: '',
	city: '',
	countryCode: '',
	primaryRoleTitle: '',
	yearsOfExperience: '',
	photoFileId: null,
	cvFileId: null,
	availabilityStatus: 'OPEN_TO_OFFERS',
	anonymous: false,
	profileVisibility: 'LIMITED',
	discoverable: false,
	allowDirectMessages: false,
	jobAlertsEnabled: false,
	weeklySummaryEnabled: false,
	marketingEmailsEnabled: false,
	skills: [],
	previousRoles: []
});

export const validateCandidateProfileForm = (
	form: CandidateProfileFormState
): CandidateProfileFormErrors => {
	const errors: CandidateProfileFormErrors = {};

	if (!form.fullName.trim()) {
		errors.fullName = 'Full name is required.';
	} else if (form.fullName.trim().length > 150) {
		errors.fullName = 'Full name must stay within 150 characters.';
	}

	if (form.headline.trim().length > 160) {
		errors.headline = 'Headline must stay within 160 characters.';
	}

	if (form.city.trim().length > 120) {
		errors.city = 'City must stay within 120 characters.';
	}

	const normalizedCountryCode = form.countryCode.trim();
	if (normalizedCountryCode && normalizedCountryCode.length !== 2) {
		errors.countryCode = 'Country code must be exactly 2 characters, such as HU or DE.';
	}

	if (form.primaryRoleTitle.trim().length > 120) {
		errors.primaryRoleTitle = 'Primary role title must stay within 120 characters.';
	}

	const parsedYearsOfExperience = parseYearsOfExperience(form.yearsOfExperience);
	if (form.yearsOfExperience.trim()) {
		if (Number.isNaN(parsedYearsOfExperience)) {
			errors.yearsOfExperience = 'Years of experience must be a whole number.';
		} else if ((parsedYearsOfExperience ?? 0) < 0) {
			errors.yearsOfExperience = 'Years of experience cannot be negative.';
		}
	}

	return errors;
};

export const buildUpdateCandidateProfileRequest = (
	profile: CurrentCandidateProfile,
	form: CandidateProfileFormState
): UpdateCurrentCandidateProfileRequest => ({
	fullName: form.fullName.trim(),
	headline: normalizeOptionalText(form.headline),
	summary: normalizeOptionalText(form.summary),
	city: normalizeOptionalText(form.city),
	countryCode: normalizeOptionalText(form.countryCode)?.toUpperCase(),
	primaryRoleTitle: normalizeOptionalText(form.primaryRoleTitle),
	yearsOfExperience: parseYearsOfExperience(form.yearsOfExperience),
	photoFileId: form.photoFileId ?? undefined,
	cvFileId: form.cvFileId ?? undefined,
	availabilityStatus: form.availabilityStatus,
	settings: {
		anonymous: form.anonymous,
		profileVisibility: form.profileVisibility,
		discoverable: form.discoverable,
		allowDirectMessages: form.allowDirectMessages,
		jobAlertsEnabled: form.jobAlertsEnabled,
		weeklySummaryEnabled: form.weeklySummaryEnabled,
		marketingEmailsEnabled: form.marketingEmailsEnabled
	},
	skillIds: form.skills.map((skill) => skill.id),
	previousRoles: form.previousRoles.map((prevRole) => ({
		id: prevRole.id || undefined,
		companyName: prevRole.companyName.trim(),
		jobTitle: prevRole.jobTitle.trim(),
		employmentType: prevRole.employmentType,
		startDate: prevRole.startDate.trim(),
		endDate: normalizeOptionalText(prevRole.endDate),
		description: normalizeOptionalText(prevRole.description),
		sortOrder: prevRole.sortOrder,
		skillIds: prevRole.skills.map((skill) => skill.id)
	}))
});
