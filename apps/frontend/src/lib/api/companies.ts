import { requestJson } from '$api/request';

const EMPLOYER_API_BASE = '/api/employer';

// --- Types ---

export interface CreateCompanyRequest {
	companyName: string;
	description?: string | null;
	website?: string | null;
	industry?: string | null;
	sizeRange?: string | null;
	location?: string | null;
	countryCode?: string | null;
}

export interface UpdateCompanyRequest {
	companyName?: string | null;
	description?: string | null;
	website?: string | null;
	industry?: string | null;
	sizeRange?: string | null;
	location?: string | null;
	countryCode?: string | null;
}

export interface CompanyResponse {
	companyId: string;
	companyName: string;
	sizeRange: string | null;
	industry: string | null;
	website: string | null;
	location: string | null;
	countryCode: string | null;
	description: string | null;
	verificationStatus: string;
	logoUrl: string | null;
	role: string;
	createdAt: string;
	updatedAt: string;
}

export interface InviteResponse {
	inviteId: string;
	companyId: string;
	invitedEmail: string;
	inviteToken: string;
	status: string;
	invitedByUserId: string;
	expiresAt: string;
	createdAt: string;
}

export interface InviteEmployerRequest {
	email: string;
}

export interface AcceptInviteRequest {
	token: string;
}

// --- API wrappers ---

export const createCompany = (request: CreateCompanyRequest): Promise<CompanyResponse> =>
	requestJson(`${EMPLOYER_API_BASE}/companies`, {
		method: 'POST',
		headers: { 'Content-Type': 'application/json' },
		body: JSON.stringify(request)
	});

export const getCurrentCompany = (): Promise<CompanyResponse | null> =>
	requestJson<CompanyResponse | null>(`${EMPLOYER_API_BASE}/companies/current`);

export const updateCompany = (request: UpdateCompanyRequest): Promise<CompanyResponse> =>
	requestJson(`${EMPLOYER_API_BASE}/companies/current`, {
		method: 'PUT',
		headers: { 'Content-Type': 'application/json' },
		body: JSON.stringify(request)
	});

export const inviteEmployer = (companyId: string, request: InviteEmployerRequest): Promise<InviteResponse> =>
	requestJson(`${EMPLOYER_API_BASE}/companies/${companyId}/invites`, {
		method: 'POST',
		headers: { 'Content-Type': 'application/json' },
		body: JSON.stringify(request)
	});

export const acceptInvite = (request: AcceptInviteRequest): Promise<CompanyResponse> =>
	requestJson(`${EMPLOYER_API_BASE}/invites/accept`, {
		method: 'POST',
		headers: { 'Content-Type': 'application/json' },
		body: JSON.stringify(request)
	});

export const listPendingInvites = (companyId: string): Promise<InviteResponse[]> =>
	requestJson(`${EMPLOYER_API_BASE}/companies/${companyId}/invites`);

export const cancelInvite = (companyId: string, inviteId: string): Promise<void> =>
	requestJson(`${EMPLOYER_API_BASE}/companies/${companyId}/invites/${inviteId}`, {
		method: 'DELETE'
	});
