import { routes } from '$config/routes';
import type { HeaderAction, HeaderModel, HeaderNavigationItem } from '$ui/header/types';

export const unauthenticatedHeaderNavigation: HeaderNavigationItem[] = [
	{
		label: 'nav.about',
		href: routes.about,
		description: 'nav.aboutDescription'
	},
	{
		label: 'nav.candidate',
		href: routes.aboutCandidates,
		description: 'nav.candidateDescription'
	},
	{
		label: 'nav.employer',
		href: routes.aboutEmployers,
		description: 'nav.employerDescription'
	}
];

export const unauthenticatedPrimaryAction: HeaderAction = {
	label: 'nav.signIn',
	href: routes.signIn,
	tone: 'primary'
};

export const unauthenticatedSecondaryAction: HeaderAction = {
	label: 'auth.register',
	href: routes.register,
	tone: 'secondary'
};

export const unauthenticatedHeaderModel: HeaderModel = {
	variant: 'unauthenticated',
	navigation: unauthenticatedHeaderNavigation,
	primaryAction: unauthenticatedPrimaryAction,
	secondaryAction: unauthenticatedSecondaryAction,
	showMenuToggle: true,
	collapseBelow: 'lg'
};
