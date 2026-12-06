import {
	deleteMe,
	me,
	updateMe,
	type EmployerProfileResponse,
	type UpdateEmployerProfileRequest
} from '$api/generated/employer';
import {
	deleteMeMutation as generatedDeleteMeMutation,
	meOptions as generatedCurrentEmployerProfileOptions,
	meQueryKey as generatedCurrentEmployerProfileQueryKey,
	updateMeMutation as generatedUpdateCurrentEmployerProfileMutation
} from '$api/generated/employer/@tanstack/svelte-query.gen';

export type CurrentEmployerProfile = EmployerProfileResponse;
export type UpdateCurrentEmployerProfileRequest = UpdateEmployerProfileRequest;

export const readCurrentEmployerProfile = async (): Promise<CurrentEmployerProfile | null> => {
	const result = await me<false>({
		throwOnError: false
	});

	if ([401, 403, 404].includes(result.response.status)) {
		return null;
	}

	return result.data ?? null;
};

export const updateCurrentEmployerProfile = async (
	request: UpdateCurrentEmployerProfileRequest
): Promise<CurrentEmployerProfile> => {
	const { data } = await updateMe({
		body: request,
		throwOnError: true
	});

	return data;
};

export const deactivateCurrentEmployerProfile = async (): Promise<void> => {
	const result = await deleteMe<false>({
		throwOnError: false
	});

	if ([200, 204, 401, 403, 404].includes(result.response.status)) {
		return;
	}

	throw result.error ?? new Error('Unable to deactivate the employer profile right now.');
};

export const currentEmployerProfileOptions = generatedCurrentEmployerProfileOptions;
export const currentEmployerProfileQueryKey = generatedCurrentEmployerProfileQueryKey;
export const updateCurrentEmployerProfileMutation = generatedUpdateCurrentEmployerProfileMutation;
export const deactivateCurrentEmployerProfileMutation = generatedDeleteMeMutation;
