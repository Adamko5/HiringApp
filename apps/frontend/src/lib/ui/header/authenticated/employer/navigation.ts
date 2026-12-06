export interface EmployerNavItem {
	href: string;
	label: string;
	description: string;
}

export const employerNavigationItems: EmployerNavItem[] = [
	{
		href: '/employer',
		label: 'Dashboard',
		description: 'Employer workspace home'
	},
	{
		href: '/employer/jobs',
		label: 'Jobs',
		description: 'Manage job postings and drafts'
	},
	{
		href: '/employer/profile',
		label: 'Profile',
		description: 'Account settings and preferences'
	}
];
