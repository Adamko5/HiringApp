import {
	deleteMe,
	me,
	searchSkills,
	updateMe,
	type CandidateProfileResponse,
	type CandidateSkillResponse,
	type UpdateCandidateProfileRequest
} from '$api/generated/candidate';
import {
	deleteMeMutation as generatedDeleteMeMutation,
	meOptions as generatedCurrentCandidateProfileOptions,
	meQueryKey as generatedCurrentCandidateProfileQueryKey,
	searchSkillsOptions as generatedSearchSkillsOptions,
	updateMeMutation as generatedUpdateCurrentCandidateProfileMutation
} from '$api/generated/candidate/@tanstack/svelte-query.gen';

export type CurrentCandidateProfile = CandidateProfileResponse;
export type UpdateCurrentCandidateProfileRequest = UpdateCandidateProfileRequest;
export type CandidateSkill = CandidateSkillResponse;

export const readCurrentCandidateProfile = async (): Promise<CurrentCandidateProfile | null> => {
	const result = await me<false>({
		throwOnError: false
	});

	if ([401, 403, 404].includes(result.response.status)) {
		return null;
	}

	return result.data ?? null;
};

export const updateCurrentCandidateProfile = async (
	request: UpdateCurrentCandidateProfileRequest
): Promise<CurrentCandidateProfile> => {
	const { data } = await updateMe({
		body: request,
		throwOnError: true
	});

	return data;
};

export const deactivateCurrentCandidateProfile = async (): Promise<void> => {
	const result = await deleteMe<false>({
		throwOnError: false
	});

	if ([200, 204, 401, 403, 404].includes(result.response.status)) {
		return;
	}

	throw result.error ?? new Error('Unable to deactivate the candidate profile right now.');
};

export const searchSkillsSdk = searchSkills;

export const currentCandidateProfileOptions = generatedCurrentCandidateProfileOptions;
export const currentCandidateProfileQueryKey = generatedCurrentCandidateProfileQueryKey;
export const updateCurrentCandidateProfileMutation = generatedUpdateCurrentCandidateProfileMutation;
export const deactivateCurrentCandidateProfileMutation = generatedDeleteMeMutation;
export const searchSkillsOptions = generatedSearchSkillsOptions;
