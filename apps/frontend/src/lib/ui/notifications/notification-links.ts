export type NotificationPayload = Record<string, string | number | boolean | null | undefined>;

function parsePayload(raw: string): NotificationPayload {
	try {
		return JSON.parse(raw) as NotificationPayload;
	} catch {
		return {};
	}
}

export type NotificationLinkInfo = {
	href: string | null;
	label: string;
};

const typeLinkMaps: Record<
	string,
	{ route: (payload: NotificationPayload) => string | null; label: string }
> = {
	COMPANY_INVITE_ACCEPTED: {
		route: () => '/employer/company/manage',
		label: 'View team',
	},
};

export function getNotificationLink(type: string, payloadRaw: string): NotificationLinkInfo | null {
	const mapping = typeLinkMaps[type];
	if (!mapping) return null;

	const payload = parsePayload(payloadRaw);
	const href = mapping.route(payload);
	if (!href) return null;

	return { href, label: mapping.label };
}

export function getNotificationTypeLabel(type: string): string {
	const labels: Record<string, string> = {
		COMPANY_INVITE_ACCEPTED: 'Company invite accepted',
	};
	return labels[type] ?? type;
}
