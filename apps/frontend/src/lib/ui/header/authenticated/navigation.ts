import { routes } from '$config/routes';
import {
	type HeaderAction,
	type HeaderModel,
	type HeaderNavigationItem
} from '$ui/header/types';

export const authenticatedHeaderNavigation: HeaderNavigationItem[] = [
	{
		label: 'nav.home',
		href: routes.home,
		description: 'nav.homeDescription'
	}
];

export const authenticatedHomeAction: HeaderAction = {
	label: 'nav.home',
	href: routes.home,
	tone: 'secondary'
};

export const authenticatedHeaderModel: HeaderModel = {
	variant: 'authenticated',
	navigation: authenticatedHeaderNavigation,
	primaryAction: authenticatedHomeAction,
	showMenuToggle: false,
	collapseBelow: 'lg'
};
