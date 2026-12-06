import { unauthenticatedHeaderNavigation } from '../header/unauthenticated/navigation';
import { routes } from '../../config/routes';

export type FooterIconName = 'github' | 'linkedin' | 'mail' | 'phone' | 'x';

export type FooterLink = {
	description?: string;
	href: string;
	icon?: FooterIconName;
	label: string;
};

export type FooterLinkGroup = {
	display?: 'compact' | 'default';
	links: FooterLink[];
	title: string;
};

export type FooterModel = {
	description: string;
	groups: FooterLinkGroup[];
	metaLinks: FooterLink[];
	note: string;
	primaryAction: FooterLink;
	secondaryAction: FooterLink;
};

export const footerModel: FooterModel = {
	description:
		'HiringApp is building a calmer, more structured hiring experience where discoverability, clarity, and trust matter on both sides.',
	primaryAction: {
		label: 'About',
		href: routes.about
	},
	secondaryAction: {
		label: 'Home',
		href: routes.home
	},
	groups: [
		{
			title: 'About',
			display: 'default',
			links: unauthenticatedHeaderNavigation
		},
		{
			title: 'Project',
			display: 'compact',
			links: [
				{
					label: 'GitHub',
					href: 'https://github.com/Adamko5/HiringApp',
					icon: 'github'
				}
			]
		}
	],
	metaLinks: [
		{
			label: 'Home',
			href: routes.home
		}
	],
	note: 'Candidate-first hiring, structured for scale.'
} as const;
