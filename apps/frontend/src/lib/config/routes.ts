import { Role, hasAnyRole, hasRole, type AppRole } from '$lib/auth/roles';

export const routes = {
	home: '/',
	about: '/about',
	aboutCandidates: '/about/candidates',
	aboutEmployers: '/about/employers',
	signIn: '/sign-in',
	register: '/register',
	registerCandidate: '/register/candidate',
	registerEmployer: '/register/employer',
	candidate: '/candidate',
	employer: '/employer',
	employerSetup: '/employer/setup',
	employerCompanyManage: '/employer/company/manage',
	employerInviteAccept: '/employer/invite/accept'
} as const;

export const profileRoutes = {
	candidate: '/candidate/profile',
	employer: '/employer/profile'
} as const;

export type AppRoute = (typeof routes)[keyof typeof routes];

type RouteAccessRule = {
	pathPrefix: string;
	requiredRoles: ReadonlyArray<AppRole>;
};

const routeAccessRules: ReadonlyArray<RouteAccessRule> = [
	{
		pathPrefix: routes.candidate,
		requiredRoles: [Role.Candidate]
	},
	{
		pathPrefix: routes.employer,
		requiredRoles: [Role.Employer]
	}
] as const;

const postLoginPathPrefixes = [
	routes.home,
	routes.about,
	routes.aboutCandidates,
	routes.aboutEmployers,
	routes.candidate,
	routes.employer
] as const;
type PostLoginPath = (typeof postLoginPathPrefixes)[number];

const normalizeInternalPath = (value: string | null | undefined) => {
	const trimmed = value?.trim();

	if (!trimmed || !trimmed.startsWith('/') || trimmed.startsWith('//')) {
		return null;
	}

	return trimmed;
};

const extractPathname = (value: string) => {
	const delimiterIndex = value.search(/[?#]/);
	return delimiterIndex === -1 ? value : value.slice(0, delimiterIndex);
};

const matchesPathPrefix = (pathname: string, pathPrefix: string) =>
	pathname === pathPrefix || pathname.startsWith(`${pathPrefix}/`);

const isPostLoginPath = (path: string): path is PostLoginPath =>
	postLoginPathPrefixes.some((pathPrefix) => matchesPathPrefix(path, pathPrefix));

const isAllowedPostLoginPath = (path: string): path is PostLoginPath => {
	const pathname = extractPathname(path);

	return isPostLoginPath(pathname);
};

export const requiredRolesForPath = (path: string) => {
	const pathname = extractPathname(path);
	const matchingRule = routeAccessRules.find(({ pathPrefix }) =>
		matchesPathPrefix(pathname, pathPrefix)
	);

	return matchingRule?.requiredRoles ?? [];
};

export const canAccessPath = (path: string, roles: ReadonlyArray<string>) => {
	const requiredRoles = requiredRolesForPath(path);

	return requiredRoles.length === 0 || hasAnyRole(roles, requiredRoles);
};

export const isPublicPath = (path: string) => requiredRolesForPath(path).length === 0;

export const resolvePostLoginRoute = (roles: ReadonlyArray<string>): PostLoginPath => {
	if (hasRole(roles, Role.Employer)) {
		return routes.employer;
	}

	if (hasRole(roles, Role.Candidate)) {
		return routes.candidate;
	}

	return routes.about;
};

export const resolveAuthorizedRoute = (
	roles: ReadonlyArray<string>,
	preferredPath?: string | null
): PostLoginPath => {
	const normalizedPreferredPath = normalizeInternalPath(preferredPath);

	if (
		normalizedPreferredPath &&
		isAllowedPostLoginPath(normalizedPreferredPath) &&
		canAccessPath(normalizedPreferredPath, roles)
	) {
		return normalizedPreferredPath;
	}

	return resolvePostLoginRoute(roles);
};

export type NavigationItem = {
	href: AppRoute;
	label: string;
	description: string;
};

export const workspaceNavigation: NavigationItem[] = [
	{
		href: routes.candidate,
		label: 'Candidate',
		description: 'Profiles, privacy, CVs, and discoverability'
	},
	{
		href: routes.employer,
		label: 'Employer',
		description: 'Search, pipelines, recruiter activity, and matching'
	}
];

export const visibleWorkspaceNavigation = (roles: ReadonlyArray<string>) =>
	workspaceNavigation.filter((item) => canAccessPath(item.href, roles));
