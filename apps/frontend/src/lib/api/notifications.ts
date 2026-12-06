import { appConfig } from '$config/app';
import { requestJson } from '$api/request';

export type NotificationDbo = {
	id: string;
	recipientUserId: string;
	type: string;
	title: string;
	body: string | null;
	payload: string;
	dedupeKey: string | null;
	readAt: string | null;
	createdAt: string;
};

export type NotificationPreferenceDbo = {
	userId: string;
	notificationType: string;
	channel: string;
	enabled: boolean;
	defaultEnabled: boolean;
	mandatory: boolean;
	updatedAt: string | null;
};

type PaginatedResponse<T> = {
	content: T[];
	totalElements: number;
	totalPages: number;
	number: number;
	size: number;
};

const baseUrl = () => `${appConfig.apiBaseUrl}/notifications`;

export const listNotifications = async (
	params: { unreadOnly?: boolean; page?: number; size?: number } = {}
): Promise<PaginatedResponse<NotificationDbo>> => {
	const searchParams = new URLSearchParams();
	if (params.unreadOnly) searchParams.set('unreadOnly', 'true');
	if (params.page !== undefined) searchParams.set('page', String(params.page));
	if (params.size !== undefined) searchParams.set('size', String(params.size));

	const query = searchParams.toString();
	const url = `${baseUrl()}${query ? `?${query}` : ''}`;

	return requestJson<PaginatedResponse<NotificationDbo>>(url);
};

export const getUnreadCount = async (): Promise<number> => {
	const result = await requestJson<{ count: number }>(`${baseUrl()}/unread-count`);
	return result.count;
};

export const markAsRead = async (id: string): Promise<void> => {
	await requestJson<void>(`${baseUrl()}/${id}/read`, { method: 'PATCH' });
};

export const markAllAsRead = async (): Promise<number> => {
	const result = await requestJson<{ updated: number }>(`${baseUrl()}/read-all`, { method: 'PATCH' });
	return result.updated;
};

export const deleteNotification = async (id: string): Promise<void> => {
	await requestJson<void>(`${baseUrl()}/${id}`, { method: 'DELETE' });
};

export const getPreferences = async (): Promise<NotificationPreferenceDbo[]> => {
	return requestJson<NotificationPreferenceDbo[]>(`${baseUrl()}/preferences`);
};

export const upsertPreference = async (
	preference: { notificationType: string; channel: string; enabled: boolean }
): Promise<NotificationPreferenceDbo> => {
	return requestJson<NotificationPreferenceDbo>(`${baseUrl()}/preferences`, {
		method: 'PUT',
		headers: { 'Content-Type': 'application/json' },
		body: JSON.stringify(preference)
	});
};
