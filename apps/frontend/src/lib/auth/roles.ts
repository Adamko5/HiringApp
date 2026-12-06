export const Role = {
	Candidate: 'CANDIDATE',
	Employer: 'EMPLOYER',
	Administrator: 'ADMINISTRATOR'
} as const;

export type AppRole = (typeof Role)[keyof typeof Role];

type RoleSource = ReadonlyArray<string> | { roles: ReadonlyArray<string> } | null | undefined;

const readRoles = (source: RoleSource): ReadonlyArray<string> => {
	if (!source) {
		return [];
	}

	return 'roles' in source ? source.roles : source;
};

export const isRole = (value: string): value is AppRole =>
	Object.values(Role).includes(value as AppRole);

export const toKnownRoles = (roles: ReadonlyArray<string>): AppRole[] => roles.filter(isRole);

export const hasRole = (source: RoleSource, role: AppRole) => readRoles(source).includes(role);

export const hasAnyRole = (source: RoleSource, roles: ReadonlyArray<AppRole>) =>
	roles.some((role) => hasRole(source, role));
