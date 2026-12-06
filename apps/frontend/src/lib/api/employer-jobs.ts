import { requestJson } from '$api/request';

// Hand-written API wrapper for employer job endpoints.
// Generated client integration will replace these types after OpenAPI regeneration.

// --- Types (mirroring backend responses until OpenAPI regeneration) ---

export interface JobWorkspaceResponse {
	employerUserId: string;
	state: 'READY' | 'NO_COMPANY' | 'VIEWER_ONLY' | 'PROFILE_MISSING';
	companies: CompanyAccessResponse[];
	activeJobCount: number;
	activeJobs: JobSummaryResponse[];
}

export interface CompanyAccessResponse {
	companyId: string;
	companyName: string;
	verificationStatus: string;
	role: string;
	canCreate: boolean;
	canPublish: boolean;
}

export interface JobSummaryResponse {
	jobId: string;
	companyId: string;
	companyName: string;
	title: string;
	status: 'DRAFT' | 'PUBLISHED' | 'CLOSED' | 'ARCHIVED';
	employmentType: string;
	location: string | null;
	remoteAllowed: boolean;
	countryCode: string | null;
	requiredSkillNames: string[];
	updatedAt: string;
	publishedAt: string | null;
	canEdit: boolean;
	canPublish: boolean;
	canClose: boolean;
	canArchive: boolean;
}

export interface JobDetailResponse {
	jobId: string;
	company: CompanySummaryResponse;
	title: string;
	description: string;
	requirements: string | null;
	responsibilities: string | null;
	employmentType: string;
	location: string | null;
	countryCode: string | null;
	remoteAllowed: boolean;
	salaryCurrency: string | null;
	salaryMin: number | null;
	salaryMax: number | null;
	salaryPeriod: string | null;
	status: 'DRAFT' | 'PUBLISHED' | 'CLOSED' | 'ARCHIVED';
	expiresAt: string | null;
	skills: JobSkillResponse[];
	managers: { employerUserId: string }[];
	createdAt: string;
	updatedAt: string;
	publishedAt: string | null;
	closedAt: string | null;
	allowedActions: JobAllowedActionsResponse;
}

export interface CompanySummaryResponse {
	companyId: string;
	companyName: string;
	verificationStatus: string;
}

export interface JobSkillResponse {
	skillId: string;
	skillName: string;
	requirementLevel: 'REQUIRED' | 'PREFERRED' | 'NICE_TO_HAVE';
}

export interface JobAllowedActionsResponse {
	canEdit: boolean;
	canPublish: boolean;
	canClose: boolean;
	canArchive: boolean;
}

export interface SkillSearchResponse {
	skillId: string;
	name: string;
}

export interface CreateJobRequest {
	companyId: string;
	title: string;
	description: string;
	requirements?: string | null;
	responsibilities?: string | null;
	employmentType: string;
	location?: string | null;
	countryCode?: string | null;
	remoteAllowed: boolean;
	salaryCurrency?: string | null;
	salaryMin?: number | null;
	salaryMax?: number | null;
	salaryPeriod?: string | null;
	expiresAt?: string | null;
	skills: JobSkillRequest[];
}

export interface UpdateJobRequest {
	title: string;
	description: string;
	requirements?: string | null;
	responsibilities?: string | null;
	employmentType: string;
	location?: string | null;
	countryCode?: string | null;
	remoteAllowed: boolean;
	salaryCurrency?: string | null;
	salaryMin?: number | null;
	salaryMax?: number | null;
	salaryPeriod?: string | null;
	expiresAt?: string | null;
	skills: JobSkillRequest[];
}

export interface JobSkillRequest {
	skillId: string;
	requirementLevel: string;
}

const EMPLOYER_API_BASE = '/api/employer';

const apiGet = <T>(path: string): Promise<T> => requestJson<T>(`${EMPLOYER_API_BASE}${path}`);

const apiPost = <T>(path: string, body?: unknown): Promise<T> =>
	requestJson<T>(`${EMPLOYER_API_BASE}${path}`, {
		method: 'POST',
		headers: { 'Content-Type': 'application/json' },
		body: body ? JSON.stringify(body) : undefined
	});

const apiPut = <T>(path: string, body: unknown): Promise<T> =>
	requestJson<T>(`${EMPLOYER_API_BASE}${path}`, {
		method: 'PUT',
		headers: { 'Content-Type': 'application/json' },
		body: JSON.stringify(body)
	});

// --- Job API wrappers ---

export const readJobWorkspace = (): Promise<JobWorkspaceResponse> => apiGet('/job-workspace');

export const listJobs = (): Promise<JobSummaryResponse[]> => apiGet('/jobs');

export const readJobDetail = (jobId: string): Promise<JobDetailResponse> => apiGet(`/jobs/${jobId}`);

export const createJob = (request: CreateJobRequest): Promise<JobDetailResponse> =>
	apiPost('/jobs', request);

export const updateJob = (jobId: string, request: UpdateJobRequest): Promise<JobDetailResponse> =>
	apiPut(`/jobs/${jobId}`, request);

export const publishJob = (jobId: string): Promise<JobDetailResponse> =>
	apiPost(`/jobs/${jobId}/publish`);

export const closeJob = (jobId: string): Promise<JobDetailResponse> =>
	apiPost(`/jobs/${jobId}/close`);

export const archiveJob = (jobId: string): Promise<JobDetailResponse> =>
	apiPost(`/jobs/${jobId}/archive`);

export const searchSkills = (query: string): Promise<SkillSearchResponse[]> =>
	apiGet(`/skills?q=${encodeURIComponent(query)}`);
