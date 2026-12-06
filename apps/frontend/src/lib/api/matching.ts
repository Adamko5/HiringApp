import { requestJson } from '$api/request';

const MATCHING_API_BASE = '/api/matching/employer';

export interface EmployerDashboardResponse {
	employerUserId: string;
	discoveryAccessState: 'READY' | 'NO_COMPANY' | 'VIEWER_ONLY' | string;
	jobContextState: 'HAS_JOBS' | 'NO_MANAGED_JOBS' | string;
	company: MatchingCompanyResponse | null;
	jobs: MatchingJobSummaryResponse[];
	defaultJobId: string | null;
	savedCandidateCount: number;
	totalDiscoverableCandidateCount: number | null;
}

export interface MatchingCompanyResponse {
	companyId: string;
	companyName: string;
	verificationStatus: string;
	role: string;
}

export interface MatchingJobSummaryResponse {
	jobId: string;
	companyId: string;
	companyName: string;
	title: string;
	status: string;
	location: string | null;
	countryCode: string | null;
	remoteAllowed: boolean;
	skillCount: number;
}

export interface CandidateSearchResultPage {
	jobId: string;
	total: number;
	limit: number;
	offset: number;
	candidates: CandidateCardResponse[];
}

export interface CandidateCardResponse {
	candidateUserId: string;
	identityMode: 'NAMED' | 'ANONYMOUS' | string;
	displayLabel: string;
	headline: string | null;
	primaryRoleTitle: string | null;
	city: string | null;
	countryCode: string | null;
	yearsOfExperience: number | null;
	availabilityStatus: string;
	topSkills: CandidateSkillResponse[];
	relevanceScore: number;
	scoreFactors: string[];
	saved: boolean;
	completenessScore: number;
	hasPhoto: boolean;
}

export interface CandidateSkillResponse {
	skillId: string;
	name: string;
}

export interface CandidateDetailResponse {
	candidate: CandidateCardResponse;
	summary: string | null;
	previousRoles: CandidatePreviousRoleResponse[];
	skills: CandidateSkillResponse[];
	hasCv: boolean;
}

export interface CandidatePreviousRoleResponse {
	id: string;
	companyName: string | null;
	jobTitle: string;
	employmentType: string;
	startDate: string;
	endDate: string | null;
	description: string | null;
	skills: CandidateSkillResponse[];
}

export interface CandidateSearchFilters {
	query?: string;
	skillIds?: string[];
	availabilityStatus?: string;
	countryCode?: string;
	minimumYearsOfExperience?: number;
	savedOnly?: boolean;
	limit?: number;
	offset?: number;
}

const toQueryString = (filters: CandidateSearchFilters) => {
	const params = new URLSearchParams();
	if (filters.query?.trim()) params.set('query', filters.query.trim());
	for (const skillId of filters.skillIds ?? []) {
		params.append('skillIds', skillId);
	}
	if (filters.availabilityStatus) params.set('availabilityStatus', filters.availabilityStatus);
	if (filters.countryCode?.trim()) params.set('countryCode', filters.countryCode.trim().toUpperCase());
	if (filters.minimumYearsOfExperience !== undefined && filters.minimumYearsOfExperience !== null) {
		params.set('minimumYearsOfExperience', String(filters.minimumYearsOfExperience));
	}
	if (filters.savedOnly) params.set('savedOnly', 'true');
	params.set('limit', String(filters.limit ?? 24));
	params.set('offset', String(filters.offset ?? 0));
	return params.toString();
};

export const readEmployerDashboard = (): Promise<EmployerDashboardResponse> =>
	requestJson(`${MATCHING_API_BASE}/dashboard`);

export const listJobCandidates = (
	jobId: string,
	filters: CandidateSearchFilters
): Promise<CandidateSearchResultPage> =>
	requestJson(`${MATCHING_API_BASE}/jobs/${jobId}/candidates?${toQueryString(filters)}`);

export const readJobCandidate = (
	jobId: string,
	candidateUserId: string
): Promise<CandidateDetailResponse> =>
	requestJson(`${MATCHING_API_BASE}/jobs/${jobId}/candidates/${candidateUserId}`);

export const saveJobCandidate = (jobId: string, candidateUserId: string): Promise<void> =>
	requestJson(`${MATCHING_API_BASE}/jobs/${jobId}/saved-candidates/${candidateUserId}`, {
		method: 'POST'
	});

export const unsaveJobCandidate = (jobId: string, candidateUserId: string): Promise<void> =>
	requestJson(`${MATCHING_API_BASE}/jobs/${jobId}/saved-candidates/${candidateUserId}`, {
		method: 'DELETE'
	});

// Notes

export interface NoteResponse {
	id: string;
	reviewId: string;
	authorEmployerUserId: string;
	updatedByEmployerUserId: string;
	body: string;
	visibility: string;
	clientRequestId: string | null;
	version: number;
	createdAt: string;
	updatedAt: string;
}

export const listReviewNotes = (
	jobId: string,
	candidateUserId: string
): Promise<NoteResponse[]> =>
	requestJson(`${MATCHING_API_BASE}/jobs/${jobId}/reviews/${candidateUserId}/notes`);

export const addReviewNote = (
	jobId: string,
	candidateUserId: string,
	body: string,
	clientRequestId?: string
): Promise<NoteResponse> =>
	requestJson(`${MATCHING_API_BASE}/jobs/${jobId}/reviews/${candidateUserId}/notes`, {
		method: 'POST',
		body: JSON.stringify({ body, clientRequestId: clientRequestId ?? null })
	});

export const updateReviewNote = (
	noteId: string,
	body: string,
	expectedVersion: number
): Promise<NoteResponse> =>
	requestJson(`${MATCHING_API_BASE}/review-notes/${noteId}`, {
		method: 'PATCH',
		body: JSON.stringify({ body, expectedVersion })
	});

export const deleteReviewNote = (noteId: string, expectedVersion: number): Promise<void> =>
	requestJson(`${MATCHING_API_BASE}/review-notes/${noteId}?expectedVersion=${expectedVersion}`, {
		method: 'DELETE'
	});

// Reviews & Status

export interface ReviewResponse {
	id: string;
	companyId: string;
	jobId: string;
	candidateUserId: string;
	shortlisted: boolean;
	status: string;
	assignedEmployerUserId: string | null;
	version: number;
	canChangeStatus: boolean;
	allowedNextStatuses: string[];
	lastActivityAt: string;
	createdAt: string;
}

export const listReviews = (jobId: string): Promise<ReviewResponse[]> =>
	requestJson(`${MATCHING_API_BASE}/jobs/${jobId}/reviews`);

export const getReview = (jobId: string, candidateUserId: string): Promise<ReviewResponse> =>
	requestJson(`${MATCHING_API_BASE}/jobs/${jobId}/reviews/${candidateUserId}`);

export const startReview = (jobId: string, candidateUserId: string): Promise<ReviewResponse> =>
	requestJson(`${MATCHING_API_BASE}/jobs/${jobId}/reviews/${candidateUserId}/start`, {
		method: 'POST'
	});

export const changeReviewStatus = (
	jobId: string,
	candidateUserId: string,
	status: string,
	expectedVersion: number
): Promise<ReviewResponse> =>
	requestJson(`${MATCHING_API_BASE}/jobs/${jobId}/reviews/${candidateUserId}/status`, {
		method: 'PATCH',
		body: JSON.stringify({ status, expectedVersion })
	});

// Invitations

export interface InvitationResponse {
	id: string;
	reviewId: string;
	jobId: string;
	candidateUserId: string;
	employerUserId: string;
	message: string | null;
	status: string;
	version: number;
	createdAt: string;
}

export const listInvitations = (
	jobId: string,
	candidateUserId: string
): Promise<InvitationResponse[]> =>
	requestJson(`${MATCHING_API_BASE}/jobs/${jobId}/reviews/${candidateUserId}/invitations`);

export const createInvitation = (
	jobId: string,
	candidateUserId: string,
	message?: string
): Promise<InvitationResponse> =>
	requestJson(`${MATCHING_API_BASE}/jobs/${jobId}/reviews/${candidateUserId}/invitations`, {
		method: 'POST',
		body: JSON.stringify({ message: message ?? null })
	});

export const cancelInvitation = (invitationId: string): Promise<InvitationResponse> =>
	requestJson(`${MATCHING_API_BASE}/review-invitations/${invitationId}/cancel`, {
		method: 'POST'
	});

// Assignment

export const assignReview = (
	jobId: string,
	candidateUserId: string,
	assigneeEmployerUserId: string | null,
	expectedVersion: number
): Promise<ReviewResponse> =>
	requestJson(`${MATCHING_API_BASE}/jobs/${jobId}/reviews/${candidateUserId}/assign`, {
		method: 'PATCH',
		body: JSON.stringify({ assigneeEmployerUserId, expectedVersion })
	});

// Activity

export interface ActivityResponse {
	id: string;
	reviewId: string;
	actorType: string;
	actorUserId: string | null;
	activityType: string;
	payload: Record<string, string>;
	occurredAt: string;
}

export const readActivity = (
	jobId: string,
	candidateUserId: string,
	limit?: number
): Promise<ActivityResponse[]> => {
	const params = new URLSearchParams();
	if (limit !== undefined) params.set('limit', String(limit));
	return requestJson(`${MATCHING_API_BASE}/jobs/${jobId}/reviews/${candidateUserId}/activity?${params}`);
};
