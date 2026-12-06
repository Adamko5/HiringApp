import { routes } from '$config/routes';
import type { CurrentEmployerProfile } from '$api/employer';
import type { ProfileSettingItem, WorkspaceProfileModel } from '$ui/profile/shared/types';

const toTitleCase = (value: string) =>
	value
		.toLowerCase()
		.split('_')
		.map((part) => part.charAt(0).toUpperCase() + part.slice(1))
		.join(' ');

const formatVisibility = (
	value: CurrentEmployerProfile['profile']['settings']['profileVisibility']
) => toTitleCase(value);

const formatBoolean = (value: boolean, truthy: string, falsy: string) => (value ? truthy : falsy);

const formatLocation = (profile: CurrentEmployerProfile['profile']) => {
	const location = profile.location;

	return location ?? 'Location not added yet';
};

const createIdentityItems = (
	profile: CurrentEmployerProfile['profile']
): ReadonlyArray<ProfileSettingItem> => [
	{
		label: 'Company name',
		description: profile.companyName
	},
	{
		label: 'Recruiter name',
		description: profile.recruiterName
	},
	{
		label: 'Job title',
		description: profile.jobTitle ?? 'Not set yet'
	},
	{
		label: 'Department',
		description: profile.department ?? 'Not set yet'
	},
	{
		label: 'Phone',
		description: profile.phone ?? 'Not added yet'
	},
	{
		label: 'Location',
		description: formatLocation(profile)
	}
];

const createDiscoveryItems = (
	profile: CurrentEmployerProfile['profile']
): ReadonlyArray<ProfileSettingItem> => [
	{
		label: 'Profile visibility',
		description: `${formatVisibility(profile.settings.profileVisibility)} visibility. ${formatBoolean(
			profile.settings.discoverable,
			'The employer profile is discoverable by candidates.',
			'The employer profile is hidden from candidate discovery.'
		)}`
	},
	{
		label: 'Direct messages',
		description: formatBoolean(
			profile.settings.allowDirectMessages,
			'Candidates can send direct messages to this employer profile.',
			'Direct candidate messages are disabled for this employer profile.'
		)
	}
];

const createPreferenceItems = (
	profile: CurrentEmployerProfile['profile'],
	account: CurrentEmployerProfile['account']
): ReadonlyArray<ProfileSettingItem> => [
	{
		label: 'Candidate interest alerts',
		description: formatBoolean(
			profile.settings.candidateInterestAlerts,
			'Interest alerts are enabled, so the recruiter can respond to candidate interest quickly.',
			'Candidate interest alerts are turned off.'
		)
	},
	{
		label: 'New match alerts',
		description: formatBoolean(
			profile.settings.newMatchAlerts,
			'New match alerts are enabled for the employer account.',
			'New match alerts are disabled for the employer account.'
		)
	},
	{
		label: 'Weekly digest',
		description: formatBoolean(
			profile.settings.weeklyDigestEnabled,
			'Weekly digest emails are enabled.',
			'Weekly digest emails are disabled.'
		)
	},
	{
		label: 'Marketing emails',
		description: formatBoolean(
			profile.settings.marketingEmailsEnabled,
			'Marketing emails are enabled for the employer account.',
			'Marketing emails are disabled for the employer account.'
		)
	},
	{
		label: 'Account-managed identity',
		description: `${account.displayName} uses ${account.email} as the read-only sign-in identity. Account email, password, and role membership still belong to the auth service.`
	}
];

export const createEmployerProfileModel = (
	employerProfile: CurrentEmployerProfile
): WorkspaceProfileModel => {
	const { account, profile } = employerProfile;
	const roleSummary = account.roles.map(toTitleCase).join(', ');

	return {
		profileEyebrow: 'Employer profile',
		profileTitle: profile.companyName,
		roleLabel: 'Employer',
		accountDescription: [
			`${profile.recruiterName} represents ${profile.companyName} as a recruiter.`,
			profile.jobTitle
				? `Hiring role: ${profile.jobTitle}.`
				: 'A hiring role title has not been set yet.',
			`Located in ${formatLocation(profile)} with ${formatVisibility(profile.settings.profileVisibility).toLowerCase()} visibility.`
		].join(' '),
		dashboardHref: routes.employer,
		dashboardLabel: 'Dashboard',
		overviewCards: [
			{
				eyebrow: 'Recruiter profile',
				title: `${profile.recruiterName} at ${profile.companyName}`,
				description: `Job title: ${profile.jobTitle ?? 'not set yet'}. Department: ${profile.department ?? 'not set'}. Phone: ${profile.phone ?? 'not added'}.`
			},
			{
				eyebrow: 'Visibility',
				title: `${formatVisibility(profile.settings.profileVisibility)} visibility`,
				description: `${formatBoolean(
					profile.settings.discoverable,
					'Discoverable by candidates.',
					'Hidden from candidate discovery.'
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
			title: 'Tune how this recruiter account works',
			description: `This profile now reads from persisted employer data. Company identity, recruiter visibility, discovery preferences, and alert choices are all coming from the backend profile aggregate rather than placeholder content.`,
			sections: [
				{
					title: 'Recruiter identity',
					summary: `Core identity, company details, and recruiter presence for ${profile.recruiterName}.`,
					items: createIdentityItems(profile)
				},
				{
					title: 'Discovery preferences',
					summary: 'How visible this employer profile is, and how candidates can reach out.',
					items: createDiscoveryItems(profile)
				},
				{
					title: 'Alerts and security',
					summary: 'Notification choices, session context, and read-only account identity.',
					items: createPreferenceItems(profile, account)
				}
			]
		}
	};
};
