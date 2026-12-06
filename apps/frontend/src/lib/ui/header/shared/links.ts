import { base } from '$app/paths';

export const normalizeHeaderPathname = (value: string) => value.replace(/\/+$/, '') || '/';

export const toHeaderHref = (href: string) => (href.startsWith('/') ? `${base}${href}` : href);

const extractInternalPathname = (href: string) => {
	if (!href.startsWith('/')) {
		return null;
	}

	const delimiterIndex = href.search(/[?#]/);
	return normalizeHeaderPathname(delimiterIndex === -1 ? href : href.slice(0, delimiterIndex));
};

export const isCurrentInternalHref = (href: string, currentPathname: string) => {
	const targetPathname = extractInternalPathname(href);
	return targetPathname !== null && targetPathname === currentPathname;
};
