import type { CandidatePreviousRoleResponse } from '$api/generated/candidate/types.gen';
import type { CandidateSkill } from '$api/candidate';

export type PreviousRoleFormData = {
	id: string;
	companyName: string;
	jobTitle: string;
	employmentType: 'FULL_TIME' | 'PART_TIME' | 'CONTRACT' | 'INTERN' | 'FREELANCE';
	startDate: string;
	endDate: string;
	description: string;
	sortOrder: number;
	skills: CandidateSkill[];
};

export type PreviousRoleFormErrors = Partial<Record<keyof PreviousRoleFormData, string>>;

type EmploymentTypeOption = {
	value: PreviousRoleFormData['employmentType'];
	label: string;
	description: string;
};

export const employmentTypeOptions: ReadonlyArray<EmploymentTypeOption> = [
	{
		value: 'FULL_TIME',
		label: 'Full-time',
		description: 'Standard full-time employment'
	},
	{
		value: 'PART_TIME',
		label: 'Part-time',
		description: 'Reduced hours or part-time arrangement'
	},
	{
		value: 'CONTRACT',
		label: 'Contract',
		description: 'Fixed-term or project-based contract'
	},
	{
		value: 'INTERN',
		label: 'Internship',
		description: 'Short-term internship or placement'
	},
	{
		value: 'FREELANCE',
		label: 'Freelance',
		description: 'Self-employed or freelance engagement'
	}
] as const;

const formatDateForInput = (isoDate: string | undefined | null): string => {
	if (!isoDate) {
		return '';
	}

	return isoDate.substring(0, 10);
};

export const createPreviousRoleFormData = (
	role: CandidatePreviousRoleResponse
): PreviousRoleFormData => ({
	id: role.id,
	companyName: role.companyName,
	jobTitle: role.jobTitle,
	employmentType: role.employmentType,
	startDate: formatDateForInput(role.startDate),
	endDate: formatDateForInput(role.endDate),
	description: role.description ?? '',
	sortOrder: role.sortOrder,
	skills: [...role.skills]
});

export const createEmptyPreviousRoleFormData = (
	sortOrder: number
): PreviousRoleFormData => ({
	id: '',
	companyName: '',
	jobTitle: '',
	employmentType: 'FULL_TIME',
	startDate: '',
	endDate: '',
	description: '',
	sortOrder,
	skills: []
});

export const validatePreviousRoleForm = (
	form: PreviousRoleFormData
): PreviousRoleFormErrors => {
	const errors: PreviousRoleFormErrors = {};

	if (!form.companyName.trim()) {
		errors.companyName = 'Company name is required.';
	} else if (form.companyName.trim().length > 200) {
		errors.companyName = 'Company name must stay within 200 characters.';
	}

	if (!form.jobTitle.trim()) {
		errors.jobTitle = 'Job title is required.';
	} else if (form.jobTitle.trim().length > 200) {
		errors.jobTitle = 'Job title must stay within 200 characters.';
	}

	if (!form.startDate.trim()) {
		errors.startDate = 'Start date is required.';
	}

	if (form.endDate.trim() && form.endDate < form.startDate) {
		errors.endDate = 'End date cannot be before the start date.';
	}

	if (form.description.trim().length > 2000) {
		errors.description = 'Description must stay within 2000 characters.';
	}

	return errors;
};

export type PreviousRolesListState = {
	roles: PreviousRoleFormData[];
};

export const createPreviousRolesListState = (
	roles: CandidatePreviousRoleResponse[]
): PreviousRolesListState => ({
	roles: roles.map(createPreviousRoleFormData)
});

export const createEmptyPreviousRolesListState = (): PreviousRolesListState => ({
	roles: []
});

export const addRole = (
	state: PreviousRolesListState
): PreviousRolesListState => ({
	roles: [
		...state.roles,
		createEmptyPreviousRoleFormData(
			state.roles.length > 0
				? Math.max(...state.roles.map((r) => r.sortOrder)) + 1
				: 0
		)
	]
});

export const removeRole = (
	state: PreviousRolesListState,
	index: number
): PreviousRolesListState => ({
	roles: state.roles.filter((_, i) => i !== index)
});

export const updateRole = (
	state: PreviousRolesListState,
	index: number,
	role: PreviousRoleFormData
): PreviousRolesListState => ({
	roles: state.roles.map((r, i) => (i === index ? role : r))
});

export const moveRoleUp = (
	state: PreviousRolesListState,
	index: number
): PreviousRolesListState => {
	if (index <= 0) {
		return state;
	}

	const roles = [...state.roles];
	const temp = roles[index];
	roles[index] = roles[index - 1];
	roles[index - 1] = temp;

	return { roles: roles.map((r, i) => ({ ...r, sortOrder: i })) };
};

export const moveRoleDown = (
	state: PreviousRolesListState,
	index: number
): PreviousRolesListState => {
	if (index >= state.roles.length - 1) {
		return state;
	}

	const roles = [...state.roles];
	const temp = roles[index];
	roles[index] = roles[index + 1];
	roles[index + 1] = temp;

	return { roles: roles.map((r, i) => ({ ...r, sortOrder: i })) };
};
