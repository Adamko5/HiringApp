export type HeaderNavigationItem = {
	description: string;
	href: string;
	label: string;
};

export type HeaderAction = {
	href: string;
	label: string;
	tone: 'primary' | 'secondary';
};

export type HeaderVariant = 'unauthenticated' | 'authenticated';

export type HeaderModel = {
	collapseBelow: 'lg';
	navigation: HeaderNavigationItem[];
	primaryAction: HeaderAction;
	secondaryAction?: HeaderAction;
	showMenuToggle: boolean;
	variant: HeaderVariant;
};
