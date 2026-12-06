import { routes } from '$config/routes';
import type { CurrentCandidateProfile } from '$api/candidate';
import type { ProfileSettingItem, WorkspaceProfileModel } from '$ui/profile/shared/types';

const toTitleCase = (value: string) =>
	value
		.toLowerCase()
		.split('_')
		.map((part) => part.charAt(0).toUpperCase() + part.slice(1))
		.join(' ');

const formatAvailabilityStatus = (value: CurrentCandidateProfile['profile']['availabilityStatus']) =>
	toTitleCase(value);

const formatVisibility = (value: CurrentCandidateProfile['profile']['settings']['profileVisibility']) =>
	toTitleCase(value);

const formatBoolean = (value: boolean, truthy: string, falsy: string) => (value ? truthy : falsy);

const formatLocation = (profile: CurrentCandidateProfile['profile']) => {
	const parts = [profile.city, profile.countryCode].filter(Boolean);

	return parts.length > 0 ? parts.join(', ') : 'Location not added yet';
};

const summarizeSkills = (profile: CurrentCandidateProfile['profile'], limit = 5) => {
	const names = profile.skills.map((skill) => skill.name);

	if (names.length === 0) {
		return 'No shared skills selected yet.';
	}

	if (names.length <= limit) {
		return names.join(', ');
	}

	return `${names.slice(0, limit).join(', ')}, and ${names.length - limit} more`;
};

const summarizePreviousRoles = (profile: CurrentCandidateProfile['profile']) => {
	if (profile.previousRoles.length === 0) {
		return 'No role history added yet.';
	}

	return profile.previousRoles
		.slice()
		.sort((left, right) => left.sortOrder - right.sortOrder)
		.map((role) => `${role.jobTitle} at ${role.companyName}`)
		.join(' · ');
};

const createProfileEssentialsItems = (
	profile: CurrentCandidateProfile['profile']
): ReadonlyArray<ProfileSettingItem> => [
	{
		label: 'Public summary',
		description:
			profile.summary ??
			'This candidate has not added a written profile summary yet, but the section is ready to show it once saved.',
		richDescription: Boolean(profile.summary)
	},
	{
		label: 'Career focus',
		description: [
			profile.primaryRoleTitle ? `Primary role: ${profile.primaryRoleTitle}.` : null,
			profile.headline ? `Headline: ${profile.headline}.` : null,
			profile.yearsOfExperience != null
				? `${profile.yearsOfExperience} years of experience recorded.`
				: 'Years of experience have not been added yet.'
		]
			.filter(Boolean)
			.join(' ')
	},
	{
		label: 'Core skills',
		description: summarizeSkills(profile)
	},
	{
		label: 'Previous roles',
		description: summarizePreviousRoles(profile)
	}
];

const createVisibilityItems = (
	profile: CurrentCandidateProfile['profile']
): ReadonlyArray<ProfileSettingItem> => [
	{
		label: 'Anonymous profile mode',
		description: formatBoolean(
			profile.settings.anonymous,
			'Anonymous mode is enabled, so the candidate can explore better opportunities without exposing their identity by default.',
			'Anonymous mode is disabled, so the candidate profile can present the real identity details directly.'
		)
	},
	{
		label: 'Discoverability',
		description: `${formatVisibility(profile.settings.profileVisibility)} visibility. ${formatBoolean(
			profile.settings.discoverable,
			'The profile is discoverable in candidate search.',
			'The profile is currently hidden from search discovery.'
		)}`
	},
	{
		label: 'Direct messages',
		description: formatBoolean(
			profile.settings.allowDirectMessages,
			'Employers can send direct messages to this candidate profile.',
			'Direct employer messages are disabled for this candidate profile.'
		)
	},
	{
		label: 'Availability status',
		description: `${formatAvailabilityStatus(profile.availabilityStatus)}. ${formatLocation(profile)}.`
	}
];

const createPreferenceItems = (
	profile: CurrentCandidateProfile['profile'],
	account: CurrentCandidateProfile['account']
): ReadonlyArray<ProfileSettingItem> => [
	{
		label: 'Job alerts',
		description: formatBoolean(
			profile.settings.jobAlertsEnabled,
			'Job alerts are enabled, so new matching roles can reach the candidate account quickly.',
			'Job alerts are turned off for the candidate account.'
		)
	},
	{
		label: 'Weekly summary',
		description: formatBoolean(
			profile.settings.weeklySummaryEnabled,
			'Weekly candidate summary emails are enabled.',
			'Weekly candidate summary emails are disabled.'
		)
	},
	{
		label: 'Marketing emails',
		description: formatBoolean(
			profile.settings.marketingEmailsEnabled,
			'Marketing emails are enabled for the candidate account.',
			'Marketing emails are disabled for the candidate account.'
		)
	},
	{
		label: 'Account-managed identity',
		description: `${account.displayName} uses ${account.email} as the read-only sign-in identity. Account email, password, and role membership still belong to the auth service.`
	}
];

export const createCandidateProfileModel = (
	candidateProfile: CurrentCandidateProfile
): WorkspaceProfileModel => {
	const { account, profile } = candidateProfile;
	const roleSummary = account.roles.map(toTitleCase).join(', ');

	return {
		profileEyebrow: 'Candidate profile',
		profileTitle: profile.fullName,
		roleLabel: 'Candidate',
		accountDescription: [
			`${profile.fullName} is set up as ${profile.primaryRoleTitle ?? 'a candidate profile'} in ${formatLocation(profile)}.`,
			profile.headline ? `${profile.headline}.` : 'A public headline has not been added yet.',
			`${formatAvailabilityStatus(profile.availabilityStatus)} and ${formatVisibility(profile.settings.profileVisibility).toLowerCase()} visibility.`,
			profile.settings.anonymous
				? 'Anonymous mode is currently enabled for higher-discretion job discovery.'
				: 'Anonymous mode is currently disabled.'
		].join(' '),
		dashboardHref: routes.candidate,
		dashboardLabel: 'Dashboard',
		overviewCards: [
			{
				eyebrow: 'Public profile',
				title: profile.headline ?? profile.fullName,
				description: `Full name: ${profile.fullName}. Location: ${formatLocation(profile)}. Primary role: ${
					profile.primaryRoleTitle ?? 'not set yet'
				}.`
			},
			{
				eyebrow: 'Visibility',
				title: `${formatVisibility(profile.settings.profileVisibility)} visibility with ${
					profile.settings.anonymous ? 'anonymous mode' : 'named profile'
				}`,
				description: `${formatBoolean(
					profile.settings.discoverable,
					'Discoverable in search.',
					'Hidden from search.'
				)} ${formatBoolean(
					profile.settings.allowDirectMessages,
					'Direct messages are enabled.',
					'Direct messages are disabled.'
				)}`
			},
			{
				eyebrow: 'Account',
				title: account.displayName,
				description: `${account.email}. Roles: ${roleSummary}. These account identity fields stay read-only here and continue to be managed by the auth service.`
			}
		],
		settings: {
			eyebrow: 'Account settings',
			title: 'Shape how employers discover you',
			description: `This profile now reads from persisted candidate data. Skills, previous roles, visibility, and alert preferences are all coming from the backend profile aggregate rather than placeholder content.`,
			sections: [
				{
					title: 'Profile essentials',
					summary: `Core identity, role focus, shared skills, and role history for ${profile.fullName}.`,
					items: createProfileEssentialsItems(profile)
				},
				{
					title: 'Visibility and privacy',
					summary: 'How visible the candidate is, and how safely that visibility is controlled.',
					items: createVisibilityItems(profile)
				},
				{
					title: 'Preferences and alerts',
					summary: 'Communication choices, account preferences, and read-only account identity context.',
					items: createPreferenceItems(profile, account)
				}
			]
		}
	};
};
